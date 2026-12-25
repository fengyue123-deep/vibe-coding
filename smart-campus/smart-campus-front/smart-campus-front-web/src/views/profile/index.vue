<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'

import { getStudentProfile, updateStudentProfile } from '@/api/profile'
import { useUserStore } from '@/stores/user'
import AvatarUpload from './components/AvatarUpload.vue'
import PasswordDialog from './components/PasswordDialog.vue'
import PhoneDialog from './components/PhoneDialog.vue'

const userStore = useUserStore()

const loading = ref(false)
const saving = ref(false)
const profile = ref({})

const passwordVisible = ref(false)
const phoneVisible = ref(false)

const formRef = ref(null)
const form = reactive({
  realName: '',
  gender: 0,
  phone: '',
  email: ''
})

const rules = {
  realName: [
    { required: true, message: '请输入姓名', trigger: 'blur' },
    { max: 50, message: '姓名不能超过50个字符', trigger: 'blur' }
  ],
  gender: [{ required: true, message: '请选择性别', trigger: 'change' }],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }
  ],
  email: [{ type: 'email', message: '邮箱格式不正确', trigger: 'blur' }]
}

// 头部展示：院系 · 专业 · 班级
const schoolText = computed(() => {
  const info = profile.value
  const parts = [info.departmentName, info.majorName, info.className].filter(Boolean)
  return parts.length ? parts.join(' · ') : '学生'
})

// 学习成就
const achievements = computed(() => [
  { label: '连续学习', value: profile.value.continuousDays ?? 0, unit: '天' },
  { label: '完成课程', value: profile.value.completedCourseCount ?? 0, unit: '门' },
  { label: '学习时长', value: formatHours(profile.value.totalLearnHours), unit: '小时' }
])

const registerDate = computed(() => {
  const time = profile.value.createTime
  return time ? String(time).slice(0, 10) : ''
})

function formatHours(value) {
  const num = Number(value || 0)
  return Number.isInteger(num) ? String(num) : num.toFixed(1)
}

function fillForm() {
  const info = profile.value
  form.realName = info.realName || ''
  form.gender = info.gender ?? 0
  form.phone = info.phone || ''
  form.email = info.email || ''
}

function syncUserStore(info) {
  userStore.setUserInfo({
    ...userStore.userInfo,
    userId: info.userId,
    studentNo: info.studentNo,
    realName: info.realName,
    gender: info.gender,
    phone: info.phone,
    avatar: info.avatar,
    className: info.className
  })
}

async function loadProfile() {
  loading.value = true
  try {
    const data = await getStudentProfile()
    profile.value = data || {}
    fillForm()
    syncUserStore(profile.value)
  } catch (e) {
    // 接口错误由请求拦截器统一提示
  } finally {
    loading.value = false
  }
}

async function handleSave() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) {
    return
  }
  const payload = {
    realName: form.realName.trim(),
    gender: form.gender,
    phone: form.phone.trim(),
    email: (form.email || '').trim()
  }
  saving.value = true
  try {
    await updateStudentProfile(payload)
    profile.value = { ...profile.value, ...payload }
    syncUserStore(profile.value)
    ElMessage.success('个人资料已保存')
  } catch (e) {
    // 接口错误由请求拦截器统一提示
  } finally {
    saving.value = false
  }
}

function handleReset() {
  fillForm()
  formRef.value?.clearValidate()
  ElMessage.info('已重置为当前资料')
}

function handleAvatarUploaded(avatar) {
  profile.value = { ...profile.value, avatar }
  syncUserStore(profile.value)
}

function handlePhoneSuccess(phone) {
  profile.value = { ...profile.value, phone }
  form.phone = phone
  syncUserStore(profile.value)
}

onMounted(loadProfile)
</script>

