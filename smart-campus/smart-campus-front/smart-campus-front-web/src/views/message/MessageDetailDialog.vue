<script setup>
import { computed } from 'vue'

import { getMessageMeta } from '@/utils/messageType'

const props = defineProps({
  // 显示开关
  modelValue: {
    type: Boolean,
    default: false
  },
  // 当前查看的消息
  message: {
    type: Object,
    default: null
  }
})

const emit = defineEmits(['update:modelValue', 'go'])

const visible = computed({
  get: () => props.modelValue,
  set: (val) => emit('update:modelValue', val)
})

const meta = computed(() => getMessageMeta(props.message?.messageType))

// 按消息类型生成详情跳转地址；公告消息仅展示正文，不提供跳转
const targetPath = computed(() => {
  const msg = props.message
  if (!msg) {
    return ''
  }
  switch (msg.messageType) {
    case 1: {
      const courseId = msg.courseId || msg.bizId
      return courseId ? `/courses/${courseId}` : '/courses'
    }
    case 2:
      return '/exams'
    case 3:
      return msg.courseId && msg.courseResourceId
        ? `/courses/${msg.courseId}/homework/${msg.courseResourceId}/result`
        : '/courses'
    case 4:
      return msg.examId ? `/exams/${msg.examId}/result` : '/exams'
    default:
      return ''
  }
})

function handleGo() {
  if (!targetPath.value) {
    return
  }
  emit('update:modelValue', false)
  emit('go', targetPath.value)
}
</script>

<template>
  <el-dialog v-model="visible" width="560px" class="message-dialog" append-to-body>
    <template #header>
      <div class="dialog-head">
        <div class="dialog-icon" :class="`theme-${meta.theme}`">
          <i class="iconfont" :class="meta.icon"></i>
        </div>
        <div class="dialog-head-main">
          <span class="dialog-type">{{ meta.label }}</span>
          <h3>{{ message?.title || '消息详情' }}</h3>
        </div>
      </div>
    </template>

    <div v-if="message" class="dialog-body">
      <div class="dialog-meta">
        <span v-if="message.senderName">发送人：{{ message.senderName }}</span>
        <span>时间：{{ message.createTime }}</span>
      </div>
      <div class="dialog-content">{{ message.content }}</div>
    </div>

    <template #footer>
      <el-button @click="visible = false">关闭</el-button>
      <el-button v-if="targetPath" type="primary" @click="handleGo">前往查看</el-button>
    </template>
  </el-dialog>
</template>

<style scoped>
.dialog-head {
  display: flex;
  align-items: center;
  gap: 14px;
  padding-right: 24px;
}

.dialog-icon {
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  width: 44px;
  height: 44px;
  border-radius: 12px;
}

.dialog-icon .iconfont {
  font-size: 20px;
}

.dialog-head-main {
  min-width: 0;
}

.dialog-type {
  display: inline-block;
  margin-bottom: 4px;
  padding: 1px 10px;
  font-size: 12px;
  color: #2f6bff;
  background: #eaf1ff;
  border-radius: 10px;
}

.dialog-head-main h3 {
  margin: 0;
  font-size: 17px;
  color: #24304a;
  word-break: break-word;
}

.dialog-body {
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.dialog-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 6px 20px;
  font-size: 12px;
  color: #8a94a6;
}

.dialog-content {
  max-height: 50vh;
  padding: 16px 18px;
  overflow-y: auto;
  font-size: 14px;
  line-height: 1.8;
  color: #3a465e;
  white-space: pre-wrap;
  word-break: break-word;
  background: #f7f9fd;
  border-radius: 12px;
}

.theme-blue {
  color: #2f6bff;
  background: #eaf1ff;
}

.theme-green {
  color: #12b886;
  background: #e6f8f1;
}

.theme-orange {
  color: #f59f00;
  background: #fff5e0;
}

.theme-purple {
  color: #9775fa;
  background: #f1ebff;
}

.theme-cyan {
  color: #0ca5b8;
  background: #e3f7fa;
}

@media (max-width: 700px) {
  .dialog-content {
    padding: 12px 14px;
  }
}
</style>
