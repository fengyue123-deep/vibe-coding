// 习题管理接口
// 与后端 /questionInfo 模块对齐：列表 / 新增 / 修改 / 删除 / 详情。
import request from '@/utils/request'

const EMPTY_PAGE = { totalCount: 0, pageSize: 15, pageNo: 1, pageTotal: 0, list: [] }

// 查询习题列表（后端模糊字段为 questionContentFuzzy / knowledgePointFuzzy）
export async function loadQuestionList(params = {}) {
  const data = await request({
    url: '/questionInfo/loadDataList',
    method: 'post',
    data: params
  })
  return data || {
    ...EMPTY_PAGE,
    pageNo: params.pageNo || 1,
    pageSize: params.pageSize || 15
  }
}

// 新增习题
export function addQuestion(data) {
  return request({
    url: '/questionInfo/add',
    method: 'post',
    data
  })
}

// 修改习题
export function updateQuestion(data) {
  return request({
    url: '/questionInfo/update',
    method: 'post',
    data
  })
}

// 删除习题
export function deleteQuestion(questionId) {
  return request({
    url: '/questionInfo/delete',
    method: 'post',
    data: { questionId }
  })
}

// 习题详情（含选项）
export function getQuestionDetail(questionId) {
  return request({
    url: '/questionInfo/detail',
    method: 'post',
    data: { questionId }
  })
}

// 批量习题详情（含选项），试卷组卷选题使用
export function loadQuestionDetailList(questionIds) {
  return request({
    url: '/questionInfo/detailList',
    method: 'post',
    data: { questionIds }
  })
}
