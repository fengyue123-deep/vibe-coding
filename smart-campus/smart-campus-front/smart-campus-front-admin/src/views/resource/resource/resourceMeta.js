// 资源管理展示元数据与格式化工具（与后端 resource_info 字段保持一致）
const KB = 1024
const MB = 1024 * 1024

export const RESOURCE_TYPE_OPTIONS = [
  { value: 1, label: '视频' },
  { value: 2, label: '图片' },
  { value: 3, label: '文档' },
  { value: 4, label: '压缩包' },
  { value: 5, label: '其他' }
]

const RESOURCE_TYPE_LABELS = {
  1: '视频',
  2: '图片',
  3: '文档',
  4: '压缩包',
  5: '其他'
}

export const RESOURCE_TYPE_TAG = {
  1: 'primary',
  2: 'success',
  3: 'warning',
  4: 'info',
  5: 'info'
}

// 状态:1上传中 2转码中 3上传成功 4转码失败 5上传失败
const STATUS_META = {
  1: { label: '上传中', type: 'info' },
  2: { label: '转码中', type: 'warning' },
  3: { label: '已完成', type: 'success' },
  4: { label: '转码失败', type: 'danger' },
  5: { label: '上传失败', type: 'danger' }
}

export function resourceTypeLabel(type) {
  return RESOURCE_TYPE_LABELS[type] || '未知'
}

export function resourceStatusMeta(status) {
  return STATUS_META[status] || { label: '未知', type: 'info' }
}

export function formatFileSize(size) {
  if (!size) return '-'
  if (size < KB) return `${size} B`
  if (size < MB) return `${(size / KB).toFixed(1)} KB`
  if (size < MB * KB) return `${(size / MB).toFixed(1)} MB`
  return `${(size / MB / KB).toFixed(2)} GB`
}

export function formatDuration(seconds) {
  if (!seconds) return '-'
  const pad = (value) => String(value).padStart(2, '0')
  const hour = Math.floor(seconds / 3600)
  const minute = Math.floor((seconds % 3600) / 60)
  const second = seconds % 60
  return hour > 0 ? `${hour}:${pad(minute)}:${pad(second)}` : `${pad(minute)}:${pad(second)}`
}

// 媒体信息：目前仅视频有可识别时长
export function formatMediaInfo(row) {
  if (row?.resourceType === 1) {
    return formatDuration(row.duration)
  }
  return '-'
}
