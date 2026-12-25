<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'

import { getExamResult } from '@/api/exam'

const route = useRoute()
const router = useRouter()

const examId = route.params.examId
const loading = ref(true)
const result = ref(null)

const typeMeta = {
  1: { text: '单选题' },
  2: { text: '多选题' },
  3: { text: '判断题' },
  4: { text: '简答题' }
}

// 提交状态：0作答中 1待批阅 2批阅完成
const SUBMIT_STATUS_PENDING = 1
const SUBMIT_STATUS_GRADED = 2

const answers = computed(() => result.value?.answers || [])
const pending = computed(() => result.value?.status === SUBMIT_STATUS_PENDING)
const graded = computed(() => result.value?.status === SUBMIT_STATUS_GRADED)

// 顶部提交状态：待批阅 / 批阅完成
const statusTag = computed(() =>
  graded.value
    ? { type: 'success', text: '批阅完成' }
    : { type: 'warning', text: '待批阅' }
)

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

const scoreText = computed(() => formatScore(result.value?.score))
const passText = computed(() => (result.value?.isPass === 1 ? '及格' : '不及格'))

function formatScore(value) {
  if (value === undefined || value === null || value === '') {
    return '-'
  }
  return Number(value).toString()
}

function optionText(question) {
  // 多选答案按逗号拼接，单题用顿号分隔展示
  return question.studentAnswer ? question.studentAnswer.split(',').join('、') : ''
}

function correctText(question) {
  return question.correctAnswer ? question.correctAnswer.split(',').join('、') : ''
}

function answerState(question) {
  // 人工批阅的简答题：未批阅为「待批阅」，批阅后为「已批阅」
  if (question.questionType === 4 && question.gradeType === 2) {
    return question.isCorrect == null ? 'pending' : 'graded'
  }
  return question.isCorrect === 1 ? 'correct' : 'wrong'
}

function answerScoreText(question) {
  if (question.questionType === 4 && question.gradeType === 2 && question.isCorrect == null) {
    return '-'
  }
  return formatScore(question.scoreObtained)
}

function goBack() {
  router.replace('/exams')
}

async function loadData() {
  loading.value = true
  try {
    result.value = await getExamResult(examId)
  } catch (e) {
    router.replace('/exams')
  } finally {
    loading.value = false
  }
}

onMounted(loadData)
</script>

