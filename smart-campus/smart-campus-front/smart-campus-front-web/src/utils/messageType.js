// 消息类型元数据：与后端 MessageTypeEnum 对齐（1课程通知 2考试安排 3课后习题批阅 4考试批阅 5公告消息）
export const MESSAGE_TYPE_META = {
  1: { label: '课程通知', icon: 'icon-courses', theme: 'green' },
  2: { label: '考试安排', icon: 'icon-menu-exam', theme: 'orange' },
  3: { label: '课后习题批阅', icon: 'icon-homework', theme: 'purple' },
  4: { label: '考试批阅', icon: 'icon-homework', theme: 'cyan' },
  5: { label: '公告消息', icon: 'icon-sys_message', theme: 'blue' }
}

// 消息类型展示顺序
export const MESSAGE_TYPES = [1, 2, 3, 4, 5]

// 获取消息类型图标 / 主题 / 文案，未识别的类型兜底为普通消息
export function getMessageMeta(type) {
  return MESSAGE_TYPE_META[type] || { label: '消息', icon: 'icon-menu-message', theme: 'blue' }
}
