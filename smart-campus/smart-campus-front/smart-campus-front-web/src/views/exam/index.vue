<script setup>
import { computed, ref } from 'vue'
import { ElMessage } from 'element-plus'

const activeTab = ref('pending')

const tabs = [
  { name: 'pending', label: '待参加' },
  { name: 'ongoing', label: '进行中' },
  { name: 'finished', label: '已结束' }
]

const exams = [
  {
    id: 1,
    name: '数据结构与算法 · 期中考试',
    course: '数据结构与算法',
    teacher: '李老师',
    status: 'pending',
    date: '12-05',
    weekday: '周五',
    timeRange: '14:00 - 15:30',
    duration: 90,
    score: 100,
    questionCount: 40,
    remark: '闭卷考试，请提前 10 分钟进入考场'
  },
  {
    id: 2,
    name: '计算机网络 · 第三章单元测验',
    course: '计算机网络',
    teacher: '王老师',
    status: 'pending',
    date: '12-08',
    weekday: '周一',
    timeRange: '10:00 - 10:45',
    duration: 45,
    score: 100,
    questionCount: 20,
    remark: '开卷测验，可查阅课程资料'
  },
  {
    id: 3,
    name: '数据库系统原理 · 在线测验',
    course: '数据库系统原理',
    teacher: '赵老师',
    status: 'ongoing',
    date: '今天',
    weekday: '星期六',
    timeRange: '20:00 - 21:00',
    duration: 60,
    score: 50,
    questionCount: 25,
    remark: '剩余 18 分钟，请及时提交试卷'
  },
  {
    id: 4,
    name: '操作系统 · 期末考试',
    course: '操作系统',
    teacher: '陈老师',
    status: 'finished',
    date: '07-05',
    weekday: '周日',
    timeRange: '09:00 - 11:00',
    duration: 120,
    score: 100,
    resultScore: 92,
    questionCount: 50,
    remark: '成绩已发布'
  },
  {
    id: 5,
    name: '软件工程 · 随堂测试',
    course: '软件工程',
    teacher: '周老师',
    status: 'finished',
    date: '06-20',
    weekday: '周六',
    timeRange: '15:00 - 15:30',
    duration: 30,
    score: 100,
    resultScore: 88,
    questionCount: 15,
    remark: '成绩已发布'
  }
]

const statusMeta = {
  pending: { text: '待参加', type: 'warning' },
  ongoing: { text: '进行中', type: 'danger' },
  finished: { text: '已结束', type: 'info' }
}

const filteredExams = computed(() => exams.filter((exam) => exam.status === activeTab.value))

const summary = computed(() => [
  { label: '待参加考试', value: exams.filter((item) => item.status === 'pending').length, icon: 'icon-menu-exam', theme: 'orange' },
  { label: '进行中', value: exams.filter((item) => item.status === 'ongoing').length, icon: 'icon-progress', theme: 'red' },
  { label: '已完成', value: exams.filter((item) => item.status === 'finished').length, icon: 'icon-completed', theme: 'green' }
])

function handleExam(exam) {
  if (exam.status === 'pending') {
    ElMessage.info(`考试尚未开始：${exam.name}（示例）`)
    return
  }
  if (exam.status === 'ongoing') {
    ElMessage.success(`进入考试：${exam.name}（示例）`)
    return
  }
  ElMessage.info(`查看成绩：${exam.name}（示例）`)
}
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

    <section v-if="filteredExams.length" class="exam-list">
      <article v-for="exam in filteredExams" :key="exam.id" class="exam-card">
        <div class="exam-date" :class="`date-${exam.status}`">
          <span class="date-day">{{ exam.date }}</span>
          <span class="date-week">{{ exam.weekday }}</span>
        </div>
        <div class="exam-main">
          <div class="exam-head">
            <h3>{{ exam.name }}</h3>
            <el-tag :type="statusMeta[exam.status].type" effect="light" round>
              {{ statusMeta[exam.status].text }}
            </el-tag>
          </div>
          <p class="exam-course">{{ exam.course }} · {{ exam.teacher }}</p>
          <div class="exam-meta">
            <span><i class="iconfont icon-time"></i>{{ exam.timeRange }}</span>
            <span><i class="iconfont icon-progress"></i>{{ exam.duration }} 分钟</span>
            <span><i class="iconfont icon-homework"></i>{{ exam.questionCount }} 题</span>
            <span><i class="iconfont icon-medal"></i>满分 {{ exam.score }} 分</span>
          </div>
          <p class="exam-remark">{{ exam.remark }}</p>
        </div>
        <div class="exam-action">
          <div v-if="exam.status === 'finished'" class="exam-result">
            <span class="result-label">成绩</span>
            <span class="result-score">{{ exam.resultScore }}<em>分</em></span>
          </div>
          <el-button
            :type="exam.status === 'ongoing' ? 'danger' : 'primary'"
            round
            @click="handleExam(exam)"
          >
            {{ exam.status === 'pending' ? '查看详情' : exam.status === 'ongoing' ? '继续考试' : '查看成绩' }}
          </el-button>
        </div>
      </article>
    </section>

    <el-empty v-else description="暂无考试安排" />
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

.exam-result {
  display: flex;
  align-items: baseline;
  gap: 6px;
}

.result-label {
  font-size: 12px;
  color: #8a94a6;
}

.result-score {
  font-size: 24px;
  font-weight: 700;
  color: #12b886;
}

.result-score em {
  margin-left: 2px;
  font-size: 12px;
  font-style: normal;
  font-weight: 400;
  color: #8a94a6;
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
