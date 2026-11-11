// 资源管理静态模拟数据：后端接口就绪后由 src/api/resource.js 替换
const KB = 1024
const MB = 1024 * 1024

export const RESOURCE_TYPE_OPTIONS = [
  { value: 1, label: '视频' },
  { value: 2, label: '文档' },
  { value: 3, label: '音频' },
  { value: 4, label: '图片' }
]

const RESOURCE_TYPE_LABELS = {
  1: '视频',
  2: '文档',
  3: '音频',
  4: '图片'
}

const PROCESS_STATUS_META = {
  0: { label: '待处理', type: 'info' },
  1: { label: '处理中', type: 'warning' },
  2: { label: '已完成', type: 'success' },
  3: { label: '处理失败', type: 'danger' }
}

export const RESOURCE_TYPE_TAG = {
  1: 'primary',
  2: 'success',
  3: 'warning',
  4: 'info'
}

export function resourceTypeLabel(type) {
  return RESOURCE_TYPE_LABELS[type] || '未知'
}

export function processStatusMeta(status) {
  return PROCESS_STATUS_META[status] || { label: '未知', type: 'info' }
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

export function formatMediaInfo(row) {
  if (row.resourceType === 1 || row.resourceType === 3) {
    return formatDuration(row.duration)
  }
  if (row.resourceType === 2) {
    return row.pageCount ? `${row.pageCount} 页` : '-'
  }
  return '-'
}

export function formatDateTime(date) {
  const pad = (value) => String(value).padStart(2, '0')
  return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())} ${pad(date.getHours())}:${pad(date.getMinutes())}:${pad(date.getSeconds())}`
}

export const directoryTree = [
  {
    directoryId: 'root',
    directoryName: '全部资源',
    children: [
      {
        directoryId: 'dir-video',
        directoryName: '教学视频',
        children: [
          { directoryId: 'dir-video-java', directoryName: 'Java 程序设计', children: [] },
          { directoryId: 'dir-video-db', directoryName: '数据库原理', children: [] }
        ]
      },
      {
        directoryId: 'dir-doc',
        directoryName: '课件文档',
        children: [
          { directoryId: 'dir-doc-java', directoryName: 'Java 课件', children: [] },
          { directoryId: 'dir-doc-db', directoryName: '数据库课件', children: [] }
        ]
      },
      { directoryId: 'dir-audio', directoryName: '音频资料', children: [] },
      { directoryId: 'dir-image', directoryName: '图片素材', children: [] },
      { directoryId: 'dir-other', directoryName: '其他资料', children: [] }
    ]
  }
]

export const resourceList = [
  {
    resourceId: 'res-video-001',
    resourceName: 'Java 面向对象基础.mp4',
    resourceType: 1,
    fileExt: 'mp4',
    fileSize: 428.5 * MB,
    duration: 1825,
    pageCount: null,
    directoryId: 'dir-video-java',
    processStatus: 2,
    uploaderName: '王建国',
    createTime: '2026-11-08 09:20:00'
  },
  {
    resourceId: 'res-video-002',
    resourceName: 'JDK 安装与环境配置.mp4',
    resourceType: 1,
    fileExt: 'mp4',
    fileSize: 156 * MB,
    duration: 965,
    pageCount: null,
    directoryId: 'dir-video-java',
    processStatus: 2,
    uploaderName: '王建国',
    createTime: '2026-11-08 10:05:00'
  },
  {
    resourceId: 'res-video-003',
    resourceName: '集合框架源码解析.mp4',
    resourceType: 1,
    fileExt: 'mp4',
    fileSize: 512 * MB,
    duration: 2730,
    pageCount: null,
    directoryId: 'dir-video-java',
    processStatus: 1,
    uploaderName: '王建国',
    createTime: '2026-11-09 14:30:00'
  },
  {
    resourceId: 'res-video-004',
    resourceName: '数据库范式讲解.mp4',
    resourceType: 1,
    fileExt: 'mp4',
    fileSize: 302 * MB,
    duration: 2103,
    pageCount: null,
    directoryId: 'dir-video-db',
    processStatus: 2,
    uploaderName: '李静',
    createTime: '2026-11-07 16:12:00'
  },
  {
    resourceId: 'res-video-005',
    resourceName: '索引与执行计划.mp4',
    resourceType: 1,
    fileExt: 'mp4',
    fileSize: 286 * MB,
    duration: 1980,
    pageCount: null,
    directoryId: 'dir-video-db',
    processStatus: 3,
    uploaderName: '李静',
    createTime: '2026-11-09 17:45:00'
  },
  {
    resourceId: 'res-doc-001',
    resourceName: 'Java 第一章课件.pdf',
    resourceType: 2,
    fileExt: 'pdf',
    fileSize: 8.6 * MB,
    duration: 0,
    pageCount: 45,
    directoryId: 'dir-doc-java',
    processStatus: 2,
    uploaderName: '王建国',
    createTime: '2026-11-06 11:00:00'
  },
  {
    resourceId: 'res-doc-002',
    resourceName: 'Java 第二章课件.pptx',
    resourceType: 2,
    fileExt: 'pptx',
    fileSize: 12.4 * MB,
    duration: 0,
    pageCount: 36,
    directoryId: 'dir-doc-java',
    processStatus: 2,
    uploaderName: '王建国',
    createTime: '2026-11-07 09:15:00'
  },
  {
    resourceId: 'res-doc-003',
    resourceName: '数据库设计规范.pdf',
    resourceType: 2,
    fileExt: 'pdf',
    fileSize: 3.2 * MB,
    duration: 0,
    pageCount: 28,
    directoryId: 'dir-doc-db',
    processStatus: 2,
    uploaderName: '李静',
    createTime: '2026-11-05 15:40:00'
  },
  {
    resourceId: 'res-doc-004',
    resourceName: '实验指导书.docx',
    resourceType: 2,
    fileExt: 'docx',
    fileSize: 1.8 * MB,
    duration: 0,
    pageCount: 16,
    directoryId: 'dir-doc',
    processStatus: 2,
    uploaderName: '赵敏',
    createTime: '2026-11-04 10:20:00'
  },
  {
    resourceId: 'res-audio-001',
    resourceName: '数据库索引讲解.mp3',
    resourceType: 3,
    fileExt: 'mp3',
    fileSize: 24.6 * MB,
    duration: 1580,
    pageCount: null,
    directoryId: 'dir-audio',
    processStatus: 2,
    uploaderName: '李静',
    createTime: '2026-11-03 19:00:00'
  },
  {
    resourceId: 'res-audio-002',
    resourceName: '课程导学.mp3',
    resourceType: 3,
    fileExt: 'mp3',
    fileSize: 18.2 * MB,
    duration: 1120,
    pageCount: null,
    directoryId: 'dir-audio',
    processStatus: 2,
    uploaderName: '赵敏',
    createTime: '2026-11-02 08:50:00'
  },
  {
    resourceId: 'res-image-001',
    resourceName: 'ER 图示例.png',
    resourceType: 4,
    fileExt: 'png',
    fileSize: 860 * KB,
    duration: 0,
    pageCount: null,
    directoryId: 'dir-image',
    processStatus: 2,
    uploaderName: '李静',
    createTime: '2026-11-01 13:25:00'
  },
  {
    resourceId: 'res-image-002',
    resourceName: '架构示意图.png',
    resourceType: 4,
    fileExt: 'png',
    fileSize: 1.4 * MB,
    duration: 0,
    pageCount: null,
    directoryId: 'dir-image',
    processStatus: 2,
    uploaderName: '王建国',
    createTime: '2026-10-30 16:10:00'
  },
  {
    resourceId: 'res-doc-005',
    resourceName: '课程大纲.txt',
    resourceType: 2,
    fileExt: 'txt',
    fileSize: 26 * KB,
    duration: 0,
    pageCount: 3,
    directoryId: 'dir-other',
    processStatus: 2,
    uploaderName: '赵敏',
    createTime: '2026-10-28 09:00:00'
  }
]
