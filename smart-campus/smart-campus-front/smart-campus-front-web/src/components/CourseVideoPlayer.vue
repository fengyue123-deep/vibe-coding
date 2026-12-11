<script setup>
import { onBeforeUnmount, onMounted, ref, watch } from 'vue'
import Artplayer from 'artplayer'
import Hls from 'hls.js'
import { ElMessage } from 'element-plus'

import { getCoursePlayTicket, reportStudy } from '@/api/course'

const props = defineProps({
  // 视频资源ID（resource_info.resource_id）
  resourceId: {
    type: String,
    default: ''
  },
  // 课时名称，用于播放器标题
  title: {
    type: String,
    default: ''
  },
  // 课程ID，学习上报用
  courseId: {
    type: String,
    default: ''
  },
  // 课时ID，学习上报用
  lessonId: {
    type: String,
    default: ''
  },
  // 上次播放位置（秒），用于课时续播
  lastPosition: {
    type: Number,
    default: 0
  }
})

const emit = defineEmits(['progress'])

const playerRef = ref(null)
const loading = ref(false)
// 已观看的最大时间点，用于阻止快进
let maxWatched = 0
let art = null
let requestToken = 0

// 学习上报：累计媒体时间达到阈值后上报一次，暂停 / 切换时立即结算剩余时长
const REPORT_TYPE_VIDEO = 1
const REPORT_INTERVAL_SECONDS = 10
let reportTimer = null
let watchedSeconds = 0
let lastSampleTime = 0
let reportedStart = 0
let wasPlaying = false
let resumePosition = 0
// 当前播放会话归属，避免切换课时后把上一次的剩余时长记到新课时
let sessionCourseId = ''
let sessionLessonId = ''
let sessionResourceId = ''

function resetReportState() {
  watchedSeconds = 0
  lastSampleTime = 0
  reportedStart = 0
  wasPlaying = false
  resumePosition = 0
  sessionCourseId = ''
  sessionLessonId = ''
  sessionResourceId = ''
  if (reportTimer) {
    clearInterval(reportTimer)
    reportTimer = null
  }
}

// 结算本次观看并上报；force=true 时暂停 / 结束时立即上报剩余时长
function flushReport(force = false) {
  if (!art?.video || !sessionCourseId || !sessionLessonId || !sessionResourceId) {
    return
  }
  const video = art.video
  const current = Number(video.currentTime) || 0
  // 仅统计正常播放增量，规避异常跳转造成的时长污染
  if (!video.paused && current > lastSampleTime && current - lastSampleTime < 5) {
    watchedSeconds += current - lastSampleTime
  }
  lastSampleTime = current

  const duration = Math.round(watchedSeconds)
  if (duration <= 0 || (!force && duration < REPORT_INTERVAL_SECONDS)) {
    return
  }

  const videoDuration = Number.isFinite(video.duration) ? Math.round(video.duration) : 0
  const endPosition = Math.round(current)
  const progress = videoDuration > 0
    ? Math.min(100, Math.round((endPosition * 100) / videoDuration))
    : 0

  reportStudy({
    courseId: sessionCourseId,
    lessonId: sessionLessonId,
    resourceId: sessionResourceId,
    learnType: REPORT_TYPE_VIDEO,
    duration,
    startPosition: Math.round(reportedStart),
    endPosition,
    videoDuration,
    progress
  }).catch(() => {})

  watchedSeconds = 0
  reportedStart = current
  // 携带课时ID：切换课时时旧课时的收尾结算不应更新到新课时
  emit('progress', {
    lessonId: sessionLessonId,
    progress,
    completed: progress >= 100,
    position: endPosition
  })
}

function tick() {
  if (!art?.video) {
    return
  }
  const video = art.video
  const playing = !video.paused && !video.ended
  if (wasPlaying && !playing) {
    // 暂停 / 结束：立即结算剩余时长
    flushReport(true)
  }
  wasPlaying = playing
  if (playing) {
    flushReport(false)
  } else {
    lastSampleTime = Number(video.currentTime) || 0
  }
}

function destroyPlayer() {
  flushReport(true)
  resetReportState()
  if (art) {
    art.destroy()
    art = null
  }
  maxWatched = 0
}

// HLS 播放：hls.js 拉取切片索引后按片请求，避免大文件长连接被中断
function playM3u8(video, url, artplayer) {
  const destroyHls = () => {
    if (artplayer.hls) {
      artplayer.hls.destroy()
      artplayer.hls = null
    }
  }
  if (Hls.isSupported()) {
    destroyHls()
    const hls = new Hls({ maxBufferLength: 30 })
    hls.loadSource(url)
    hls.attachMedia(video)
    artplayer.hls = hls
    hls.on(Hls.Events.ERROR, (event, data) => {
      if (!data.fatal) return
      destroyHls()
      ElMessage.error('视频播放失败，视频切片损坏或格式不受支持')
    })
    artplayer.on('destroy', destroyHls)
    return
  }
  // Safari 等浏览器原生支持 HLS
  if (video.canPlayType('application/vnd.apple.mpegurl')) {
    video.src = url
    return
  }
  ElMessage.error('当前浏览器不支持 HLS 播放')
}

