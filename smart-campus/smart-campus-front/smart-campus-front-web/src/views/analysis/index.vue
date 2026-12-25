<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'

import { getStudyAnalysis } from '@/api/analysis'

const router = useRouter()

const loading = ref(false)
const analysis = ref(null)

const learnTypeThemes = {
  1: { color: '#2f6bff', theme: 'blue' },
  2: { color: '#12b886', theme: 'green' },
  3: { color: '#f59f00', theme: 'orange' },
  4: { color: '#9775fa', theme: 'purple' }
}
const courseColors = ['#2f6bff', '#12b886', '#9775fa', '#f59f00', '#22b8cf', '#e64980']

function formatHours(value) {
  return Number(value || 0).toFixed(1)
}

function formatDate(dateStr) {
  return dateStr ? String(dateStr).slice(0, 10) : '暂无'
}

function formatScore(value) {
  const num = Number(value || 0)
  return Number.isInteger(num) ? String(num) : num.toFixed(1)
}

// 柱状图标签：学习时长不足 1 小时时用秒 / 分钟展示，避免小数位全部显示 0
function formatDurationShort(seconds) {
  const value = Number(seconds || 0)
  if (value <= 0) {
    return '0'
  }
  if (value < 60) {
    return `${value}秒`
  }
  if (value < 3600) {
    return `${Math.floor(value / 60)}分`
  }
  return `${(value / 3600).toFixed(1)}h`
}

const hasExamScore = computed(() => (analysis.value?.examScoreList || []).length > 0)

const stats = computed(() => {
  const data = analysis.value || {}
  return [
    {
      label: '累计学习时长',
      value: formatHours(data.totalLearnHours),
      unit: '小时',
      icon: 'icon-time',
      theme: 'blue'
    },
    {
      label: '平均考试成绩',
      value: hasExamScore.value ? formatScore(data.avgExamScore) : '--',
      unit: '分',
      icon: 'icon-medal',
      theme: 'green'
    },
    {
      label: '已完成课程',
      value: data.completedCourseCount ?? 0,
      unit: '门',
      icon: 'icon-completed',
      theme: 'purple'
    },
    {
      label: '连续学习天数',
      value: data.continuousDays ?? 0,
      unit: '天',
      icon: 'icon-analysis',
      theme: 'orange'
    }
  ]
})

// 近 7 天学习时长柱状图：按当日最大学习秒数归一化高度
const weekData = computed(() => {
  const list = analysis.value?.weekLearnList || []
  const maxSeconds = Math.max(...list.map((item) => Number(item.learnSeconds || 0)), 1)
  return list.map((item) => {
    const seconds = Number(item.learnSeconds || 0)
    return {
      date: item.date,
      day: item.weekday,
      value: formatDurationShort(seconds),
      height: seconds > 0 ? Math.max(6, Math.round((seconds / maxSeconds) * 100)) : 0
    }
  })
})

const courseProgress = computed(() =>
  (analysis.value?.courseProgressList || []).map((item, index) => ({
    ...item,
    color: courseColors[index % courseColors.length],
    startText: item.startTime ? formatDate(item.startTime) : '尚未开始'
  }))
)

const examScores = computed(() =>
  (analysis.value?.examScoreList || []).map((item) => {
    const total = Number(item.totalScore || 0)
    const score = Number(item.score || 0)
    return {
      ...item,
      percent: total > 0 ? Math.max(0, Math.min(100, Math.round((score * 100) / total))) : 0
    }
  })
)

const preferences = computed(() =>
  (analysis.value?.learnTypeList || []).map((item) => {
    const meta = learnTypeThemes[item.learnType] || learnTypeThemes[4]
    return { ...item, color: meta.color }
  })
)

const preferenceTip = computed(() => {
  const list = preferences.value
  if (!list.length) {
    return '开始学习后即可查看你的学习偏好分布'
  }
  const top = [...list].sort((a, b) => b.learnSeconds - a.learnSeconds)[0]
  if (top.learnType === 1) {
    return `你更偏好${top.typeName}，建议搭配文档与练习巩固知识`
  }
  return `你更偏好${top.typeName}，保持多种学习方式结合效果更好`
})

function goCourse(course) {
  router.push(`/courses/${course.courseId}`)
}

async function fetchAnalysis() {
  loading.value = true
  try {
    analysis.value = await getStudyAnalysis()
  } catch (e) {
    analysis.value = null
  } finally {
    loading.value = false
  }
}

onMounted(fetchAnalysis)
</script>

