import { ref } from 'vue'
import { defineStore } from 'pinia'

import { getMessageUnreadCount } from '@/api/message'

// 学生端消息中心 store：未读总数 + 各类型未读数
// 侧边栏角标与消息中心标签页共用，任何已读操作后调用 refreshUnreadCount 同步刷新。
export const useMessageStore = defineStore('studentMessage', () => {
  const unreadCount = ref(0)
  const typeUnreadMap = ref({})

  async function refreshUnreadCount() {
    try {
      const data = await getMessageUnreadCount()
      unreadCount.value = data.totalCount || 0
      const map = {}
      for (const item of data.types || []) {
        if (item && item.messageType != null) {
          map[item.messageType] = Number(item.count) || 0
        }
      }
      typeUnreadMap.value = map
    } catch (e) {
      // 未读统计失败不影响页面使用，保留上次数据
    }
  }

  function getTypeUnread(messageType) {
    return typeUnreadMap.value[messageType] || 0
  }

  function reset() {
    unreadCount.value = 0
    typeUnreadMap.value = {}
  }

  return {
    unreadCount,
    typeUnreadMap,
    refreshUnreadCount,
    getTypeUnread,
    reset
  }
})
