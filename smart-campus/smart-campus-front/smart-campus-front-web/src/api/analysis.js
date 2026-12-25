// 学生端学习分析接口
// 与后端 /studyAnalysis 模块对齐：聚合课程学习进度 / 学习时长趋势 / 考试成绩 / 学习偏好。
import request from '@/utils/request'

// 当前学生的学习分析数据
export function getStudyAnalysis() {
  return request({
    url: '/studyAnalysis/getStudyAnalysis',
    method: 'get'
  })
}
