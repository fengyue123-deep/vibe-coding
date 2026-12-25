<script setup>
import { computed, nextTick, ref, watch } from 'vue'
import { ElMessage } from 'element-plus'

import { uploadStudentAvatar } from '@/api/profile'
import AvatarCropDialog from './AvatarCropDialog.vue'

const props = defineProps({
  // 当前头像地址（由外部根据头像文件名拼接）
  src: {
    type: String,
    default: ''
  },
  // 姓名（无头像时取首字符兜底）
  name: {
    type: String,
    default: '同学'
  },
  // 头像尺寸
  size: {
    type: Number,
    default: 86
  },
  // 是否显示下方提示文案
  showTip: {
    type: Boolean,
    default: true
  }
})

const emit = defineEmits(['uploaded'])

// 头像单文件大小上限：5MB（与后端保持一致）
const MAX_SIZE = 5 * 1024 * 1024

const fileInput = ref(null)
const uploading = ref(false)
const loadError = ref(false)

const cropVisible = ref(false)
const cropFile = ref(null)

// 头像加载失败时回退为姓名首字
const showImage = computed(() => Boolean(props.src) && !loadError.value)
const initial = computed(() => (props.name || '学').charAt(0))

watch(
  () => props.src,
  () => {
    loadError.value = false
  }
)

function triggerSelect() {
  if (uploading.value) {
    return
  }
  fileInput.value?.click()
}

function onFileChange(event) {
  const file = event.target.files?.[0]
  // 清空 input，保证同一文件可重复选择
  event.target.value = ''
  if (!file) {
    return
  }
  if (!file.type || !file.type.startsWith('image/')) {
    ElMessage.error('请选择图片文件')
    return
  }
  if (file.size > MAX_SIZE) {
    ElMessage.error('头像图片不能超过5MB')
    return
  }
  cropFile.value = file
  cropVisible.value = true
}

function resetCrop() {
  cropFile.value = null
}

// 裁剪弹窗确认：上传裁剪后的头像
async function handleCropConfirm(croppedFile) {
  if (!croppedFile) {
    return
  }
  uploading.value = true
  try {
    const data = await uploadStudentAvatar(croppedFile)
    ElMessage.success('头像已更新')
    cropVisible.value = false
    emit('uploaded', data.avatar)
  } catch (e) {
    // 接口错误由请求拦截器统一提示，保留弹窗便于重试
  } finally {
    uploading.value = false
  }
}

// 裁剪弹窗重新选择
function handleReselect() {
  cropVisible.value = false
  nextTick(() => {
    resetCrop()
    fileInput.value?.click()
  })
}

function handleCropClosed() {
  resetCrop()
}
</script>

<template>
  <div class="avatar-editor">
    <div
      class="avatar-wrap"
      :class="{ 'is-uploading': uploading }"
      :title="src ? '点击更换头像' : '点击上传头像'"
      @click="triggerSelect"
    >
      <el-avatar
        :size="size"
        :src="showImage ? src : undefined"
        class="avatar-img"
        @error="loadError = true"
      >
        {{ initial }}
      </el-avatar>
      <div class="avatar-mask">
        <template v-if="uploading">
          <el-icon class="is-loading mask-icon"><Loading /></el-icon>
          <span>上传中</span>
        </template>
        <template v-else>
          <i class="iconfont icon-edit mask-icon"></i>
          <span>{{ src ? '更换头像' : '上传头像' }}</span>
        </template>
      </div>
    </div>
    <p v-if="showTip" class="avatar-tip">点击头像上传，选择后可拖动调整裁剪范围，支持 jpg / png / gif / webp，不超过 5MB</p>

    <input
      ref="fileInput"
      class="avatar-file-input"
      type="file"
      accept="image/*"
      @change="onFileChange"
    />

    <AvatarCropDialog
      v-model="cropVisible"
      :file="cropFile"
      :loading="uploading"
      @confirm="handleCropConfirm"
      @reselect="handleReselect"
      @closed="handleCropClosed"
    />
  </div>
</template>

<style scoped>
.avatar-editor {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.avatar-wrap {
  position: relative;
  flex-shrink: 0;
  overflow: hidden;
  cursor: pointer;
  background: #ffffff;
  border: 4px solid #ffffff;
  border-radius: 50%;
  box-shadow: 0 8px 20px rgba(16, 41, 79, 0.22);
}

.avatar-wrap:hover .avatar-mask {
  opacity: 1;
}

.avatar-wrap.is-uploading {
  cursor: default;
}

.avatar-wrap.is-uploading .avatar-mask {
  opacity: 1;
}

.avatar-img {
  display: block;
  font-size: 30px;
  font-weight: 600;
  color: #2f6bff;
  background: #ffffff;
  object-fit: cover;
}

.avatar-mask {
  position: absolute;
  inset: 0;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 4px;
  font-size: 12px;
  color: #ffffff;
  background: rgba(16, 41, 79, 0.55);
  border-radius: 50%;
  opacity: 0;
  transition: opacity 0.2s;
}

.mask-icon {
  font-size: 18px;
}

.avatar-tip {
  margin: 10px 0 0;
  font-size: 12px;
  color: #a0a8b8;
  text-align: center;
}

.avatar-file-input {
  display: none;
}
</style>
