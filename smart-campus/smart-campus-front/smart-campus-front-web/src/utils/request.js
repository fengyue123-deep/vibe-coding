import axios from 'axios'
import { ElMessage } from 'element-plus'

import { useUserStore } from '@/stores/user'

// 学生端统一请求实例
// baseURL 固定为 /api，开发环境由 vite 代理转发到用户端后端服务。
const request = axios.create({
  baseURL: '/api',
  timeout: 15000
})

// 登录失效统一处理：清空登录态并跳转登录页
function handleUnauthorized(message) {
  const userStore = useUserStore()
  userStore.logout()
  ElMessage.error(message || '登录已过期，请重新登录')
  if (window.location.pathname !== '/login') {
    const redirect = encodeURIComponent(window.location.pathname + window.location.search)
    window.location.href = `/login?redirect=${redirect}`
  }
}

// 请求拦截器：写入登录 token
request.interceptors.request.use((config) => {
  const userStore = useUserStore()
  if (userStore.token) {
    config.headers.studentToken = userStore.token
  }
  return config
})

// 响应拦截器：解包统一响应 ResponseVo，code === 200 时直接返回业务数据
request.interceptors.response.use(
  (response) => {
    // 文件下载等二进制响应不做统一解包，交由调用方处理
    if (response.config.responseType === 'blob') {
      return response
    }
    const res = response.data
    if (res.code === 200) {
      return res.data
    }
    if (res.code === 401) {
      handleUnauthorized(res.info)
      return Promise.reject(new Error(res.info || '登录已过期，请重新登录'))
    }
    // 调用方可通过 showError: false 关闭默认错误弹窗（如静默上报场景）
    if (response.config.showError !== false) {
      ElMessage.error(res.info || '请求失败')
    }
    return Promise.reject(new Error(res.info || '请求失败'))
  },
  (error) => {
    // 业务侧标识拦截器已处理（如登录失效跳转），不再重复弹错
    if (error.config?.handled) {
      return Promise.reject(error)
    }
    if (error.config?.showError !== false) {
      ElMessage.error(error.message || '网络异常，请稍后重试')
    }
    return Promise.reject(error)
  }
)

export default request
