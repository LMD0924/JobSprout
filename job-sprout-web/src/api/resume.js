import request from '../utils/request'

// 我的简历
export const getMyResume = () => request.get('/resume/my')

// 新建简历
export const createResume = (data) => request.post('/resume', data)

// 更新简历
export const updateResume = (id, data) => request.put(`/resume/${id}`, data)

// 删除简历
export const deleteResume = (id) => request.delete(`/resume/${id}`)
