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

/** 文档 URL 与图片同规则，仅扩展名不同。 */
export const fileUrl = imageUrl

/** 上传聊天文档（doc/docx/pdf，最大 5 MB）。 */
export function uploadDocument(file, onUploadProgress) {
  const data = new FormData()
  data.append('file', file)
  return request.post('/user/files/docs', data, { timeout: 60000, onUploadProgress })
}

/** 带 token 下载文档；直接 window.open 会被网关鉴权拦截，因此走 fetch + blob。 */
export async function downloadFile(url, filename) {
  const token = localStorage.getItem('token')
  const response = await fetch(fileUrl(url), {
    headers: token ? { Authorization: `Bearer ${token}` } : {},
  })
  if (!response.ok) throw new Error(`下载失败（${response.status}）`)
  const blob = await response.blob()
  const link = document.createElement('a')
  const objectUrl = URL.createObjectURL(blob)
  link.href = objectUrl
  link.download = filename || url.split('/').pop()
  document.body.appendChild(link)
  link.click()
  link.remove()
  setTimeout(() => URL.revokeObjectURL(objectUrl), 2000)
}