<template>
  <div v-loading="loading" class="profile-page">
    <section class="profile-hero">
      <div class="hero-main">
        <AvatarUpload
          :src="userStore.avatarUrl"
          :name="profile.realName || userStore.userInfo.realName"
          :size="92"
          :show-tip="false"
          @uploaded="handleAvatarUploaded"
        />
        <div class="hero-info">
          <h2>{{ profile.realName || userStore.userInfo.realName || '同学' }}</h2>
          <div class="hero-meta">
            <span class="hero-badge">学号 {{ profile.studentNo || '未设置' }}</span>
            <span v-if="profile.username" class="hero-badge">账号 {{ profile.username }}</span>
          </div>
          <p class="hero-school">
            <i class="iconfont icon-courses"></i>
            {{ schoolText }}
          </p>
        </div>
      </div>

      <div class="hero-stats">
        <div v-for="item in achievements" :key="item.label" class="hero-stat">
          <span class="hero-stat-value">{{ item.value }}<em>{{ item.unit }}</em></span>
          <span class="hero-stat-label">{{ item.label }}</span>
        </div>
      </div>
    </section>

    <div class="profile-grid">
      <section class="panel">
        <div class="panel-header">
          <h2>基本资料</h2>
          <span class="panel-tip">完善个人信息，方便老师联系你</span>
        </div>
        <el-form ref="formRef" :model="form" :rules="rules" label-width="90px" class="profile-form">
          <el-row :gutter="20">
            <el-col :xs="24" :sm="12">
              <el-form-item label="姓名" prop="realName">
                <el-input v-model="form.realName" maxlength="50" placeholder="请输入姓名" />
              </el-form-item>
            </el-col>
            <el-col :xs="24" :sm="12">
              <el-form-item label="性别" prop="gender">
                <el-select v-model="form.gender" placeholder="请选择性别">
                  <el-option label="男" :value="1" />
                  <el-option label="女" :value="2" />
                  <el-option label="保密" :value="0" />
                </el-select>
              </el-form-item>
            </el-col>
            <el-col :xs="24" :sm="12">
              <el-form-item label="手机号" prop="phone">
                <el-input v-model="form.phone" maxlength="11" placeholder="请输入手机号" />
              </el-form-item>
            </el-col>
            <el-col :xs="24" :sm="12">
              <el-form-item label="邮箱" prop="email">
                <el-input v-model="form.email" maxlength="100" placeholder="请输入邮箱（选填）" />
              </el-form-item>
            </el-col>
          </el-row>

          <div class="form-divider">
            <span>学籍信息（由管理员维护）</span>
          </div>

          <el-row :gutter="20">
            <el-col :xs="24" :sm="12">
              <el-form-item label="学号">
                <el-input :model-value="profile.studentNo || ''" disabled />
              </el-form-item>
            </el-col>
            <el-col :xs="24" :sm="12">
              <el-form-item label="入学年份">
                <el-input :model-value="profile.admissionYear || ''" disabled />
              </el-form-item>
            </el-col>
            <el-col :xs="24" :sm="12">
              <el-form-item label="院系">
                <el-input :model-value="profile.departmentName || ''" disabled />
              </el-form-item>
            </el-col>
            <el-col :xs="24" :sm="12">
              <el-form-item label="专业">
                <el-input :model-value="profile.majorName || ''" disabled />
              </el-form-item>
            </el-col>
            <el-col :span="24">
              <el-form-item label="所在班级">
                <el-input :model-value="profile.className || ''" disabled />
              </el-form-item>
            </el-col>
          </el-row>

          <el-form-item class="form-actions">
            <el-button type="primary" round :loading="saving" @click="handleSave">保存修改</el-button>
            <el-button round @click="handleReset">重置</el-button>
          </el-form-item>
        </el-form>
      </section>

      <section class="panel security-panel">
        <div class="panel-header">
          <h2>账号与安全</h2>
        </div>
        <div class="security-list">
          <div class="security-item">
            <div class="security-info">
              <i class="iconfont icon-password"></i>
              <div>
                <p class="security-name">登录密码</p>
                <p class="security-desc">已设置，建议定期更换密码</p>
              </div>
            </div>
            <el-button link type="primary" @click="passwordVisible = true">修改</el-button>
          </div>
          <div class="security-item">
            <div class="security-info">
              <i class="iconfont icon-phone"></i>
              <div>
                <p class="security-name">手机绑定</p>
                <p class="security-desc">{{ profile.phone ? `已绑定 ${profile.phone}` : '未绑定手机号' }}</p>
              </div>
            </div>
            <el-button link type="primary" @click="phoneVisible = true">
              {{ profile.phone ? '更换' : '绑定' }}
            </el-button>
          </div>
          <div class="security-item">
            <div class="security-info">
              <i class="iconfont icon-time"></i>
              <div>
                <p class="security-name">登录账号</p>
                <p class="security-desc">
                  {{ profile.username || '-' }}
                  <template v-if="registerDate"> · 注册于 {{ registerDate }}</template>
                </p>
              </div>
            </div>
            <span class="security-safe">安全</span>
          </div>
        </div>
      </section>
    </div>

    <PasswordDialog v-model="passwordVisible" />
    <PhoneDialog v-model="phoneVisible" :profile="profile" @success="handlePhoneSuccess" />
  </div>
</template>

