import axios from 'axios'
import { ElMessage } from 'element-plus'

const http = axios.create({
  baseURL: '/api',
  timeout: 20000
})

http.interceptors.request.use((config) => {
  const token = localStorage.getItem('pet_token')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

http.interceptors.response.use(
  (response) => response.data?.data,
  (error) => {
    const status = error.response?.status
    const message = error.response?.data?.message || '网络开小差了，请稍后再试'
    if (status === 401) {
      localStorage.removeItem('pet_token')
      localStorage.removeItem('pet_user')
      if (!location.pathname.startsWith('/login')) {
        ElMessage.warning('登录已失效，请重新登录')
        location.href = '/login'
      }
    } else {
      ElMessage.error(message)
    }
    return Promise.reject(new Error(message))
  }
)

export default http
