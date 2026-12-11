<script setup>
import { useUserStore } from '@/stores/user'
import homeBanner from '@/assets/1.jpg'

const userStore = useUserStore()

const stats = [
  { label: '在学课程', value: '4', unit: '门', icon: 'icon-courses', theme: 'blue' },
  { label: '累计学习', value: '23.5', unit: '小时', icon: 'icon-time', theme: 'green' },
  { label: '待参加考试', value: '2', unit: '场', icon: 'icon-menu-exam', theme: 'orange' },
  { label: '未读消息', value: '5', unit: '条', icon: 'icon-menu-message', theme: 'red' }
]

const courses = [
  {
    id: 1,
    name: '数据结构与算法',
    teacher: '李老师',
    cover: 'cover-blue',
    icon: 'icon-chapter',
    lesson: '第 5 章 · 树与二叉树',
    progress: 75,
    duration: '已学 8.5 小时'
  },
  {
    id: 2,
    name: '计算机网络',
    teacher: '王老师',
    cover: 'cover-green',
    icon: 'icon-play-cover',
    lesson: '第 3 章 · 传输层协议',
    progress: 46,
    duration: '已学 5.2 小时'
  },
  {
    id: 3,
    name: '数据库系统原理',
    teacher: '赵老师',
    cover: 'cover-purple',
    icon: 'icon-courses',
    lesson: '第 2 章 · 关系模型',
    progress: 20,
    duration: '已学 2.1 小时'
  }
]

const notices = [
  { title: '关于期中考试安排的通知', time: '今天 09:30', tag: '教务' },
  { title: '《数据结构》第五章作业已发布', time: '昨天 16:20', tag: '课程' },
  { title: '在线考试系统维护公告', time: '11-25', tag: '系统' },
  { title: '图书馆自习室预约开放', time: '11-24', tag: '校园' }
]

const todayPlans = [
  { name: '学习《数据结构》第 5 章', time: '19:00 - 20:30', done: true },
  { name: '完成计算机网络课后作业', time: '20:30 - 21:30', done: false },
  { name: '复习数据库关系模型', time: '21:30 - 22:00', done: false }
]
</script>

<template>
  <div class="home-page">
    <section class="hero">
      <img class="hero-image" :src="homeBanner" alt="在线学习" />
      <div class="hero-mask"></div>
      <div class="hero-content">
        <p class="hero-greeting">欢迎回来</p>
        <h1>{{ userStore.userInfo.realName || '同学' }}，今天也要加油学习哦</h1>
        <p class="hero-desc">
          {{ userStore.userInfo.className || '智慧校园' }} · 已连续学习 6 天，继续保持
        </p>
        <div class="hero-tags">
          <span><i class="iconfont icon-calendar"></i> 2026-11-28 星期六</span>
          <span><i class="iconfont icon-medal"></i> 学习达人 Lv.3</span>
        </div>
      </div>
    </section>

    <section class="stats">
      <div v-for="item in stats" :key="item.label" class="stat-card">
        <div class="stat-icon" :class="`theme-${item.theme}`">
          <i class="iconfont" :class="item.icon"></i>
        </div>
        <div class="stat-info">
          <p class="stat-value">{{ item.value }}<span class="stat-unit">{{ item.unit }}</span></p>
          <p class="stat-label">{{ item.label }}</p>
        </div>
      </div>
    </section>

    <div class="content-grid">
      <section class="panel course-panel">
        <div class="panel-header">
          <h2>继续学习</h2>
          <router-link to="/courses" class="panel-more">全部课程 <i class="iconfont icon-arrow-right"></i></router-link>
        </div>
        <div class="course-list">
          <article v-for="course in courses" :key="course.id" class="course-item">
            <div class="course-cover" :class="course.cover">
              <i class="iconfont" :class="course.icon"></i>
            </div>
            <div class="course-main">
              <div class="course-top">
                <h3>{{ course.name }}</h3>
                <span class="course-teacher">{{ course.teacher }}</span>
              </div>
              <p class="course-lesson">{{ course.lesson }}</p>
              <el-progress :percentage="course.progress" :stroke-width="8" />
              <div class="course-bottom">
                <span>{{ course.duration }}</span>
                <span>进度 {{ course.progress }}%</span>
              </div>
            </div>
            <el-button type="primary" round class="course-btn">继续学习</el-button>
          </article>
        </div>
      </section>

      <div class="side-column">
        <section class="panel">
          <div class="panel-header">
            <h2>最新公告</h2>
            <router-link to="/messages" class="panel-more">更多</router-link>
          </div>
          <ul class="notice-list">
            <li v-for="notice in notices" :key="notice.title">
              <span class="notice-tag">{{ notice.tag }}</span>
              <span class="notice-title">{{ notice.title }}</span>
              <span class="notice-time">{{ notice.time }}</span>
            </li>
          </ul>
        </section>

        <section class="panel">
          <div class="panel-header">
            <h2>今日学习计划</h2>
            <router-link to="/plan" class="panel-more">全部计划</router-link>
          </div>
          <ul class="plan-list">
            <li v-for="plan in todayPlans" :key="plan.name" :class="{ 'is-done': plan.done }">
              <i class="iconfont" :class="plan.done ? 'icon-completed' : 'icon-pending'"></i>
              <div class="plan-info">
                <p class="plan-name">{{ plan.name }}</p>
                <p class="plan-time">{{ plan.time }}</p>
              </div>
            </li>
          </ul>
        </section>
      </div>
    </div>
  </div>
</template>

