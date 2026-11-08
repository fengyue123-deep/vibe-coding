// 教师管理接口
// 与后端 /teacherInfo 模块对齐：列表 / 新增 / 修改 / 删除 / 详情。
import request from '@/utils/request'

// 查询教师列表（后端模糊字段为 realNameFuzzy / teacherNoFuzzy）
export function loadTeacherList(params = {}) {
  return request({
    url: '/teacherInfo/loadDataList',
    method: 'post',
    data: params
  })
}

// 新增教师
export function addTeacher(data) {
  return request({
    url: '/teacherInfo/add',
    method: 'post',
    data
  })
}

// 修改教师
export function updateTeacher(data) {
  return request({
    url: '/teacherInfo/update',
    method: 'post',
    data
  })
}

// 删除教师
export function deleteTeacher(userId) {
  return request({
    url: '/teacherInfo/delete',
    method: 'post',
    data: { userId }
  })
}

// 教师详情
export function getTeacherDetail(userId) {
  return request({
    url: '/teacherInfo/detail',
    method: 'post',
    data: { userId }
  })
}
