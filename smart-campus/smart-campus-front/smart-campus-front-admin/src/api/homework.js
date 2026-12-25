// 课后习题批改接口
// 与后端 /homework 模块对齐：课程习题树 / 学生提交情况 / 答卷详情 / 简答题人工批阅。
import request from '@/utils/request'

const EMPTY_PAGE = { totalCount: 0, pageSize: 15, pageNo: 1, pageTotal: 0, list: [] }

// 加载课程章节 / 课时 / 课后习题树
export async function loadCourseHomeworkTree(courseId) {
  const data = await request({
    url: '/homework/loadCourseHomeworkTree',
    method: 'post',
    data: { courseId }
  })
  return data || []
}

// 分页查询课后习题学生提交情况（含未提交学生）
export async function loadHomeworkSubmitList(params = {}) {
  const data = await request({
    url: '/homework/loadSubmitList',
    method: 'post',
    data: params
  })
  return data || {
    ...EMPTY_PAGE,
    pageNo: params.pageNo || 1,
    pageSize: params.pageSize || 15
  }
}

// 学生课后习题答卷详情（逐题明细）
export function getHomeworkSubmitDetail(submitId) {
  return request({
    url: '/homework/detail',
    method: 'post',
    data: { submitId }
  })
}

// 简答题人工批阅
export function gradeHomeworkAnswer(data) {
  return request({
    url: '/homework/gradeAnswer',
    method: 'post',
    data
  })
}

// 一键批阅：一次性提交同一份答卷的多道简答题批阅结果
export function gradeHomeworkBatch(data) {
  return request({
    url: '/homework/gradeBatch',
    method: 'post',
    data
  })
}
