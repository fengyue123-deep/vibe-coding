import { computed, reactive } from 'vue'
import { ElMessage } from 'element-plus'

import { abortUploadTask, getUploadTaskStatus, uploadChunk } from '@/api/resource'

// 同时上传的文件数量
const MAX_CONCURRENT = 5
// 处理状态轮询间隔
const STATUS_POLL_INTERVAL = 2000
// 单文件处理最长等待次数（约 10 分钟）
const STATUS_POLL_MAX = 300

function delay(ms) {
  return new Promise((resolve) => setTimeout(resolve, ms))
}

/**
 * 资源分片上传组合式函数
 * 负责分片切分、并发控制、进度统计与处理状态轮询；文件列表刷新的时机通过 onTaskFinished 回调交给页面。
 */
export function useResourceUpload(options = {}) {
  const tasks = reactive([])

  const uploadingCount = computed(
    () => tasks.filter((task) => task.phase === 'waiting' || task.phase === 'uploading').length
  )
  const processingCount = computed(() => tasks.filter((task) => task.phase === 'processing').length)
  const finishedCount = computed(() => tasks.filter((task) => task.phase === 'success').length)
  const totalCount = computed(() => tasks.length)

  function pump() {
    const active = tasks.filter((task) => task.phase === 'uploading').length
    let slots = MAX_CONCURRENT - active
    for (const task of tasks) {
      if (slots <= 0) break
      if (task.phase === 'waiting') {
        task.phase = 'uploading'
        slots -= 1
        runTask(task)
      }
    }
  }

  async function runTask(task) {
    try {
      for (let index = 0; index < task.totalChunks; index += 1) {
        const start = index * task.chunkSize
        const end = Math.min(start + task.chunkSize, task.file.size)
        await uploadChunk({
          resourceId: task.resourceId,
          chunkIndex: index,
          chunk: task.file.slice(start, end)
        })
        task.progress = Math.round(((index + 1) / task.totalChunks) * 100)
      }
      task.phase = 'processing'
      task.progress = 100
      pollProcessing(task)
    } catch (e) {
      task.phase = 'error'
      task.error = e.message || '上传失败'
      // 清理服务端未完成的任务，避免列表长期停留在“上传中”
      try {
        await abortUploadTask(task.resourceId)
      } catch (abortError) {
        // 取消失败由请求拦截器提示，这里仅更新本地状态
      }
      options.onTaskFinished?.(task)
      pump()
    }
  }

  async function pollProcessing(task) {
    for (let attempt = 0; attempt < STATUS_POLL_MAX; attempt += 1) {
      await delay(STATUS_POLL_INTERVAL)
      if (task.phase !== 'processing') return
      let status
      try {
        status = await getUploadTaskStatus(task.resourceId)
      } catch (e) {
        continue
      }
      if (status === 3) {
        task.phase = 'success'
        ElMessage.success(`「${task.name}」上传完成`)
        options.onTaskFinished?.(task)
        pump()
        return
      }
      if (status === 4 || status === 5) {
        task.phase = 'error'
        task.error = status === 4 ? '视频转码失败' : '文件处理失败'
        ElMessage.error(`「${task.name}」处理失败`)
        options.onTaskFinished?.(task)
        pump()
        return
      }
    }
    if (task.phase === 'processing') {
      task.phase = 'error'
      task.error = '处理超时，请稍后刷新列表查看'
      options.onTaskFinished?.(task)
      pump()
    }
  }

  /**
   * 加入上传任务：created 与 files 顺序一一对应
   */
  function addTasks(created, files) {
    created.forEach((item, index) => {
      tasks.push({
        resourceId: item.resourceId,
        name: item.resourceName,
        size: item.fileSize,
        chunkSize: item.chunkSize,
        totalChunks: item.totalChunks,
        file: files[index],
        phase: 'waiting',
        progress: 0,
        error: ''
      })
    })
    pump()
  }

  /**
   * 清理已完成（成功 / 失败）的文件记录
   */
  function clearFinished() {
    for (let index = tasks.length - 1; index >= 0; index -= 1) {
      if (tasks[index].phase === 'success' || tasks[index].phase === 'error') {
        tasks.splice(index, 1)
      }
    }
  }

  return {
    tasks,
    uploadingCount,
    processingCount,
    finishedCount,
    totalCount,
    addTasks,
    clearFinished
  }
}
