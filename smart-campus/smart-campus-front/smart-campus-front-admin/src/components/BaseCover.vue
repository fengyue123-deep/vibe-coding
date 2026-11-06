<script setup>
import { computed } from 'vue'

/**
 * 管理后台通用封面 / 头像组件
 * 封装 el-image：自定义宽度、圆角、高宽比，支持课程封面、个人头像等场景。
 *
 * 用法示例：
 * <BaseCover src="..." width="160px" aspect-ratio="16/9" radius="8px" />
 * <BaseCover src="..." width="64px" aspect-ratio="1/1" radius="50%" />
 *
 * 特性：
 * - width：图片宽度，百分比 / 具体值，如 '100%' / '160px'
 * - aspectRatio：高宽比（宽:高），如 '16/9' / '1/1' / '3/4'，配合宽度自动算高度
 * - radius：圆角，具体值 / 百分比，如 '8px' / '50%'（50% 即圆形头像）
 * - fit：图片填充方式（cover / contain / fill），默认 cover
 * - preview：是否点击预览大图，默认 false
 */
const props = defineProps({
  // 图片地址
  src: {
    type: String,
    default: ''
  },
  // 图片宽度：百分比 / 具体值
  width: {
    type: [String, Number],
    default: '100%'
  },
  // 高宽比（宽:高）
  aspectRatio: {
    type: String,
    default: '1/1'
  },
  // 圆角：具体值 / 百分比
  radius: {
    type: [String, Number],
    default: '8px'
  },
  // 图片填充方式
  fit: {
    type: String,
    default: 'cover'
  },
  // 替代文本
  alt: {
    type: String,
    default: ''
  },
  // 是否支持点击预览大图
  preview: {
    type: Boolean,
    default: false
  }
})

const widthValue = computed(() =>
  typeof props.width === 'number' ? `${props.width}px` : props.width || '100%'
)

const radiusValue = computed(() =>
  typeof props.radius === 'number' ? `${props.radius}px` : props.radius || '8px'
)

// CSS aspect-ratio 要求比值间带空格
const ratioValue = computed(() => props.aspectRatio.replace('/', ' / '))

const coverStyle = computed(() => ({
  width: widthValue.value,
  aspectRatio: ratioValue.value,
  borderRadius: radiusValue.value
}))
</script>

<template>
  <div class="base-cover" :style="coverStyle">
    <el-image
      v-if="src"
      :src="src"
      :fit="fit"
      :alt="alt"
      :preview-src-list="preview ? [src] : undefined"
    >
      <template #error>
        <div class="base-cover-placeholder">
          <el-icon><Picture /></el-icon>
        </div>
      </template>
    </el-image>
    <div v-else class="base-cover-placeholder">
      <el-icon><Picture /></el-icon>
    </div>
  </div>
</template>

<style scoped lang="scss">
.base-cover {
  display: block;
  overflow: hidden;
  background: var(--color-primary-bg);
  flex-shrink: 0;

  :deep(.el-image) {
    display: block;
    width: 100%;
    height: 100%;
  }

  .base-cover-placeholder {
    display: flex;
    align-items: center;
    justify-content: center;
    width: 100%;
    height: 100%;
    font-size: 24px;
    color: var(--color-text-placeholder);
  }
}
</style>
