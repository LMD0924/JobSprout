import request from '../utils/request'

// 我的投递列表
export const getApplications = (params) => request.get('/applications', { params })

// 投递详情
export const getApplicationDetail = (id) => request.get(`/applications/${id}`)

// 撤回投递
export const withdrawApplication = (id) => request.delete(`/applications/${id}`)

// 获取投递统计（各状态数量）
export const getApplicationStats = () => request.get('/applications/stats')
