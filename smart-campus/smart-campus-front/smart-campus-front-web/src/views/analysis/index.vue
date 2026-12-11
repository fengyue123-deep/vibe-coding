<script setup>
const stats = [
  { label: '累计学习时长', value: '23.5', unit: '小时', icon: 'icon-time', theme: 'blue' },
  { label: '平均考试成绩', value: '87', unit: '分', icon: 'icon-medal', theme: 'green' },
  { label: '已完成课程', value: '2', unit: '门', icon: 'icon-completed', theme: 'purple' },
  { label: '连续学习天数', value: '6', unit: '天', icon: 'icon-analysis', theme: 'orange' }
]

const weekData = [
  { day: '周一', hours: 1.5, height: 30 },
  { day: '周二', hours: 2.8, height: 56 },
  { day: '周三', hours: 1.2, height: 24 },
  { day: '周四', hours: 3.6, height: 72 },
  { day: '周五', hours: 2.1, height: 42 },
  { day: '周六', hours: 4.5, height: 90 },
  { day: '周日', hours: 3.0, height: 60 }
]

const courseProgress = [
  { name: '数据结构与算法', percent: 75, color: '#2f6bff' },
  { name: '计算机网络', percent: 46, color: '#12b886' },
  { name: '数据库系统原理', percent: 20, color: '#9775fa' },
  { name: '人工智能导论', percent: 5, color: '#f59f00' }
]

const examScores = [
  { name: '操作系统 · 期末', score: 92 },
  { name: '软件工程 · 随堂', score: 88 },
  { name: '计算机网络 · 单元', score: 85 }
]

const preferences = [
  { name: '视频学习', percent: 62, color: '#2f6bff' },
  { name: '文档阅读', percent: 23, color: '#12b886' },
  { name: '在线练习', percent: 15, color: '#f59f00' }
]
</script>

<template>
  <div class="analysis-page">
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
          <span class="panel-tip">共 18.7 小时</span>
        </div>
        <div class="bar-chart">
          <div v-for="item in weekData" :key="item.day" class="bar-item">
            <span class="bar-value">{{ item.hours }}h</span>
            <div class="bar-track">
              <div class="bar-fill" :style="{ height: item.height + '%' }"></div>
            </div>
            <span class="bar-day">{{ item.day }}</span>
          </div>
        </div>
      </section>

      <section class="panel">
        <div class="panel-header">
          <h2>课程学习进度</h2>
          <router-link to="/courses" class="panel-more">查看课程</router-link>
        </div>
        <div class="progress-list">
          <div v-for="course in courseProgress" :key="course.name" class="progress-item">
            <div class="progress-head">
              <span class="progress-name">{{ course.name }}</span>
              <span class="progress-percent">{{ course.percent }}%</span>
            </div>
            <el-progress
              :percentage="course.percent"
              :stroke-width="10"
              :show-text="false"
              :color="course.color"
            />
          </div>
        </div>
      </section>

      <section class="panel">
        <div class="panel-header">
          <h2>考试成绩</h2>
          <router-link to="/exams" class="panel-more">查看考试</router-link>
        </div>
        <div class="score-list">
          <div v-for="item in examScores" :key="item.name" class="score-item">
            <div class="score-info">
              <span class="score-name">{{ item.name }}</span>
              <span class="score-num">{{ item.score }}<em>分</em></span>
            </div>
            <div class="score-track">
              <div class="score-fill" :style="{ width: item.score + '%' }"></div>
            </div>
          </div>
        </div>
        <div class="score-summary">
          <i class="iconfont icon-medal"></i>
          <span>平均分 88.3，超过 76% 的同学，继续加油！</span>
        </div>
      </section>

      <section class="panel">
        <div class="panel-header">
          <h2>学习偏好分布</h2>
          <span class="panel-tip">按学习时长统计</span>
        </div>
        <div class="preference-list">
          <div v-for="item in preferences" :key="item.name" class="preference-item">
            <div class="preference-head">
              <span class="preference-dot" :style="{ background: item.color }"></span>
              <span class="preference-name">{{ item.name }}</span>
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
          <span>你更偏好视频学习，建议搭配文档与练习巩固知识</span>
        </div>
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

.bar-item:nth-child(6) .bar-fill {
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
  gap: 20px;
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
