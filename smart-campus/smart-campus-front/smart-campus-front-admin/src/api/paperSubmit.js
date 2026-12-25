// 考试批阅接口
// 与后端 /paperSubmit 模块对齐：提交列表 / 答卷详情 / 简答题人工批阅。
import request from '@/utils/request'

const EMPTY_PAGE = { totalCount: 0, pageSize: 15, pageNo: 1, pageTotal: 0, list: [] }

// 分页查询考试提交列表（按考试ID过滤，可再按提交状态筛选）
export async function loadPaperSubmitList(params = {}) {
  const data = await request({
    url: '/paperSubmit/loadDataList',
    method: 'post',
    data: params
  })
  return data || {
    ...EMPTY_PAGE,
    pageNo: params.pageNo || 1,
    pageSize: params.pageSize || 15
  }
}

// 答卷详情（逐题明细）
export function getPaperSubmitDetail(submitId) {
  return request({
    url: '/paperSubmit/detail',
    method: 'post',
    data: { submitId }
  })
}

// 简答题人工批阅
export function gradeAnswer(data) {
  return request({
    url: '/paperSubmit/gradeAnswer',
    method: 'post',
    data
  })
}

// 一键批阅：一次性提交同一份答卷的多道简答题批阅结果
export function gradePaperSubmitBatch(data) {
  return request({
    url: '/paperSubmit/gradeBatch',
    method: 'post',
    data
  })
}
