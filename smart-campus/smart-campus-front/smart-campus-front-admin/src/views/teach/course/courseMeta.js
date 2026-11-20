// 课程模块常量与格式化工具
export const COURSE_TYPES = [
  { value: 1, label: '必修', tag: 'danger' },
  { value: 2, label: '选修', tag: 'success' }
]

export const RECORD_STATUS_OPTIONS = [
  { value: 0, label: '录制中', tag: 'warning' },
  { value: 1, label: '录制完成', tag: 'success' }
]

export const RESOURCE_TYPES = [
  { value: 1, label: '视频' },
  { value: 2, label: '课件' },
  { value: 3, label: '课后习题' }
]

export function courseTypeLabel(value) {
  const item = COURSE_TYPES.find((type) => type.value === value)
  return item ? item.label : '-'
}

export function courseTypeTag(value) {
  const item = COURSE_TYPES.find((type) => type.value === value)
  return item ? item.tag : 'info'
}

export function recordStatusLabel(value) {
  const item = RECORD_STATUS_OPTIONS.find((status) => status.value === value)
  return item ? item.label : '-'
}

export function recordStatusTag(value) {
  const item = RECORD_STATUS_OPTIONS.find((status) => status.value === value)
  return item ? item.tag : 'info'
}

export function resourceTypeLabel(value) {
  const item = RESOURCE_TYPES.find((type) => type.value === value)
  return item ? item.label : '-'
}

// 秒 → 分:秒（超过 1 小时显示 时:分:秒）
export function formatDuration(seconds) {
  const total = Math.max(0, Number(seconds || 0))
  const hour = Math.floor(total / 3600)
  const minute = Math.floor((total % 3600) / 60)
  const second = total % 60
  const pad = (value) => String(value).padStart(2, '0')
  return hour > 0 ? `${hour}:${pad(minute)}:${pad(second)}` : `${minute}:${pad(second)}`
}

// 字节 → 可读大小
export function formatFileSize(bytes) {
  const size = Number(bytes || 0)
  if (size <= 0) return '-'
  if (size < 1024) return `${size} B`
  if (size < 1024 * 1024) return `${(size / 1024).toFixed(1)} KB`
  return `${(size / 1024 / 1024).toFixed(1)} MB`
}
