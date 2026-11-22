<script setup>
import { computed, nextTick, onMounted, reactive, ref, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'

import BaseDataTable from '@/components/BaseDataTable.vue'
import MenuFormDialog from './MenuFormDialog.vue'
import {
  loadMenuTree,
  deleteMenu,
  loadRoleMenuIds,
  saveRoleMenu
} from '@/api/permission'

const activeTab = ref('menu')

// ---------- 菜单管理 ----------
const menuTree = ref([])
const menuLoading = ref(false)

const searchForm = reactive({
  menuNameFuzzy: '',
  status: ''
})
const appliedSearch = ref({ menuNameFuzzy: '', status: '' })

const columns = [
  { prop: 'menuName', label: '菜单名称', minWidth: 220, align: 'left', slot: 'menuName' },
  { prop: 'path', label: '路由路径', minWidth: 220, align: 'left', slot: 'path' },
  { prop: 'permissionCode', label: '权限编码', minWidth: 180, align: 'left', slot: 'permissionCode' },
  { prop: 'sort', label: '排序', width: 80, align: 'center' },
  { prop: 'status', label: '状态', width: 100, align: 'center', slot: 'status' },
  { prop: 'operation', label: '操作', width: 180, align: 'center', slot: 'operation', fixed: 'right' }
]

// 按名称 / 状态过滤树，命中节点或存在命中子节点时保留（保留链路）
function filterTree(nodes, keyword, status) {
  if (!Array.isArray(nodes)) return []
  const result = []
  for (const node of nodes) {
    const children = filterTree(node.children, keyword, status)
    const nameMatch = !keyword || (node.menuName || '').includes(keyword)
    const statusMatch = status == null || status === '' || node.status === status
    if ((nameMatch && statusMatch) || children.length) {
      const copy = { ...node }
      if (children.length) {
        copy.children = children
      } else {
        delete copy.children
      }
      result.push(copy)
    }
  }
  return result
}

const displayTree = computed(() => {
  const { menuNameFuzzy, status } = appliedSearch.value
  return filterTree(menuTree.value, menuNameFuzzy, status)
})

const tableData = computed(() => ({
  totalCount: displayTree.value.length,
  pageSize: 0,
  pageNo: 1,
  pageTotal: 1,
  list: displayTree.value
}))

async function loadTree() {
  menuLoading.value = true
  try {
    menuTree.value = await loadMenuTree()
  } finally {
    menuLoading.value = false
  }
}

function handleSearch() {
  appliedSearch.value = {
    menuNameFuzzy: searchForm.menuNameFuzzy.trim(),
    status: searchForm.status
  }
}

function handleReset() {
  searchForm.menuNameFuzzy = ''
  searchForm.status = ''
  handleSearch()
}

// ---------- 菜单弹窗 ----------
const dialogVisible = ref(false)
const dialogMode = ref('create')
const currentRow = ref(null)

function handleAdd() {
  dialogMode.value = 'create'
  currentRow.value = null
  dialogVisible.value = true
}

function handleView(row) {
  dialogMode.value = 'view'
  currentRow.value = row
  dialogVisible.value = true
}

function handleEdit(row) {
  dialogMode.value = 'edit'
  currentRow.value = row
  dialogVisible.value = true
}

async function handleDelete(row) {
  try {
    await ElMessageBox.confirm('确定删除该菜单吗？删除后其角色授权也会一并清理。', '删除确认', {
      type: 'warning',
      confirmButtonText: '确定',
      cancelButtonText: '取消'
    })
  } catch (e) {
    return
  }
  await deleteMenu(row.menuId)
  ElMessage.success('删除成功')
  await loadTree()
  if (activeTab.value === 'role') {
    await loadRoleGrant()
  }
}

async function handleDialogSuccess() {
  dialogVisible.value = false
  await loadTree()
}

// ---------- 角色权限 ----------
const roleType = ref(1)
const roleTreeRef = ref(null)
const roleLoading = ref(false)
const roleSaving = ref(false)

const roleOptions = [
  { value: 1, label: '管理员' },
  { value: 2, label: '教师' }
]

const roleTreeProps = {
  label: 'menuName',
  children: 'children'
}

async function loadRoleGrant() {
  roleLoading.value = true
  try {
    const menuIds = await loadRoleMenuIds(roleType.value)
    await nextTick()
    roleTreeRef.value?.setCheckedKeys(menuIds)
  } finally {
    roleLoading.value = false
  }
}

async function handleSaveRole() {
  const menuIds = roleTreeRef.value?.getCheckedKeys() || []
  roleSaving.value = true
  try {
    await saveRoleMenu(roleType.value, menuIds)
    ElMessage.success('授权已保存')
    await loadRoleGrant()
  } finally {
    roleSaving.value = false
  }
}

watch(roleType, () => {
  loadRoleGrant()
})

watch(activeTab, (val) => {
  if (val === 'role') {
    loadRoleGrant()
  }
})

onMounted(async () => {
  await loadTree()
})
</script>

<template>
  <div class="permission-page">
    <div class="toolbar card">
      <el-radio-group v-model="activeTab">
        <el-radio-button value="menu">菜单管理</el-radio-button>
        <el-radio-button value="role">角色权限</el-radio-button>
      </el-radio-group>
    </div>

    <!-- 菜单管理 -->
    <div v-if="activeTab === 'menu'" class="page-main">
      <div class="card search-card">
        <div class="search-bar">
          <el-form :model="searchForm" label-width="80px" class="search-form" @submit.prevent>
            <el-row :gutter="16">
              <el-col :span="8">
                <el-form-item label="菜单名称">
                  <el-input
                    v-model="searchForm.menuNameFuzzy"
                    placeholder="请输入菜单名称"
                    clearable
                    @keyup.enter="handleSearch"
                    @clear="handleSearch"
                  />
                </el-form-item>
              </el-col>
              <el-col :span="8">
                <el-form-item label="状态">
                  <el-select
                    v-model="searchForm.status"
                    placeholder="全部"
                    clearable
                    filterable
                    @change="handleSearch"
                  >
                    <el-option label="启用" :value="1" />
                    <el-option label="停用" :value="0" />
                  </el-select>
                </el-form-item>
              </el-col>
              <el-col :span="8">
                <div class="search-actions">
                  <el-button type="primary" @click="handleSearch">
                    <el-icon><Search /></el-icon>查询
                  </el-button>
                  <el-button @click="handleReset">
                    <el-icon><RefreshLeft /></el-icon>重置
                  </el-button>
                </div>
              </el-col>
            </el-row>
          </el-form>
          <el-button type="primary" class="add-btn" @click="handleAdd">
            <el-icon><Plus /></el-icon>新增菜单
          </el-button>
        </div>
      </div>

      <div class="card table-card">
        <BaseDataTable
          :columns="columns"
          :data="tableData"
          :loading="menuLoading"
          :selection="false"
          :show-pagination="false"
          row-key="menuId"
          :tree-props="{ children: 'children' }"
          default-expand-all
        >
          <template #menuName="{ row }">
            <span class="menu-name">{{ row.menuName }}</span>
          </template>
          <template #path="{ row }">
            <span :class="{ muted: !row.path }">{{ row.path || '-' }}</span>
          </template>
          <template #permissionCode="{ row }">
            <span :class="{ muted: !row.permissionCode }">{{ row.permissionCode || '-' }}</span>
          </template>
          <template #status="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'" effect="plain" size="small">
              {{ row.status === 1 ? '启用' : '停用' }}
            </el-tag>
          </template>
          <template #operation="{ row }">
            <div class="operation-cell">
              <el-button link type="primary" @click="handleView(row)">查看</el-button>
              <el-button link type="primary" @click="handleEdit(row)">编辑</el-button>
              <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
            </div>
          </template>
        </BaseDataTable>
      </div>
    </div>

    <!-- 角色权限 -->
    <div v-else-if="activeTab === 'role'" class="page-main">
      <div class="card role-card">
        <div class="role-header">
          <el-radio-group v-model="roleType">
            <el-radio-button v-for="item in roleOptions" :key="item.value" :value="item.value">
              {{ item.label }}
            </el-radio-button>
          </el-radio-group>
          <div class="role-actions">
            <el-button @click="loadRoleGrant">重新加载</el-button>
            <el-button type="primary" :loading="roleSaving" @click="handleSaveRole">保存授权</el-button>
          </div>
        </div>
        <div v-loading="roleLoading" class="role-tree">
          <el-tree
            ref="roleTreeRef"
            :data="menuTree"
            :props="roleTreeProps"
            node-key="menuId"
            show-checkbox
            check-strictly
            default-expand-all
            empty-text="暂无菜单"
          />
        </div>
      </div>
    </div>

    <MenuFormDialog
      v-model="dialogVisible"
      :mode="dialogMode"
      :row="currentRow"
      :menu-tree="menuTree"
      @success="handleDialogSuccess"
    />
  </div>
</template>

<style scoped lang="scss">
.permission-page {
  display: flex;
  flex-direction: column;
  height: 100%;
  gap: 16px;

  .card {
    background: var(--color-white);
    border-radius: var(--radius-base);
    box-shadow: var(--shadow-base);
    padding: 16px;
  }

  .toolbar {
    flex-shrink: 0;
  }

  .page-main {
    display: flex;
    flex-direction: column;
    flex: 1;
    min-height: 0;
    gap: 16px;
  }

  .search-card {
    flex-shrink: 0;

    .search-bar {
      display: flex;
      align-items: flex-start;
      flex-wrap: wrap;
      gap: 12px;

      .search-form {
        flex: 1;
        min-width: 0;

        :deep(.el-row) {
          row-gap: 12px;
        }

        :deep(.el-form-item) {
          margin-bottom: 0;
          width: 100%;
        }

        :deep(.el-input),
        :deep(.el-select) {
          width: 100%;
        }
      }

      .search-actions {
        display: flex;
        align-items: center;
        justify-content: flex-end;
        flex-wrap: wrap;
        row-gap: 8px;
      }

      .add-btn {
        margin-left: auto;
        flex-shrink: 0;
      }
    }
  }

  .table-card {
    display: flex;
    flex-direction: column;
    flex: 1;
    min-height: 0;
    overflow: hidden;

    :deep(.el-table .cell) {
      padding: 0 8px;
    }

    :deep(.el-table__body tr.el-table__row) {
      height: 48px;
    }
  }

  .menu-name {
    font-weight: 600;
    color: var(--color-text-main);
  }

  .muted {
    color: var(--color-text-placeholder);
  }

  .operation-cell {
    display: inline-flex;
    align-items: center;
    justify-content: center;
    gap: 2px;
    white-space: nowrap;
    overflow: hidden;

    :deep(.el-button) {
      margin-left: 0;
      padding: 2px 6px;
      height: 24px;
      font-size: 13px;
      border-radius: 4px;
      transition: background-color 0.2s;

      &:hover {
        background-color: var(--el-fill-color-light);
      }
    }
  }

  .role-card {
    display: flex;
    flex-direction: column;
    flex: 1;
    min-height: 0;

    .role-header {
      display: flex;
      align-items: center;
      justify-content: space-between;
      flex-wrap: wrap;
      gap: 12px;
      padding-bottom: 12px;
      border-bottom: 1px solid var(--el-border-color-lighter);
    }

    .role-actions {
      display: flex;
      align-items: center;
      gap: 8px;
    }

    .role-tree {
      flex: 1;
      min-height: 0;
      overflow: auto;
      padding-top: 12px;
    }
  }
}
</style>
