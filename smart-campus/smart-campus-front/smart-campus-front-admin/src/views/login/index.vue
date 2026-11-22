<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'

import { adminLogin, getAdminMenus, getCaptcha } from '@/api/auth'
import { useUserStore } from '@/stores/user'

// 记住的账号本地存储 key，最多保留 5 个
const REMEMBER_KEY = 'adminRememberedAccounts'
const REMEMBER_MAX = 5

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const formRef = ref(null)
const accountAutocompleteRef = ref(null)
const loading = ref(false)
const captchaImage = ref('')
const captchaKey = ref('')
const savedAccounts = ref(loadSavedAccounts())

const form = reactive({
  username: savedAccounts.value[0] || '',
  password: '',
  captchaCode: '',
  remember: savedAccounts.value.length > 0
})

const rules = {
  username: [{ required: true, message: '请输入用户名、手机号或工号', trigger: 'blur' }],
  password: [{ required: true, message: '请输入登录密码', trigger: 'blur' }],
  captchaCode: [
    { required: true, message: '请输入验证码', trigger: 'blur' },
    { min: 4, max: 4, message: '验证码为 4 位字符', trigger: 'blur' }
  ]
}

function loadSavedAccounts() {
  try {
    const list = JSON.parse(localStorage.getItem(REMEMBER_KEY) || '[]')
    return Array.isArray(list) ? list.filter((item) => typeof item === 'string' && item) : []
  } catch (e) {
    return []
  }
}

function persistAccounts(list) {
  savedAccounts.value = list
  localStorage.setItem(REMEMBER_KEY, JSON.stringify(list))
}

function addSavedAccount(username) {
  const account = username.trim()
  if (!account) {
    return
  }
  const list = [account, ...savedAccounts.value.filter((item) => item !== account)]
  persistAccounts(list.slice(0, REMEMBER_MAX))
}

function removeSavedAccount(username) {
  persistAccounts(savedAccounts.value.filter((item) => item !== username))
  // 删除后刷新下拉候选
  accountAutocompleteRef.value?.getData('')
}

// 下拉候选：已记住的账号（聚焦即展示，仍可直接输入新账号）
function fetchAccountSuggestions(_queryString, callback) {
  callback(savedAccounts.value.map((account) => ({ value: account })))
}

function handleAccountSelect(item) {
  form.username = item.value
  form.password = ''
  form.captchaCode = ''
  refreshCaptcha()
}

function focusAccountInput() {
  const autocomplete = accountAutocompleteRef.value
  if (!autocomplete) {
    return
  }
  autocomplete.focus()
  autocomplete.getData('')
}

async function refreshCaptcha() {
  try {
    const data = await getCaptcha()
    captchaKey.value = data.captchaKey
    captchaImage.value = data.captchaImage
  } catch (e) {
    captchaKey.value = ''
    captchaImage.value = ''
  }
}

async function handleLogin() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) {
    return
  }
  loading.value = true
  try {
    const data = await adminLogin({
      username: form.username.trim(),
      password: form.password,
      captchaKey: captchaKey.value,
      captchaCode: form.captchaCode.trim()
    })
    userStore.setToken(data.token)
    userStore.setUserInfo(data)
    // 登录后立即拉取当前角色可见菜单，决定落地页
    const menuData = await getAdminMenus()
    userStore.setMenus(menuData)
    if (form.remember) {
      addSavedAccount(form.username)
    } else {
      removeSavedAccount(form.username.trim())
    }
    ElMessage.success('登录成功')

    // 优先回到原页面（需有对应菜单权限），否则进入第一个可访问菜单
    let target = userStore.firstMenuPath || '/'
    const redirect = typeof route.query.redirect === 'string' ? route.query.redirect : ''
    if (redirect) {
      const resolved = router.resolve(redirect)
      if (!resolved.meta?.menuCode || userStore.hasMenuCode(resolved.meta.menuCode)) {
        target = redirect
      }
    }
    router.replace(target)
  } catch (e) {
    // 验证码一次性使用，失败后必须刷新
    form.captchaCode = ''
    refreshCaptcha()
  } finally {
    loading.value = false
  }
}

onMounted(refreshCaptcha)
</script>

