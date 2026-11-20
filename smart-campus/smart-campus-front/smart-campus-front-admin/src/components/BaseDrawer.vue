<script setup>
import { computed } from 'vue'

/**
 * 管理后台通用抽屉组件
 * 封装 el-drawer：标题 / 内容 / 底部按钮三区域，内容超高内部滚动。
 *
 * 用法示例：
 * <BaseDrawer
 *   v-model="visible"
 *   title="新增院系"
 *   size="480px"
 *   :show-cancel="true"
 *   @cancel="handleCancel"
 * >
 *   <el-form>...</el-form>
 *   <template #footer="{ cancel, close }">
 *     <el-button type="primary" @click="onSave">保 存</el-button>
 *   </template>
 * </BaseDrawer>
 *
 * 特性：
 * - title：自定义标题（字符串），或用 #header 插槽完全自定义标题区
 * - size：抽屉尺寸，左右开为宽度、上下开为高度，支持百分比 / 具体值，如 '30%' / '600px'
 * - direction：开合方向，rtl / ltr / ttb / btt，默认 rtl
 * - showCancel：是否显示取消按钮（link 样式）；showClose：是否显示右上关闭按钮
 * - contentPadding：内容区 padding，如 '0' / '16px 24px'，默认跟随 Element Plus
 * - closeOnClickModal：是否点击遮罩关闭抽屉，默认 false
 * - footerAlign：底部按钮区对齐方式，right / center，默认 right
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
  // 抽屉尺寸：百分比 / 具体值
  size: {
    type: [String, Number],
    default: '480px'
  },
  // 开合方向
  direction: {
    type: String,
    default: 'rtl'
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
  // 是否点击遮罩关闭抽屉（表单类建议关闭）
  closeOnClickModal: {
    type: Boolean,
    default: false
  },
  // 底部按钮区对齐方式：right / center
  footerAlign: {
    type: String,
    default: 'right'
  }
})

const emit = defineEmits(['update:modelValue', 'cancel'])

const drawerVisible = computed({
  get: () => props.modelValue,
  set: (val) => emit('update:modelValue', val)
})

const sizeValue = computed(() =>
  typeof props.size === 'number' ? `${props.size}px` : props.size || '480px'
)

const drawerStyle = computed(() => ({
  '--base-drawer-body-padding': props.contentPadding || 'var(--el-drawer-padding-primary)',
  '--base-drawer-footer-justify': props.footerAlign === 'center' ? 'center' : 'flex-end'
}))

function handleCancel() {
  emit('cancel')
  drawerVisible.value = false
}

function handleClose() {
  drawerVisible.value = false
}
</script>

<template>
  <div class="base-drawer" :style="drawerStyle">
    <el-drawer
      v-model="drawerVisible"
      :title="title"
      :size="sizeValue"
      :direction="direction"
      :show-close="showClose"
      :close-on-click-modal="closeOnClickModal"
    >
      <!-- 标题区 -->
      <template #header="{ close }">
        <slot name="header" :close="close">
          <span class="base-drawer-title">{{ title }}</span>
        </slot>
      </template>

      <!-- 内容区 -->
      <slot />

      <!-- 底部按钮区 -->
      <template #footer>
        <div class="base-drawer-footer">
          <el-button v-if="showCancel" link @click="handleCancel">{{ cancelText }}</el-button>
          <slot name="footer" :close="handleClose" :cancel="handleCancel" />
        </div>
      </template>
    </el-drawer>
  </div>
</template>

<style scoped lang="scss">
.base-drawer {
  // 抽屉垂直布局：标题 / 内容 / 底部按钮
  :deep(.el-drawer) {
    display: flex;
    flex-direction: column;
  }

  // 标题区不收缩，去掉默认过大的下边距
  :deep(.el-drawer__header) {
    flex-shrink: 0;
    margin-bottom: 0;
  }

  // 内容区撑满剩余高度，超出后内部滚动；横向不出现滚动条
  :deep(.el-drawer__body) {
    flex: 1;
    min-height: 0;
    overflow-x: hidden;
    overflow-y: auto;
    padding: var(--base-drawer-body-padding);
  }

  // 底部按钮区不收缩
  :deep(.el-drawer__footer) {
    flex-shrink: 0;
    text-align: right;
  }

  .base-drawer-title {
    font-size: 16px;
    font-weight: 600;
    color: var(--color-text-main);
  }

  .base-drawer-footer {
    display: flex;
    align-items: center;
    justify-content: var(--base-drawer-footer-justify, flex-end);
    gap: 12px;
  }
}
</style>