// 进度条已禁用拖动，这里兜底键盘 / 程序触发的跳转，只允许顺序播放
function bindSeekGuard() {
  const video = art?.video
  if (!video) {
    return
  }
  let restoring = false
  const onTimeUpdate = () => {
    if (!video.seeking && video.currentTime > maxWatched) {
      maxWatched = video.currentTime
    }
  }
  const onSeeking = () => {
    if (restoring || Math.abs(video.currentTime - maxWatched) <= 0.5) {
      return
    }
    restoring = true
    video.currentTime = maxWatched
    setTimeout(() => {
      restoring = false
    }, 0)
  }
  video.addEventListener('timeupdate', onTimeUpdate)
  video.addEventListener('seeking', onSeeking)
}

// 续播：恢复上次播放位置，并同步续播守卫与上报基准
function applyResume() {
  const video = art?.video
  if (!video) {
    return
  }
  const duration = Number(video.duration)
  if (resumePosition <= 0 || (Number.isFinite(duration) && resumePosition >= duration - 2)) {
    lastSampleTime = Number(video.currentTime) || 0
    return
  }
  maxWatched = resumePosition
  reportedStart = resumePosition
  lastSampleTime = resumePosition
  try {
    video.currentTime = resumePosition
  } catch (e) {
    // 忽略个别格式不支持定位的情况
  }
}

async function initPlayer() {
  if (!props.resourceId) {
    return
  }
  const token = ++requestToken
  loading.value = true
  try {
    // 播放器无法携带 studentToken，先换取短期播放凭证
    const { ticket, hls } = await getCoursePlayTicket(props.resourceId)
    if (token !== requestToken) {
      return
    }
    const encodedTicket = encodeURIComponent(ticket)
    resumePosition = Number(props.lastPosition) || 0
    sessionCourseId = props.courseId
    sessionLessonId = props.lessonId
    sessionResourceId = props.resourceId
    art = new Artplayer({
      container: playerRef.value,
      // 优先播放处理时生成的 HLS 切片；未生成切片时退回原始视频流
      url: hls
        ? `/api/courseInfo/play/${encodedTicket}/index.m3u8`
        : `/api/courseInfo/stream?ticket=${encodedTicket}`,
      type: hls ? 'm3u8' : undefined,
      customType: { m3u8: playM3u8 },
      autoplay: true,
      volume: 0.7,
      fullscreen: true,
      fullscreenWeb: true,
      // 学习场景限制倍速与画中画，并关闭快捷键跳转
      setting: false,
      playbackRate: false,
      aspectRatio: true,
      pip: false,
      hotkey: false,
      theme: '#2f6bff',
      lang: 'zh-cn'
    })
    bindSeekGuard()
    art.on('ready', () => {
      applyResume()
      reportTimer = setInterval(tick, 1000)
    })
    art.on('video:ended', () => flushReport(true))
    art.on('video:error', () => ElMessage.error('视频播放失败，可能是不支持的视频格式'))
  } catch (e) {
    if (token === requestToken) {
      ElMessage.error('视频加载失败，请稍后重试')
    }
  } finally {
    if (token === requestToken) {
      loading.value = false
    }
  }
}

function reload() {
  requestToken += 1
  destroyPlayer()
  initPlayer()
}

onMounted(reload)

watch(() => [props.resourceId, props.lessonId], reload)

onBeforeUnmount(() => {
  requestToken += 1
  destroyPlayer()
})
</script>

<template>
  <div class="course-video-player">
    <div ref="playerRef" v-loading="loading" class="video-stage"></div>
    <div v-if="!resourceId" class="video-placeholder">
      <i class="iconfont icon-play-cover"></i>
      <p>本节暂无视频，请查看右侧课件资料</p>
    </div>
  </div>
</template>

<style scoped>
.course-video-player {
  position: relative;
  overflow: hidden;
  aspect-ratio: 16 / 9;
  background: #0b1220;
  border-radius: 16px;
}

.video-stage {
  width: 100%;
  height: 100%;
}

/* 学习场景禁止拖动进度条：仅保留进度展示，屏蔽点击 / 拖动交互 */
.video-stage :deep(.art-progress),
.video-stage :deep(.art-progress *) {
  pointer-events: none;
  cursor: default;
}

.video-placeholder {
  position: absolute;
  inset: 0;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 12px;
  color: rgba(255, 255, 255, 0.72);
  background: linear-gradient(135deg, #1f2a44, #0b1220);
}

.video-placeholder .iconfont {
  font-size: 52px;
  opacity: 0.7;
}

.video-placeholder p {
  margin: 0;
  font-size: 14px;
}
</style>
