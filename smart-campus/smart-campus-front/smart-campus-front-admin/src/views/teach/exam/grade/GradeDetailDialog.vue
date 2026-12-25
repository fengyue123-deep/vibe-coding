<script setup>
import { computed, reactive, ref, watch } from 'vue'
import { ElMessage } from 'element-plus'

import BaseDialog from '@/components/BaseDialog.vue'
import { getPaperSubmitDetail, gradeAnswer, gradePaperSubmitBatch } from '@/api/paperSubmit'

const props = defineProps({
  modelValue: {
    type: Boolean,
    default: false
  },
  submitId: {
    type: String,
    default: ''
  }
})

const emit = defineEmits(['update:modelValue', 'success'])

const dialogVisible = computed({
  get: () => props.modelValue,
  set: (val) => emit('update:modelValue', val)
})

const loading = ref(false)
const saving = ref(false)
const batchSaving = ref(false)
const detail = ref(null)

// 简答题批阅草稿：answerId -> { score, comment }
const gradeDraft = reactive({})

const typeMeta = {
  1: { text: '单选题' },
  2: { text: '多选题' },
  3: { text: '判断题' },
  4: { text: '简答题' }
}

const statusMeta = {
  0: { text: '作答中', type: 'info' },
  1: { text: '待批阅', type: 'warning' },
  2: { text: '批阅完成', type: 'success' }
}

const answers = computed(() => detail.value?.answers || [])

// 大题序号：0 -> 一、1 -> 二、…
const CHINESE_NUMBERS = ['一', '二', '三', '四', '五', '六', '七', '八', '九', '十']

function groupLabel(index) {
  return index < CHINESE_NUMBERS.length ? CHINESE_NUMBERS[index] : String(index + 1)
}

// 按大题分组：同一 groupName 的题目连续展示
const answerGroups = computed(() => {
  const groups = []
  let current = null
  for (const answer of answers.value) {
    const name = answer.groupName || ''
    if (!current || current.groupName !== name) {
      current = { groupName: name, answers: [] }
      groups.push(current)
    }
    current.answers.push(answer)
  }
  return groups
})

function formatScore(value) {
  if (value === undefined || value === null || value === '') return '-'
  return String(Math.round(Number(value) * 100) / 100)
}

function joinAnswer(value) {
  return value ? String(value).split(',').join('、') : ''
}

// 需要人工批阅的简答题
function isManualShort(answer) {
  return answer.questionType === 4 && answer.gradeType === 2
}

// 判断已批阅简答题的草稿是否被修改
function isDraftChanged(answer, draft) {
  if (!draft) return false
  const originScore = answer.scoreObtained == null ? null : Number(answer.scoreObtained)
  const draftScore = draft.score === null || draft.score === undefined || draft.score === ''
    ? null
    : Number(draft.score)
  return draftScore !== originScore || (draft.comment || '') !== (answer.teacherComment || '')
}

// 待批阅或已被修改的简答题（用于一键提交批阅）
const batchCandidates = computed(() =>
  answers.value.filter((answer) => {
    if (!isManualShort(answer)) return false
    return answer.isCorrect == null || isDraftChanged(answer, gradeDraft[answer.answerId])
  })
)

function answerState(answer) {
  if (isManualShort(answer)) {
    return answer.isCorrect == null
      ? { text: '待批阅', type: 'warning' }
      : { text: '已批阅', type: 'success' }
  }
  return answer.isCorrect === 1 ? { text: '正确', type: 'success' } : { text: '错误', type: 'danger' }
}

function obtainedText(answer) {
  if (isManualShort(answer) && answer.isCorrect == null) return '-'
  return formatScore(answer.scoreObtained)
}

async function loadDetail() {
  if (!props.submitId) return
  loading.value = true
  try {
    const data = await getPaperSubmitDetail(props.submitId)
    detail.value = data
    resetDraft()
  } finally {
    loading.value = false
  }
}

function resetDraft() {
  Object.keys(gradeDraft).forEach((key) => delete gradeDraft[key])
  ;(detail.value?.answers || []).forEach((answer) => {
    if (isManualShort(answer)) {
      gradeDraft[answer.answerId] = {
        score: answer.isCorrect == null
          ? null
          : (answer.scoreObtained == null ? null : Number(answer.scoreObtained)),
        comment: answer.teacherComment || ''
      }
    }
  })
}

async function handleGrade(answer) {
  const draft = gradeDraft[answer.answerId]
  const maxScore = Number(answer.questionScore || 0)
  if (draft.score === null || draft.score === undefined || draft.score === '') {
    ElMessage.warning('请填写得分')
    return
  }
  if (Number(draft.score) < 0 || Number(draft.score) > maxScore) {
    ElMessage.warning(`得分需在 0 到 ${formatScore(maxScore)} 之间`)
    return
  }
  saving.value = true
  try {
    await gradeAnswer({
      answerId: answer.answerId,
      scoreObtained: Number(draft.score),
      teacherComment: draft.comment || ''
    })
    ElMessage.success('批阅成功')
    await loadDetail()
    emit('success')
  } finally {
    saving.value = false
  }
}

