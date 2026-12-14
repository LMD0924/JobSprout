import request from '../utils/request'

// ============ AI 模拟面试 ============
export const aiInterviewStart = (data) => request.post('/interviews/ai/start', data)
export const aiInterviewSubmit = (id, data) => request.post(`/interviews/ai/${id}/submit`, data)
export const aiInterviewHistory = () => request.get('/interviews/ai/history')
export const aiInterviewDetail = (id) => request.get(`/interviews/ai/${id}`)

// ============ AI 简历诊断 / 人岗匹配 / 技能 / Offer ============
export const aiResumeDiagnose = (data) => request.post('/resume/ai/diagnose', data)
export const aiResumeHistory = () => request.get('/resume/ai/history')
export const aiResumeDetail = (id) => request.get(`/resume/ai/${id}`)
export const matchJob = (jobId) => request.get(`/match/job/${jobId}`)
export const matchJobs = () => request.get('/match/jobs')
export const saveSkills = (data) => request.post('/user/skills', data)
export const getSkills = () => request.get('/user/skills')
export const createOffer = (data) => request.post('/offers', data)
export const myOffers = () => request.get('/offers/mine')
export const companyOffers = () => request.get('/offers/company')
export const respondOffer = (id, accept) => request.post(`/offers/${id}/respond`, { accept })
export const offerDetail = (id) => request.get(`/offers/${id}`)

// ============ 面经社区增强 ============
export const toggleExpLike = (id) => request.post(`/interview-experiences/${id}/like`)
export const getExpComments = (id) => request.get(`/interview-experiences/${id}/comments`)
export const postExpComment = (id, data) => request.post(`/interview-experiences/${id}/comments`, data)
export const viewExp = (id) => request.post(`/interview-experiences/${id}/view`)

// ============ 信誉度深化 ============
export const creditOverview = () => request.get('/credit/my')
export const creditRecords = (params) => request.get('/credit/records', { params })
export const creditAppeal = (data) => request.post('/credit/appeal', data)
export const creditRanking = () => request.get('/credit/ranking')
export const handleAppeal = (id, data) => request.post(`/credit/admin/appeal/${id}/handle`, data)

// ============ 数据统计 ============
export const statsOverview = () => request.get('/stats/my/overview')
export const statsFunnel = () => request.get('/stats/my/funnel')
export const statsTrend = () => request.get('/stats/my/trend')
export const statsSalary = () => request.get('/stats/my/salary')
export const statsAbility = () => request.get('/stats/my/ability')
export const companyFunnel = () => request.get('/stats/company/funnel')
export const companyStatsOverview = () => request.get('/stats/company/overview')
export const auditOverview = () => request.get('/stats/audit/overview')
export const auditRisk = () => request.get('/stats/audit/risk')
export const auditTrend = () => request.get('/stats/audit/trend')

// ============ 消息增强 ============
export const recallMessage = (id) => request.post(`/chat/messages/${id}/recall`)

// ============ 语音消息上传 ============
export function uploadAudio(blob, duration) {
  const data = new FormData()
  const ext = blob.type.includes('mp3') ? 'mp3' : blob.type.includes('ogg') ? 'ogg' : 'webm'
  data.append('file', new File([blob], `voice.${ext}`, { type: blob.type || 'audio/webm' }))
  data.append('duration', String(Math.round(duration || 0)))
  return request.post('/user/files/audio', data, { timeout: 60000, params: { duration: Math.round(duration || 0) } })
}

// 语音文件 URL 兼容分域部署（与 imageUrl 同规则）
export function audioUrl(url) {
  if (!url || !url.startsWith('/api/')) return url || ''
  const apiBase = import.meta.env.VITE_API_BASE_URL || '/api'
  return `${apiBase.replace(/\/$/, '')}/${url.slice(5)}`
}