<template>
  <div v-loading="loading" class="result-page">
    <template v-if="result">
      <div class="result-header">
        <button class="back-btn" title="返回考试列表" @click="goBack">
          <i class="iconfont icon-arrow-left"></i>
        </button>
        <div class="header-main">
          <h2>{{ result.examName }}</h2>
          <p class="header-sub">
            提交时间：{{ result.submitTime || '-' }}
          </p>
        </div>
        <div class="header-tags">
          <el-tag :type="statusTag.type" effect="light" round>
            {{ statusTag.text }}
          </el-tag>
          <el-tag
            v-if="graded && result.isPass != null"
            :type="result.isPass === 1 ? 'success' : 'danger'"
            effect="light"
            round
          >
            {{ passText }}
          </el-tag>
        </div>
      </div>

      <section class="score-card">
        <div class="score-main">
          <p class="score-value">{{ scoreText }}</p>
          <p class="score-label">最终得分 / {{ formatScore(result.totalScore) }} 分</p>
          <p v-if="pending" class="score-tip">
            <i class="iconfont icon-time"></i>
            简答题批阅中，成绩以最终批阅结果为准
          </p>
        </div>
        <div class="score-meta">
          <div class="meta-item">
            <span class="meta-value">{{ formatScore(result.objectiveScore) }}</span>
            <span class="meta-label">客观题得分</span>
          </div>
          <div class="meta-item">
            <span class="meta-value">{{ formatScore(result.subjectiveScore) }}</span>
            <span class="meta-label">主观题得分</span>
          </div>
          <div class="meta-item">
            <span class="meta-value">{{ result.correctCount ?? 0 }} / {{ result.wrongCount ?? 0 }}</span>
            <span class="meta-label">客观题 对 / 错</span>
          </div>
          <div class="meta-item">
            <span class="meta-value">{{ result.subjectivePending ?? 0 }}</span>
            <span class="meta-label">未批阅简答题</span>
          </div>
        </div>
      </section>

      <section class="answer-list">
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
            v-for="question in group.answers"
            :key="question.answerId || question.questionId"
            class="answer-card"
            :class="`state-${answerState(question)}`"
          >
          <div class="answer-head">
            <span class="question-no">{{ question.questionNo ?? '-' }}.</span>
            <span class="question-type">{{ typeMeta[question.questionType]?.text }}</span>
            <span class="answer-state">
              <template v-if="answerState(question) === 'pending'">待批阅</template>
              <template v-else-if="answerState(question) === 'graded'">已批阅</template>
              <template v-else-if="answerState(question) === 'correct'">正确</template>
              <template v-else>错误</template>
            </span>
            <span class="question-score">
              {{ answerScoreText(question) }} / {{ formatScore(question.questionScore) }} 分
            </span>
          </div>
          <p class="question-content">{{ question.questionContent }}</p>

          <div v-if="question.options?.length && question.questionType !== 3" class="option-list">
            <div
              v-for="option in question.options"
              :key="option.optionLabel"
              class="option-item"
            >
              <span class="option-label">{{ option.optionLabel }}</span>
              <span class="option-content">{{ option.optionContent }}</span>
            </div>
          </div>

          <div v-if="question.questionType === 4" class="text-block">
            <p class="block-title">我的作答</p>
            <p class="block-content">{{ question.studentAnswer || '未作答' }}</p>
            <p class="block-title">参考答案</p>
            <p class="block-content">{{ question.correctAnswer || '无' }}</p>
            <p v-if="question.teacherComment" class="block-title">老师评语</p>
            <p v-if="question.teacherComment" class="block-content comment">
              {{ question.teacherComment }}
            </p>
          </div>

          <div v-else class="answer-compare">
            <p class="compare-item">
              <span class="compare-label">我的作答</span>
              <span class="compare-value">{{ optionText(question) || '未作答' }}</span>
            </p>
            <p class="compare-item">
              <span class="compare-label">正确答案</span>
              <span class="compare-value correct-value">{{ correctText(question) || '无' }}</span>
            </p>
          </div>

          <p v-if="question.analysis" class="analysis">
            <i class="iconfont icon-tip"></i>
            解析：{{ question.analysis }}
          </p>
          </article>
        </div>
      </section>

      <div class="result-footer">
        <el-button type="primary" size="large" round @click="goBack">返回考试列表</el-button>
      </div>
    </template>
  </div>
</template>

<style scoped>
.result-page {
  display: flex;
  flex-direction: column;
  gap: 18px;
  padding-bottom: 40px;
}

