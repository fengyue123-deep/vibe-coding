// 管理端个人中心接口
// 与后端 /adminProfile 模块对齐：个人资料 / 密码修改 / 头像上传。
import request from '@/utils/request'

// 当前登录用户的个人中心资料
export function getAdminProfile() {
  return request({
    url: '/adminProfile/getProfile',
    method: 'get'
  })
}

// 修改个人资料（姓名 / 性别 / 手机号 / 邮箱）
export function updateAdminProfile(data) {
  return request({
    url: '/adminProfile/updateProfile',
    method: 'post',
    data
  })
}

// 修改登录密码
export function updateAdminPassword(data) {
  return request({
    url: '/adminProfile/updatePassword',
    method: 'post',
    data
  })
}

// 上传头像图片（multipart/form-data）
export function uploadAdminAvatar(file) {
  const formData = new FormData()
  formData.append('file', file)
  return request({
    url: '/adminProfile/uploadAvatar',
    method: 'post',
    data: formData,
    headers: { 'Content-Type': 'multipart/form-data' }
  })
}
