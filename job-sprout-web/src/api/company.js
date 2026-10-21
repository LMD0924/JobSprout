import request from '../utils/request'

// ============ 企业信息 ============
export const getCompanyInfo = () => request.get('/company/info')
export const updateCompanyInfo = (data) => request.put('/company/info', data)

// ============ 职位管理（企业端） ============
export const getCompanyJobs = (params) => request.get('/company/jobs', { params })
export const createCompanyJob = (data) => request.post('/company/jobs', data)
export const updateCompanyJob = (id, data) => request.put(`/company/jobs/${id}`, data)
export const deleteCompanyJob = (id) => request.delete(`/company/jobs/${id}`)
export const toggleJobStatus = (id, status) => request.patch(`/company/jobs/${id}/status`, { status })

// ============ 简历管理 ============
export const getResumes = (params) => request.get('/company/resumes', { params })
export const getResumeDetail = (id) => request.get(`/company/resumes/${id}`)
export const updateResumeStatus = (id, status) => request.patch(`/company/resumes/${id}/status`, { status })

// ============ 工作台数据 ============
export const getDashboardStats = () => request.get('/company/dashboard')
export const getRecentApplications = () => request.get('/company/dashboard/recent')
export const getInterviewSchedule = (range) => request.get('/company/dashboard/schedule', { params: { range } })

// 独立企业主页与企业自有职位详情（含审核信息）。
export const getCompanyDetail = (id) => request.get(`/company/${id}`)
export const getCompanyJobDetail = (id) => request.get(`/company/jobs/${id}`)
