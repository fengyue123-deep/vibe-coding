// 学生端个人中心接口
// 与后端 /studentProfile 模块对齐：个人资料 / 密码修改 / 头像上传。
import request from '@/utils/request'

// 当前学生的个人中心资料（基本信息 + 学籍信息 + 学习成就）
export function getStudentProfile() {
  return request({
    url: '/studentProfile/getProfile',
    method: 'get'
  })
}

// 修改个人资料（姓名 / 性别 / 手机号 / 邮箱）
export function updateStudentProfile(data) {
  return request({
    url: '/studentProfile/updateProfile',
    method: 'post',
    data
  })
}

// 修改登录密码
export function updateStudentPassword(data) {
  return request({
    url: '/studentProfile/updatePassword',
    method: 'post',
    data
  })
}

// 上传头像图片（multipart/form-data）
export function uploadStudentAvatar(file) {
  const formData = new FormData()
  formData.append('file', file)
  return request({
    url: '/studentProfile/uploadAvatar',
    method: 'post',
    data: formData,
    headers: { 'Content-Type': 'multipart/form-data' }
  })
}
