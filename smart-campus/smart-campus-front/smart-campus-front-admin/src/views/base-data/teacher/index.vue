<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'

import BaseDataTable from '@/components/BaseDataTable.vue'
import TeacherFormDrawer from './TeacherFormDrawer.vue'
import { loadTeacherList, deleteTeacher } from '@/api/teacher'
import { loadDepartmentOptions } from '@/api/department'

// ---------- 搜索条件 ----------
const searchForm = reactive({
  realNameFuzzy: '',
  teacherNoFuzzy: '',
  departmentId: '',
  titleFuzzy: '',
  status: ''
})

// ---------- 搜索区展开状态 ----------
const expanded = ref(false)

function toggleExpand() {
  expanded.value = !expanded.value
}

// ---------- 院系下拉选项 ----------
const departmentOptions = ref([])

// ---------- 列表数据 ----------
const pageData = ref({ totalCount: 0, pageSize: 15, pageNo: 1, pageTotal: 0, list: [] })
const pageNo = ref(1)
const pageSize = ref(15)
const loading = ref(false)

const columns = [
  { prop: 'teacherNo', label: '工号', width: 130 },
  { prop: 'realName', label: '姓名', width: 100 },
  {
    prop: 'gender',
    label: '性别',
    width: 80,
    align: 'center',
    formatter: (row) => (row.gender === 1 ? '男' : row.gender === 2 ? '女' : '未知')
  },
  { prop: 'departmentNames', label: '所属院系', minWidth: 180 },
  { prop: 'title', label: '职称', width: 110 },
  { prop: 'classNames', label: '带班班级', minWidth: 180 },
  { prop: 'phone', label: '手机号', width: 130 },
  { prop: 'status', label: '状态', width: 90, align: 'center', slot: 'status' },
  { prop: 'createTime', label: '创建时间', width: 170 },
  { prop: 'operation', label: '操作', width: 180, slot: 'operation', fixed: 'right' }
]

