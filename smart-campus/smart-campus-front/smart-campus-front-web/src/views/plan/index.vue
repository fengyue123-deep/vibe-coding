<script setup>
import { computed, reactive, ref } from 'vue'

const activeFilter = ref('all')

const filters = [
  { name: 'all', label: '全部计划' },
  { name: 'pending', label: '未完成' },
  { name: 'done', label: '已完成' }
]

const groups = reactive([
  {
    date: '今天 · 11-28 周六',
    items: [
      { id: 1, name: '学习《数据结构》第 5 章：树与二叉树', course: '数据结构与算法', time: '19:00 - 20:30', priority: 'high', done: true },
      { id: 2, name: '完成计算机网络第三章课后作业', course: '计算机网络', time: '20:30 - 21:30', priority: 'high', done: false },
      { id: 3, name: '复习数据库关系模型笔记', course: '数据库系统原理', time: '21:30 - 22:00', priority: 'normal', done: false }
    ]
  },
  {
    date: '明天 · 11-29 周日',
    items: [
      { id: 4, name: '观看《操作系统》进程管理视频', course: '操作系统', time: '09:00 - 10:30', priority: 'normal', done: false },
      { id: 5, name: '预习人工智能导论第一讲', course: '人工智能导论', time: '15:00 - 16:00', priority: 'low', done: false }
    ]
  },
  {
    date: '本周内 · 12-03 前',
    items: [
      { id: 6, name: '准备数据结构期中考试', course: '数据结构与算法', time: '12-03 19:00', priority: 'high', done: false },
      { id: 7, name: '整理软件工程课程设计文档', course: '软件工程', time: '12-02 20:00', priority: 'normal', done: true },
      { id: 8, name: '完成在线英语听力练习', course: '大学英语', time: '12-01 08:00', priority: 'low', done: true }
    ]
  }
])

const priorityMeta = {
  high: { text: '高优先级', type: 'danger' },
  normal: { text: '普通', type: 'primary' },
  low: { text: '低优先级', type: 'info' }
}

const allItems = computed(() => groups.flatMap((group) => group.items))
const doneCount = computed(() => allItems.value.filter((item) => item.done).length)
const totalCount = computed(() => allItems.value.length)
const completionRate = computed(() =>
  totalCount.value === 0 ? 0 : Math.round((doneCount.value / totalCount.value) * 100)
)

const filteredGroups = computed(() =>
  groups
    .map((group) => ({
      ...group,
      items: group.items.filter((item) => {
        if (activeFilter.value === 'pending') {
          return !item.done
        }
        if (activeFilter.value === 'done') {
          return item.done
        }
        return true
      })
    }))
    .filter((group) => group.items.length > 0)
)
</script>

<template>
  <div class="plan-page">
    <section class="plan-overview">
      <div class="overview-main">
        <div>
          <h1>学习计划</h1>
          <p>合理规划学习时间，让每一分钟都有收获</p>
        </div>
        <div class="overview-progress">
          <el-progress type="dashboard" :percentage="completionRate" :width="120" :stroke-width="10" color="#2f6bff">
            <template #default="{ percentage }">
              <span class="progress-value">{{ percentage }}%</span>
              <span class="progress-caption">本周完成率</span>
            </template>
          </el-progress>
        </div>
      </div>
      <div class="overview-stats">
        <div class="overview-stat">
          <span class="stat-num">{{ totalCount }}</span>
          <span class="stat-text">计划总数</span>
        </div>
        <div class="overview-stat">
          <span class="stat-num done">{{ doneCount }}</span>
          <span class="stat-text">已完成</span>
        </div>
        <div class="overview-stat">
          <span class="stat-num pending">{{ totalCount - doneCount }}</span>
          <span class="stat-text">待完成</span>
        </div>
      </div>
    </section>

    <section class="filters">
      <button
        v-for="filter in filters"
        :key="filter.name"
        class="filter"
        :class="{ 'is-active': activeFilter === filter.name }"
        @click="activeFilter = filter.name"
      >
        {{ filter.label }}
      </button>
    </section>

    <section v-if="filteredGroups.length" class="plan-groups">
      <div v-for="group in filteredGroups" :key="group.date" class="plan-group">
        <div class="group-title">
          <i class="iconfont icon-calendar"></i>
          <span>{{ group.date }}</span>
        </div>
        <div class="plan-list">
          <div v-for="item in group.items" :key="item.id" class="plan-item" :class="{ 'is-done': item.done }">
            <el-checkbox v-model="item.done" class="plan-check" />
            <div class="plan-info">
              <p class="plan-name">{{ item.name }}</p>
              <p class="plan-meta">
                <span><i class="iconfont icon-courses"></i>{{ item.course }}</span>
                <span><i class="iconfont icon-time"></i>{{ item.time }}</span>
              </p>
            </div>
            <el-tag :type="priorityMeta[item.priority].type" effect="plain" round class="plan-priority">
              {{ priorityMeta[item.priority].text }}
            </el-tag>
          </div>
        </div>
      </div>
    </section>

    <el-empty v-else description="暂无符合条件的计划" />
  </div>
