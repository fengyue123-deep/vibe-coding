<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'

import { loadMessageList, markAllMessageRead, markMessageRead } from '@/api/message'
import { useMessageStore } from '@/stores/message'
import { MESSAGE_TYPES, getMessageMeta } from '@/utils/messageType'
import MessageDetailDialog from './MessageDetailDialog.vue'

const router = useRouter()
const messageStore = useMessageStore()

const PAGE_SIZE = 10

// 当前类型筛选：null 表示全部
const activeTab = ref(null)
const pageNo = ref(1)
const totalCount = ref(0)
const loading = ref(false)
const messages = ref([])

// 详情弹窗
const detailVisible = ref(false)
const currentMessage = ref(null)

// 标签页：全部 + 5 种消息类型，附带未读数
const tabs = computed(() => [
  { value: null, label: '全部', count: messageStore.unreadCount },
  ...MESSAGE_TYPES.map((type) => ({
    value: type,
    label: getMessageMeta(type).label,
    count: messageStore.getTypeUnread(type)
  }))
])

const unreadTotal = computed(() => messageStore.unreadCount)

async function loadList() {
  loading.value = true
  try {
    const params = { pageNo: pageNo.value, pageSize: PAGE_SIZE }
    if (activeTab.value) {
      params.messageType = activeTab.value
    }
    const data = await loadMessageList(params)
    messages.value = data.list
    totalCount.value = data.totalCount
  } catch (e) {
    messages.value = []
    totalCount.value = 0
  } finally {
    loading.value = false
  }
}

function handleTabChange(value) {
  if (activeTab.value === value) {
    return
  }
  activeTab.value = value
  pageNo.value = 1
  loadList()
}

function handlePageChange(page) {
  pageNo.value = page
  loadList()
}

async function openMessage(item) {
  currentMessage.value = item
  detailVisible.value = true
  if (item.readStatus === 1) {
    return
  }
  try {
    await markMessageRead(item.messageId)
    item.readStatus = 1
    messageStore.refreshUnreadCount()
  } catch (e) {
    // 标记已读失败不阻断详情查看，未读角标保留待下次刷新
  }
}

async function handleMarkAllRead() {
  if (unreadTotal.value === 0) {
    ElMessage.info('没有未读消息')
    return
  }
  try {
    await markAllMessageRead()
  } catch (e) {
    return
  }
  ElMessage.success('已全部标为已读')
  await Promise.all([loadList(), messageStore.refreshUnreadCount()])
}

function handleGo(path) {
  detailVisible.value = false
  router.push(path)
}

onMounted(() => {
  loadList()
  messageStore.refreshUnreadCount()
})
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
          <p>
            你有 <span class="unread">{{ unreadTotal }}</span> 条未读消息，及时查看不错过重要通知
          </p>
        </div>
      </div>
      <el-button round type="primary" plain :disabled="unreadTotal === 0" @click="handleMarkAllRead">
        全部标为已读
      </el-button>
    </section>

    <section class="tabs">
      <button
        v-for="tab in tabs"
        :key="tab.value ?? 'all'"
        class="tab"
        :class="{ 'is-active': activeTab === tab.value }"
        @click="handleTabChange(tab.value)"
      >
        {{ tab.label }}
        <span v-if="tab.count > 0" class="tab-count">{{ tab.count > 99 ? '99+' : tab.count }}</span>
      </button>
    </section>

    <div v-loading="loading" class="list-wrap">
      <section v-if="messages.length" class="message-list">
        <article
          v-for="item in messages"
          :key="item.id"
          class="message-item"
          :class="{ 'is-unread': item.readStatus !== 1 }"
          @click="openMessage(item)"
        >
          <div class="message-icon" :class="`theme-${getMessageMeta(item.messageType).theme}`">
            <i class="iconfont" :class="getMessageMeta(item.messageType).icon"></i>
          </div>
          <div class="message-main">
            <div class="message-head">
              <h3>{{ item.title }}</h3>
              <span v-if="item.readStatus !== 1" class="unread-dot"></span>
            </div>
            <p class="message-content">{{ item.content }}</p>
            <div class="message-foot">
              <span class="message-type">{{ getMessageMeta(item.messageType).label }}</span>
              <span v-if="item.senderName" class="message-sender">{{ item.senderName }}</span>
              <span class="message-time">{{ item.createTime }}</span>
            </div>
          </div>
          <el-button link type="primary" class="message-action">查看详情</el-button>
        </article>
      </section>

      <el-empty v-else-if="!loading" description="暂无消息" />
    </div>

    <div v-if="totalCount > PAGE_SIZE" class="pager">
      <el-pagination
        background
        layout="prev, pager, next"
        :total="totalCount"
        :page-size="PAGE_SIZE"
        :current-page="pageNo"
        @current-change="handlePageChange"
      />
    </div>

    <MessageDetailDialog v-model="detailVisible" :message="currentMessage" @go="handleGo" />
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
  display: inline-flex;
  align-items: center;
  gap: 6px;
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

.tab-count {
  min-width: 18px;
  height: 18px;
  padding: 0 5px;
  font-size: 11px;
  font-weight: 600;
  line-height: 18px;
  color: #ffffff;
  text-align: center;
  background: #f03e3e;
  border-radius: 9px;
}

.list-wrap {
  min-height: 160px;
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

.theme-cyan {
  color: #0ca5b8;
  background: #e3f7fa;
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
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.unread-dot {
  flex-shrink: 0;
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: #f03e3e;
}

.message-content {
  display: -webkit-box;
  margin: 0 0 8px;
  overflow: hidden;
  font-size: 13px;
  line-height: 1.6;
  color: #6b7688;
  word-break: break-word;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.message-foot {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 6px 12px;
  font-size: 12px;
  color: #a0a8b8;
}

.message-type {
  padding: 1px 8px;
  color: #4d8bff;
  background: #eef4ff;
  border-radius: 8px;
}

.message-action {
  flex-shrink: 0;
  align-self: center;
}

.pager {
  display: flex;
  justify-content: center;
  padding: 4px 0 8px;
}

@media (max-width: 700px) {
  .message-banner {
    flex-direction: column;
    align-items: flex-start;
    padding: 20px;
  }

  .message-item {
    flex-wrap: wrap;
    padding: 14px 16px;
  }

  .message-action {
    display: none;
  }

  .message-content {
    -webkit-line-clamp: 3;
  }
}
</style>
