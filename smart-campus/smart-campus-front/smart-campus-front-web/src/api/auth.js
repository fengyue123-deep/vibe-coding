// 学生登录接口
// 与后端 /studentAuth 模块对齐：登录 / 退出登录。
import request from '@/utils/request'

// 学生登录（账号支持手机号或学号）
export function studentLogin(data) {
  return request({
    url: '/studentAuth/login',
    method: 'post',
    data
  })
}

// 退出登录
export function studentLogout() {
  return request({
    url: '/studentAuth/logout',
    method: 'post'
  })
}
