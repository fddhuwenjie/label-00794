import axios from 'axios'
import { showToast } from 'vant'
import router from '@/router'

const request = axios.create({
  baseURL: '/api',
  timeout: 30000
})

request.interceptors.request.use(
  config => {
    // 直接从 localStorage 读取 token，避免 Pinia 初始化问题
    const token = localStorage.getItem('user_token')
    if (token) {
      config.headers['Authorization'] = `Bearer ${token}`
    }
    return config
  },
  error => Promise.reject(error)
)

request.interceptors.response.use(
  response => {
    const res = response.data
    if (res.code !== 200) {
      showToast(res.message || '请求失败')
      if (res.code === 401) {
        // 清除本地存储
        localStorage.removeItem('user_token')
        localStorage.removeItem('user_info')
        router.push('/login')
      }
      return Promise.reject(new Error(res.message))
    }
    return res
  },
  error => {
    console.error('请求错误:', error)
    // 处理 HTTP 401 状态码
    if (error.response?.status === 401) {
      showToast('登录已过期，请重新登录')
      localStorage.removeItem('user_token')
      localStorage.removeItem('user_info')
      router.push('/login')
      return Promise.reject(error)
    }
    showToast(error.response?.data?.message || error.message || '网络错误')
    return Promise.reject(error)
  }
)

export default request
