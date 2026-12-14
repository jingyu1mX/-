import request from '../utils/request'

export const aiChat = {
  // 发送消息
  send: (sessionId, message) => request.post('/ai/chat/send', { sessionId, message }),
  // 当前用户的所有会话
  listSessions: () => request.get('/ai/chat/sessions'),
  // 会话消息历史
  listMessages: (sessionId) => request.get(`/ai/chat/session/${sessionId}`),
  // 新建空会话
  createSession: () => request.post('/ai/chat/session'),
  // 删除会话
  deleteSession: (sessionId) => request.delete(`/ai/chat/session/${sessionId}`)
}
