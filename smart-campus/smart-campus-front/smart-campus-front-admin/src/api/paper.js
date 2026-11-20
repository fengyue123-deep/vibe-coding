// 试卷管理接口
// 与后端 /paperInfo 模块对齐：列表 / 新增 / 修改 / 删除 / 详情。
import request from '@/utils/request'

const EMPTY_PAGE = { totalCount: 0, pageSize: 15, pageNo: 1, pageTotal: 0, list: [] }

// 查询试卷列表（后端模糊字段为 paperNameFuzzy）
export async function loadPaperList(params = {}) {
  const data = await request({
    url: '/paperInfo/loadDataList',
    method: 'post',
    data: params
  })
  return data || {
    ...EMPTY_PAGE,
    pageNo: params.pageNo || 1,
    pageSize: params.pageSize || 15
  }
}

// 新增试卷
export function addPaper(data) {
  return request({
    url: '/paperInfo/add',
    method: 'post',
    data
  })
}

// 修改试卷
export function updatePaper(data) {
  return request({
    url: '/paperInfo/update',
    method: 'post',
    data
  })
}

// 修改试卷状态（列表内启用 / 禁用）
export function updatePaperStatus(paperId, status) {
  return request({
    url: '/paperInfo/updateStatus',
    method: 'post',
    data: { paperId, status }
  })
}

// 删除试卷
export function deletePaper(paperId) {
  return request({
    url: '/paperInfo/delete',
    method: 'post',
    data: { paperId }
  })
}

// 试卷详情（含分组题目与选项）
export function getPaperDetail(paperId) {
  return request({
    url: '/paperInfo/detail',
    method: 'post',
    data: { paperId }
  })
}