<style scoped>
.home-page {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.hero {
  position: relative;
  display: flex;
  align-items: center;
  min-height: 200px;
  padding: 0 44px;
  overflow: hidden;
  border-radius: 18px;
  background: linear-gradient(120deg, #2f6bff 0%, #1f4e99 100%);
  box-shadow: 0 16px 36px rgba(31, 78, 153, 0.2);
}

.hero-image {
  position: absolute;
  top: 0;
  right: 0;
  width: 66%;
  height: 100%;
  object-fit: cover;
  object-position: right center;
  opacity: 0.92;
  mask-image: linear-gradient(90deg, transparent 0%, #000 42%);
  -webkit-mask-image: linear-gradient(90deg, transparent 0%, #000 42%);
}

.hero-mask {
  position: absolute;
  inset: 0;
  background: linear-gradient(90deg, rgba(23, 58, 116, 0.9) 0%, rgba(23, 58, 116, 0.45) 50%, rgba(23, 58, 116, 0) 72%);
}

.hero-content {
  position: relative;
  z-index: 1;
  max-width: 520px;
  color: #ffffff;
}

.hero-greeting {
  margin: 0 0 8px;
  font-size: 14px;
  letter-spacing: 2px;
  color: rgba(255, 255, 255, 0.78);
}

.hero-content h1 {
  margin: 0 0 12px;
  font-size: 27px;
  line-height: 1.35;
}

.hero-desc {
  margin: 0 0 18px;
  font-size: 14px;
  color: rgba(255, 255, 255, 0.82);
}

.hero-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
}

.hero-tags span {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 6px 14px;
  font-size: 13px;
  color: #ffffff;
  background: rgba(255, 255, 255, 0.16);
  border-radius: 20px;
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

.theme-orange {
  color: #f59f00;
  background: #fff5e0;
}

.theme-red {
  color: #f76707;
  background: #fff0e6;
}

.stat-value {
  margin: 0 0 4px;
  font-size: 24px;
  font-weight: 700;
  color: #24304a;
}

.stat-unit {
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

.content-grid {
  display: grid;
  grid-template-columns: 1.55fr 1fr;
  gap: 20px;
  align-items: stretch;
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
  margin-bottom: 18px;
}

.panel-header h2 {
  margin: 0;
  font-size: 17px;
  color: #24304a;
}

.panel-more {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  font-size: 13px;
  color: #2f6bff;
  text-decoration: none;
}

.course-panel {
  display: flex;
  flex-direction: column;
}

.course-panel .course-list {
  flex: 1;
}

.course-panel .course-item {
  flex: 1;
}

.course-list {
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.course-item {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 14px;
  border: 1px solid #eef2f8;
  border-radius: 14px;
  transition: all 0.2s;
}

.course-item:hover {
  border-color: #d6e2f7;
  box-shadow: 0 8px 20px rgba(47, 107, 255, 0.08);
}

.course-cover {
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  width: 84px;
  height: 84px;
  color: #ffffff;
  border-radius: 12px;
}

.course-cover .iconfont {
  font-size: 30px;
}

.cover-blue {
  background: linear-gradient(135deg, #4d8bff, #1f4e99);
}

.cover-green {
  background: linear-gradient(135deg, #38d9a9, #0ca678);
}

.cover-purple {
  background: linear-gradient(135deg, #9775fa, #6741d9);
}

.course-main {
  flex: 1;
  min-width: 0;
}

.course-top {
  display: flex;
  align-items: center;
  gap: 10px;
}

.course-top h3 {
  margin: 0;
  font-size: 15px;
  color: #24304a;
}

.course-teacher {
  font-size: 12px;
  color: #8a94a6;
}

.course-lesson {
  margin: 6px 0 10px;
  font-size: 13px;
  color: #6b7688;
}

.course-bottom {
  display: flex;
  justify-content: space-between;
  margin-top: 6px;
  font-size: 12px;
  color: #a0a8b8;
}

.course-btn {
  flex-shrink: 0;
}

.side-column {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.notice-list,
.plan-list {
  margin: 0;
  padding: 0;
  list-style: none;
}

.notice-list li {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 11px 0;
  border-bottom: 1px dashed #eef2f8;
}

.notice-list li:last-child {
  border-bottom: none;
}

.notice-tag {
  flex-shrink: 0;
  padding: 2px 8px;
  font-size: 11px;
  color: #2f6bff;
  background: #eaf1ff;
  border-radius: 6px;
}

.notice-title {
  flex: 1;
  overflow: hidden;
  font-size: 13px;
  color: #3c4657;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.notice-time {
  flex-shrink: 0;
  font-size: 12px;
  color: #a0a8b8;
}

.plan-list li {
  display: flex;
  align-items: flex-start;
  gap: 10px;
  padding: 10px 0;
}

.plan-list li .iconfont {
  margin-top: 2px;
  font-size: 18px;
  color: #f59f00;
}

.plan-list li.is-done .iconfont {
  color: #12b886;
}

.plan-name {
  margin: 0 0 4px;
  font-size: 13px;
  color: #3c4657;
}

.plan-list li.is-done .plan-name {
  color: #a0a8b8;
  text-decoration: line-through;
}

.plan-time {
  margin: 0;
  font-size: 12px;
  color: #a0a8b8;
}

@media (max-width: 1100px) {
  .stats {
    grid-template-columns: repeat(2, 1fr);
  }

  .content-grid {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 700px) {
  .hero {
    min-height: 180px;
    padding: 24px;
  }

  .hero-image {
    width: 100%;
    opacity: 0.3;
  }

  .hero-content h1 {
    font-size: 21px;
  }

  .stats {
    grid-template-columns: 1fr;
  }

  .course-item {
    flex-wrap: wrap;
  }

  .course-btn {
    width: 100%;
  }
}
</style>
