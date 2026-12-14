package com.camp.service;

import com.camp.common.Result;
import com.camp.entity.AiChatMessage;
import com.camp.entity.AiChatSession;

import java.util.List;

/** 智能客服服务 */
public interface AiChatService {

    /** 创建一个新会话（空 title 由服务端生成） */
    AiChatSession createSession(Integer userId);

    /** 获取当前用户所有会话，按最后活跃时间倒序 */
    List<AiChatSession> listSessions(Integer userId);

    /** 获取某个会话的完整消息历史，按时间升序 */
    List<AiChatMessage> listMessages(Integer sessionId, Integer userId);

    /** 删除会话（连带消息） */
    boolean deleteSession(Integer sessionId, Integer userId);

    /**
     * 发送消息 → 调豆包 API → 落库 → 返回 AI 回复
     * @param sessionId 会话 ID，可为 null（为 null 时自动新建）
     * @param userId    当前用户
     * @param userText  用户输入
     * @return  AI 回复文本
     */
    Result<String> chat(Integer sessionId, Integer userId, String userText);
}
