package com.camp.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.camp.common.Result;
import com.camp.entity.AiChatMessage;
import com.camp.entity.AiChatSession;
import com.camp.mapper.AiChatMessageMapper;
import com.camp.mapper.AiChatSessionMapper;
import com.camp.service.AiChatService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.util.*;

/**
 * 智能客服服务实现
 * —— 会话级记忆：历史消息按 sessionId 取最近 N 条，结构化注入豆包 chat.completions 请求
 * —— 用户隔离：每个 session 绑定 userId，跨用户完全隔离
 */
@Slf4j
@Service
public class AiChatServiceImpl implements AiChatService {

    private static final int MAX_HISTORY = 20;
    /** 豆包方舟 API 端点（火山引擎方舟） */
    private static final String DOUBAO_ENDPOINT = "https://ark.cn-beijing.volces.com/api/v3/chat/completions";

    @Autowired
    private AiChatSessionMapper sessionMapper;

    @Autowired
    private AiChatMessageMapper messageMapper;

    @Autowired
    private ObjectMapper objectMapper;

    @Value("${camp.ai.model:}")
    private String modelId;

    @Value("${camp.ai.api-key:}")
    private String configApiKey;

    private final RestTemplate restTemplate = new RestTemplate();

    /**
     * 优先级：配置文件 camp.ai.api-key → 环境变量 Duo Bao_apikey（按用户原样指定，带空格）
     */
    private String resolveApiKey() {
        if (configApiKey != null && !configApiKey.trim().isEmpty()) {
            return configApiKey.trim();
        }
        String env = System.getenv("Duo Bao_apikey");
        return env == null ? "" : env.trim();
    }

    private String resolveModel() {
        return modelId == null ? "" : modelId.trim();
    }

    @Override
    public AiChatSession createSession(Integer userId) {
        AiChatSession s = new AiChatSession();
        s.setUserId(userId);
        s.setTitle("新对话");
        Date now = new Date();
        s.setLastTime(now);
        s.setCreateTime(now);
        s.setUpdateTime(now);
        sessionMapper.insert(s);
        return s;
    }

    @Override
    public List<AiChatSession> listSessions(Integer userId) {
        return sessionMapper.selectList(new QueryWrapper<AiChatSession>()
                .eq("user_id", userId)
                .orderByDesc("last_time")
        );
    }

