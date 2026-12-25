import { ref, computed } from 'vue'
import { defineStore } from 'pinia'

import {
  getToken,
  getUserInfo,
  removeToken,
  removeUserInfo,
  setToken as saveToken,
  setUserInfo as saveUserInfo
} from '@/utils/token'

// 登录态 store：token、用户信息、菜单树、菜单编码
// token 与用户信息通过 utils/token 与 localStorage 同步，刷新页面不丢失；
// 菜单树在路由守卫中按 token 重新拉取，保证不同角色看到不同菜单。
export const useUserStore = defineStore('user', () => {
  const token = ref(getToken())
  const userInfo = ref(getUserInfo())
  const menus = ref([])
  const menuCodes = ref([])
  const menusLoaded = ref(false)

  // 用户头像文字：无头像时取姓名 / 账号首字符
  const avatarText = computed(() => {
    const name = userInfo.value.realName || userInfo.value.username || '管'
    return name.charAt(0)
  })

  // 头像访问地址：后端存的是头像文件名，通过个人中心头像接口读取
  const avatarUrl = computed(() => {
    const avatar = userInfo.value.avatar
    if (!avatar) {
      return ''
    }
    if (avatar.startsWith('http://') || avatar.startsWith('https://') || avatar.startsWith('data:')) {
      return avatar
    }
    return `/api/adminProfile/avatar/${avatar}`
  })

  // 是否拥有某菜单编码（菜单跳转 / 按钮级权限用）
  function hasMenuCode(code) {
    return menuCodes.value.includes(code)
  }

  // 第一个可访问的菜单路径，用于登录后 / 无权限时的兜底跳转
  const firstMenuPath = computed(() => {
    const findPath = (nodes) => {
      for (const node of nodes || []) {
        if (node.path) {
          return node.path
        }
        const childPath = findPath(node.children)
        if (childPath) {
          return childPath
        }
      }
      return ''
    }
    return findPath(menus.value)
  })

  function setToken(value) {
    token.value = value
    saveToken(value)
  }

  function setUserInfo(info) {
    userInfo.value = info || {}
    saveUserInfo(info)
  }

  // 写入后端返回的菜单树与权限编码
  function setMenus(data) {
    menus.value = data?.menus || []
    menuCodes.value = data?.menuCodes || []
    menusLoaded.value = true
  }

  function resetMenus() {
    menus.value = []
    menuCodes.value = []
    menusLoaded.value = false
  }

  function logout() {
    token.value = ''
    userInfo.value = {}
    resetMenus()
    removeToken()
    removeUserInfo()
  }

  return {
    token,
    userInfo,
    menus,
    menuCodes,
    menusLoaded,
    avatarText,
    avatarUrl,
    firstMenuPath,
    hasMenuCode,
    setToken,
    setUserInfo,
    setMenus,
    resetMenus,
    logout
  }
})
