<script setup>
import { computed, nextTick, onBeforeUnmount, ref } from 'vue'
import Artplayer from 'artplayer'
import Hls from 'hls.js'
import { ElMessage } from 'element-plus'

import BaseDialog from '@/components/BaseDialog.vue'
import { getResourcePlayTicket } from '@/api/resource'

const props = defineProps({
  modelValue: {
    type: Boolean,
    default: false
  },
  row: {
    type: Object,
    default: null
  }
})

const emit = defineEmits(['update:modelValue'])

const dialogVisible = computed({
  get: () => props.modelValue,
  set: (val) => emit('update:modelValue', val)
})

const playerRef = ref(null)
const loading = ref(false)
let art = null

function destroyPlayer() {
  if (art) {
    art.destroy()
    art = null
  }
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

async function initPlayer() {
  if (!props.row?.resourceId) return
  loading.value = true
  try {
    // 播放器无法携带 adminToken，先换取短期播放凭证
    const { ticket, hls } = await getResourcePlayTicket(props.row.resourceId)
    const encodedTicket = encodeURIComponent(ticket)
    await nextTick()
    destroyPlayer()
    art = new Artplayer({
      container: playerRef.value,
      // 优先播放处理时生成的 HLS 切片；未生成切片（如重新上传的视频）时退回原始视频流
      url: hls
        ? `/api/resourceInfo/play/${encodedTicket}/index.m3u8`
        : `/api/resourceInfo/stream?ticket=${encodedTicket}`,
      type: hls ? 'm3u8' : undefined,
      customType: { m3u8: playM3u8 },
      autoplay: true,
      volume: 0.7,
      fullscreen: true,
      fullscreenWeb: true,
      setting: true,
      playbackRate: true,
      aspectRatio: true,
      pip: true,
      hotkey: true,
      theme: '#409eff',
      lang: 'zh-cn'
    })
    art.on('video:error', () => ElMessage.error('视频播放失败，可能是不支持的视频格式'))
  } catch (e) {
    // 接口异常已由请求拦截器提示，关闭弹窗即可
    emit('update:modelValue', false)
  } finally {
    loading.value = false
  }
}

onBeforeUnmount(destroyPlayer)
</script>

<template>
  <BaseDialog
    v-model="dialogVisible"
    class="video-player-dialog"
    :title="row?.resourceName || '视频播放'"
    width="80%"
    top="10vh"
    :show-cancel="false"
    :show-close="false"
    :draggable="false"
    :close-on-click-modal="true"
    content-padding="0"
    @opened="initPlayer"
    @close="destroyPlayer"
  >
    <div class="video-shell">
      <div ref="playerRef" v-loading="loading" class="video-player"></div>
      <!-- 悬浮标题与关闭按钮，代替弹窗标题栏，实现无边框效果 -->
      <div class="video-topbar">
        <span class="video-title" :title="row?.resourceName">{{ row?.resourceName || '视频播放' }}</span>
        <el-button class="video-close" circle text @click="dialogVisible = false">
          <el-icon><Close /></el-icon>
        </el-button>
      </div>
    </div>
  </BaseDialog>
</template>

<style scoped lang="scss">
// 视频弹窗：无标题栏、无圆角、无阴影，黑底直角铺满，占据屏幕 80% 宽高
.video-player-dialog {
  :deep(.el-dialog) {
    height: 80vh;
    padding: 0;
    border-radius: 0;
    background: #000;
    box-shadow: none;
    overflow: hidden;
  }

  // 隐藏默认标题栏，改用视频上的悬浮标题
  :deep(.el-dialog__header) {
    display: none;
  }

  :deep(.el-dialog__body) {
    height: 100%;
    padding: 0;
    overflow: hidden;
  }

  .video-shell {
    position: relative;
    height: 100%;
    min-height: 0;
    background: #000;
  }

  .video-player {
    width: 100%;
    height: 100%;
    background: #000;
  }

  .video-topbar {
    position: absolute;
    top: 0;
    left: 0;
    right: 0;
    z-index: 10;
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 12px;
    padding: 10px 16px;
    // 顶部渐隐，避免文字压在画面上看不清
    background: linear-gradient(rgba(0, 0, 0, 0.6), transparent);
    pointer-events: none;

    .video-title {
      overflow: hidden;
      text-overflow: ellipsis;
      white-space: nowrap;
      font-size: 14px;
      color: #fff;
      text-shadow: 0 1px 4px rgba(0, 0, 0, 0.6);
    }

    .video-close {
      flex-shrink: 0;
      color: #fff;
      background: rgba(0, 0, 0, 0.35);
      pointer-events: auto;

      &:hover {
        background: rgba(0, 0, 0, 0.6);
      }
    }
  }
}
</style>
