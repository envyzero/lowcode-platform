import axios from 'axios'
import NProgress from 'nprogress'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'

const service = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || '/api',
  timeout: 15000,
  headers: { 'Content-Type': 'application/json' }
})

service.interceptors.request.use(
  config => {
    NProgress.start()
    const userStore = useUserStore()
    if (userStore.token) {
      config.headers.Authorization = `Bearer ${userStore.token}`
    }
    return config
  },
  error => {
    NProgress.done()
    return Promise.reject(error)
  }
)

let isRefreshing = false
let refreshSubscribers: ((token: string) => void)[] = []

function subscribeTokenRefresh(cb: (token: string) => void) {
  refreshSubscribers.push(cb)
}

function onRefreshed(token: string) {
  refreshSubscribers.forEach(cb => cb(token))
  refreshSubscribers = []
}

service.interceptors.response.use(
  response => {
    NProgress.done()
    const res = response.data
    if (res instanceof Blob) {
      return res
    }
    if (res.code !== 200) {
      ElMessage.error(res.msg || '请求失败')
      if (res.code === 401 || res.code === 500) {
        const userStore = useUserStore()
        if (res.code === 401) {
          userStore.logout()
        }
      }
      return Promise.reject(new Error(res.msg || '请求失败'))
    }
    return res
  },
  async error => {
    NProgress.done()
    const originalRequest = error.config
    if (error.response?.status === 401 && !originalRequest._retry) {
      if (isRefreshing) {
        return new Promise(resolve => {
          subscribeTokenRefresh((token: string) => {
            originalRequest.headers.Authorization = `Bearer ${token}`
            resolve(service(originalRequest))
          })
        })
      }
      originalRequest._retry = true
      isRefreshing = true
      const userStore = useUserStore()
      try {
        const success = await userStore.tryRefreshToken()
        isRefreshing = false
        if (success) {
          onRefreshed(userStore.token)
          return service(originalRequest)
        }
      } catch (e) {
        isRefreshing = false
        await userStore.logout()
        return Promise.reject(e)
      }
    }
    ElMessage.error(error.message || '网络错误')
    console.error('[request error]', error.config?.url, 'status=', error.response?.status, 'data=', error.response?.data)
    return Promise.reject(error)
  }
)

export default service