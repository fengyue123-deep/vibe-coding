// 管理端一级/二级菜单配置
// 与 src/router/index.js 路由表同步维护
export default [
  {
    code: 'home',
    name: '首页',
    icon: 'HomeFilled',
    children: [
      { code: 'homeDashboard', name: '数据看板', path: '/home/dashboard' }
    ]
  },
  {
    code: 'baseData',
    name: '基础数据',
    icon: 'Grid',
    children: [
      { code: 'baseDepartment', name: '院系管理', path: '/base-data/department' },
      { code: 'baseMajor', name: '专业管理', path: '/base-data/major' },
      { code: 'baseClass', name: '班级管理', path: '/base-data/class' },
      { code: 'baseStudent', name: '学生管理', path: '/base-data/student' },
      { code: 'baseTeacher', name: '教师管理', path: '/base-data/teacher' }
    ]
  },
  {
    code: 'resourceCenter',
    name: '资源中心',
    icon: 'FolderOpened',
    children: [
      { code: 'resourceManage', name: '资源管理', path: '/resource-center/resource' }
    ]
  },
  {
    code: 'teachBusiness',
    name: '教学业务',
    icon: 'Reading',
    children: [
      { code: 'teachCourse', name: '课程管理', path: '/teach-business/course' },
      { code: 'teachExercise', name: '习题管理', path: '/teach-business/exercise' },
      { code: 'teachPaper', name: '试卷管理', path: '/teach-business/paper' },
      { code: 'teachExam', name: '考试管理', path: '/teach-business/exam' }
    ]
  },
  {
    code: 'systemManage',
    name: '系统管理',
    icon: 'Setting',
    children: [
      { code: 'systemAnnouncement', name: '公告管理', path: '/system-manage/announcement' },
      { code: 'systemPermission', name: '权限管理', path: '/system-manage/permission' }
    ]
  }
]
