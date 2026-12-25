<script setup>
import { computed, reactive, ref, watch } from 'vue'
import { ElMessage } from 'element-plus'

import { updateAdminProfile } from '@/api/profile'

const props = defineProps({
  // 显示开关
  modelValue: {
    type: Boolean,
    default: false
  },
  // 当前资料（用于回填姓名 / 性别 / 邮箱，避免覆盖其他字段）
  profile: {
    type: Object,
    default: () => ({})
  }
})

const emit = defineEmits(['update:modelValue', 'success'])

const visible = computed({
  get: () => props.modelValue,
  set: (val) => emit('update:modelValue', val)
})

const formRef = ref(null)
const saving = ref(false)

const form = reactive({
  phone: ''
})

const rules = {
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }
  ]
}

watch(visible, (val) => {
  if (val) {
    form.phone = props.profile.phone || ''
    formRef.value?.clearValidate()
  }
})

async function handleSubmit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) {
    return
  }
  if (!props.profile.realName) {
    ElMessage.error('个人资料尚未加载完成，请稍后重试')
    return
  }
  const phone = form.phone.trim()
  if (phone === (props.profile.phone || '')) {
    ElMessage.info('手机号未发生变化')
    return
  }
  saving.value = true
  try {
    await updateAdminProfile({
      realName: props.profile.realName,
      gender: props.profile.gender ?? 0,
      phone,
      email: props.profile.email || ''
    })
    ElMessage.success('手机号已更新')
    visible.value = false
    emit('success', phone)
  } catch (e) {
    // 接口错误由请求拦截器统一提示
  } finally {
    saving.value = false
  }
}
</script>

<template>
  <el-dialog
    v-model="visible"
    title="更换绑定手机"
    width="440px"
    append-to-body
    :close-on-click-modal="false"
  >
    <el-form ref="formRef" :model="form" :rules="rules" label-width="86px" @submit.prevent>
      <el-form-item label="当前手机">
        <el-input :model-value="profile.phone || '未绑定'" disabled />
      </el-form-item>
      <el-form-item label="新手机号" prop="phone">
        <el-input
          v-model.trim="form.phone"
          maxlength="11"
          placeholder="请输入新的手机号"
          @keyup.enter="handleSubmit"
        />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="visible = false">取消</el-button>
      <el-button type="primary" :loading="saving" @click="handleSubmit">确定更换</el-button>
    </template>
  </el-dialog>
</template>