<template>
  <div v-loading="loading" class="analysis-page">
    <section v-if="analysis" class="study-meta">
      <div class="meta-item">
        <i class="iconfont icon-calendar"></i>
        <span>首次开始学习：{{ formatDate(analysis.firstStudyTime) }}</span>
      </div>
      <div class="meta-item">
        <i class="iconfont icon-time"></i>
        <span>最近学习：{{ formatDate(analysis.lastStudyTime) }}</span>
      </div>
      <div class="meta-item">
        <i class="iconfont icon-courses"></i>
        <span>累计学习 {{ analysis.totalStudyDays ?? 0 }} 天 · 在学 {{ analysis.studyingCourseCount ?? 0 }} 门</span>
      </div>
    </section>

    <section class="stats">
      <div v-for="item in stats" :key="item.label" class="stat-card">
        <div class="stat-icon" :class="`theme-${item.theme}`">
          <i class="iconfont" :class="item.icon"></i>
        </div>
        <div>
          <p class="stat-value">{{ item.value }}<span>{{ item.unit }}</span></p>
          <p class="stat-label">{{ item.label }}</p>
        </div>
      </div>
    </section>

    <div class="analysis-grid">
      <section class="panel">
        <div class="panel-header">
          <h2>近 7 天学习时长</h2>
          <span class="panel-tip">共 {{ formatHours(analysis?.recentWeekLearnHours) }} 小时</span>
        </div>
        <div v-if="weekData.length" class="bar-chart">
          <div v-for="(item, index) in weekData" :key="item.date" class="bar-item">
            <span class="bar-value">{{ item.value }}</span>
            <div class="bar-track">
              <div class="bar-fill" :class="{ 'is-highlight': index === 5 }" :style="{ height: item.height + '%' }"></div>
            </div>
            <span class="bar-day">{{ item.day }}</span>
          </div>
        </div>
        <el-empty v-else description="暂无学习时长数据" :image-size="70" />
      </section>

      <section class="panel">
        <div class="panel-header">
          <h2>课程学习进度</h2>
          <router-link to="/courses" class="panel-more">查看课程</router-link>
        </div>
        <div v-if="courseProgress.length" class="progress-list">
          <div
            v-for="course in courseProgress"
            :key="course.courseId"
            class="progress-item"
            @click="goCourse(course)"
          >
            <div class="progress-head">
              <span class="progress-name">{{ course.courseName }}</span>
              <span class="progress-percent">{{ course.progress }}%</span>
            </div>
            <el-progress
              :percentage="course.progress"
              :stroke-width="10"
              :show-text="false"
              :color="course.color"
            />
            <div class="progress-sub">
              <span>开始于 {{ course.startText }}</span>
              <span>已学 {{ formatHours(course.learnHours) }} 小时</span>
            </div>
          </div>
        </div>
        <el-empty v-else description="暂无课程学习数据" :image-size="70" />
      </section>

      <section class="panel">
        <div class="panel-header">
          <h2>考试成绩</h2>
          <router-link to="/exams" class="panel-more">查看考试</router-link>
        </div>
        <template v-if="examScores.length">
          <div class="score-list">
            <div v-for="item in examScores" :key="item.examId" class="score-item">
              <div class="score-info">
                <span class="score-name">{{ item.examName }}</span>
                <span class="score-num">{{ formatScore(item.score) }}<em>分</em></span>
              </div>
              <div class="score-track">
                <div class="score-fill" :style="{ width: item.percent + '%' }"></div>
              </div>
            </div>
          </div>
          <div class="score-summary">
            <i class="iconfont icon-medal"></i>
            <span>平均分 {{ formatScore(analysis?.avgExamScore) }}，已批阅 {{ examScores.length }} 场考试，继续加油！</span>
          </div>
        </template>
        <el-empty v-else description="暂无已批阅的考试成绩" :image-size="70" />
      </section>

      <section class="panel">
        <div class="panel-header">
          <h2>学习偏好分布</h2>
          <span class="panel-tip">按学习时长统计</span>
        </div>
        <template v-if="preferences.length">
          <div class="preference-list">
            <div v-for="item in preferences" :key="item.learnType" class="preference-item">
              <div class="preference-head">
                <span class="preference-dot" :style="{ background: item.color }"></span>
                <span class="preference-name">{{ item.typeName }}</span>
                <span class="preference-percent">{{ item.percent }}%</span>
              </div>
              <el-progress
                :percentage="item.percent"
                :stroke-width="10"
                :show-text="false"
                :color="item.color"
              />
            </div>
          </div>
          <div class="preference-tip">
            <i class="iconfont icon-play-cover"></i>
            <span>{{ preferenceTip }}</span>
          </div>
        </template>
        <el-empty v-else description="暂无学习偏好数据" :image-size="70" />
      </section>
    </div>
  </div>
</template>

<style scoped>
.analysis-page {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.study-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 12px 28px;
  padding: 14px 22px;
  background: #ffffff;
  border-radius: 14px;
  box-shadow: 0 6px 18px rgba(31, 78, 153, 0.06);
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
  color: #6b7688;
}

