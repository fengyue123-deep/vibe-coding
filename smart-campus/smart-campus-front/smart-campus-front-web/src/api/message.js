// 学生端消息中心接口
// 与后端 /message 模块对齐：消息列表 / 未读统计 / 单条已读 / 全部已读。
import request from '@/utils/request'

// 消息列表（分页；messageType 可选 1课程通知 2考试安排 3课后习题批阅 4考试批阅 5公告消息）
// 返回统一分页结构：{ totalCount, pageSize, pageNo, pageTotal, list }
export async function loadMessageList(params = {}) {
  const data = await request({
    url: '/message/loadMessageList',
    method: 'get',
    params
  })
  return {
    totalCount: Number(data?.totalCount) || 0,
    pageSize: Number(data?.pageSize) || params.pageSize || 10,
    pageNo: Number(data?.pageNo) || params.pageNo || 1,
    pageTotal: Number(data?.pageTotal) || 0,
    list: Array.isArray(data?.list) ? data.list : []
  }
}

// 未读消息统计（静默接口：失败不弹错，保留上次统计结果）
// 返回 { totalCount, types: [{ messageType, count }] }
export async function getMessageUnreadCount() {
  const data = await request({
    url: '/message/getUnreadCount',
    method: 'get',
    showError: false
  })
  return {
    totalCount: Number(data?.totalCount) || 0,
    types: Array.isArray(data?.types) ? data.types : []
  }
}

// 标记单条消息已读（静默接口：失败不打断详情查看）
export function markMessageRead(messageId) {
  return request({
    url: '/message/markRead',
    method: 'post',
    data: { messageId },
    showError: false
  })
}

// 全部未读消息标记为已读
export function markAllMessageRead() {
  return request({
    url: '/message/markAllRead',
    method: 'post'
  })
}
