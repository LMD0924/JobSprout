import request from '../utils/request'
import { getMyResume } from './resume'

// 职位列表（带分页/筛选）
export const getJobList = (params) => request.get('/jobs', { params })

// 职位详情
export const getJobDetail = (id) => request.get(`/jobs/${id}`)

// 发布职位（企业端）
export const createJob = (data) => request.post('/jobs', data)

// 更新职位
export const updateJob = (id, data) => request.put(`/jobs/${id}`, data)

// 删除/下架职位
export const deleteJob = (id) => request.delete(`/jobs/${id}`)

// 投递职位
export const applyJob = async (id, data = {}) => {
  // 列表和详情共用默认简历获取逻辑，禁止发送空 resumeId。
  let resumeId = data.resumeId
  if (!resumeId) resumeId = (await getMyResume()).data?.id
  if (!resumeId) throw new Error('简历不能为空')
  return request.post(`/jobs/${id}/apply`, { ...data, resumeId })
}

// 收藏职位
export const favoriteJob = (id) => request.post(`/jobs/${id}/favorite`)

// 取消收藏
export const unfavoriteJob = (id) => request.delete(`/jobs/${id}/favorite`)

// 推荐职位
export const getRecommendedJobs = () => request.get('/jobs/recommend')
