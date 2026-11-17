<script setup>
import { nextTick, onBeforeUnmount, ref } from 'vue'
import Artplayer from 'artplayer'
import Hls from 'hls.js'
import { ElMessage } from 'element-plus'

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
  <el-dialog
    :model-value="modelValue"
    :title="row?.resourceName || '视频播放'"
    width="900px"
    top="6vh"
    append-to-body
    destroy-on-close
    @update:model-value="emit('update:modelValue', $event)"
    @opened="initPlayer"
    @close="destroyPlayer"
  >
    <div ref="playerRef" v-loading="loading" class="video-player"></div>
  </el-dialog>
</template>

<style scoped lang="scss">
.video-player {
  width: 100%;
  height: 500px;
  background: #000;
  border-radius: var(--radius-base);
  overflow: hidden;
}
</style>
