import request from '../utils/request'

// ============ 数据看板 ============
export const getDashboardData = () => request.get('/admin/dashboard')
export const getDashboardTrend = (range) => request.get('/admin/dashboard/trend', { params: { range } })

// ============ 用户管理 ============
export const getUsers = (params) => request.get('/admin/users', { params })
export const updateUserStatus = (id, status) => request.patch(`/admin/users/${id}/status`, { status })
export const deleteUser = (id) => request.delete(`/admin/users/${id}`)

// ============ 职位审核 ============
export const getPendingJobs = (params) => request.get('/admin/jobs', { params })
export const auditJob = (id, action, reason) => request.post(`/admin/jobs/${id}/audit`, { action, reason })
export const updateJobStatus = (id, status) => request.patch(`/admin/jobs/${id}/status`, { status })

// ============ 企业管理 ============
export const getCompanies = (params) => request.get('/admin/companies', { params })
export const auditCompany = (id, action, reason) => request.post(`/admin/companies/${id}/audit`, { action, reason })
export const updateCompanyStatus = (id, status) => request.patch(`/admin/companies/${id}/status`, { status })

// ============ 投递管理 ============
export const getAdminApplications = (params) => request.get('/admin/applications', { params })

// ============ 面经审核 ============
export const getExperiences = (params) => request.get('/admin/experiences', { params })
export const auditExperience = (id, action, reason) => request.post(`/admin/experiences/${id}/audit`, { action, reason })

// ============ 聊天监控 ============
export const getChatSessions = (params) => request.get('/admin/chat/sessions', { params })
export const getChatMessages = (sessionId, params) => request.get(`/admin/chat/sessions/${sessionId}/messages`, { params })

// ============ 消息通知 ============
export const getNotifications = (params) => request.get('/admin/notifications', { params })
export const createNotification = (data) => request.post('/admin/notifications', data)
export const deleteNotification = (id) => request.delete(`/admin/notifications/${id}`)

// ============ 系统配置 ============
export const getSystemSettings = () => request.get('/admin/settings')
export const updateSystemSettings = (data) => request.put('/admin/settings', data)

// 管理员操作日志（服务端分页）。
export const getOperationLogs = (params) => request.get('/admin/operation-logs', { params })
export const getBranding = () => request.get('/admin/branding')
