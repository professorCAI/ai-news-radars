import axios from 'axios'
import { ElMessage } from 'element-plus'

// 所有请求都以 /api 开头（vite.config.js 里代理到 http://localhost:8080）
const http = axios.create({ baseURL: '/api', timeout: 15000 })

// 请求拦截器：自动带上 token
http.interceptors.request.use((config) => {
  const token = localStorage.getItem('token')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

// 响应拦截器：统一处理 { code, message, data }
http.interceptors.response.use(
  (res) => {
    const body = res.data
    if (body && body.code === 0) {
      return body.data // 业务成功，直接返回 data
    }
    const message = (body && body.message) || '请求失败'
    ElMessage.error(message)
    return Promise.reject(new Error(message))
  },
  (err) => {
    const status = err.response?.status
    if (status === 401) {
      localStorage.removeItem('token')
      localStorage.removeItem('user')
      ElMessage.error('登录已过期，请重新登录')
      if (!location.pathname.startsWith('/login')) {
        location.href = '/login'
      }
    } else {
      const message = err.response?.data?.message || err.message || '网络异常'
      ElMessage.error(message)
    }
    return Promise.reject(err)
  }
)

export default http
