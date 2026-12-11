// 学生端登录 token / 用户信息本地存储
const TOKEN_KEY = 'studentToken'
const USER_INFO_KEY = 'studentUserInfo'

export function getToken() {
  return localStorage.getItem(TOKEN_KEY) || ''
}

export function setToken(token) {
  localStorage.setItem(TOKEN_KEY, token)
}

export function removeToken() {
  localStorage.removeItem(TOKEN_KEY)
}

export function getUserInfo() {
  const raw = localStorage.getItem(USER_INFO_KEY)
  if (!raw) {
    return {}
  }
  try {
    return JSON.parse(raw) || {}
  } catch (e) {
    return {}
  }
}

export function setUserInfo(info) {
  localStorage.setItem(USER_INFO_KEY, JSON.stringify(info || {}))
}

export function removeUserInfo() {
  localStorage.removeItem(USER_INFO_KEY)
}