.result-header {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 20px 24px;
  background: #ffffff;
  border-radius: 16px;
  box-shadow: 0 6px 18px rgba(31, 78, 153, 0.06);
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

.header-main {
  flex: 1;
  min-width: 0;
}

.header-tags {
  display: flex;
  align-items: center;
  flex-shrink: 0;
  gap: 8px;
}

.header-main h2 {
  margin: 0;
  font-size: 18px;
  color: #24304a;
}

.header-sub {
  margin: 4px 0 0;
  font-size: 13px;
  color: #8a94a6;
}

.score-card {
  display: flex;
  align-items: center;
  gap: 30px;
  flex-wrap: wrap;
  padding: 26px 30px;
  background: linear-gradient(120deg, #eaf2ff, #f4f9ff);
  border-radius: 18px;
}

.score-main {
  display: flex;
  flex-direction: column;
  align-items: center;
  min-width: 140px;
}

.score-value {
  margin: 0;
  font-size: 46px;
  font-weight: 700;
  color: #1f4e99;
  line-height: 1.1;
}

.score-label {
  margin: 6px 0 0;
  font-size: 13px;
  color: #6b7688;
}

.score-tip {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  margin: 10px 0 0;
  font-size: 12px;
  color: #f59f00;
}

.score-meta {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 18px;
  flex: 1;
}

.meta-item {
  display: flex;
  flex-direction: column;
  gap: 6px;
  padding: 14px 16px;
  background: rgba(255, 255, 255, 0.7);
  border-radius: 14px;
}

.meta-value {
  font-size: 20px;
  font-weight: 700;
  color: #24304a;
}

.meta-label {
  font-size: 12px;
  color: #8a94a6;
}

.answer-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.answer-group {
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

.answer-card {
  padding: 20px 24px;
  background: #ffffff;
  border-radius: 16px;
  border-left: 4px solid #e6ecf5;
  box-shadow: 0 6px 18px rgba(31, 78, 153, 0.06);
}

.answer-card.state-correct {
  border-left-color: #12b886;
}

.answer-card.state-wrong {
  border-left-color: #f03e3e;
}

.answer-card.state-pending {
  border-left-color: #f59f00;
}

.answer-card.state-graded {
  border-left-color: #2f6bff;
}

.answer-head {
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

.answer-state {
  padding: 2px 10px;
  font-size: 12px;
  border-radius: 10px;
  color: #6b7688;
  background: #f1f3f7;
}

.state-correct .answer-state {
  color: #0f9d6b;
  background: #e6f8f1;
}

.state-wrong .answer-state {
  color: #d6336c;
  background: #ffe8e8;
}

.state-pending .answer-state {
  color: #b8860b;
  background: #fff5e0;
}

.state-graded .answer-state {
  color: #2f6bff;
  background: #eef4ff;
}

.question-score {
  margin-left: auto;
  font-size: 13px;
  color: #8a94a6;
}

.question-content {
  margin: 0 0 16px;
  font-size: 15px;
  line-height: 1.7;
  color: #24304a;
}

.option-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
  margin-bottom: 14px;
}

.option-item {
  display: flex;
  gap: 10px;
  padding: 10px 14px;
  font-size: 14px;
  color: #3a4560;
  background: #f7f9fc;
  border-radius: 10px;
}

.option-label {
  font-weight: 600;
  color: #1f4e99;
}

.answer-compare {
  display: flex;
  flex-wrap: wrap;
  gap: 14px;
}

.compare-item {
  display: flex;
  align-items: center;
  gap: 8px;
  margin: 0;
  font-size: 14px;
}

.compare-label {
  padding: 3px 10px;
  font-size: 12px;
  color: #6b7688;
  background: #f1f3f7;
  border-radius: 8px;
}

.compare-value {
  color: #24304a;
}

.correct-value {
  color: #0f9d6b;
  font-weight: 600;
}

.text-block {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.block-title {
  margin: 6px 0 0;
  font-size: 13px;
  font-weight: 600;
  color: #1f4e99;
}

.block-content {
  margin: 0;
  padding: 10px 14px;
  font-size: 14px;
  line-height: 1.7;
  color: #3a4560;
  background: #f7f9fc;
  border-radius: 10px;
  white-space: pre-wrap;
}

.block-content.comment {
  color: #b8860b;
  background: #fff9ec;
}

.analysis {
  display: flex;
  gap: 6px;
  margin: 14px 0 0;
  padding: 12px 16px;
  font-size: 13px;
  line-height: 1.6;
  color: #6b7688;
  background: #f7f9fc;
  border-radius: 10px;
}

.result-footer {
  display: flex;
  justify-content: center;
}

@media (max-width: 760px) {
  .score-meta {
    grid-template-columns: repeat(2, 1fr);
  }

  .result-header {
    flex-wrap: wrap;
  }
}
</style>
