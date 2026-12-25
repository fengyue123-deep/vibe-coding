// 学生端课后习题接口
// 与后端 /homework 模块对齐：作答页 / 提交 / 结果查看。
import request from '@/utils/request'

// 进入课后习题作答（返回题目，不含答案）；redo=true 表示重做
export function getHomeworkTake(courseResourceId, redo = false) {
  return request({
    url: '/homework/take',
    method: 'get',
    params: { courseResourceId, redo }
  })
}

// 提交课后习题作答（客观题自动判分，简答题待人工批阅）
export function submitHomework(data) {
  return request({
    url: '/homework/submit',
    method: 'post',
    data
  })
}

// 查看课后习题结果与答卷明细
export function getHomeworkResult(courseResourceId) {
  return request({
    url: '/homework/result',
    method: 'get',
    params: { courseResourceId }
  })
}