async function handleBatchGrade() {
  const candidates = batchCandidates.value
  if (!candidates.length) {
    ElMessage.info('暂无待批阅或已改动的简答题')
    return
  }
  const payload = []
  for (const answer of candidates) {
    const draft = gradeDraft[answer.answerId] || {}
    const maxScore = Number(answer.questionScore || 0)
    if (draft.score === null || draft.score === undefined || draft.score === '') {
      ElMessage.warning(`请填写第 ${answer.questionNo ?? ''} 题的得分`)
      return
    }
    if (Number(draft.score) < 0 || Number(draft.score) > maxScore) {
      ElMessage.warning(`第 ${answer.questionNo ?? ''} 题得分需在 0 到 ${formatScore(maxScore)} 之间`)
      return
    }
    payload.push({
      answerId: answer.answerId,
      scoreObtained: Number(draft.score),
      teacherComment: draft.comment || ''
    })
  }
  batchSaving.value = true
  try {
    const count = await gradePaperSubmitBatch({ submitId: props.submitId, answers: payload })
    ElMessage.success(`已提交批阅 ${count || payload.length} 道简答题`)
    await loadDetail()
    emit('success')
  } finally {
    batchSaving.value = false
  }
}

watch(
  () => props.modelValue,
  (visible) => {
    if (visible) {
      loadDetail()
    } else {
      detail.value = null
    }
  }
)
</script>

<template>
  <BaseDialog
    v-model="dialogVisible"
    title="答卷批阅"
    width="880px"
    :show-cancel="false"
    content-padding="16px 20px"
  >
    <div v-loading="loading" class="grade-detail">
      <template v-if="detail">
        <!-- 学生信息 -->
        <div class="student-bar">
          <div class="student-info">
            <span class="student-name">{{ detail.studentName || '-' }}</span>
            <span class="student-sub">
              学号：{{ detail.studentNo || '-' }}　班级：{{ detail.className || '-' }}
            </span>
          </div>
          <div class="score-summary">
            <el-tag :type="statusMeta[detail.status]?.type || 'info'" effect="light" round>
              {{ statusMeta[detail.status]?.text || '-' }}
            </el-tag>
            <span class="score-total">
              总分 <strong>{{ formatScore(detail.score) }}</strong> / {{ formatScore(detail.totalScore) }}
            </span>
            <span class="score-sub">
              客观 {{ formatScore(detail.objectiveScore) }} · 主观 {{ formatScore(detail.subjectiveScore) }}
            </span>
          </div>
        </div>

        <!-- 逐题明细（按大题分组） -->
        <div class="answer-list">
          <div
            v-for="(group, groupIndex) in answerGroups"
            :key="groupIndex"
            class="answer-group"
          >
            <div v-if="group.groupName" class="group-header">
              <span class="group-index">{{ groupLabel(groupIndex) }}、</span>
              <span class="group-name">{{ group.groupName }}</span>
            </div>
            <article
              v-for="answer in group.answers"
              :key="answer.answerId"
              class="answer-card"
              :class="`state-${answerState(answer).type}`"
            >
            <div class="answer-head">
              <span class="question-no">{{ answer.questionNo ?? '-' }}.</span>
              <span class="question-type">{{ typeMeta[answer.questionType]?.text }}</span>
              <el-tag :type="answerState(answer).type" size="small" effect="plain">
                {{ answerState(answer).text }}
              </el-tag>
              <span class="question-score">
                {{ obtainedText(answer) }} / {{ formatScore(answer.questionScore) }} 分
              </span>
            </div>
            <p class="question-content">{{ answer.questionContent }}</p>

            <div v-if="answer.questionType === 4" class="text-block">
              <p class="block-label">学生作答</p>
              <p class="block-content">{{ answer.studentAnswer || '未作答' }}</p>
              <p class="block-label">参考答案</p>
              <p class="block-content">{{ answer.correctAnswer || '无' }}</p>
            </div>
            <div v-else class="compare">
              <span><em>学生作答：</em>{{ joinAnswer(answer.studentAnswer) || '未作答' }}</span>
              <span><em>正确答案：</em><b>{{ joinAnswer(answer.correctAnswer) || '无' }}</b></span>
            </div>

            <!-- 简答题批阅区 -->
            <div v-if="isManualShort(answer)" class="grade-area">
              <div class="grade-field">
                <span class="field-label">得分</span>
                <el-input-number
                  v-model="gradeDraft[answer.answerId].score"
                  :min="0"
                  :max="Number(answer.questionScore || 0)"
                  :precision="2"
                  :step="0.5"
                  controls-position="right"
                />
                <span class="field-unit">/ {{ formatScore(answer.questionScore) }} 分</span>
              </div>
              <div class="grade-field comment-field">
                <span class="field-label">评语</span>
                <el-input
                  v-model="gradeDraft[answer.answerId].comment"
                  type="textarea"
                  :rows="2"
                  maxlength="500"
                  show-word-limit
                  placeholder="请输入批阅评语（选填）"
                />
              </div>
              <div class="grade-actions">
                <el-button type="primary" :loading="saving" @click="handleGrade(answer)">
                  保存批阅
                </el-button>
              </div>
            </div>
            </article>
          </div>
        </div>
      </template>
      <el-empty v-else-if="!loading" description="暂无答卷数据" />
    </div>

    <template #footer="{ close }">
      <el-button
        type="success"
        :loading="batchSaving"
        :disabled="loading || saving || !batchCandidates.length"
        @click="handleBatchGrade"
      >
        一键批阅
      </el-button>
      <el-button @click="close">关 闭</el-button>
    </template>
  </BaseDialog>