async function loadList() {
  loading.value = true
  try {
    pageData.value = await loadTeacherList({
      ...searchForm,
      pageNo: pageNo.value,
      pageSize: pageSize.value
    })
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  pageNo.value = 1
  loadList()
}

function handleReset() {
  searchForm.realNameFuzzy = ''
  searchForm.teacherNoFuzzy = ''
  searchForm.departmentId = ''
  searchForm.titleFuzzy = ''
  searchForm.status = ''
  handleSearch()
}

function handlePageChange({ pageNo: no, pageSize: size }) {
  pageNo.value = no
  pageSize.value = size
  loadList()
}

// ---------- 抽屉状态 ----------
const drawerVisible = ref(false)
const drawerMode = ref('create')
const currentRow = ref(null)

function handleAdd() {
  drawerMode.value = 'create'
  currentRow.value = null
  drawerVisible.value = true
}

function handleView(row) {
  drawerMode.value = 'view'
  currentRow.value = row
  drawerVisible.value = true
}

function handleEdit(row) {
  drawerMode.value = 'edit'
  currentRow.value = row
  drawerVisible.value = true
}

async function handleDelete(row) {
  try {
    await ElMessageBox.confirm(`确定删除教师「${row.realName}」吗？`, '删除确认', {
      type: 'warning',
      confirmButtonText: '确定',
      cancelButtonText: '取消'
    })
  } catch (e) {
    return
  }
  await deleteTeacher(row.userId)
  ElMessage.success('删除成功')
  if (pageData.value.list.length === 1 && pageNo.value > 1) {
    pageNo.value -= 1
  }
  loadList()
}

function handleDrawerSuccess() {
  drawerVisible.value = false
  loadList()
}

onMounted(async () => {
  departmentOptions.value = await loadDepartmentOptions()
  loadList()
})
</script>

<template>
  <div class="teacher-page">
    <!-- 搜索卡片（el-row / el-col 栅格布局） -->
    <div class="card search-card">
      <div class="search-bar">
        <el-form :model="searchForm" label-width="80px" class="search-form" @submit.prevent>
          <el-row :gutter="16">
            <el-col :span="6">
              <el-form-item label="教师姓名">
                <el-input
                  v-model="searchForm.realNameFuzzy"
                  placeholder="请输入教师姓名"
                  clearable
                  @keyup.enter="handleSearch"
                  @clear="handleSearch"
                />
              </el-form-item>
            </el-col>
            <el-col :span="6">
              <el-form-item label="工号">
                <el-input
                  v-model="searchForm.teacherNoFuzzy"
                  placeholder="请输入工号"
                  clearable
                  @keyup.enter="handleSearch"
                  @clear="handleSearch"
                />
              </el-form-item>
            </el-col>
            <el-col :span="6">
              <el-form-item label="所属院系">
                <el-select
                  v-model="searchForm.departmentId"
                  placeholder="全部"
                  clearable
                  filterable
                  @change="handleSearch"
                >
                  <el-option
                    v-for="item in departmentOptions"
                    :key="item.departmentId"
                    :label="item.departmentName"
                    :value="item.departmentId"
                  />
                </el-select>
              </el-form-item>
            </el-col>
            <el-col :span="6">
              <div class="search-actions">
                <el-button class="expand-btn" @click="toggleExpand">
                  {{ expanded ? '收起' : '展开' }}
                  <el-icon>
                    <ArrowDown v-if="!expanded" />
                    <ArrowUp v-else />
                  </el-icon>
                </el-button>
                <el-button type="primary" @click="handleSearch">
                  <el-icon><Search /></el-icon>查询
                </el-button>
                <el-button @click="handleReset">
                  <el-icon><RefreshLeft /></el-icon>重置
                </el-button>
              </div>
            </el-col>
            <el-col v-show="expanded" :span="6">
              <el-form-item label="职称">
                <el-input
                  v-model="searchForm.titleFuzzy"
                  placeholder="请输入职称"
                  clearable
                  @keyup.enter="handleSearch"
                  @clear="handleSearch"
                />
              </el-form-item>
            </el-col>
            <el-col v-show="expanded" :span="6">
              <el-form-item label="状态">
                <el-select
                  v-model="searchForm.status"
                  placeholder="全部"
                  clearable
                  filterable
                  @change="handleSearch"
                >
                  <el-option label="启用" :value="1" />
                  <el-option label="禁用" :value="0" />
                </el-select>
              </el-form-item>
            </el-col>
          </el-row>
        </el-form>
        <el-button type="primary" class="add-btn" @click="handleAdd">
          <el-icon><Plus /></el-icon>新增教师
        </el-button>
      </div>
    </div>

    <!-- 表格卡片（分页） -->
    <div class="card table-card">
      <BaseDataTable
        :columns="columns"
        :data="pageData"
        :loading="loading"
        :selection="false"
        row-key="userId"
        @page-change="handlePageChange"
      >
        <template #status="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'danger'" effect="light">
            {{ row.status === 1 ? '启用' : '禁用' }}
          </el-tag>
        </template>
        <template #operation="{ row }">
          <el-button link type="primary" @click="handleView(row)">查看</el-button>
          <el-button link type="primary" @click="handleEdit(row)">编辑</el-button>
          <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
        </template>
      </BaseDataTable>
    </div>

    <!-- 表单抽屉 -->
    <TeacherFormDrawer
      v-model="drawerVisible"
      :mode="drawerMode"
      :row="currentRow"
      @success="handleDrawerSuccess"
    />
  </div>
</template>

<style scoped lang="scss">
.teacher-page {
  display: flex;
  flex-direction: column;
  gap: 16px;
  height: 100%;

  .card {
    background: var(--color-white);
    border-radius: var(--radius-base);
    box-shadow: var(--shadow-base);
    padding: 16px;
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
  }
}
</style>
