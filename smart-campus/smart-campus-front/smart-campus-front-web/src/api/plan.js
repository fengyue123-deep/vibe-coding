// 学生端学习计划接口
// 与后端 /studyPlan 模块对齐：计划列表 / 可选课程章节 / 新增计划 / 完成状态更新。
import request from '@/utils/request'

// 当前学生的学习计划列表（按日期、开始时间升序）
export function loadStudyPlanList() {
  return request({
    url: '/studyPlan/loadStudyPlanList',
    method: 'get'
  })
}

// 可添加计划的课程与章节选项（当前班级已开放课程）
export function loadPlanCourseOptions() {
  return request({
    url: '/studyPlan/loadStudyPlanCourseOptions',
    method: 'get'
  })
}

// 新增学习计划
export function addStudyPlan(data) {
  return request({
    url: '/studyPlan/addStudyPlan',
    method: 'post',
    data
  })
}

// 更新学习计划完成状态：completed 1已完成 0未完成
export function updatePlanCompleted(data) {
  return request({
    url: '/studyPlan/updateStudyPlanCompleted',
    method: 'post',
    data
  })
}
