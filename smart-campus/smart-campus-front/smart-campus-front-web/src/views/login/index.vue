<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'

import { getCaptcha, studentLogin } from '@/api/auth'
import { useUserStore } from '@/stores/user'
import loginIllustration from '@/assets/bg.png'

// 记住账号本地存储 key
const REMEMBER_KEY = 'studentRememberedAccount'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const formRef = ref(null)
const loading = ref(false)
const captchaImage = ref('')
const captchaKey = ref('')
const rememberedAccount = ref(localStorage.getItem(REMEMBER_KEY) || '')

const form = reactive({
  account: rememberedAccount.value,
  password: '',
  captchaCode: '',
  remember: Boolean(rememberedAccount.value)
})

const rules = {
  account: [{ required: true, message: '请输入登录账号、手机号或学号', trigger: 'blur' }],
  password: [{ required: true, message: '请输入登录密码', trigger: 'blur' }],
  captchaCode: [
    { required: true, message: '请输入验证码', trigger: 'blur' },
    { min: 4, max: 4, message: '验证码为 4 位字符', trigger: 'blur' }
  ]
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

function saveRememberedAccount() {
  if (form.remember) {
    localStorage.setItem(REMEMBER_KEY, form.account.trim())
  } else {
    localStorage.removeItem(REMEMBER_KEY)
  }
}

async function handleLogin() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) {
    return
  }
  loading.value = true
  try {
    const data = await studentLogin({
      account: form.account.trim(),
      password: form.password,
      captchaKey: captchaKey.value,
      captchaCode: form.captchaCode.trim()
    })
    userStore.setToken(data.token)
    userStore.setUserInfo(data)
    saveRememberedAccount()
    ElMessage.success('登录成功')
    const redirect = typeof route.query.redirect === 'string' ? route.query.redirect : '/'
    router.replace(redirect)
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
    <div class="login-glow login-glow-left"></div>
    <div class="login-glow login-glow-right"></div>

    <div class="login-container">
      <section class="login-intro">
        <div class="intro-brand">
          <div class="brand-icon">
            <el-icon :size="26"><Reading /></el-icon>
          </div>
          <span class="brand-name">智慧校园</span>
        </div>
        <h1 class="intro-title">开启你的在线学习之旅</h1>
        <p class="intro-subtitle">课程学习 · 在线考试 · 学习分析</p>
        <ul class="intro-features">
          <li><el-icon><VideoPlay /></el-icon>随时学习课程视频，进度自动续播</li>
          <li><el-icon><EditPen /></el-icon>在线完成考试与作业，成绩及时反馈</li>
          <li><el-icon><TrendCharts /></el-icon>学习数据分析，掌握学习节奏</li>
        </ul>
        <img class="intro-illustration" :src="loginIllustration" alt="在线学习" />
      </section>

      <section class="login-card">
        <div class="login-header">
          <h2>学生登录</h2>
          <p>欢迎回来，请登录你的学习账号</p>
        </div>

        <el-form ref="formRef" :model="form" :rules="rules" size="large" @submit.prevent>
          <el-form-item prop="account">
            <el-input
              v-model.trim="form.account"
              placeholder="请输入登录账号、手机号或学号"
              autocomplete="username"
              clearable
              @keyup.enter="handleLogin"
            >
              <template #prefix>
                <el-icon><User /></el-icon>
              </template>
            </el-input>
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
            <span class="login-tip">支持登录账号、手机号或学号登录</span>
          </div>

          <el-button type="primary" class="login-btn" :loading="loading" @click="handleLogin">
            登 录
          </el-button>
        </el-form>
      </section>
    </div>
  </div>
</template>

<style scoped>
.login-page {
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
  height: 100%;
  overflow: hidden;
  background: linear-gradient(135deg, #eaf2ff 0%, #f6f9ff 48%, #e8f7f1 100%);
}

.login-glow {
  position: absolute;
  border-radius: 50%;
  filter: blur(80px);
  opacity: 0.55;
  pointer-events: none;
}

.login-glow-left {
  top: -140px;
  left: -120px;
  width: 420px;
  height: 420px;
  background: #bcd4ff;
}

.login-glow-right {
  right: -140px;
  bottom: -160px;
  width: 460px;
  height: 460px;
  background: #b9ecd9;
}

.login-container {
  position: relative;
  z-index: 1;
  display: grid;
  grid-template-columns: 1.15fr 0.85fr;
  width: min(1040px, 92vw);
  min-height: 560px;
  overflow: hidden;
  background: #ffffff;
  border-radius: 24px;
  box-shadow: 0 28px 70px rgba(31, 78, 153, 0.18);
}

.login-intro {
  position: relative;
  display: flex;
  flex-direction: column;
  padding: 44px 48px 0;
  color: #ffffff;
  background: linear-gradient(150deg, #2f6bff 0%, #1f4e99 62%, #163a72 100%);
}

.intro-brand {
  display: flex;
  align-items: center;
  gap: 10px;
}

.brand-icon {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 44px;
  height: 44px;
  border-radius: 12px;
  background: rgba(255, 255, 255, 0.16);
}

.brand-name {
  font-size: 20px;
  font-weight: 700;
  letter-spacing: 2px;
}

.intro-title {
  margin: 34px 0 10px;
  font-size: 28px;
  font-weight: 700;
  letter-spacing: 1px;
}

.intro-subtitle {
  margin: 0;
  font-size: 14px;
  letter-spacing: 2px;
  color: rgba(255, 255, 255, 0.78);
}

.intro-features {
  margin: 26px 0 0;
  padding: 0;
  list-style: none;
}

.intro-features li {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 14px;
  font-size: 14px;
  color: rgba(255, 255, 255, 0.9);
}

.intro-features li .el-icon {
  font-size: 18px;
  color: #9fd8ff;
}

.intro-illustration {
  width: 100%;
  max-width: 420px;
  margin: auto auto 12px;
  pointer-events: none;
  user-select: none;
}

.login-card {
  display: flex;
  flex-direction: column;
  justify-content: center;
  padding: 46px 44px;
}

.login-header {
  margin-bottom: 26px;
}

.login-header h2 {
  margin: 0 0 8px;
  font-size: 24px;
  color: #1f4e99;
}

.login-header p {
  margin: 0;
  font-size: 13px;
  color: #8a94a6;
}

.captcha-row {
  display: flex;
  gap: 12px;
  margin-bottom: 18px;
}

.captcha-row .captcha-field {
  flex: 1;
  margin-bottom: 0;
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
  color: #a0a8b8;
  background: #f5f8fc;
  border: 1px solid #dbe4f0;
  border-radius: 6px;
  cursor: pointer;
}

.captcha-image img {
  display: block;
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.login-options {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 20px;
}

.login-tip {
  font-size: 12px;
  color: #a0a8b8;
}

.login-btn {
  width: 100%;
  height: 44px;
  font-size: 16px;
  letter-spacing: 4px;
}

@media (max-width: 900px) {
  .login-container {
    grid-template-columns: 1fr;
    width: min(440px, 92vw);
    min-height: auto;
  }

  .login-intro {
    display: none;
  }

  .login-card {
    padding: 38px 28px;
  }
}
</style>
