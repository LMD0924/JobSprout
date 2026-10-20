import request from '../utils/request'

// ============ 学生端 ============
export const getMyInterviews = (params) => request.get('/interviews', { params })
export const getInterviewDetail = (id) => request.get(`/interviews/${id}`)

// ============ 企业端 ============
export const getCompanyInterviews = (params) => request.get('/company/interviews', { params })
export const createInterview = (data) => request.post('/company/interviews', data)
export const updateInterview = (id, data) => request.put(`/company/interviews/${id}`, data)
export const cancelInterview = (id) => request.delete(`/company/interviews/${id}`)
export const submitEvaluation = (id, data) => request.post(`/company/interviews/${id}/evaluation`, data)

// ============ 面经 ============
export const getInterviewExperiences = (params) => request.get('/interview-experiences', { params })
export const createInterviewExperience = (data) => request.post('/interview-experiences', data)