    @Override
    public List<AiChatMessage> listMessages(Integer sessionId, Integer userId) {
        AiChatSession s = sessionMapper.selectById(sessionId);
        if (s == null || !s.getUserId().equals(userId)) {
            return Collections.emptyList();
        }
        return messageMapper.selectList(new QueryWrapper<AiChatMessage>()
                .eq("session_id", sessionId)
                .eq("user_id", userId)
                .orderByAsc("create_time")
        );
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteSession(Integer sessionId, Integer userId) {
        AiChatSession s = sessionMapper.selectById(sessionId);
        if (s == null || !s.getUserId().equals(userId)) {
            return false;
        }
        messageMapper.delete(new QueryWrapper<AiChatMessage>().eq("session_id", sessionId));
        sessionMapper.deleteById(sessionId);
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<String> chat(Integer sessionId, Integer userId, String userText) {
        if (userText == null || userText.trim().isEmpty()) {
            return Result.error("请输入内容");
        }

        // 豆包配置缺失时降级：用兜底回复替代真实 AI 调用
        String apiKey = resolveApiKey();
        String model = resolveModel();
        boolean doubaoReady = !apiKey.isEmpty() && !model.isEmpty();
        if (!doubaoReady) {
            log.warn("智能客服未配置 apiKey={} model={}，将使用降级回复",
                    apiKey.isEmpty() ? "未设置" : "已设置", model.isEmpty() ? "未设置" : "已设置");
        }

        // 2. 拿到（或新建）会话
        AiChatSession session;
        if (sessionId == null) {
            session = createSession(userId);
        } else {
            session = sessionMapper.selectById(sessionId);
            if (session == null || !session.getUserId().equals(userId)) {
                return Result.error("会话不存在");
            }
        }

        // 3. 保存用户消息
        AiChatMessage userMsg = new AiChatMessage();
        userMsg.setSessionId(session.getId());
        userMsg.setUserId(userId);
        userMsg.setRole("user");
        userMsg.setContent(userText);
        messageMapper.insert(userMsg);

        // 4. 结构化历史：取最近 MAX_HISTORY 条（不含 system），按时间升序注入豆包
        List<AiChatMessage> history = messageMapper.selectList(new QueryWrapper<AiChatMessage>()
                .eq("session_id", session.getId())
                .eq("user_id", userId)
                .orderByAsc("create_time")
                .last("LIMIT " + MAX_HISTORY)
        );

        // 5. 构建豆包 messages
        ArrayNode messages = objectMapper.createArrayNode();

        ObjectNode systemMsg = objectMapper.createObjectNode();
        systemMsg.put("role", "system");
        systemMsg.put("content", buildSystemPrompt(userId));
        messages.add(systemMsg);

        for (AiChatMessage m : history) {
            if ("system".equals(m.getRole())) continue;
            ObjectNode one = objectMapper.createObjectNode();
            one.put("role", m.getRole());
            one.put("content", m.getContent());
            messages.add(one);
        }

        // 6. 调豆包（或降级）
        String reply;
        if (doubaoReady) {
            try {
                reply = callDoubao(apiKey, model, messages);
            } catch (Exception e) {
                log.error("豆包调用失败: {}", e.getMessage(), e);
                reply = "抱歉，智能客服暂时无法响应，请稍后再试。";
            }
        } else {
            // 豆包未配置时的降级回复：仍然落库，保证会话历史完整
            reply = buildFallbackReply(userText);
        }

        // 7. 保存 assistant 回复
        AiChatMessage assistantMsg = new AiChatMessage();
        assistantMsg.setSessionId(session.getId());
        assistantMsg.setUserId(userId);
        assistantMsg.setRole("assistant");
        assistantMsg.setContent(reply);
        messageMapper.insert(assistantMsg);

        // 8. 更新会话
        session.setLastMessage(reply.length() > 200 ? reply.substring(0, 200) + "..." : reply);
        session.setLastTime(new Date());
        if (session.getTitle() == null || "新对话".equals(session.getTitle())) {
            String t = userText.trim();
            session.setTitle(t.length() > 20 ? t.substring(0, 20) : t);
        }
        session.setUpdateTime(new Date());
        sessionMapper.updateById(session);

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("sessionId", session.getId());
        data.put("reply", reply);
        try {
            return Result.success(objectMapper.writeValueAsString(data));
        } catch (Exception e) {
            return Result.success("{\"sessionId\":" + session.getId() + ",\"reply\":" + escapeJson(reply) + "}");
        }
    }

    private String escapeJson(String s) {
        return "\"" + (s == null ? "" : s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n")) + "\"";
    }

    private String buildSystemPrompt(Integer userId) {
        return "你是「露营地在线预约管理系统」的智能客服小助手，帮助露营者完成如下业务：\n"
                + "1) 查询个人信息、我的订单、我的收藏；\n"
                + "2) 推荐营地（按地区、类型、价位）；\n"
                + "3) 解释平台规则、协助商户入驻申请。\n"
                + "你当前服务的用户 ID = " + userId + "。用户未直接告知的信息，请引导他们说清楚。\n"
                + "回答友好、简洁，优先给出明确指引。不要编造营地、订单等具体业务数据。";
    }

    /** 豆包未配置时的关键词匹配兜底回复 */
    private String buildFallbackReply(String userText) {
        String t = userText.toLowerCase();
        if (t.contains("个人") || t.contains("资料") || t.contains("信息")) {
            return "💡 你可以点击右上角头像 → 「个人中心」查看和修改个人资料。";
        }
        if (t.contains("订单") || t.contains("预约")) {
            return "💡 你可以点击顶部导航「我的预约」查看所有订单，或在首页 → 登录后 → 右上角「我的预约」进入。";
        }
        if (t.contains("收藏")) {
            return "💡 顶部导航 → 「我的收藏」可以查看/取消收藏的营地。";
        }
        if (t.contains("推荐") || t.contains("找") || t.contains("营地")) {
            return "🌲 推荐你去「营地列表」页，按分类、地区、关键词筛选会更精准哦～目前系统有 山地露营、水岸露营、森林露营、草原露营、星空露营 五类。";
        }
        if (t.contains("入驻") || t.contains("商户") || t.contains("商家")) {
            return "🏪 商户入驻：登录后点击顶部导航「商户入驻」填写表单 → 管理员审核 → 通过后账号自动升级为商户角色。";
        }
        if (t.contains("登录") || t.contains("账号")) {
            return "🔑 登录入口在右上角，支持 登录 / 注册 / 忘记密码。";
        }
        return "🤖 你好！我目前处于离线模式（管理员尚未配置豆包 API），但我仍可以帮你导航：\n· 个人资料 → 右上角头像 → 个人中心\n· 我的订单 → 顶部导航「我的预约」\n· 推荐营地 → 营地列表页筛选\n· 商户入驻 → 顶部导航「商户入驻」";
    }

    private String callDoubao(String apiKey, String model, ArrayNode messages) throws Exception {
        ObjectNode body = objectMapper.createObjectNode();
        body.put("model", model);
        body.set("messages", messages);
        body.put("stream", false);
        body.put("temperature", 0.7);

        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "Bearer " + apiKey);
        headers.setContentType(MediaType.APPLICATION_JSON);

        String jsonBody = objectMapper.writeValueAsString(body);
        log.info("调用豆包 /chat/completions model={} messages={}", model, messages.size());

        HttpEntity<String> entity = new HttpEntity<>(jsonBody, headers);
        ResponseEntity<String> resp = restTemplate.postForEntity(DOUBAO_ENDPOINT, entity, String.class);

        if (!resp.getStatusCode().is2xxSuccessful() || resp.getBody() == null) {
            throw new RuntimeException("豆包返回非 2xx: " + resp.getStatusCode());
        }

        JsonNode root = objectMapper.readTree(resp.getBody());
        JsonNode choices = root.path("choices");
        if (!choices.isArray() || choices.size() == 0) {
            throw new RuntimeException("豆包返回无 choices：" + resp.getBody());
        }
        JsonNode message = choices.get(0).path("message");
        String content = message.path("content").asText("");
        return content.trim();
    }
}
