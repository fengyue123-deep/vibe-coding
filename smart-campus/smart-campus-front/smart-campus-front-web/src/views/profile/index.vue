<script setup>
import { reactive } from 'vue'
import { ElMessage } from 'element-plus'

import { useUserStore } from '@/stores/user'

const userStore = useUserStore()

const form = reactive({
  realName: userStore.userInfo.realName || '张同学',
  studentNo: userStore.userInfo.studentNo || '2023010101',
  gender: userStore.userInfo.gender ?? 1,
  phone: userStore.userInfo.phone || '138****8888',
  email: 'student@example.com',
  className: userStore.userInfo.className || '计算机科学与技术 2023-1 班',
  admissionYear: '2023'
})

const achievements = [
  { label: '连续学习', value: '6', unit: '天', icon: 'icon-completed' },
  { label: '完成课程', value: '2', unit: '门', icon: 'icon-courses' },
  { label: '学习时长', value: '23.5', unit: '小时', icon: 'icon-time' }
]

function handleSave() {
  ElMessage.success('个人资料保存成功（示例数据）')
}

function handleChangePassword() {
  ElMessage.info('修改密码功能建设中')
}

function handleBindPhone() {
  ElMessage.info('手机绑定功能建设中')
}
</script>

<template>
  <div class="profile-page">
    <section class="profile-card">
      <div class="profile-cover">
        <i class="iconfont icon-menu-user"></i>
      </div>
      <div class="profile-body">
        <el-avatar :size="86" :src="userStore.userInfo.avatar || undefined" class="profile-avatar">
          {{ userStore.avatarText }}
        </el-avatar>
        <h2>{{ form.realName }}</h2>
        <p class="profile-no">学号：{{ form.studentNo }}</p>
        <p class="profile-class">{{ form.className }}</p>
        <el-button round class="profile-edit" @click="ElMessage.info('更换头像功能建设中')">
          <i class="iconfont icon-edit"></i>
          更换头像
        </el-button>

        <div class="achievements">
          <div v-for="item in achievements" :key="item.label" class="achievement">
            <span class="achievement-value">{{ item.value }}<em>{{ item.unit }}</em></span>
            <span class="achievement-label">{{ item.label }}</span>
          </div>
        </div>
      </div>
    </section>

    <div class="profile-main">
      <section class="panel">
        <div class="panel-header">
          <h2>基本资料</h2>
          <span class="panel-tip">完善个人信息，方便老师联系你</span>
        </div>
        <el-form :model="form" label-width="90px" class="profile-form">
          <el-row :gutter="20">
            <el-col :xs="24" :sm="12">
              <el-form-item label="姓名">
                <el-input v-model="form.realName" />
              </el-form-item>
            </el-col>
            <el-col :xs="24" :sm="12">
              <el-form-item label="学号">
                <el-input v-model="form.studentNo" disabled />
              </el-form-item>
            </el-col>
            <el-col :xs="24" :sm="12">
              <el-form-item label="性别">
                <el-select v-model="form.gender" placeholder="请选择性别">
                  <el-option label="男" :value="1" />
                  <el-option label="女" :value="2" />
                  <el-option label="保密" :value="0" />
                </el-select>
              </el-form-item>
            </el-col>
            <el-col :xs="24" :sm="12">
              <el-form-item label="手机号">
                <el-input v-model="form.phone" />
              </el-form-item>
            </el-col>
            <el-col :xs="24" :sm="12">
              <el-form-item label="邮箱">
                <el-input v-model="form.email" />
              </el-form-item>
            </el-col>
            <el-col :xs="24" :sm="12">
              <el-form-item label="入学年份">
                <el-input v-model="form.admissionYear" disabled />
              </el-form-item>
            </el-col>
            <el-col :span="24">
              <el-form-item label="所在班级">
                <el-input v-model="form.className" disabled />
              </el-form-item>
            </el-col>
          </el-row>
          <el-form-item>
            <el-button type="primary" round @click="handleSave">保存修改</el-button>
            <el-button round @click="ElMessage.info('已重置为当前资料')">重置</el-button>
          </el-form-item>
        </el-form>
      </section>

      <section class="panel">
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
            <el-button link type="primary" @click="handleChangePassword">修改</el-button>
          </div>
          <div class="security-item">
            <div class="security-info">
              <i class="iconfont icon-phone"></i>
              <div>
                <p class="security-name">手机绑定</p>
                <p class="security-desc">已绑定 {{ form.phone }}</p>
              </div>
            </div>
            <el-button link type="primary" @click="handleBindPhone">更换</el-button>
          </div>
          <div class="security-item">
            <div class="security-info">
              <i class="iconfont icon-time"></i>
              <div>
                <p class="security-name">最近登录</p>
                <p class="security-desc">2026-11-28 08:30 · 校园网</p>
              </div>
            </div>
            <span class="security-safe">安全</span>
          </div>
        </div>
      </section>
    </div>
  </div>
</template>

<style scoped>
.profile-page {
  display: grid;
  grid-template-columns: 320px 1fr;
  gap: 20px;
  align-items: start;
}

.profile-card {
  overflow: hidden;
  background: #ffffff;
  border-radius: 18px;
  box-shadow: 0 6px 18px rgba(31, 78, 153, 0.06);
}

.profile-cover {
  display: flex;
  align-items: center;
  justify-content: center;
  height: 116px;
  color: #ffffff;
  background: linear-gradient(135deg, #4d8bff, #1f4e99);
}

.profile-cover .iconfont {
  font-size: 44px;
  opacity: 0.7;
}

.profile-body {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 0 24px 26px;
}

.profile-avatar {
  margin-top: -43px;
  font-size: 30px;
  font-weight: 600;
  color: #ffffff;
  background: #2f6bff;
  border: 4px solid #ffffff;
}

.profile-body h2 {
  margin: 14px 0 6px;
  font-size: 20px;
  color: #24304a;
}

.profile-no {
  margin: 0 0 4px;
  font-size: 13px;
  color: #8a94a6;
}

.profile-class {
  margin: 0;
  font-size: 13px;
  color: #8a94a6;
}

.profile-edit {
  margin-top: 16px;
}

.profile-edit .iconfont {
  margin-right: 4px;
  font-size: 14px;
}

.achievements {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  width: 100%;
  margin-top: 22px;
  padding-top: 20px;
  border-top: 1px solid #eef2f8;
}

.achievement {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.achievement-value {
  font-size: 18px;
  font-weight: 700;
  color: #1f4e99;
}

.achievement-value em {
  margin-left: 2px;
  font-size: 11px;
  font-style: normal;
  font-weight: 400;
  color: #8a94a6;
}

.achievement-label {
  margin-top: 4px;
  font-size: 12px;
  color: #8a94a6;
}

.profile-main {
  display: flex;
  flex-direction: column;
  gap: 20px;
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

.profile-form {
  max-width: 720px;
}

.security-list {
  display: flex;
  flex-direction: column;
}

.security-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  padding: 16px 4px;
  border-bottom: 1px dashed #eef2f8;
}

.security-item:last-child {
  border-bottom: none;
}

.security-info {
  display: flex;
  align-items: center;
  gap: 14px;
}

.security-info .iconfont {
  display: flex;
  align-items: center;
  justify-content: center;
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
  padding: 2px 10px;
  font-size: 12px;
  color: #12b886;
  background: #e6f8f1;
  border-radius: 10px;
}

@media (max-width: 1000px) {
  .profile-page {
    grid-template-columns: 1fr;
  }
}
</style>
