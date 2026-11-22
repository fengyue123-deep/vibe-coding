// 考试管理接口
// 与后端 /examInfo 模块对齐：列表 / 新增 / 修改 / 删除 / 详情 / 下拉选项。
import request from '@/utils/request'

const EMPTY_PAGE = { totalCount: 0, pageSize: 15, pageNo: 1, pageTotal: 0, list: [] }

// 查询考试列表（后端模糊字段为 examNameFuzzy）
export async function loadExamList(params = {}) {
  const data = await request({
    url: '/examInfo/loadDataList',
    method: 'post',
    data: params
  })
  return data || {
    ...EMPTY_PAGE,
    pageNo: params.pageNo || 1,
    pageSize: params.pageSize || 15
  }
}

// 新增考试
export function addExam(data) {
  return request({
    url: '/examInfo/add',
    method: 'post',
    data
  })
}

// 修改考试
export function updateExam(data) {
  return request({
    url: '/examInfo/update',
    method: 'post',
    data
  })
}

// 修改考试状态（列表内启用 / 停用）
export function updateExamStatus(examId, status) {
  return request({
    url: '/examInfo/updateStatus',
    method: 'post',
    data: { examId, status }
  })
}

// 删除考试
export function deleteExam(examId) {
  return request({
    url: '/examInfo/delete',
    method: 'post',
    data: { examId }
  })
}

// 考试详情
export function getExamDetail(examId) {
  return request({
    url: '/examInfo/detail',
    method: 'post',
    data: { examId }
  })
}

// 考试表单下拉选项（考试试卷 / 所属课程 / 参考班级）
export function loadExamFormOptions() {
  return request({
    url: '/examInfo/getExamFormOptions',
    method: 'get'
  })
}
