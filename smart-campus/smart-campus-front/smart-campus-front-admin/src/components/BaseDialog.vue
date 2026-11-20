<script setup>
import { computed } from 'vue'

/**
 * 管理后台通用弹出框组件
 * 封装 el-dialog：标题 / 内容 / 底部按钮三区域，内容超高内部滚动。
 *
 * 用法示例：
 * <BaseDialog
 *   v-model="visible"
 *   title="新增院系"
 *   width="480px"
 *   :show-cancel="true"
 *   @cancel="handleCancel"
 * >
 *   <el-form>...</el-form>
 *   <template #footer="{ cancel, close }">
 *     <el-button type="primary" @click="onSave">保 存</el-button>
 *   </template>
 * </BaseDialog>
 *
 * 特性：
 * - title：自定义标题（字符串），或用 #header 插槽完全自定义标题区
 * - width：宽度，支持百分比 / 具体值，如 '50%' / '600px'
 * - top：距离顶部高度，默认 30px，内容最高 = 视口高度 - top，超出内部滚动
 * - showCancel：是否显示取消按钮（link 样式）；showClose：是否显示右上关闭按钮
 * - contentPadding：内容区 padding，如 '0' / '16px 24px'，默认跟随 Element Plus
 * - draggable：是否可拖拽，默认 true，通过标题栏拖拽
 */
const props = defineProps({
  // 显示开关
  modelValue: {
    type: Boolean,
    default: false
  },
  // 标题
  title: {
    type: String,
    default: ''
  },
  // 宽度：百分比 / 具体值
  width: {
    type: [String, Number],
    default: '600px'
  },
  // 距离顶部高度
  top: {
    type: [String, Number],
    default: '30px'
  },
  // 是否显示取消按钮（link 样式）
  showCancel: {
    type: Boolean,
    default: true
  },
  cancelText: {
    type: String,
    default: '取 消'
  },
  // 是否显示右上角关闭按钮
  showClose: {
    type: Boolean,
    default: true
  },
  // 内容区 padding
  contentPadding: {
    type: String,
    default: ''
  },
  // 是否点击遮罩关闭弹窗（表单类建议关闭）
  closeOnClickModal: {
    type: Boolean,
    default: false
  },
  // 是否可拖拽，默认可拖拽
  draggable: {
    type: Boolean,
    default: true
  }
})

const emit = defineEmits(['update:modelValue', 'cancel', 'open', 'opened', 'close', 'closed'])

const dialogVisible = computed({
  get: () => props.modelValue,
  set: (val) => emit('update:modelValue', val)
})

const widthValue = computed(() =>
  typeof props.width === 'number' ? `${props.width}px` : props.width || '600px'
)

const topValue = computed(() =>
  typeof props.top === 'number' ? `${props.top}px` : props.top || '30px'
)

const dialogStyle = computed(() => ({
  // 内容最高 = 视口高度 - 顶部距离
  '--base-dialog-max-height': `calc(100vh - ${topValue.value})`,
  '--base-dialog-body-padding': props.contentPadding || 'var(--el-dialog-padding-primary)'
}))

function handleCancel() {
  emit('cancel')
  dialogVisible.value = false
}

function handleClose() {
  dialogVisible.value = false
}
</script>

<template>
  <div class="base-dialog" :style="dialogStyle">
    <el-dialog
      v-model="dialogVisible"
      :title="title"
      :width="widthValue"
      :top="topValue"
      :show-close="showClose"
      :close-on-click-modal="closeOnClickModal"
      :draggable="draggable"
      @open="emit('open')"
      @opened="emit('opened')"
      @close="emit('close')"
      @closed="emit('closed')"
    >
      <!-- 标题区 -->
      <template #header="{ close }">
        <slot name="header" :close="close">
          <span class="base-dialog-title">{{ title }}</span>
        </slot>
      </template>

      <!-- 内容区 -->
      <slot />

      <!-- 底部按钮区：无取消按钮且无自定义 footer 时不渲染，避免留白 -->
      <template v-if="showCancel || $slots.footer" #footer>
        <div class="base-dialog-footer">
          <el-button v-if="showCancel" link @click="handleCancel">{{ cancelText }}</el-button>
          <slot name="footer" :close="handleClose" :cancel="handleCancel" />
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped lang="scss">
.base-dialog {
  // 弹窗垂直布局：标题 / 内容 / 底部按钮
  :deep(.el-dialog) {
    display: flex;
    flex-direction: column;
    margin-bottom: 0;
    max-height: var(--base-dialog-max-height);
    overflow: hidden;
  }

  // 标题区不收缩
  :deep(.el-dialog__header) {
    flex-shrink: 0;
  }

  // 内容区撑满剩余高度，超出后内部滚动；横向不出现滚动条
  :deep(.el-dialog__body) {
    flex: 1;
    min-height: 0;
    overflow-x: hidden;
    overflow-y: auto;
    padding: var(--base-dialog-body-padding);
  }

  // 底部按钮区不收缩
  :deep(.el-dialog__footer) {
    flex-shrink: 0;
  }

  .base-dialog-title {
    font-size: 16px;
    font-weight: 600;
    color: var(--color-text-main);
  }

  .base-dialog-footer {
    display: flex;
    align-items: center;
    justify-content: flex-end;
    gap: 12px;
  }
}
</style>
