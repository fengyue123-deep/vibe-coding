// 系统公告管理接口
// 与后端 /sysNotice 模块对齐：列表 / 新增 / 修改 / 删除 / 详情 / 发布撤回 / 下拉选项。
import request from '@/utils/request'

const EMPTY_PAGE = { totalCount: 0, pageSize: 15, pageNo: 1, pageTotal: 0, list: [] }

// 查询公告列表（后端模糊字段为 noticeTitleFuzzy）
export async function loadNoticeList(params = {}) {
  const data = await request({
    url: '/sysNotice/loadDataList',
    method: 'post',
    data: params
  })
  return data || {
    ...EMPTY_PAGE,
    pageNo: params.pageNo || 1,
    pageSize: params.pageSize || 15
  }
}

// 新增公告
export function addNotice(data) {
  return request({
    url: '/sysNotice/add',
    method: 'post',
    data
  })
}

// 修改公告
export function updateNotice(data) {
  return request({
    url: '/sysNotice/update',
    method: 'post',
    data
  })
}

// 发布 / 撤回公告（1 已发布，0 未发布）
export function updateNoticeStatus(noticeId, status) {
  return request({
    url: '/sysNotice/updateStatus',
    method: 'post',
    data: { noticeId, status }
  })
}

// 删除公告
export function deleteNotice(noticeId) {
  return request({
    url: '/sysNotice/delete',
    method: 'post',
    data: { noticeId }
  })
}

// 公告详情
export function getNoticeDetail(noticeId) {
  return request({
    url: '/sysNotice/detail',
    method: 'post',
    data: { noticeId }
  })
}

// 公告表单下拉选项（班级 / 专业）
export function loadNoticeFormOptions() {
  return request({
    url: '/sysNotice/getNoticeFormOptions',
    method: 'get'
  })
}
