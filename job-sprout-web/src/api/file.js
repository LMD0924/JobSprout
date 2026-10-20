import request from '@/utils/request'

/** 图片上传统一入口；不要手动设置 boundary，由浏览器自动生成。 */
export function uploadImage(file, onUploadProgress) {
  const data = new FormData()
  data.append('file', file)
  return request.post('/user/files/images', data, { timeout: 60000, onUploadProgress })
}

/** 兼容前后端分域部署，保存到数据库的仍然是相对 URL。 */
export function imageUrl(url) {
  if (!url || !url.startsWith('/api/')) return url || ''
  const apiBase = import.meta.env.VITE_API_BASE_URL || '/api'
  return `${apiBase.replace(/\/$/, '')}/${url.slice(5)}`
}
