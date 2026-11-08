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

// 登录态 store：token、用户信息、菜单编码
// token 与用户信息通过 utils/token 与 localStorage 同步，刷新页面不丢失
export const useUserStore = defineStore('user', () => {
  const token = ref(getToken())
  const userInfo = ref(getUserInfo())
  const menuCodes = ref([])

  // 用户头像文字：无头像时取姓名 / 账号首字符
  const avatarText = computed(() => {
    const name = userInfo.value.realName || userInfo.value.username || '管'
    return name.charAt(0)
  })

  // 是否拥有某菜单编码（按钮级权限用）
  function hasMenuCode(code) {
    return menuCodes.value.includes(code)
  }

  function setToken(value) {
    token.value = value
    saveToken(value)
  }

  function setUserInfo(info) {
    userInfo.value = info || {}
    saveUserInfo(info)
  }

  function setMenuCodes(codes) {
    menuCodes.value = codes
  }

  function logout() {
    token.value = ''
    userInfo.value = {}
    menuCodes.value = []
    removeToken()
    removeUserInfo()
  }

  return {
    token,
    userInfo,
    menuCodes,
    avatarText,
    hasMenuCode,
    setToken,
    setUserInfo,
    setMenuCodes,
    logout
  }
})
