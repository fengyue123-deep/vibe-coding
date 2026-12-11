// 学生登录接口
// 与后端 /studentAuth 模块对齐：验证码 / 登录 / 当前登录信息 / 退出登录。
import request from '@/utils/request'

// 获取图片验证码
export function getCaptcha() {
  return request({
    url: '/studentAuth/captcha',
    method: 'get'
  })
}

// 学生登录（账号支持登录账号、手机号或学号）
export function studentLogin(data) {
  return request({
    url: '/studentAuth/login',
    method: 'post',
    data
  })
}

// 获取当前登录学生信息（刷新页面后恢复登录态）
export function getLoginInfo() {
  return request({
    url: '/studentAuth/getLoginInfo',
    method: 'get'
  })
}

// 退出登录
export function studentLogout() {
  return request({
    url: '/studentAuth/logout',
    method: 'post'
  })
}
