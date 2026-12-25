<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'

import { loadExamInfoList } from '@/api/exam'

const router = useRouter()

const activeTab = ref('pending')
const loading = ref(false)
const exams = ref([])

const tabs = [
  { name: 'pending', label: '待参加' },
  { name: 'ongoing', label: '进行中' },
  { name: 'finished', label: '已结束' }
]

const statusMeta = {
  pending: { text: '待参加', type: 'warning' },
  ongoing: { text: '进行中', type: 'danger' },
  finished: { text: '已结束', type: 'info' }
}

// 已结束考试的提交 / 批阅状态：后端 submitStatus 1待批阅 2批阅完成，空为未提交
function isSubmitted(exam) {
  return exam.submitStatus === 1 || exam.submitStatus === 2
}

function submitMeta(exam) {
  if (exam.submitStatus === 2) {
    return { text: '批阅完成', type: 'success' }
  }
  if (exam.submitStatus === 1) {
    return { text: '已提交 · 待批阅', type: 'warning' }
  }
  return { text: '未提交', type: 'info' }
}

const weekMap = ['周日', '周一', '周二', '周三', '周四', '周五', '周六']

// 解析后端 "yyyy-MM-dd HH:mm:ss" 字符串为分段字段，避免时区转换偏差
function parseDateTime(value) {
  if (!value) {
    return null
  }
  const [datePart, timePart = ''] = value.split(' ')
  const [year, month, day] = datePart.split('-').map(Number)
  if ([year, month, day].some((item) => Number.isNaN(item))) {
    return null
  }
  const [hour, minute] = timePart.split(':').map(Number)
  return { year, month, day, hour: hour || 0, minute: minute || 0 }
}

function pad(value) {
  return String(value).padStart(2, '0')
}

// 由真实开考 / 截止时间派生卡片展示字段（日期、星期、时间段）
function toExamCard(exam) {
  const start = parseDateTime(exam.startTime)
  const end = parseDateTime(exam.endTime)
  const date = start ? `${pad(start.month)}-${pad(start.day)}` : ''
  const weekday = start ? weekMap[new Date(start.year, start.month - 1, start.day).getDay()] : ''
  const timeRange = start && end
    ? `${pad(start.hour)}:${pad(start.minute)} - ${pad(end.hour)}:${pad(end.minute)}`
    : ''
  return { ...exam, date, weekday, timeRange }
}

function courseLine(exam) {
  return [exam.courseName, exam.teacherName].filter(Boolean).join(' · ')
}

const allExams = computed(() => exams.value.map(toExamCard))

const filteredExams = computed(() =>
  allExams.value.filter((exam) => exam.status === activeTab.value)
)

const summary = computed(() => [
  {
    label: '待参加考试',
    value: allExams.value.filter((item) => item.status === 'pending').length,
    icon: 'icon-menu-exam',
    theme: 'orange'
  },
  {
    label: '进行中',
    value: allExams.value.filter((item) => item.status === 'ongoing').length,
    icon: 'icon-progress',
    theme: 'red'
  },
  {
    label: '已完成',
    value: allExams.value.filter((item) => item.status === 'finished').length,
    icon: 'icon-completed',
    theme: 'green'
  }
])

async function loadData() {
  loading.value = true
  try {
    const data = await loadExamInfoList()
    exams.value = Array.isArray(data) ? data : []
  } catch (e) {
    exams.value = []
  } finally {
    loading.value = false
  }
}

function handleExam(exam) {
  if (exam.status === 'pending') {
    ElMessage.info(`考试尚未开始：${exam.examName}`)
    return
  }
  if (exam.status === 'ongoing') {
    router.push(`/exams/${exam.examId}`)
    return
  }
  if (!isSubmitted(exam)) {
    ElMessage.info('本场考试未提交，暂无成绩')
    return
  }
  router.push(`/exams/${exam.examId}/result`)
}

onMounted(loadData)
</script>

<template>
  <div class="exam-page">
    <section class="summary">
      <div v-for="item in summary" :key="item.label" class="summary-card">
        <div class="summary-icon" :class="`theme-${item.theme}`">
          <i class="iconfont" :class="item.icon"></i>
        </div>
        <div>
          <p class="summary-value">{{ item.value }}<span>场</span></p>
          <p class="summary-label">{{ item.label }}</p>
        </div>
      </div>
      <div class="summary-tip">
        <i class="iconfont icon-calendar"></i>
        <div>
          <p class="tip-title">考试提醒</p>
          <p class="tip-desc">请提前 10 分钟进入考场，保持网络稳定</p>
        </div>
      </div>
    </section>

    <section class="tabs">
      <button
        v-for="tab in tabs"
        :key="tab.name"
        class="tab"
        :class="{ 'is-active': activeTab === tab.name }"
        @click="activeTab = tab.name"
      >
        {{ tab.label }}
      </button>
    </section>

    <section v-loading="loading" class="exam-list">
      <article v-for="exam in filteredExams" :key="exam.examId" class="exam-card">
        <div class="exam-date" :class="`date-${exam.status}`">
          <span class="date-day">{{ exam.date }}</span>
          <span class="date-week">{{ exam.weekday }}</span>
        </div>
        <div class="exam-main">
          <div class="exam-head">
            <h3>{{ exam.examName }}</h3>
            <el-tag
              v-if="exam.status === 'finished'"
              :type="submitMeta(exam).type"
              effect="light"
              round
            >
              {{ submitMeta(exam).text }}
            </el-tag>
            <el-tag v-else :type="statusMeta[exam.status].type" effect="light" round>
              {{ statusMeta[exam.status].text }}
            </el-tag>
          </div>
          <p class="exam-course">{{ courseLine(exam) }}</p>
          <div class="exam-meta">
            <span><i class="iconfont icon-time"></i>{{ exam.timeRange }}</span>
            <span><i class="iconfont icon-progress"></i>{{ exam.duration ? `${exam.duration} 分钟` : '不限时' }}</span>
            <span><i class="iconfont icon-homework"></i>{{ exam.questionCount ?? 0 }} 题</span>
            <span><i class="iconfont icon-medal"></i>满分 {{ exam.totalScore ?? '-' }} 分</span>
          </div>
          <p v-if="exam.description" class="exam-remark">{{ exam.description }}</p>
        </div>
        <div class="exam-action">
          <el-button
            :type="exam.status === 'ongoing' ? 'danger' : 'primary'"
            round
            :disabled="exam.status === 'finished' && !isSubmitted(exam)"
            @click="handleExam(exam)"
          >
            {{
              exam.status === 'pending'
                ? '查看详情'
                : exam.status === 'ongoing'
                  ? '继续考试'
                  : isSubmitted(exam)
                    ? '查看详情'
                    : '未提交'
            }}
          </el-button>
        </div>
      </article>
    </section>

    <el-empty v-if="!loading && !filteredExams.length" description="暂无考试安排" />
  </div>
