<script setup>
import { computed, onBeforeUnmount, onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'

import { getHomeworkTake, submitHomework } from '@/api/homework'

const route = useRoute()
const router = useRouter()

const courseId = route.params.courseId
const courseResourceId = route.params.courseResourceId
// 重做模式：忽略历史提交，重新作答并覆盖原成绩
const redo = route.query.redo === '1'
const loading = ref(true)
const submitting = ref(false)
const homework = ref(null)

// 作答存储：单选 / 判断存字符串，多选存数组，简答存文本
const answers = reactive({})

// 剩余时间（秒），0 表示不限时
const remaining = ref(0)
let timer = null
let answeredAt = 0

const typeMeta = {
  1: { text: '单选题' },
  2: { text: '多选题' },
  3: { text: '判断题' },
  4: { text: '简答题' }
}

const questions = computed(() => homework.value?.questions || [])

// 大题序号：0 -> 一、1 -> 二、…
const CHINESE_NUMBERS = ['一', '二', '三', '四', '五', '六', '七', '八', '九', '十']

function groupLabel(index) {
  return index < CHINESE_NUMBERS.length ? CHINESE_NUMBERS[index] : String(index + 1)
}

// 按大题分组：同一 groupName 的题目连续展示（后端已按编排顺序返回）
const questionGroups = computed(() => {
  const groups = []
  let current = null
  for (const question of questions.value) {
    const name = question.groupName || ''
    if (!current || current.groupName !== name) {
      current = { groupName: name, questions: [] }
      groups.push(current)
    }
    current.questions.push(question)
  }
  return groups
})

const countdownText = computed(() => {
  if (!homework.value || !(homework.value.duration > 0)) return '不限时'
  const total = remaining.value
  const hour = Math.floor(total / 3600)
  const minute = Math.floor((total % 3600) / 60)
  const second = total % 60
  const pad = (n) => String(n).padStart(2, '0')
  return `${pad(hour)}:${pad(minute)}:${pad(second)}`
})

const answeredCount = computed(() =>
  questions.value.filter((item) => hasAnswer(item)).length
)

function hasAnswer(question) {
  const value = answers[question.questionId]
  if (Array.isArray(value)) return value.length > 0
  return value !== undefined && value !== null && String(value).trim() !== ''
}

function resultPath() {
  return `/courses/${courseId}/homework/${courseResourceId}/result`
}

async function loadData() {
  loading.value = true
  try {
    const data = await getHomeworkTake(courseResourceId, redo)
    homework.value = data
    if (data.submitted) {
      ElMessage.info('你已提交本题，正在跳转结果页')
      router.replace(resultPath())
      return
    }
    initAnswers(data.questions || [])
    startCountdown(data)
  } catch (e) {
    backToCourse()
  } finally {
    loading.value = false
  }
}

function initAnswers(list) {
  list.forEach((question) => {
    if (question.questionType === 2) {
      answers[question.questionId] = []
    } else {
      answers[question.questionId] = ''
    }
  })
}

function startCountdown(data) {
  answeredAt = Date.now()
  if (!(data.duration > 0)) {
    remaining.value = 0
    return
  }
  const deadline = Date.now() + data.duration * 60 * 1000
  const tick = () => {
    remaining.value = Math.max(0, Math.round((deadline - Date.now()) / 1000))
    if (remaining.value <= 0) {
      clearInterval(timer)
      timer = null
      autoSubmit()
    }
  }
  tick()
  timer = setInterval(tick, 1000)
}

function buildPayload() {
  const list = questions.value.map((question) => {
    const value = answers[question.questionId]
    let studentAnswer = ''
    if (Array.isArray(value)) {
      studentAnswer = [...value].sort().join(',')
    } else if (value !== undefined && value !== null) {
      studentAnswer = String(value).trim()
    }
    return { questionId: question.questionId, studentAnswer }
  })
  return {
    courseResourceId,
    durationSeconds: Math.floor((Date.now() - answeredAt) / 1000),
    redo,
    answers: list
  }
}

async function doSubmit() {
  submitting.value = true
  try {
    await submitHomework(buildPayload())
    ElMessage.success('提交成功')
    router.replace(resultPath())
  } finally {
    submitting.value = false
  }
}

async function handleSubmit() {
  const unanswered = questions.value.length - answeredCount.value
  const tip = unanswered > 0
    ? `还有 ${unanswered} 道题未作答，提交后不可修改，确定提交吗？`
    : '提交后不可修改，确定提交吗？'
  try {
    await ElMessageBox.confirm(tip, '提交确认', {
      type: 'warning',
      confirmButtonText: '确定提交',
      cancelButtonText: '再检查一下'
    })
  } catch (e) {
    return
  }
  doSubmit()
}

function autoSubmit() {
  ElMessageBox.confirm('作答时间已到，将自动提交你的答案。', '时间到', {
    type: 'warning',
    showCancelButton: false,
    confirmButtonText: '确定'
  }).then(doSubmit).catch(() => {})
}

function backToCourse() {
  router.replace(`/courses/${courseId}`)
}

onMounted(loadData)

onBeforeUnmount(() => {
  if (timer) {
    clearInterval(timer)
    timer = null
  }
})
</script>

<template>
  <div v-loading="loading" class="homework-page">
    <div v-if="homework" class="homework-header">
      <div class="header-left">
        <button class="back-btn" @click="backToCourse">
          <i class="iconfont icon-arrow-left"></i>
        </button>
        <div>
          <h2>{{ homework.homeworkName }}</h2>
          <p class="header-sub">
            共 {{ questions.length }} 题 · 满分 {{ homework.totalScore ?? '-' }} 分
          </p>
        </div>
      </div>
      <div class="header-right">
        <div class="countdown" :class="{ 'is-warning': homework.duration > 0 && remaining <= 300 }">
          <i class="iconfont icon-time"></i>
          <span>{{ countdownText }}</span>
        </div>
        <el-button type="primary" round :loading="submitting" @click="handleSubmit">
          提交习题
        </el-button>
      </div>
    </div>

    <p v-if="homework?.description" class="homework-desc">{{ homework.description }}</p>

    <section v-if="homework" class="question-list">
      <div
        v-for="(group, groupIndex) in questionGroups"
        :key="groupIndex"
        class="question-group"
      >
        <div v-if="group.groupName" class="group-header">
          <span class="group-index">{{ groupLabel(groupIndex) }}、</span>
          <span class="group-name">{{ group.groupName }}</span>
        </div>
        <article
          v-for="question in group.questions"
          :key="question.questionId"
          class="question-card"
        >
        <div class="question-head">
          <span class="question-no">{{ question.questionNo ?? '-' }}.</span>
          <span class="question-type">{{ typeMeta[question.questionType]?.text }}</span>
          <span class="question-score">{{ question.score ?? 0 }} 分</span>
        </div>
        <p class="question-content">{{ question.questionContent }}</p>

        <!-- 单选 -->
        <el-radio-group
          v-if="question.questionType === 1"
          v-model="answers[question.questionId]"
          class="option-group"
        >
          <el-radio
            v-for="option in question.options"
            :key="option.optionLabel"
            :value="option.optionLabel"
            class="option-item"
          >
            <span class="option-label">{{ option.optionLabel }}</span>
            <span class="option-content">{{ option.optionContent }}</span>
          </el-radio>
        </el-radio-group>

        <!-- 多选 -->
        <el-checkbox-group
          v-else-if="question.questionType === 2"
          v-model="answers[question.questionId]"
          class="option-group"
        >
          <el-checkbox
            v-for="option in question.options"
            :key="option.optionLabel"
            :value="option.optionLabel"
            class="option-item"
          >
            <span class="option-label">{{ option.optionLabel }}</span>
            <span class="option-content">{{ option.optionContent }}</span>
          </el-checkbox>
        </el-checkbox-group>

        <!-- 判断 -->
        <el-radio-group
          v-else-if="question.questionType === 3"
          v-model="answers[question.questionId]"
          class="option-group"
        >
          <el-radio value="正确" class="option-item">
            <span class="option-label">正确</span>
          </el-radio>
          <el-radio value="错误" class="option-item">
            <span class="option-label">错误</span>
          </el-radio>
        </el-radio-group>

        <!-- 简答 -->
        <el-input
          v-else
          v-model="answers[question.questionId]"
          type="textarea"
          :rows="4"
          maxlength="2000"
          show-word-limit
          placeholder="请输入你的作答"
        />
        </article>
      </div>
    </section>

    <div v-if="homework" class="homework-footer">
      <span class="progress-text">已作答 {{ answeredCount }} / {{ questions.length }} 题</span>
      <el-button type="primary" size="large" round :loading="submitting" @click="handleSubmit">
        提交习题
      </el-button>
    </div>
  </div>
</template>

<style scoped>
.homework-page {
  display: flex;
  flex-direction: column;
  gap: 18px;
  padding-bottom: 80px;
}

.homework-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  flex-wrap: wrap;
  gap: 12px;
  padding: 20px 24px;
  background: #ffffff;
  border-radius: 16px;
  box-shadow: 0 6px 18px rgba(31, 78, 153, 0.06);
}

