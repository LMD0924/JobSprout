import request from '../utils/request'

// 会话列表
export const getSessions = (params) => request.get('/chat/sessions', { params })

// 消息记录
export const getMessages = (sessionId, params) => request.get(`/chat/sessions/${sessionId}/messages`, { params })

// 发送消息
export const sendMessage = (sessionId, data) => request.post(`/chat/sessions/${sessionId}/messages`, data)

// 系统消息列表
export const getSystemMessages = (params) => request.get('/messages', { params })

// 标记已读
export const markRead = (messageId) => request.patch(`/messages/${messageId}/read`)

// 全部标记已读
export const markAllRead = () => request.patch('/messages/read-all')

// 未读数量
export const getUnreadCount = () => request.get('/messages/unread-count')
