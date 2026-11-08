// 管理后台登录接口
// 与后端 /adminAuth 模块对齐：图片验证码 / 登录 / 退出登录。
import request from '@/utils/request'

// 获取图片验证码
export function getCaptcha() {
  return request({
    url: '/adminAuth/captcha',
    method: 'get'
  })
}

// 管理后台登录
export function adminLogin(data) {
  return request({
    url: '/adminAuth/login',
    method: 'post',
    data
  })
}

// 退出登录
export function adminLogout() {
  return request({
    url: '/adminAuth/logout',
    method: 'post'
  })
}