.meta-item .iconfont {
  font-size: 16px;
  color: #2f6bff;
}

.stats {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 18px;
}

.stat-card {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 20px 22px;
  background: #ffffff;
  border-radius: 16px;
  box-shadow: 0 6px 18px rgba(31, 78, 153, 0.06);
}

.stat-icon {
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  width: 52px;
  height: 52px;
  border-radius: 14px;
}

.stat-icon .iconfont {
  font-size: 24px;
}

.theme-blue {
  color: #2f6bff;
  background: #eaf1ff;
}

.theme-green {
  color: #12b886;
  background: #e6f8f1;
}

.theme-purple {
  color: #9775fa;
  background: #f1ebff;
}

.theme-orange {
  color: #f59f00;
  background: #fff5e0;
}

.stat-value {
  margin: 0 0 4px;
  font-size: 24px;
  font-weight: 700;
  color: #24304a;
}

.stat-value span {
  margin-left: 2px;
  font-size: 13px;
  font-weight: 400;
  color: #8a94a6;
}

.stat-label {
  margin: 0;
  font-size: 13px;
  color: #8a94a6;
}

.analysis-grid {
  display: grid;
  grid-template-columns: 1.2fr 1fr;
  gap: 20px;
}

.panel {
  padding: 22px 24px;
  background: #ffffff;
  border-radius: 16px;
  box-shadow: 0 6px 18px rgba(31, 78, 153, 0.06);
}

.panel-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 20px;
}

.panel-header h2 {
  margin: 0;
  font-size: 17px;
  color: #24304a;
}

.panel-tip {
  font-size: 12px;
  color: #8a94a6;
}

.panel-more {
  font-size: 13px;
  color: #2f6bff;
  text-decoration: none;
}

.bar-chart {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 16px;
  height: 200px;
  padding: 0 6px;
}

.bar-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  flex: 1;
  height: 100%;
}

.bar-value {
  margin-bottom: 6px;
  font-size: 12px;
  color: #8a94a6;
}

.bar-track {
  display: flex;
  align-items: flex-end;
  width: 100%;
  max-width: 34px;
  flex: 1;
  background: #f4f7fc;
  border-radius: 8px;
  overflow: hidden;
}

.bar-fill {
  width: 100%;
  border-radius: 8px;
  background: linear-gradient(180deg, #6aa1ff, #2f6bff);
  transition: height 0.4s;
}

.bar-fill.is-highlight {
  background: linear-gradient(180deg, #56e0b4, #12b886);
}

.bar-day {
  margin-top: 10px;
  font-size: 12px;
  color: #8a94a6;
}

.progress-list {
  display: flex;
  flex-direction: column;
  gap: 18px;
}

.progress-item {
  cursor: pointer;
}

.progress-head {
  display: flex;
  justify-content: space-between;
  margin-bottom: 8px;
  font-size: 13px;
}

.progress-name {
  color: #3c4657;
}

.progress-percent {
  color: #8a94a6;
}

.progress-sub {
  display: flex;
  justify-content: space-between;
  margin-top: 6px;
  font-size: 12px;
  color: #8a94a6;
}

.score-list {
  display: flex;
  flex-direction: column;
  gap: 18px;
}

.score-info {
  display: flex;
  justify-content: space-between;
  margin-bottom: 8px;
}

.score-name {
  font-size: 13px;
  color: #3c4657;
}

.score-num {
  font-size: 15px;
  font-weight: 700;
  color: #12b886;
}

.score-num em {
  margin-left: 2px;
  font-size: 12px;
  font-style: normal;
  font-weight: 400;
  color: #8a94a6;
}

.score-track {
  height: 10px;
  background: #f4f7fc;
  border-radius: 6px;
  overflow: hidden;
}

.score-fill {
  height: 100%;
  border-radius: 6px;
  background: linear-gradient(90deg, #56e0b4, #12b886);
}

.score-summary,
.preference-tip {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-top: 20px;
  padding: 12px 16px;
  font-size: 12px;
  color: #6b7688;
  background: #f7faff;
  border-radius: 10px;
}

.score-summary .iconfont,
.preference-tip .iconfont {
  font-size: 17px;
  color: #2f6bff;
}

.preference-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.preference-head {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 8px;
  font-size: 13px;
}

.preference-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
}

.preference-name {
  flex: 1;
  color: #3c4657;
}

.preference-percent {
  color: #8a94a6;
}

@media (max-width: 1100px) {
  .stats {
    grid-template-columns: repeat(2, 1fr);
  }

  .analysis-grid {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 700px) {
  .stats {
    grid-template-columns: 1fr;
  }
}
</style>
