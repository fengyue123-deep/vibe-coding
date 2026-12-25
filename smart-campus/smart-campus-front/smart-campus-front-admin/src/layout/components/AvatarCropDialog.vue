<script setup>
import { computed, nextTick, ref, watch } from 'vue'
import { ElMessage } from 'element-plus'

const props = defineProps({
  // 弹窗显隐
  modelValue: {
    type: Boolean,
    default: false
  },
  // 待裁剪的图片文件
  file: {
    type: Object,
    default: null
  },
  // 上传中状态
  loading: {
    type: Boolean,
    default: false
  }
})

const emit = defineEmits(['update:modelValue', 'confirm', 'reselect', 'closed'])

// 裁剪视口尺寸（正方形，展示为圆形蒙层）
const VIEW_SIZE = 300
// 输出头像尺寸（正方形像素）
const OUTPUT_SIZE = 400
const MIN_ZOOM = 1
const MAX_ZOOM = 3

const imageEl = ref(null)
// 用于展示的本地图片地址（blob URL）
const imageSrc = ref('')
const naturalSize = ref({ width: 0, height: 0 })
const imageReady = ref(false)
// 相对「铺满视口」基础比例的缩放倍数
const zoom = ref(1)
// 图片左上角相对裁剪视口的偏移（px）
const offset = ref({ x: 0, y: 0 })
const dragging = ref(false)
let dragStart = null

const visible = computed({
  get: () => props.modelValue,
  set: (value) => emit('update:modelValue', value)
})

// 基础比例：让图片短边铺满视口
const baseScale = computed(() => {
  if (!naturalSize.value.width || !naturalSize.value.height) {
    return 1
  }
  return Math.max(VIEW_SIZE / naturalSize.value.width, VIEW_SIZE / naturalSize.value.height)
})

const scale = computed(() => baseScale.value * zoom.value)
const displayWidth = computed(() => naturalSize.value.width * scale.value)
const displayHeight = computed(() => naturalSize.value.height * scale.value)

const imageStyle = computed(() => ({
  width: `${displayWidth.value}px`,
  height: `${displayHeight.value}px`,
  transform: `translate(${offset.value.x}px, ${offset.value.y}px)`
}))

// 约束偏移，保证图片始终铺满裁剪视口
function clampOffset() {
  const minX = Math.min(0, VIEW_SIZE - displayWidth.value)
  const minY = Math.min(0, VIEW_SIZE - displayHeight.value)
  offset.value.x = Math.min(0, Math.max(minX, offset.value.x))
  offset.value.y = Math.min(0, Math.max(minY, offset.value.y))
}

function centerImage() {
  offset.value.x = (VIEW_SIZE - displayWidth.value) / 2
  offset.value.y = (VIEW_SIZE - displayHeight.value) / 2
  clampOffset()
}

// 调整缩放：以视口中心为锚点，保持中心对应的图片位置不变
function setZoom(nextZoom) {
  const clamped = Math.min(MAX_ZOOM, Math.max(MIN_ZOOM, Number(nextZoom) || 1))
  if (clamped === zoom.value || !imageReady.value) {
    zoom.value = clamped
    return
  }
  const centerX = (VIEW_SIZE / 2 - offset.value.x) / displayWidth.value
  const centerY = (VIEW_SIZE / 2 - offset.value.y) / displayHeight.value
  zoom.value = clamped
  offset.value.x = VIEW_SIZE / 2 - centerX * displayWidth.value
  offset.value.y = VIEW_SIZE / 2 - centerY * displayHeight.value
  clampOffset()
}

function releaseImageSrc() {
  if (imageSrc.value) {
    URL.revokeObjectURL(imageSrc.value)
  }
  imageSrc.value = ''
}

function resetState() {
  releaseImageSrc()
  naturalSize.value = { width: 0, height: 0 }
  imageReady.value = false
  zoom.value = 1
  offset.value = { x: 0, y: 0 }
  dragging.value = false
  dragStart = null
}

// 弹窗打开且有文件时，生成本地预览地址
watch(
  () => [props.modelValue, props.file],
  () => {
    if (props.modelValue && props.file) {
      resetState()
      imageSrc.value = URL.createObjectURL(props.file)
    }
  },
  { immediate: true }
)

function onImageLoad() {
  const img = imageEl.value
  if (!img) {
    return
  }
  naturalSize.value = { width: img.naturalWidth, height: img.naturalHeight }
  imageReady.value = true
  zoom.value = 1
  nextTick(centerImage)
}

function onImageError() {
  ElMessage.error('图片加载失败，请重新选择')
}

function onPointerDown(event) {
  if (!imageReady.value || props.loading) {
    return
  }
  dragging.value = true
  dragStart = { x: event.clientX, y: event.clientY, ox: offset.value.x, oy: offset.value.y }
  event.currentTarget?.setPointerCapture?.(event.pointerId)
}

function onPointerMove(event) {
  if (!dragging.value || !dragStart) {
    return
  }
  offset.value.x = dragStart.ox + (event.clientX - dragStart.x)
  offset.value.y = dragStart.oy + (event.clientY - dragStart.y)
  clampOffset()
}

