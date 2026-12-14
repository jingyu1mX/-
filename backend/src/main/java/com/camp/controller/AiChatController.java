package com.camp.controller;

import com.camp.common.Result;
import com.camp.entity.AiChatMessage;
import com.camp.entity.AiChatSession;
import com.camp.service.AiChatService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 智能客服：仅登录用户可用（JwtInterceptor 已拦截 /ai/** 无 token 请求）
 */
@RestController
@RequestMapping("/ai/chat")
public class AiChatController {

    @Autowired
    private AiChatService aiChatService;

    @Autowired
    private ObjectMapper objectMapper;

    /** 新建空会话 */
    @PostMapping("/session")
    public Result<AiChatSession> createSession(@RequestAttribute("userId") Integer userId) {
        return Result.success(aiChatService.createSession(userId));
    }

    /** 当前用户所有会话，按最后活跃倒序 */
    @GetMapping("/sessions")
    public Result<List<AiChatSession>> listSessions(@RequestAttribute("userId") Integer userId) {
        return Result.success(aiChatService.listSessions(userId));
    }

    /** 会话历史消息（按时间升序），归属校验在 service 内 */
    @GetMapping("/session/{sessionId}")
    public Result<List<AiChatMessage>> listMessages(@PathVariable Integer sessionId,
                                                     @RequestAttribute("userId") Integer userId) {
        return Result.success(aiChatService.listMessages(sessionId, userId));
    }

    /** 删除会话（连同消息） */
    @DeleteMapping("/session/{sessionId}")
    public Result<Object> deleteSession(@PathVariable Integer sessionId,
                                         @RequestAttribute("userId") Integer userId) {
        boolean ok = aiChatService.deleteSession(sessionId, userId);
        return ok ? Result.success() : Result.error("会话不存在或无权限");
    }

    /** 发消息 → 调豆包 → 返回 AI 回复 */
    @PostMapping("/send")
    public Result<Object> send(@RequestBody Map<String, Object> body,
                                @RequestAttribute("userId") Integer userId) {
        Integer sessionId = body.get("sessionId") == null ? null : ((Number) body.get("sessionId")).intValue();
        String text = (String) body.get("message");
        Result<String> r = aiChatService.chat(sessionId, userId, text);
        if (r.getCode() != 200) {
            return Result.error(r.getMessage());
        }
        // 解包 data 字符串为对象，前端直接用
        try {
            Map<String, Object> parsed = objectMapper.readValue(r.getData(), Map.class);
            Map<String, Object> full = new HashMap<>();
            full.put("code", 200);
            full.put("message", "ok");
            full.put("data", parsed);
            return Result.success(parsed);
        } catch (Exception e) {
            return Result.success(r.getData());
        }
    }
}
