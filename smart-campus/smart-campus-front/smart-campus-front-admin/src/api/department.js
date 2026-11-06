// 院系管理接口
// 与后端 /departmentInfo 模块对齐：列表 / 新增 / 修改 / 删除 / 详情 / 下拉选项。
import request from '@/utils/request'

// 查询院系列表（后端模糊字段为 departmentNameFuzzy / departmentCodeFuzzy）
export function loadDepartmentList(params = {}) {
  return request({
    url: '/departmentInfo/loadDataList',
    method: 'post',
    data: params
  })
}

// 新增院系
export function addDepartment(data) {
  return request({
    url: '/departmentInfo/add',
    method: 'post',
    data
  })
}

// 修改院系
export function updateDepartment(data) {
  return request({
    url: '/departmentInfo/update',
    method: 'post',
    data
  })
}

// 删除院系
export function deleteDepartment(departmentId) {
  return request({
    url: '/departmentInfo/delete',
    method: 'post',
    data: { departmentId }
  })
}

// 院系详情
export function getDepartmentDetail(departmentId) {
  return request({
    url: '/departmentInfo/detail',
    method: 'post',
    data: { departmentId }
  })
}

// 院系下拉选项（供专业、班级等模块复用）
export function loadDepartmentOptions() {
  return request({
    url: '/departmentInfo/getDepartmentOptions',
    method: 'get'
  })
}

// 拖拽排序（传入拖拽后的院系ID顺序，下标 0 → 排序 1）
export function saveDepartmentSort(departmentIds) {
  return request({
    url: '/departmentInfo/saveSort',
    method: 'post',
    data: { departmentIds }
  })
}
