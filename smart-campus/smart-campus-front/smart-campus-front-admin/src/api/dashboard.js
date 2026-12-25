// 管理端数据看板接口
// 与后端 /dashboard 模块对齐：聚合基础数据 / 教学业务统计、学习活跃度、待办与公告。
import request from '@/utils/request'

// 数据看板聚合数据
export function getDashboardData() {
  return request({
    url: '/dashboard/getDashboardData',
    method: 'get'
  })
}