</template>

<style scoped>
.exam-page {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.summary {
  display: grid;
  grid-template-columns: repeat(3, 1fr) 1.4fr;
  gap: 18px;
}

.summary-card {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 20px 22px;
  background: #ffffff;
  border-radius: 16px;
  box-shadow: 0 6px 18px rgba(31, 78, 153, 0.06);
}

.summary-icon {
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  width: 48px;
  height: 48px;
  border-radius: 14px;
}

.summary-icon .iconfont {
  font-size: 22px;
}

.theme-orange {
  color: #f59f00;
  background: #fff5e0;
}

.theme-red {
  color: #f03e3e;
  background: #ffe8e8;
}

.theme-green {
  color: #12b886;
  background: #e6f8f1;
}

.summary-value {
  margin: 0 0 4px;
  font-size: 24px;
  font-weight: 700;
  color: #24304a;
}

.summary-value span {
  margin-left: 2px;
  font-size: 13px;
  font-weight: 400;
  color: #8a94a6;
}

.summary-label {
  margin: 0;
  font-size: 13px;
  color: #8a94a6;
}

.summary-tip {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 20px 22px;
  border-radius: 16px;
  background: linear-gradient(120deg, #eaf2ff, #f4f9ff);
}

.summary-tip .iconfont {
  font-size: 30px;
  color: #2f6bff;
}

.tip-title {
  margin: 0 0 4px;
  font-size: 14px;
  font-weight: 600;
  color: #1f4e99;
}

.tip-desc {
  margin: 0;
  font-size: 12px;
  color: #6b7688;
}

.tabs {
  display: flex;
  gap: 8px;
}

.tab {
  padding: 9px 22px;
  font-size: 14px;
  color: #6b7688;
  cursor: pointer;
  background: #ffffff;
  border: 1px solid #e6ecf5;
  border-radius: 20px;
  transition: all 0.2s;
}

.tab:hover {
  color: #2f6bff;
  border-color: #c7deff;
}

.tab.is-active {
  color: #ffffff;
  font-weight: 600;
  background: linear-gradient(135deg, #4d8bff, #1f4e99);
  border-color: transparent;
  box-shadow: 0 8px 18px rgba(47, 107, 255, 0.24);
}

.exam-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
  min-height: 80px;
}

.exam-card {
  display: flex;
  align-items: center;
  gap: 20px;
  padding: 20px 24px;
  background: #ffffff;
  border-radius: 16px;
  box-shadow: 0 6px 18px rgba(31, 78, 153, 0.06);
  transition: box-shadow 0.2s;
}

.exam-card:hover {
  box-shadow: 0 14px 30px rgba(31, 78, 153, 0.12);
}

.exam-date {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  width: 84px;
  height: 84px;
  color: #ffffff;
  border-radius: 14px;
}

.date-pending {
  background: linear-gradient(135deg, #ffb347, #f59f00);
}

.date-ongoing {
  background: linear-gradient(135deg, #ff6b6b, #f03e3e);
}

.date-finished {
  background: linear-gradient(135deg, #adb5bd, #868e96);
}

.date-day {
  font-size: 20px;
  font-weight: 700;
}

.date-week {
  margin-top: 2px;
  font-size: 12px;
  opacity: 0.86;
}

.exam-main {
  flex: 1;
  min-width: 0;
}

.exam-head {
  display: flex;
  align-items: center;
  gap: 10px;
}

.exam-head h3 {
  margin: 0;
  font-size: 16px;
  color: #24304a;
}

.exam-course {
  margin: 6px 0 10px;
  font-size: 13px;
  color: #8a94a6;
}

.exam-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 18px;
  font-size: 12px;
  color: #6b7688;
}

.exam-meta span {
  display: inline-flex;
  align-items: center;
  gap: 4px;
}

.exam-remark {
  margin: 10px 0 0;
  font-size: 12px;
  color: #a0a8b8;
}

.exam-action {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 10px;
  flex-shrink: 0;
}

@media (max-width: 1100px) {
  .summary {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 760px) {
  .summary {
    grid-template-columns: 1fr;
  }

  .exam-card {
    flex-wrap: wrap;
  }

  .exam-action {
    width: 100%;
    flex-direction: row;
    justify-content: space-between;
    align-items: center;
  }
}
</style>