<style scoped>
.profile-page {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

/* 顶部个人信息横幅 */
.profile-hero {
  position: relative;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 28px;
  overflow: hidden;
  padding: 28px 32px;
  color: #ffffff;
  border-radius: 18px;
  background: linear-gradient(120deg, #4f7cff 0%, #6a5cff 52%, #9b7bff 100%);
  box-shadow: 0 12px 28px rgba(79, 124, 255, 0.22);
}

.profile-hero::before {
  content: '';
  position: absolute;
  top: -70px;
  right: 18%;
  width: 190px;
  height: 190px;
  background: rgba(255, 255, 255, 0.12);
  border-radius: 50%;
}

.profile-hero::after {
  content: '';
  position: absolute;
  bottom: -80px;
  left: -40px;
  width: 180px;
  height: 180px;
  background: rgba(255, 255, 255, 0.08);
  border-radius: 50%;
}

.hero-main {
  position: relative;
  z-index: 1;
  display: flex;
  align-items: center;
  gap: 22px;
  min-width: 0;
}

.hero-info {
  min-width: 0;
}

.hero-info h2 {
  margin: 0 0 10px;
  font-size: 22px;
  font-weight: 700;
  color: #ffffff;
}

.hero-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-bottom: 10px;
}

.hero-badge {
  padding: 3px 10px;
  font-size: 12px;
  color: #ffffff;
  background: rgba(255, 255, 255, 0.18);
  border: 1px solid rgba(255, 255, 255, 0.22);
  border-radius: 10px;
}

.hero-school {
  display: flex;
  align-items: center;
  gap: 6px;
  margin: 0;
  font-size: 13px;
  color: rgba(255, 255, 255, 0.84);
}

.hero-school .iconfont {
  font-size: 14px;
}

.hero-stats {
  position: relative;
  z-index: 1;
  display: flex;
  gap: 12px;
}

.hero-stat {
  display: flex;
  flex-direction: column;
  align-items: center;
  min-width: 96px;
  padding: 12px 16px;
  background: rgba(255, 255, 255, 0.16);
  border: 1px solid rgba(255, 255, 255, 0.2);
  border-radius: 14px;
  backdrop-filter: blur(4px);
}

.hero-stat-value {
  font-size: 20px;
  font-weight: 700;
  line-height: 1.2;
}

.hero-stat-value em {
  margin-left: 3px;
  font-size: 11px;
  font-style: normal;
  font-weight: 400;
  color: rgba(255, 255, 255, 0.8);
}

.hero-stat-label {
  margin-top: 4px;
  font-size: 12px;
  color: rgba(255, 255, 255, 0.84);
}

/* 下方双栏内容 */
.profile-grid {
  display: grid;
  grid-template-columns: minmax(0, 1.65fr) minmax(0, 1fr);
  gap: 20px;
  align-items: start;
}

.panel {
  padding: 22px 26px;
  background: #ffffff;
  border-radius: 18px;
  box-shadow: 0 6px 18px rgba(31, 78, 153, 0.06);
}

.panel-header {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  margin-bottom: 20px;
}

.panel-header h2 {
  margin: 0;
  font-size: 17px;
  color: #24304a;
}

.panel-tip {
  font-size: 12px;
  color: #8a94a6;
}

.form-divider {
  position: relative;
  display: flex;
  align-items: center;
  margin: 4px 0 18px;
  font-size: 12px;
  color: #a0a8b8;
}

.form-divider::before,
.form-divider::after {
  content: '';
  flex: 1;
  height: 1px;
  background: #eef2f8;
}

.form-divider span {
  padding: 0 12px;
}

.form-actions {
  margin-bottom: 0;
}

.security-list {
  display: flex;
  flex-direction: column;
}

.security-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  padding: 14px 2px;
  border-bottom: 1px dashed #eef2f8;
}

.security-item:last-child {
  border-bottom: none;
}

.security-info {
  display: flex;
  align-items: center;
  gap: 12px;
  min-width: 0;
}

.security-info .iconfont {
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  width: 42px;
  height: 42px;
  font-size: 19px;
  color: #2f6bff;
  background: #eaf1ff;
  border-radius: 12px;
}

.security-name {
  margin: 0 0 4px;
  font-size: 14px;
  color: #24304a;
}

.security-desc {
  margin: 0;
  font-size: 12px;
  color: #8a94a6;
}

.security-safe {
  flex-shrink: 0;
  padding: 2px 10px;
  font-size: 12px;
  color: #12b886;
  background: #e6f8f1;
  border-radius: 10px;
}

@media (max-width: 1080px) {
  .profile-grid {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 760px) {
  .profile-hero {
    flex-direction: column;
    align-items: flex-start;
    padding: 22px;
  }

  .hero-stats {
    width: 100%;
  }

  .hero-stat {
    flex: 1;
    min-width: 0;
  }
}
</style>
