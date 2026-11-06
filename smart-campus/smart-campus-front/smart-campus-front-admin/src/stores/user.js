import { ref, computed } from 'vue'
import { defineStore } from 'pinia'

// 登录态 store：token、用户信息、菜单编码
// 登录模块接入后，由后端返回数据填充
export const useUserStore = defineStore('user', () => {
  const token = ref('')
  const userInfo = ref({
    userName: '管理员',
    avatar: ''
  })
  const menuCodes = ref([])

  // 用户头像文字：无头像时取用户名首字符
  const avatarText = computed(() => {
    const name = userInfo.value.userName || '管'
    return name.charAt(0)
  })

  // 是否拥有某菜单编码（按钮级权限用）
  function hasMenuCode(code) {
    return menuCodes.value.includes(code)
  }

  function setToken(value) {
    token.value = value
  }

  function setUserInfo(info) {
    userInfo.value = info
  }

  function setMenuCodes(codes) {
    menuCodes.value = codes
  }

  function logout() {
    token.value = ''
    userInfo.value = {}
    menuCodes.value = []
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
