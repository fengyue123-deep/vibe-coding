<script setup>
import { computed, reactive, ref, watch } from 'vue'
import { ElMessage } from 'element-plus'

import { getAdminProfile, updateAdminProfile } from '@/api/profile'
import { useUserStore } from '@/stores/user'
import AdminAvatarUpload from './AdminAvatarUpload.vue'
import AdminPasswordDialog from './AdminPasswordDialog.vue'
import AdminPhoneDialog from './AdminPhoneDialog.vue'

const props = defineProps({
  // 显示开关
  modelValue: {
    type: Boolean,
    default: false
  }
})

const emit = defineEmits(['update:modelValue'])

const visible = computed({
  get: () => props.modelValue,
  set: (val) => emit('update:modelValue', val)
})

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

// 是否教师角色（教师展示岗位信息）
const isTeacher = computed(() => profile.value.roleType === 2)

// 头部展示：院系 · 职称（非教师回退为角色名）
const positionText = computed(() => {
  const parts = [profile.value.departmentName, profile.value.title].filter(Boolean)
  return parts.length ? parts.join(' · ') : profile.value.roleName || '管理后台'
})

const registerDate = computed(() => {
  const time = profile.value.createTime
  return time ? String(time).slice(0, 10) : ''
})

const entryDate = computed(() => {
  const date = profile.value.entryDate
  return date ? String(date).slice(0, 10) : ''
})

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
    username: info.username,
    realName: info.realName,
    gender: info.gender,
    phone: info.phone,
    email: info.email,
    avatar: info.avatar,
    roleType: info.roleType
  })
}

async function loadProfile() {
  loading.value = true
  try {
    const data = await getAdminProfile()
    profile.value = data || {}
    fillForm()
    syncUserStore(profile.value)
  } catch (e) {
    // 接口错误由请求拦截器统一提示
  } finally {
    loading.value = false
  }
}

watch(visible, (val) => {
  if (val) {
    loadProfile()
  }
})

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
    await updateAdminProfile(payload)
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
</script>

<template>
  <el-dialog
    v-model="visible"
    title="个人中心"
    width="880px"
    top="6vh"
    append-to-body
    :close-on-click-modal="false"
  >
    <div v-loading="loading" class="profile-body">
      <section class="profile-hero">
        <div class="hero-main">
          <AdminAvatarUpload
            :src="userStore.avatarUrl"
            :name="profile.realName || userStore.userInfo.realName"
            :size="76"
            :show-tip="false"
            @uploaded="handleAvatarUploaded"
          />
          <div class="hero-info">
            <h3>{{ profile.realName || userStore.userInfo.realName || '管理员' }}</h3>
            <div class="hero-meta">
              <span class="hero-badge">{{ profile.roleName || '管理后台' }}</span>
              <span v-if="profile.username" class="hero-badge">账号 {{ profile.username }}</span>
              <span v-if="isTeacher && profile.teacherNo" class="hero-badge">
                工号 {{ profile.teacherNo }}
              </span>
            </div>
            <p class="hero-line">
              <el-icon><OfficeBuilding /></el-icon>
              <span>{{ positionText }}</span>
            </p>
          </div>
        </div>
      </section>

      <div class="profile-grid">
        <section class="panel">
          <div class="panel-header">
            <h4>基本资料</h4>
            <span class="panel-tip">修改后将同步更新到管理后台</span>
          </div>
          <el-form
            ref="formRef"
            :model="form"
            :rules="rules"
            label-width="72px"
            class="profile-form"
          >
            <el-row :gutter="16">
              <el-col :span="12">
                <el-form-item label="姓名" prop="realName">
                  <el-input v-model="form.realName" maxlength="50" placeholder="请输入姓名" />
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="性别" prop="gender">
                  <el-select v-model="form.gender" placeholder="请选择性别">
                    <el-option label="男" :value="1" />
                    <el-option label="女" :value="2" />
                    <el-option label="保密" :value="0" />
                  </el-select>
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="手机号" prop="phone">
                  <el-input v-model="form.phone" maxlength="11" placeholder="请输入手机号" />
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="邮箱" prop="email">
                  <el-input v-model="form.email" maxlength="100" placeholder="请输入邮箱（选填）" />
                </el-form-item>
              </el-col>
            </el-row>

            <template v-if="isTeacher">
              <div class="form-divider">
                <span>岗位信息（由管理员维护）</span>
              </div>
              <el-row :gutter="16">
                <el-col :span="12">
                  <el-form-item label="工号">
                    <el-input :model-value="profile.teacherNo || ''" disabled />
                  </el-form-item>
                </el-col>
                <el-col :span="12">
                  <el-form-item label="职称">
                    <el-input :model-value="profile.title || ''" disabled />
                  </el-form-item>
                </el-col>
                <el-col :span="12">
                  <el-form-item label="院系">
                    <el-input :model-value="profile.departmentName || ''" disabled />
                  </el-form-item>
                </el-col>
                <el-col :span="12">
                  <el-form-item label="入职日期">
                    <el-input :model-value="entryDate" disabled />
                  </el-form-item>
                </el-col>
              </el-row>
            </template>

            <el-form-item class="form-actions">
              <el-button type="primary" :loading="saving" @click="handleSave">保存修改</el-button>
              <el-button @click="handleReset">重置</el-button>
            </el-form-item>
          </el-form>
        </section>

        <section class="panel security-panel">
          <div class="panel-header">
            <h4>账号与安全</h4>
          </div>
          <div class="security-list">
            <div class="security-item">
              <div class="security-info">
                <span class="security-icon"><el-icon><Lock /></el-icon></span>
                <div>
                  <p class="security-name">登录密码</p>
                  <p class="security-desc">已设置，建议定期更换密码</p>
                </div>
              </div>
              <el-button link type="primary" @click="passwordVisible = true">修改</el-button>
            </div>
            <div class="security-item">
              <div class="security-info">
                <span class="security-icon"><el-icon><Iphone /></el-icon></span>
                <div>
                  <p class="security-name">手机绑定</p>
                  <p class="security-desc">
                    {{ profile.phone ? `已绑定 ${profile.phone}` : '未绑定手机号' }}
                  </p>
                </div>
              </div>
              <el-button link type="primary" @click="phoneVisible = true">
                {{ profile.phone ? '更换' : '绑定' }}
              </el-button>
            </div>
            <div class="security-item">
              <div class="security-info">
                <span class="security-icon"><el-icon><User /></el-icon></span>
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
            <div class="security-item">
              <div class="security-info">
                <span class="security-icon"><el-icon><Postcard /></el-icon></span>
                <div>
                  <p class="security-name">角色身份</p>
                  <p class="security-desc">当前以{{ profile.roleName || '管理员' }}身份登录</p>
                </div>
              </div>
              <span class="security-role">{{ profile.roleName || '管理员' }}</span>
            </div>
          </div>
        </section>
      </div>
    </div>

    <AdminPasswordDialog v-model="passwordVisible" />
    <AdminPhoneDialog v-model="phoneVisible" :profile="profile" @success="handlePhoneSuccess" />

    <template #footer>
      <el-button @click="visible = false">关闭</el-button>
    </template>
  </el-dialog>
