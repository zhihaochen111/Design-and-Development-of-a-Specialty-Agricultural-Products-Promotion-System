import axios from 'axios'
import { ElMessage } from 'element-plus'

const http = axios.create({
  baseURL: '/api',
  timeout: 20000,
})

http.interceptors.request.use((config) => {
  const token = localStorage.getItem('sc_token')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

http.interceptors.response.use(
  (response) => {
    const body = response.data
    if (body && typeof body === 'object' && 'code' in body) {
      if (body.code === 0) {
        return body.data
      }
      const message = body.message || '请求失败'
      if (body.code === 401) {
        localStorage.removeItem('sc_token')
        localStorage.removeItem('sc_user')
        if (!location.pathname.startsWith('/login')) {
          const back = encodeURIComponent(location.pathname + location.search)
          location.href = `/login?redirect=${back}`
        }
      }
      ElMessage.error(message)
      return Promise.reject(Object.assign(new Error(message), { code: body.code }))
    }
    return body
  },
  (error) => {
    const message =
      error?.response?.data?.message ||
      (error.code === 'ECONNABORTED' ? '请求超时，请检查后端服务是否已启动' : '网络异常，请检查后端服务是否已启动')
    ElMessage.error(message)
    return Promise.reject(new Error(message))
  }
)

export default http
