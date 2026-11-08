import { computed, ref } from 'vue'
import { defineStore } from 'pinia'

import { getToken, setToken as saveToken, removeToken } from '@/utils/token'

// 学生端登录态 store：token + 学生信息
export const useUserStore = defineStore('studentUser', () => {
  const token = ref(getToken())
  const userInfo = ref({})

  // 头像文字：无头像时取姓名首字符
  const avatarText = computed(() => {
    const name = userInfo.value.realName || '学'
    return name.charAt(0)
  })

  function setToken(value) {
    token.value = value
    saveToken(value)
  }

  function setUserInfo(info) {
    userInfo.value = info
  }

  function logout() {
    token.value = ''
    userInfo.value = {}
    removeToken()
  }

  return {
    token,
    userInfo,
    avatarText,
    setToken,
    setUserInfo,
    logout
  }
})
