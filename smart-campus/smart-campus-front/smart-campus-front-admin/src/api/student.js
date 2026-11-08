// 学生管理接口
// 与后端 /studentInfo 模块对齐：列表 / 新增 / 修改 / 删除 / 详情。
import request from '@/utils/request'

// 查询学生列表（后端模糊字段为 realNameFuzzy / studentNoFuzzy）
export function loadStudentList(params = {}) {
  return request({
    url: '/studentInfo/loadDataList',
    method: 'post',
    data: params
  })
}

// 新增学生
export function addStudent(data) {
  return request({
    url: '/studentInfo/add',
    method: 'post',
    data
  })
}

// 修改学生
export function updateStudent(data) {
  return request({
    url: '/studentInfo/update',
    method: 'post',
    data
  })
}

// 删除学生
export function deleteStudent(userId) {
  return request({
    url: '/studentInfo/delete',
    method: 'post',
    data: { userId }
  })
}

// 学生详情
export function getStudentDetail(userId) {
  return request({
    url: '/studentInfo/detail',
    method: 'post',
    data: { userId }
  })
}
