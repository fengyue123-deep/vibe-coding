<script setup>
import { computed, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'

const activeTab = ref('all')

const tabs = [
  { name: 'all', label: '全部' },
  { name: 'system', label: '系统通知' },
  { name: 'course', label: '课程提醒' },
  { name: 'exam', label: '考试提醒' },
  { name: 'interact', label: '互动消息' }
]

const messages = reactive([
  {
    id: 1,
    type: 'exam',
    title: '数据结构期中考试安排',
    content: '《数据结构与算法》期中考试将于 12-05 14:00 开始，考试时长 90 分钟，请提前 10 分钟进入考场。',
    time: '今天 09:30',
    read: false
  },
  {
    id: 2,
    type: 'course',
    title: '课程作业已发布',
    content: '李老师在《数据结构与算法》中发布了第五章课后作业，请在 12-02 23:59 前完成提交。',
    time: '昨天 16:20',
    read: false
  },
  {
    id: 3,
    type: 'system',
    title: '在线考试系统维护公告',
    content: '系统将于 11-30 02:00 - 04:00 进行升级维护，期间在线考试功能暂停使用，请合理安排学习时间。',
    time: '11-25 10:00',
    read: false
  },
  {
    id: 4,
    type: 'interact',
    title: '王老师回复了你的提问',
    content: '你的问题「传输层与网络层的区别」已收到回复，点击查看详细解答。',
    time: '11-24 15:42',
    read: true
  },
  {
    id: 5,
    type: 'course',
    title: '新课上架提醒',
    content: '《人工智能导论》课程已开放学习，共 32 个课时，快开始你的第一课吧。',
    time: '11-23 09:00',
    read: true
  },
  {
    id: 6,
    type: 'system',
    title: '图书馆自习室预约开放',
    content: '本学期期末自习室预约通道已开放，可通过校园服务平台预约座位。',
    time: '11-22 08:30',
    read: true
  }
])

const typeMeta = {
  system: { icon: 'icon-sys_message', theme: 'blue' },
  course: { icon: 'icon-courses', theme: 'green' },
  exam: { icon: 'icon-menu-exam', theme: 'orange' },
  interact: { icon: 'icon-homework', theme: 'purple' }
}

const unreadCount = computed(() => messages.filter((item) => !item.read).length)

const filteredMessages = computed(() =>
  messages.filter((item) => activeTab.value === 'all' || item.type === activeTab.value)
)

function markRead(item) {
  item.read = true
}

function markAllRead() {
  if (unreadCount.value === 0) {
    ElMessage.info('没有未读消息')
    return
  }
  messages.forEach((item) => {
    item.read = true
  })
  ElMessage.success('已全部标为已读')
}
</script>

<template>
  <div class="message-page">
    <section class="message-banner">
      <div class="banner-info">
        <div class="banner-icon">
          <i class="iconfont icon-menu-message"></i>
        </div>
        <div>
          <h1>消息中心</h1>
          <p>你有 <span class="unread">{{ unreadCount }}</span> 条未读消息，及时查看不错过重要通知</p>
        </div>
      </div>
      <el-button round type="primary" plain :disabled="unreadCount === 0" @click="markAllRead">
        全部标为已读
      </el-button>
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

    <section v-if="filteredMessages.length" class="message-list">
      <article
        v-for="item in filteredMessages"
        :key="item.id"
        class="message-item"
        :class="{ 'is-unread': !item.read }"
        @click="markRead(item)"
      >
        <div class="message-icon" :class="`theme-${typeMeta[item.type].theme}`">
          <i class="iconfont" :class="typeMeta[item.type].icon"></i>
        </div>
        <div class="message-main">
          <div class="message-head">
            <h3>{{ item.title }}</h3>
            <span v-if="!item.read" class="unread-dot"></span>
          </div>
          <p class="message-content">{{ item.content }}</p>
          <span class="message-time">{{ item.time }}</span>
        </div>
        <el-button link type="primary" class="message-action">查看详情</el-button>
      </article>
    </section>

    <el-empty v-else description="暂无消息" />
  </div>
</template>

<style scoped>
.message-page {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.message-banner {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 20px;
  padding: 26px 32px;
  border-radius: 18px;
  background: linear-gradient(120deg, #eaf2ff 0%, #f4f9ff 55%, #e6f8f1 100%);
}

.banner-info {
  display: flex;
  align-items: center;
  gap: 16px;
}

.banner-icon {
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  width: 60px;
  height: 60px;
  color: #2f6bff;
  background: #ffffff;
  border-radius: 18px;
  box-shadow: 0 10px 24px rgba(47, 107, 255, 0.16);
}

.banner-icon .iconfont {
  font-size: 28px;
}

.message-banner h1 {
  margin: 0 0 8px;
  font-size: 24px;
  color: #1f4e99;
}

.message-banner p {
  margin: 0;
  font-size: 14px;
  color: #6b7688;
}

.unread {
  padding: 0 6px;
  font-weight: 700;
  color: #f03e3e;
}

.tabs {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.tab {
  padding: 9px 20px;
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

.message-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.message-item {
  display: flex;
  align-items: flex-start;
  gap: 16px;
  padding: 18px 22px;
  cursor: pointer;
  background: #ffffff;
  border: 1px solid #eef2f8;
  border-radius: 16px;
  transition: all 0.2s;
}

.message-item:hover {
  border-color: #d6e2f7;
  box-shadow: 0 10px 24px rgba(31, 78, 153, 0.1);
}

.message-item.is-unread {
  background: #fbfdff;
  border-left: 3px solid #2f6bff;
}

.message-icon {
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  width: 46px;
  height: 46px;
  border-radius: 13px;
}

.message-icon .iconfont {
  font-size: 21px;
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

.message-main {
  flex: 1;
  min-width: 0;
}

.message-head {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 6px;
}

.message-head h3 {
  margin: 0;
  font-size: 15px;
  color: #24304a;
}

.unread-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: #f03e3e;
}

.message-content {
  margin: 0 0 8px;
  font-size: 13px;
  line-height: 1.6;
  color: #6b7688;
}

.message-time {
  font-size: 12px;
  color: #a0a8b8;
}

.message-action {
  flex-shrink: 0;
  align-self: center;
}

@media (max-width: 700px) {
  .message-banner {
    flex-direction: column;
    align-items: flex-start;
  }

  .message-item {
    flex-wrap: wrap;
  }

  .message-action {
    display: none;
  }
}
</style>