.header-left {
  display: flex;
  align-items: center;
  gap: 14px;
}

.back-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 36px;
  height: 36px;
  color: #2f6bff;
  cursor: pointer;
  background: #eef4ff;
  border: none;
  border-radius: 10px;
}

.header-left h2 {
  margin: 0;
  font-size: 18px;
  color: #24304a;
}

.header-sub {
  margin: 4px 0 0;
  font-size: 13px;
  color: #8a94a6;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 16px;
}

.countdown {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 8px 14px;
  font-size: 15px;
  font-weight: 600;
  color: #1f4e99;
  background: #eef4ff;
  border-radius: 12px;
  font-variant-numeric: tabular-nums;
}

.countdown.is-warning {
  color: #f03e3e;
  background: #ffe8e8;
}

.homework-desc {
  margin: 0;
  padding: 14px 20px;
  font-size: 13px;
  color: #6b7688;
  background: #f7f9fc;
  border-radius: 12px;
}

.question-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.question-group {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.group-header {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 8px 14px;
  font-size: 15px;
  font-weight: 700;
  color: #1f4e99;
  background: linear-gradient(120deg, #eef4ff, #f7fbff);
  border-left: 4px solid #2f6bff;
  border-radius: 10px;
}

.group-index {
  color: #2f6bff;
}

.question-card {
  padding: 20px 24px;
  background: #ffffff;
  border-radius: 16px;
  box-shadow: 0 6px 18px rgba(31, 78, 153, 0.06);
}

.question-head {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 10px;
}

.question-no {
  font-size: 16px;
  font-weight: 700;
  color: #1f4e99;
}

.question-type {
  padding: 2px 10px;
  font-size: 12px;
  color: #2f6bff;
  background: #eef4ff;
  border-radius: 10px;
}

.question-score {
  margin-left: auto;
  font-size: 12px;
  color: #8a94a6;
}

.question-content {
  margin: 0 0 16px;
  font-size: 15px;
  line-height: 1.7;
  color: #24304a;
}

.option-group {
  display: flex;
  flex-direction: column;
  gap: 10px;
  width: 100%;
}

.option-item {
  display: flex;
  align-items: flex-start;
  width: 100%;
  height: auto;
  margin: 0;
  padding: 12px 16px;
  border: 1px solid #e6ecf5;
  border-radius: 12px;
}

.option-item :deep(.el-radio__label),
.option-item :deep(.el-checkbox__label) {
  display: flex;
  align-items: center;
  gap: 10px;
  white-space: normal;
}

.option-label {
  font-weight: 600;
  color: #1f4e99;
}

.option-content {
  color: #3a4560;
}

.homework-footer {
  position: fixed;
  right: 0;
  bottom: 0;
  left: 240px;
  display: flex;
  align-items: center;
  justify-content: flex-end;
  gap: 20px;
  padding: 14px 32px;
  background: rgba(255, 255, 255, 0.96);
  box-shadow: 0 -6px 18px rgba(31, 78, 153, 0.08);
}

.progress-text {
  font-size: 13px;
  color: #6b7688;
}

@media (max-width: 760px) {
  .homework-footer {
    left: 0;
  }

  .homework-header {
    flex-direction: column;
    align-items: flex-start;
  }
}
</style>
