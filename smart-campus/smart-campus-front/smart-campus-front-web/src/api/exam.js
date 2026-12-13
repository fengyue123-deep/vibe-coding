// 学生端在线考试接口
// 与后端 /examInfo 模块对齐：考试列表（当前班级关联的启用考试）。
import request from '@/utils/request'

// 在线考试列表（后端按开考 / 截止时间计算 pending / ongoing / finished 状态）
export function loadExamInfoList() {
  return request({
    url: '/examInfo/loadExamInfoList',
    method: 'get'
  })
}

// 进入考试作答页（返回题目，不含答案）
export function getExamTake(examId) {
  return request({
    url: '/examInfo/take',
    method: 'get',
    params: { examId }
  })
}

// 提交考试作答（客观题自动判分，简答题待人工批阅）
export function submitExam(data) {
  return request({
    url: '/examInfo/submit',
    method: 'post',
    data
  })
}

// 查看考试成绩与答卷明细
export function getExamResult(examId) {
  return request({
    url: '/examInfo/result',
    method: 'get',
    params: { examId }
  })
}
