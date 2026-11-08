// 班级管理接口
// 与后端 /classInfo 模块对齐：列表 / 新增 / 修改 / 删除 / 详情 / 表单下拉选项。
import request from '@/utils/request'

// 查询班级列表（后端模糊字段为 classNameFuzzy / classCodeFuzzy）
export function loadClassList(params = {}) {
  return request({
    url: '/classInfo/loadDataList',
    method: 'post',
    data: params
  })
}

// 新增班级
export function addClass(data) {
  return request({
    url: '/classInfo/add',
    method: 'post',
    data
  })
}

// 修改班级
export function updateClass(data) {
  return request({
    url: '/classInfo/update',
    method: 'post',
    data
  })
}

// 删除班级
export function deleteClass(classId) {
  return request({
    url: '/classInfo/delete',
    method: 'post',
    data: { classId }
  })
}

// 拖拽排序（传入拖拽后的班级ID顺序，下标 0 → 排序 1）
export function saveClassSort(classIds) {
  return request({
    url: '/classInfo/saveSort',
    method: 'post',
    data: { classIds }
  })
}

// 班级详情
export function getClassDetail(classId) {
  return request({
    url: '/classInfo/detail',
    method: 'post',
    data: { classId }
  })
}

// 专业下拉选项（可按院系过滤）
export function loadMajorOptions(departmentId) {
  return request({
    url: '/classInfo/getMajorOptions',
    method: 'get',
    params: departmentId ? { departmentId } : {}
  })
}

// 班级下拉选项（供学生 / 教师表单复用）
export function loadClassOptions() {
  return request({
    url: '/classInfo/getClassOptions',
    method: 'get'
  })
}

// 班主任下拉选项
export function loadTeacherOptions() {
  return request({
    url: '/classInfo/getTeacherOptions',
    method: 'get'
  })
}

// 班长下拉选项
export function loadStudentOptions() {
  return request({
    url: '/classInfo/getStudentOptions',
    method: 'get'
  })
}