</template>

<style scoped lang="scss">
.grade-detail {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.student-bar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  flex-wrap: wrap;
  gap: 12px;
  padding: 14px 18px;
  background: var(--color-bg);
  border-radius: var(--radius-base);

  .student-info {
    display: flex;
    flex-direction: column;
    gap: 4px;
  }

  .student-name {
    font-size: 16px;
    font-weight: 600;
    color: var(--color-text-main);
  }

  .student-sub {
    font-size: 12px;
    color: var(--color-text-regular);
  }

  .score-summary {
    display: flex;
    align-items: center;
    gap: 14px;
  }

  .score-total {
    font-size: 13px;
    color: var(--color-text-regular);

    strong {
      font-size: 18px;
      color: var(--el-color-primary);
    }
  }

  .score-sub {
    font-size: 12px;
    color: var(--color-text-placeholder);
  }
}

.answer-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.answer-group {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.group-header {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 6px 12px;
  font-size: 14px;
  font-weight: 600;
  color: var(--el-color-primary);
  background: var(--el-color-primary-light-9);
  border-left: 3px solid var(--el-color-primary);
  border-radius: 6px;
}

.group-index {
  color: var(--el-color-primary);
}

.answer-card {
  padding: 16px 18px;
  background: var(--color-white);
  border: 1px solid var(--el-border-color-lighter);
  border-left: 3px solid var(--el-color-info-light-5);
  border-radius: var(--radius-base);

  &.state-success {
    border-left-color: var(--el-color-success);
  }

  &.state-danger {
    border-left-color: var(--el-color-danger);
  }

  &.state-warning {
    border-left-color: var(--el-color-warning);
  }
}

.answer-head {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 8px;

  .question-no {
    font-size: 15px;
    font-weight: 700;
    color: var(--el-color-primary);
  }

  .question-type {
    padding: 1px 8px;
    font-size: 12px;
    color: var(--el-color-primary);
    background: var(--el-color-primary-light-9);
    border-radius: 8px;
  }

  .question-score {
    margin-left: auto;
    font-size: 12px;
    color: var(--color-text-regular);
  }
}

.question-content {
  margin: 0 0 10px;
  font-size: 14px;
  line-height: 1.6;
  color: var(--color-text-main);
}

.compare {
  display: flex;
  flex-wrap: wrap;
  gap: 8px 24px;
  font-size: 13px;
  color: var(--color-text-regular);

  em {
    font-style: normal;
    color: var(--color-text-placeholder);
  }

  b {
    color: var(--el-color-success);
  }
}

.text-block {
  display: flex;
  flex-direction: column;
  gap: 6px;

  .block-label {
    margin: 4px 0 0;
    font-size: 12px;
    font-weight: 600;
    color: var(--el-color-primary);
  }

  .block-content {
    margin: 0;
    padding: 8px 12px;
    font-size: 13px;
    line-height: 1.6;
    color: var(--color-text-main);
    background: var(--color-bg);
    border-radius: 6px;
    white-space: pre-wrap;
  }
}

.grade-area {
  margin-top: 14px;
  padding-top: 14px;
  border-top: 1px dashed var(--el-border-color-light);
  display: flex;
  flex-direction: column;
  gap: 10px;

  .grade-field {
    display: flex;
    align-items: center;
    gap: 10px;
  }

  .field-label {
    flex-shrink: 0;
    width: 40px;
    font-size: 13px;
    color: var(--color-text-regular);
  }

  .field-unit {
    font-size: 12px;
    color: var(--color-text-placeholder);
  }

  .comment-field {
    align-items: flex-start;

    .field-label {
      line-height: 32px;
    }
  }

  .grade-actions {
    display: flex;
    justify-content: flex-end;
  }
}
</style>
