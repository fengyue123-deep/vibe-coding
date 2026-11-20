// 课程管理接口
// 与后端 /courseInfo 模块对齐：课程主体维护 + 课程编排（章节 → 课时 → 课时资源）。
import request from '@/utils/request'

const EMPTY_PAGE = { totalCount: 0, pageSize: 15, pageNo: 1, pageTotal: 0, list: [] }

// ---------- 课程 ----------

// 查询课程列表（后端模糊字段为 courseNameFuzzy）
export async function loadCourseList(params = {}) {
  const data = await request({
    url: '/courseInfo/loadDataList',
    method: 'post',
    data: params
  })
  return data || {
    ...EMPTY_PAGE,
    pageNo: params.pageNo || 1,
    pageSize: params.pageSize || 15
  }
}

// 课程详情
export function getCourseDetail(courseId) {
  return request({
    url: '/courseInfo/detail',
    method: 'post',
    data: { courseId }
  })
}

// 新增课程
export function addCourse(data) {
  return request({
    url: '/courseInfo/add',
    method: 'post',
    data
  })
}

// 修改课程
export function updateCourse(data) {
  return request({
    url: '/courseInfo/update',
    method: 'post',
    data
  })
}

// 切换课程启用状态（列表滑动开关）
export function updateCourseStatus({ courseId, status }) {
  return request({
    url: '/courseInfo/updateStatus',
    method: 'post',
    data: { courseId, status }
  })
}

// 删除课程（级联清理章节 / 课时 / 资源 / 班级关联）
export function deleteCourse(courseId) {
  return request({
    url: '/courseInfo/delete',
    method: 'post',
    data: { courseId }
  })
}

// ---------- 课程编排（章节 / 课时 / 课时资源） ----------

// 加载课程章节列表
export function loadChapterList(courseId) {
  return request({
    url: '/courseInfo/loadChapterList',
    method: 'post',
    data: { courseId }
  })
}

// 加载章节下的课时列表
export function loadLessonList(chapterId) {
  return request({
    url: '/courseInfo/loadLessonList',
    method: 'post',
    data: { chapterId }
  })
}

// 加载课时关联的资源列表
export function loadLessonResourceList(lessonId) {
  return request({
    url: '/courseInfo/loadLessonResourceList',
    method: 'post',
    data: { lessonId }
  })
}

// 课程编排整体保存（章节、课时、课时资源一次性写入）
export function saveCourseArrangement(payload) {
  return request({
    url: '/courseInfo/saveArrangement',
    method: 'post',
    data: payload
  })
}

// ---------- 表单下拉选项 ----------

// 课程表单下拉：班级 / 教师选项复用班级模块接口
export async function loadCourseFormOptions() {
  const [classOptions, teacherOptions] = await Promise.all([
    request({ url: '/classInfo/getClassOptions', method: 'get' }),
    request({ url: '/classInfo/getTeacherOptions', method: 'get' })
  ])
  return {
    classes: (classOptions || []).map((item) => ({ classId: item.id, className: item.name })),
    teachers: (teacherOptions || []).map((item) => ({ userId: item.id, realName: item.name }))
  }
}
