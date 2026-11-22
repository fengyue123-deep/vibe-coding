<script setup>
import { computed, reactive, ref, watch } from 'vue'
import { ElMessage } from 'element-plus'

import BaseDialog from '@/components/BaseDialog.vue'
import { addMenu, updateMenu } from '@/api/permission'

const props = defineProps({
  // 显示开关
  modelValue: {
    type: Boolean,
    default: false
  },
  // 模式：create / edit / view
  mode: {
    type: String,
    default: 'create'
  },
  // 编辑 / 查看时的行数据
  row: {
    type: Object,
    default: null
  },
  // 完整菜单树（用于上级菜单下拉）
  menuTree: {
    type: Array,
    default: () => []
  }
})

const emit = defineEmits(['update:modelValue', 'success'])

const dialogVisible = computed({
  get: () => props.modelValue,
  set: (val) => emit('update:modelValue', val)
})

const isView = computed(() => props.mode === 'view')
const isCreate = computed(() => props.mode === 'create')

const dialogTitle = computed(() => {
  if (props.mode === 'edit') return '编辑菜单'
  if (props.mode === 'view') return '菜单详情'
  return '新增菜单'
})

const formRef = ref(null)
const saving = ref(false)

const form = reactive({
  parentId: 0,
  menuName: '',
  path: '',
  permissionCode: '',
  sort: 0,
  status: 1
})

const rules = {
  parentId: [{ required: true, message: '请选择上级菜单', trigger: 'change' }],
  menuName: [{ required: true, message: '请输入菜单名称', trigger: 'blur' }]
}

const treeSelectProps = {
  label: 'menuName',
  value: 'menuId',
  children: 'children'
}

// 编辑时需排除「自身及其后代」，避免把菜单挂到自己的子树下形成环
function buildParentOptions(nodes, excludeId) {
  if (!Array.isArray(nodes)) return []
  const result = []
  for (const node of nodes) {
    if (excludeId != null && node.menuId === excludeId) {
      continue
    }
    const children = buildParentOptions(node.children, excludeId)
    const option = { menuId: node.menuId, menuName: node.menuName }
    if (children.length) {
      option.children = children
    }
    result.push(option)
  }
  return result
}

const parentOptions = computed(() => {
  const excludeId = isCreate.value ? null : props.row?.menuId
  return [{ menuId: 0, menuName: '顶级菜单', children: buildParentOptions(props.menuTree, excludeId) }]
})

function resetForm() {
  Object.assign(form, {
    parentId: 0,
    menuName: '',
    path: '',
    permissionCode: '',
    sort: 0,
    status: 1
  })
}

watch(
  () => props.modelValue,
  (visible) => {
    if (!visible) return
    resetForm()
    formRef.value?.clearValidate()
    if (props.mode !== 'create' && props.row) {
      Object.assign(form, {
        parentId: props.row.parentId == null ? 0 : props.row.parentId,
        menuName: props.row.menuName || '',
        path: props.row.path || '',
        permissionCode: props.row.permissionCode || '',
        sort: props.row.sort == null ? 0 : props.row.sort,
        status: props.row.status == null ? 1 : props.row.status
      })
    }
    formRef.value?.clearValidate()
  }
)

async function handleSubmit() {
  try {
    await formRef.value.validate()
  } catch (e) {
    return
  }
  saving.value = true
  try {
    const payload = {
      parentId: form.parentId,
      menuName: form.menuName.trim(),
      path: form.path.trim(),
      permissionCode: form.permissionCode.trim(),
      sort: form.sort,
      status: form.status
    }
    if (isCreate.value) {
      await addMenu(payload)
      ElMessage.success('新增成功')
    } else {
      await updateMenu({ ...payload, menuId: props.row.menuId })
      ElMessage.success('修改成功')
    }
    emit('success')
  } finally {
    saving.value = false
  }
}
</script>

<template>
  <BaseDialog v-model="dialogVisible" :title="dialogTitle" width="620px" :show-cancel="!isView">
    <el-form ref="formRef" :model="form" :rules="rules" label-width="96px" :disabled="isView">
      <el-form-item label="上级菜单" prop="parentId">
        <el-tree-select
          v-model="form.parentId"
          :data="parentOptions"
          :props="treeSelectProps"
          node-key="menuId"
          check-strictly
          default-expand-all
          placeholder="请选择上级菜单"
        />
      </el-form-item>
      <el-form-item label="菜单名称" prop="menuName">
        <el-input v-model="form.menuName" maxlength="50" placeholder="请输入菜单名称" />
      </el-form-item>
      <el-form-item label="路由路径" prop="path">
        <el-input v-model="form.path" maxlength="200" placeholder="前端路由路径，目录可留空" />
      </el-form-item>
      <el-form-item label="权限编码" prop="permissionCode">
        <el-input v-model="form.permissionCode" maxlength="100" placeholder="后端权限注解对应的编码" />
      </el-form-item>
      <el-form-item label="排序" prop="sort">
        <el-input-number v-model="form.sort" :min="0" :max="9999" controls-position="right" />
      </el-form-item>
      <el-form-item label="状态" prop="status">
        <el-radio-group v-model="form.status">
          <el-radio :value="1">启用</el-radio>
          <el-radio :value="0">停用</el-radio>
        </el-radio-group>
      </el-form-item>
    </el-form>

    <template v-if="!isView" #footer>
      <el-button type="primary" :loading="saving" @click="handleSubmit">保 存</el-button>
    </template>
  </BaseDialog>
</template>

<style scoped lang="scss">
:deep(.el-tree-select) {
  width: 100%;
}

:deep(.el-input-number) {
  width: 160px;
}
</style>