</template>

<style scoped>
.profile-body {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

/* 顶部个人信息横幅 */
.profile-hero {
  position: relative;
  overflow: hidden;
  padding: 22px 26px;
  color: #ffffff;
  border-radius: 16px;
  background: linear-gradient(120deg, #3a7cf6 0%, #5b93ff 55%, #7cb0ff 100%);
  box-shadow: 0 10px 24px rgba(58, 124, 246, 0.22);
}

.profile-hero::before {
  content: '';
  position: absolute;
  top: -70px;
  right: 14%;
  width: 170px;
  height: 170px;
  background: rgba(255, 255, 255, 0.12);
  border-radius: 50%;
}

.profile-hero::after {
  content: '';
  position: absolute;
  bottom: -70px;
  left: -30px;
  width: 150px;
  height: 150px;
  background: rgba(255, 255, 255, 0.08);
  border-radius: 50%;
}

.hero-main {
  position: relative;
  z-index: 1;
  display: flex;
  align-items: center;
  gap: 20px;
  min-width: 0;
}

.hero-info {
  min-width: 0;
}

.hero-info h3 {
  margin: 0 0 8px;
  font-size: 20px;
  font-weight: 700;
  color: #ffffff;
}

.hero-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-bottom: 8px;
}

.hero-badge {
  padding: 2px 10px;
  font-size: 12px;
  color: #ffffff;
  background: rgba(255, 255, 255, 0.18);
  border: 1px solid rgba(255, 255, 255, 0.24);
  border-radius: 10px;
}

.hero-line {
  display: flex;
  align-items: center;
  gap: 6px;
  margin: 0;
  font-size: 13px;
  color: rgba(255, 255, 255, 0.86);
}

/* 下方双栏内容 */
.profile-grid {
  display: grid;
  grid-template-columns: minmax(0, 1.45fr) minmax(0, 1fr);
  gap: 16px;
  align-items: start;
}

.panel {
  padding: 18px 20px;
  background: #f7f9fd;
  border: 1px solid #e6ebf2;
  border-radius: 14px;
}

.panel-header {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  margin-bottom: 16px;
}

.panel-header h4 {
  margin: 0;
  font-size: 15px;
  color: #1f2d3d;
}

.panel-tip {
  font-size: 12px;
  color: #9aa6b8;
}

.form-divider {
  position: relative;
  display: flex;
  align-items: center;
  margin: 2px 0 14px;
  font-size: 12px;
  color: #9aa6b8;
}

.form-divider::before,
.form-divider::after {
  content: '';
  flex: 1;
  height: 1px;
  background: #e6ebf2;
}

.form-divider span {
  padding: 0 10px;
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
  gap: 10px;
  padding: 12px 2px;
  border-bottom: 1px dashed #e6ebf2;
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

.security-icon {
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  width: 38px;
  height: 38px;
  font-size: 18px;
  color: #3a7cf6;
  background: #eaf2ff;
  border-radius: 10px;
}

.security-name {
  margin: 0 0 4px;
  font-size: 14px;
  color: #1f2d3d;
}

.security-desc {
  margin: 0;
  font-size: 12px;
  color: #8a94a6;
  word-break: break-all;
}

.security-safe {
  flex-shrink: 0;
  padding: 2px 10px;
  font-size: 12px;
  color: #12b886;
  background: #e6f8f1;
  border-radius: 10px;
}

.security-role {
  flex-shrink: 0;
  padding: 2px 10px;
  font-size: 12px;
  color: #3a7cf6;
  background: #eaf2ff;
  border-radius: 10px;
}
</style>
