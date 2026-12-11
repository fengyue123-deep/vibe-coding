// 学生端课程接口
// 与后端 /courseInfo 模块对齐：课程列表 / 课程详情（章节、课时、资源）。
import request from '@/utils/request'

// 学生课程列表（当前班级关联的有效课程）
export function loadCourseInfoList() {
  return request({
    url: '/courseInfo/loadCourseInfoList',
    method: 'get'
  })
}

// 课程详情（含章节 → 课时 → 资源，学习进度为 mock 数据）
export function getCourseInfo(courseId) {
  return request({
    url: '/courseInfo/getCourseInfo',
    method: 'get',
    params: { courseId }
  })
}

// 课程封面（二进制流，需携带 studentToken，调用方自行生成 blob URL）
export function getCourseCover(resourceId) {
  return request({
    url: '/courseInfo/getCover',
    method: 'get',
    params: { resourceId },
    responseType: 'blob',
    showError: false
  })
}

// 视频播放凭证（播放器无法携带 studentToken，返回 { ticket, hls }）
export function getCoursePlayTicket(resourceId) {
  return request({
    url: '/courseInfo/getPlayTicket',
    method: 'get',
    params: { resourceId },
    showError: false
  })
}

// 下载课件（二进制响应，大文件不限制超时）
export function downloadCourseDoc(resourceId) {
  return request({
    url: '/courseInfo/download',
    method: 'get',
    params: { resourceId },
    responseType: 'blob',
    timeout: 0
  })
}

// 学习行为上报（静默接口：失败不弹错，交由后端定时落库）
export function reportStudy(data) {
  return request({
    url: '/studyRecord/report',
    method: 'post',
    data,
    showError: false
  })
}
