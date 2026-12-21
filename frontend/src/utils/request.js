import axios from 'axios'
import { ElMessage } from 'element-plus'
import router from '@/router'

const service = axios.create({
  baseURL: '/api',
  timeout: 15000
})

service.interceptors.request.use((config) => {
  const token = localStorage.getItem('cj_token')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

let redirecting = false

service.interceptors.response.use(
  (response) => {
    const res = response.data
    if (res.code === 200) {
      return res
    }
    ElMessage.error(res.msg || '操作失败')
    return Promise.reject(new Error(res.msg || '操作失败'))
  },
  (error) => {
    const status = error.response?.status
    const msg = error.response?.data?.msg
    if (status === 401) {
      // 主动退出登录后残留的请求也会 401，此时本地已无令牌，静默处理，不再提示“登录已过期”
      if (!localStorage.getItem('cj_token')) {
        return Promise.reject(error)
      }
      if (!redirecting) {
        redirecting = true
        ElMessage.error(msg || '登录已过期，请重新登录')
        localStorage.removeItem('cj_token')
        localStorage.removeItem('cj_user')
        router.push('/login').finally(() => {
          redirecting = false
        })
      }
    } else if (status === 403) {
      ElMessage.error(msg || '无权限访问')
    } else {
      ElMessage.error(msg || '网络异常，请稍后重试')
    }
    return Promise.reject(error)
  }
)

export default service