// 专业管理接口
// 与后端 /majorInfo 模块对齐：列表 / 新增 / 修改 / 删除 / 详情 / 拖拽排序。
import request from '@/utils/request'

// 查询专业列表（后端模糊字段为 majorNameFuzzy / majorCodeFuzzy）
export function loadMajorList(params = {}) {
  return request({
    url: '/majorInfo/loadDataList',
    method: 'post',
    data: params
  })
}

// 新增专业
export function addMajor(data) {
  return request({
    url: '/majorInfo/add',
    method: 'post',
    data
  })
}

// 修改专业
export function updateMajor(data) {
  return request({
    url: '/majorInfo/update',
    method: 'post',
    data
  })
}

// 删除专业
export function deleteMajor(majorId) {
  return request({
    url: '/majorInfo/delete',
    method: 'post',
    data: { majorId }
  })
}

// 专业详情
export function getMajorDetail(majorId) {
  return request({
    url: '/majorInfo/detail',
    method: 'post',
    data: { majorId }
  })
}

// 拖拽排序（传入拖拽后的专业ID顺序，下标 0 → 排序 1）
export function saveMajorSort(majorIds) {
  return request({
    url: '/majorInfo/saveSort',
    method: 'post',
    data: { majorIds }
  })
}
