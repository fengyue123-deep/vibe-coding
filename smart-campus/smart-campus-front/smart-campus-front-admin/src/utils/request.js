import axios from 'axios'
import { ElMessage } from 'element-plus'

import { useUserStore } from '@/stores/user'

// 管理端统一请求实例
// baseURL 固定为 /api：开发环境由 vite 代理转发到管理端后端，生产环境可由环境变量拼接外部域名。
const request = axios.create({
  baseURL: '/api',
  timeout: 15000
})

// 请求拦截器：写入登录 token
request.interceptors.request.use((config) => {
  const userStore = useUserStore()
  if (userStore.token) {
    config.headers.adminToken = userStore.token
  }
  return config
})

// 响应拦截器：解包统一响应 ResponseVo，code === 200 时直接返回业务数据
request.interceptors.response.use(
  (response) => {
    const res = response.data
    if (res.code === 200) {
      return res.data
    }
    ElMessage.error(res.info || '请求失败')
    return Promise.reject(new Error(res.info || '请求失败'))
  },
  (error) => {
    ElMessage.error(error.message || '网络异常，请稍后重试')
    return Promise.reject(error)
  }
)

export default request