<template>
  <div class="login-page">
    <div class="login-mask"></div>
    <div class="login-card">
      <div class="login-brand">
        <div class="brand-icon">
          <el-icon :size="24"><Reading /></el-icon>
        </div>
        <div class="brand-text">
          <h1>智慧校园管理后台</h1>
          <p>Smart Campus Administration</p>
        </div>
      </div>

      <el-form ref="formRef" :model="form" :rules="rules" size="large" @submit.prevent>
        <el-form-item prop="username">
          <el-autocomplete
            ref="accountAutocompleteRef"
            v-model="form.username"
            :fetch-suggestions="fetchAccountSuggestions"
            :debounce="0"
            placeholder="请输入用户名、手机号或工号"
            clearable
            autocomplete="username"
            @select="handleAccountSelect"
          >
            <template #prefix>
              <el-icon><User /></el-icon>
            </template>
            <template #suffix>
              <el-icon class="account-arrow" @click="focusAccountInput"><ArrowDown /></el-icon>
            </template>
            <template #default="{ item }">
              <div class="account-option">
                <span class="account-option-name">{{ item.value }}</span>
                <el-icon
                  class="account-option-remove"
                  title="删除该账号"
                  @click.stop="removeSavedAccount(item.value)"
                >
                  <Close />
                </el-icon>
              </div>
            </template>
          </el-autocomplete>
        </el-form-item>

        <el-form-item prop="password">
          <el-input
            v-model="form.password"
            type="password"
            show-password
            placeholder="请输入登录密码"
            autocomplete="current-password"
            @keyup.enter="handleLogin"
          >
            <template #prefix>
              <el-icon><Lock /></el-icon>
            </template>
          </el-input>
        </el-form-item>

        <div class="captcha-row">
          <el-form-item prop="captchaCode" class="captcha-field">
            <el-input
              v-model.trim="form.captchaCode"
              maxlength="4"
              placeholder="请输入验证码"
              @keyup.enter="handleLogin"
            >
              <template #prefix>
                <el-icon><Key /></el-icon>
              </template>
            </el-input>
          </el-form-item>
          <div class="captcha-image" title="点击刷新验证码" @click="refreshCaptcha">
            <img v-if="captchaImage" :src="captchaImage" alt="验证码" />
            <span v-else>点击刷新</span>
          </div>
        </div>

        <div class="login-options">
          <el-checkbox v-model="form.remember">记住账号</el-checkbox>
          <span v-if="savedAccounts.length" class="switch-tip">点击输入框可从记住的账号中选择</span>
        </div>

        <el-button type="primary" class="login-btn" :loading="loading" @click="handleLogin">
          登 录
        </el-button>
      </el-form>
    </div>
  </div>
</template>

<style scoped lang="scss">
.login-page {
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
  height: 100%;
  background: url('../../assets/bg.jpg') center center / cover no-repeat;
}

.login-mask {
  position: absolute;
  inset: 0;
  background: linear-gradient(
    120deg,
    rgba(10, 28, 58, 0.7) 0%,
    rgba(10, 28, 58, 0.25) 55%,
    rgba(10, 28, 58, 0.55) 100%
  );
}

.login-card {
  position: relative;
  z-index: 1;
  width: 420px;
  padding: 36px 36px 30px;
  background: rgba(255, 255, 255, 0.96);
  border-radius: 14px;
  box-shadow: 0 20px 50px rgba(8, 25, 55, 0.35);
}

.login-brand {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 28px;

  .brand-icon {
    display: flex;
    align-items: center;
    justify-content: center;
    flex-shrink: 0;
    width: 46px;
    height: 46px;
    border-radius: 12px;
    background: var(--gradient-primary);
    color: var(--color-white);
  }

  .brand-text {
    h1 {
      margin: 0 0 4px;
      font-size: 20px;
      font-weight: 700;
      letter-spacing: 1px;
      color: var(--color-text-main);
    }

    p {
      margin: 0;
      font-size: 12px;
      letter-spacing: 0.5px;
      color: var(--color-text-placeholder);
      text-transform: uppercase;
    }
  }
}

.account-arrow {
  color: var(--color-text-placeholder);
  cursor: pointer;
}

.account-option {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;

  .account-option-name {
    flex: 1;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }

  .account-option-remove {
    flex-shrink: 0;
    color: var(--color-text-placeholder);

    &:hover {
      color: var(--color-danger);
    }
  }
}

.captcha-row {
  display: flex;
  gap: 12px;
  margin-bottom: 18px;

  .captcha-field {
    flex: 1;
    margin-bottom: 0;
  }
}

.captcha-image {
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  width: 130px;
  height: 40px;
  overflow: hidden;
  font-size: 12px;
  color: var(--color-text-placeholder);
  background: #f7f9fc;
  border: 1px solid var(--color-border);
  border-radius: 6px;
  cursor: pointer;

  img {
    display: block;
    width: 100%;
    height: 100%;
    object-fit: cover;
  }
}

.login-options {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 18px;

  .switch-tip {
    font-size: 12px;
    color: var(--color-text-placeholder);
  }
}

.login-btn {
  width: 100%;
}
</style>
