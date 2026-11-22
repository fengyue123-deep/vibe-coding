// 系统管理 - 权限管理接口
// 与后端 /sysMenu 模块对齐：菜单树维护 + 按角色的菜单授权。
import request from '@/utils/request'

// 查询菜单树
export async function loadMenuTree() {
  const data = await request({
    url: '/sysMenu/loadMenuTree',
    method: 'get'
  })
  return Array.isArray(data) ? data : []
}

// 新增菜单
export function addMenu(data) {
  return request({
    url: '/sysMenu/add',
    method: 'post',
    data
  })
}

// 修改菜单
export function updateMenu(data) {
  return request({
    url: '/sysMenu/update',
    method: 'post',
    data
  })
}

// 启用 / 停用菜单（1 正常，0 停用）
export function updateMenuStatus(menuId, status) {
  return request({
    url: '/sysMenu/updateStatus',
    method: 'post',
    data: { menuId, status }
  })
}

// 删除菜单
export function deleteMenu(menuId) {
  return request({
    url: '/sysMenu/delete',
    method: 'post',
    data: { menuId }
  })
}

// 查询指定角色已授权的菜单ID
export async function loadRoleMenuIds(roleType) {
  const data = await request({
    url: '/sysMenu/getRoleMenuIds',
    method: 'get',
    params: { roleType }
  })
  return Array.isArray(data) ? data : []
}

// 保存角色菜单授权（覆盖式）
export function saveRoleMenu(roleType, menuIds) {
  return request({
    url: '/sysMenu/saveRoleMenu',
    method: 'post',
    data: { roleType, menuIds }
  })
}
