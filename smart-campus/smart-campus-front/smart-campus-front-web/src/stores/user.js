import { computed, ref } from 'vue'
import { defineStore } from 'pinia'

import {
  getToken,
  getUserInfo,
  removeToken,
  removeUserInfo,
  setToken as saveToken,
  setUserInfo as saveUserInfo
} from '@/utils/token'

// 学生端登录态 store：token + 学生信息
// token 与用户信息通过 utils/token 与 localStorage 同步，刷新页面不丢失。
export const useUserStore = defineStore('studentUser', () => {
  const token = ref(getToken())
  const userInfo = ref(getUserInfo())

  // 头像文字：无头像时取姓名首字符
  const avatarText = computed(() => {
    const name = userInfo.value.realName || '学'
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
    return `/api/studentProfile/avatar/${avatar}`
  })

  function setToken(value) {
    token.value = value
    saveToken(value)
  }

  function setUserInfo(info) {
    userInfo.value = info || {}
    saveUserInfo(info)
  }

  function logout() {
    token.value = ''
    userInfo.value = {}
    removeToken()
    removeUserInfo()
  }

  return {
    token,
    userInfo,
    avatarText,
    avatarUrl,
    setToken,
    setUserInfo,
    logout
  }
})