</template>

<style scoped>
.plan-page {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.plan-overview {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 24px;
  padding: 28px 32px;
  border-radius: 18px;
  background: linear-gradient(120deg, #eaf2ff 0%, #f4f9ff 55%, #e6f8f1 100%);
}

.overview-main {
  display: flex;
  align-items: center;
  gap: 32px;
}

.plan-overview h1 {
  margin: 0 0 10px;
  font-size: 24px;
  color: #1f4e99;
}

.plan-overview p {
  margin: 0;
  font-size: 14px;
  color: #6b7688;
}

.overview-progress {
  flex-shrink: 0;
}

.progress-value {
  display: block;
  font-size: 24px;
  font-weight: 700;
  color: #1f4e99;
}

.progress-caption {
  display: block;
  margin-top: 2px;
  font-size: 12px;
  color: #8a94a6;
}

.overview-stats {
  display: flex;
  gap: 16px;
}

.overview-stat {
  display: flex;
  flex-direction: column;
  align-items: center;
  min-width: 92px;
  padding: 14px 18px;
  background: #ffffff;
  border-radius: 14px;
  box-shadow: 0 6px 16px rgba(47, 107, 255, 0.08);
}

.stat-num {
  font-size: 22px;
  font-weight: 700;
  color: #24304a;
}

.stat-num.done {
  color: #12b886;
}

.stat-num.pending {
  color: #f59f00;
}

.stat-text {
  margin-top: 4px;
  font-size: 12px;
  color: #8a94a6;
}

.filters {
  display: flex;
  gap: 8px;
}

.filter {
  padding: 9px 20px;
  font-size: 14px;
  color: #6b7688;
  cursor: pointer;
  background: #ffffff;
  border: 1px solid #e6ecf5;
  border-radius: 20px;
  transition: all 0.2s;
}

.filter:hover {
  color: #2f6bff;
  border-color: #c7deff;
}

.filter.is-active {
  color: #ffffff;
  font-weight: 600;
  background: linear-gradient(135deg, #4d8bff, #1f4e99);
  border-color: transparent;
  box-shadow: 0 8px 18px rgba(47, 107, 255, 0.24);
}

.plan-groups {
  display: flex;
  flex-direction: column;
  gap: 22px;
}

.group-title {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 12px;
  font-size: 15px;
  font-weight: 600;
  color: #1f4e99;
}

.group-title .iconfont {
  font-size: 17px;
}

.plan-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.plan-item {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 16px 20px;
  cursor: pointer;
  background: #ffffff;
  border: 1px solid #eef2f8;
  border-radius: 14px;
  transition: all 0.2s;
}

.plan-item:hover {
  border-color: #d6e2f7;
  box-shadow: 0 8px 20px rgba(47, 107, 255, 0.08);
}

.plan-item.is-done {
  background: #fafbfd;
}

.plan-check {
  flex-shrink: 0;
}

.plan-info {
  flex: 1;
  min-width: 0;
}

.plan-name {
  margin: 0 0 8px;
  font-size: 15px;
  color: #24304a;
}

.plan-item.is-done .plan-name {
  color: #a0a8b8;
  text-decoration: line-through;
}

.plan-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 16px;
  margin: 0;
  font-size: 12px;
  color: #8a94a6;
}

.plan-meta span {
  display: inline-flex;
  align-items: center;
  gap: 4px;
}

.plan-priority {
  flex-shrink: 0;
}

@media (max-width: 1000px) {
  .plan-overview {
    flex-direction: column;
    align-items: flex-start;
  }

  .overview-main {
    flex-wrap: wrap;
  }
}

@media (max-width: 700px) {
  .overview-stats {
    width: 100%;
  }

  .overview-stat {
    flex: 1;
    min-width: 0;
  }

  .plan-priority {
    display: none;
  }
}
</style>