function onPointerUp(event) {
  dragging.value = false
  dragStart = null
  event.currentTarget?.releasePointerCapture?.(event.pointerId)
}

function onWheel(event) {
  if (!imageReady.value || props.loading) {
    return
  }
  setZoom(zoom.value + (event.deltaY < 0 ? 0.1 : -0.1))
}

// 按当前偏移与缩放裁剪为正方形图片文件
function handleConfirm() {
  const img = imageEl.value
  if (!img || !imageReady.value) {
    ElMessage.warning('图片尚未加载完成')
    return
  }
  const cropSize = VIEW_SIZE / scale.value
  const sourceX = Math.min(naturalSize.value.width - cropSize, Math.max(0, -offset.value.x / scale.value))
  const sourceY = Math.min(naturalSize.value.height - cropSize, Math.max(0, -offset.value.y / scale.value))

  const canvas = document.createElement('canvas')
  canvas.width = OUTPUT_SIZE
  canvas.height = OUTPUT_SIZE
  const ctx = canvas.getContext('2d')
  // 透明图片（png / webp）裁剪后铺白底
  ctx.fillStyle = '#ffffff'
  ctx.fillRect(0, 0, OUTPUT_SIZE, OUTPUT_SIZE)
  ctx.drawImage(img, sourceX, sourceY, cropSize, cropSize, 0, 0, OUTPUT_SIZE, OUTPUT_SIZE)

  canvas.toBlob((blob) => {
    if (!blob) {
      ElMessage.error('裁剪失败，请重试')
      return
    }
    emit('confirm', new File([blob], 'avatar.jpg', { type: 'image/jpeg' }))
  }, 'image/jpeg', 0.92)
}

function handleReselect() {
  emit('reselect')
}

function handleCancel() {
  visible.value = false
}

function handleClosed() {
  resetState()
  emit('closed')
}
</script>

<template>
  <el-dialog
    v-model="visible"
    title="裁剪头像"
    width="420px"
    append-to-body
    :close-on-click-modal="false"
    :close-on-press-escape="!loading"
    :show-close="!loading"
    @closed="handleClosed"
  >
    <div class="crop-body">
      <div
        class="crop-viewport"
        @pointerdown="onPointerDown"
        @pointermove="onPointerMove"
        @pointerup="onPointerUp"
        @pointercancel="onPointerUp"
        @wheel.prevent="onWheel"
      >
        <img
          v-if="imageSrc"
          ref="imageEl"
          class="crop-image"
          :class="{ 'is-dragging': dragging }"
          :src="imageSrc"
          :style="imageStyle"
          alt="待裁剪头像"
          draggable="false"
          @load="onImageLoad"
          @error="onImageError"
        />
        <div class="crop-mask"></div>
      </div>

      <div class="crop-toolbar">
        <span class="toolbar-label">缩放</span>
        <el-slider
          class="zoom-slider"
          :model-value="zoom"
          :min="MIN_ZOOM"
          :max="MAX_ZOOM"
          :step="0.01"
          :disabled="!imageReady || loading"
          @input="setZoom"
        />
        <span class="zoom-value">{{ zoom.toFixed(1) }}x</span>
      </div>
      <p class="crop-tip">在图片上按住拖动调整位置，滑动滑块或滚轮缩放，圆形区域为最终头像效果</p>
    </div>
    <template #footer>
      <el-button :disabled="loading" @click="handleReselect">重新选择</el-button>
      <el-button :disabled="loading" @click="handleCancel">取消</el-button>
      <el-button type="primary" :loading="loading" :disabled="!imageReady" @click="handleConfirm">
        确认上传
      </el-button>
    </template>
  </el-dialog>
</template>

<style scoped>
.crop-body {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 4px 0 2px;
}

.crop-viewport {
  position: relative;
  width: 300px;
  height: 300px;
  overflow: hidden;
  cursor: grab;
  user-select: none;
  background: #1f2d3d;
  border-radius: 12px;
  touch-action: none;
}

.crop-viewport:active {
  cursor: grabbing;
}

.crop-image {
  position: absolute;
  top: 0;
  left: 0;
  max-width: none;
  pointer-events: none;
  user-select: none;
  will-change: transform;
}

.crop-mask {
  position: absolute;
  inset: 0;
  pointer-events: none;
  border: 2px solid rgba(255, 255, 255, 0.9);
  border-radius: 50%;
  box-shadow: 0 0 0 999px rgba(16, 41, 79, 0.55);
}

.crop-toolbar {
  display: flex;
  align-items: center;
  gap: 12px;
  width: 300px;
  margin-top: 18px;
}

.toolbar-label {
  flex-shrink: 0;
  font-size: 13px;
  color: #5a6a7a;
}

.zoom-slider {
  flex: 1;
}

.zoom-value {
  flex-shrink: 0;
  width: 40px;
  font-size: 12px;
  color: #8a94a6;
  text-align: right;
}

.crop-tip {
  width: 300px;
  margin: 10px 0 0;
  font-size: 12px;
  line-height: 1.6;
  color: #9aa6b8;
}
</style>
