import axios from 'axios'

const request = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || '/api',
  timeout: 10000,
  headers: { 'Content-Type': 'application/json' },
})

request.interceptors.request.use((config) => {
  if (config.data instanceof FormData) config.headers.delete('Content-Type')
  const token = localStorage.getItem('token')
  if (token) config.headers.Authorization = `Bearer ${token}`
  return config
})

let redirecting = false
function handleUnauthorized() {
  localStorage.removeItem('token')
  localStorage.removeItem('userInfo')
  // 并发请求可能同时收到 401，加锁避免重复跳转造成 /home <-> /login 反复横跳。
  if (redirecting) return
  redirecting = true
  const path = window.location.pathname
  // 欢迎页是公开页，即使首页数据请求失败也不应把用户踢到登录页。
  if (path !== '/' && !path.startsWith('/login')) {
    const redirect = encodeURIComponent(path + window.location.search)
    window.location.href = `/login?redirect=${redirect}`
  }
}

request.interceptors.response.use(
  (response) => {
    const result = response.data
    if (result && typeof result.code === 'number' && result.code !== 200) {
      if (result.code === 401) handleUnauthorized()
      return Promise.reject(Object.assign(new Error(result.message || '请求失败'), { response, result }))
    }
    return result
  },
  (error) => {
    if (error.response?.status === 401) handleUnauthorized()
    const result = error.response?.data
    if (result && typeof result === 'object') {
      error.result = result
      if (result.message) error.message = result.message
    }
    return Promise.reject(error)
  },
)

export default request
