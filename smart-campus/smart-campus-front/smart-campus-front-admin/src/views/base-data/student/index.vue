<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'

import BaseDataTable from '@/components/BaseDataTable.vue'
import StudentFormDrawer from './StudentFormDrawer.vue'
import { loadStudentList, deleteStudent } from '@/api/student'
import { loadClassOptions, loadMajorOptions } from '@/api/class'
import { loadDepartmentOptions } from '@/api/department'

// ---------- 搜索条件 ----------
const searchForm = reactive({
  realNameFuzzy: '',
  studentNoFuzzy: '',
  departmentId: '',
  majorId: '',
  classId: '',
  status: ''
})

// ---------- 搜索区展开状态 ----------
const expanded = ref(false)

function toggleExpand() {
  expanded.value = !expanded.value
}

// ---------- 下拉选项 ----------
const departmentOptions = ref([])
const majorOptions = ref([])
const classOptions = ref([])

// 切换院系时清空专业并联动刷新专业下拉
async function handleDepartmentChange() {
  searchForm.majorId = ''
  majorOptions.value = await loadMajorOptions(searchForm.departmentId || undefined)
  handleSearch()
}

// ---------- 列表数据 ----------
const pageData = ref({ totalCount: 0, pageSize: 15, pageNo: 1, pageTotal: 0, list: [] })
const pageNo = ref(1)
const pageSize = ref(15)
const loading = ref(false)

const columns = [
  { prop: 'studentNo', label: '学号', width: 130 },
  { prop: 'realName', label: '姓名', width: 100 },
  {
    prop: 'gender',
    label: '性别',
    width: 80,
    align: 'center',
    formatter: (row) => (row.gender === 1 ? '男' : row.gender === 2 ? '女' : '未知')
  },
  { prop: 'departmentName', label: '所属院系', minWidth: 150 },
  { prop: 'majorName', label: '所属专业', minWidth: 150 },
  { prop: 'className', label: '所属班级', minWidth: 160 },
  { prop: 'admissionYear', label: '入学年份', width: 100, align: 'center' },
  { prop: 'phone', label: '手机号', width: 130 },
  { prop: 'status', label: '状态', width: 90, align: 'center', slot: 'status' },
  { prop: 'createTime', label: '创建时间', width: 170 },
  { prop: 'operation', label: '操作', width: 180, slot: 'operation', fixed: 'right' }
]

async function loadList() {
  loading.value = true
  try {
    pageData.value = await loadStudentList({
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

async function handleReset() {
  searchForm.realNameFuzzy = ''
  searchForm.studentNoFuzzy = ''
  searchForm.departmentId = ''
  searchForm.majorId = ''
  searchForm.classId = ''
  searchForm.status = ''
  majorOptions.value = await loadMajorOptions()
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
    await ElMessageBox.confirm(`确定删除学生「${row.realName}」吗？`, '删除确认', {
      type: 'warning',
      confirmButtonText: '确定',
      cancelButtonText: '取消'
    })
  } catch (e) {
    return
  }
  await deleteStudent(row.userId)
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
  const [departments, majors, classes] = await Promise.all([
    loadDepartmentOptions(),
    loadMajorOptions(),
    loadClassOptions()
  ])
  departmentOptions.value = departments
  majorOptions.value = majors
  classOptions.value = classes
  loadList()
})
</script>

<template>
  <div class="student-page">
    <!-- 搜索卡片（el-row / el-col 栅格布局） -->
    <div class="card search-card">
      <div class="search-bar">
        <el-form :model="searchForm" label-width="80px" class="search-form" @submit.prevent>
          <el-row :gutter="16">
            <el-col :span="6">
              <el-form-item label="学生姓名">
                <el-input
                  v-model="searchForm.realNameFuzzy"
                  placeholder="请输入学生姓名"
                  clearable
                  @keyup.enter="handleSearch"
                  @clear="handleSearch"
                />
              </el-form-item>
            </el-col>
            <el-col v-show="expanded" :span="6">
              <el-form-item label="学号">
                <el-input
                  v-model="searchForm.studentNoFuzzy"
                  placeholder="请输入学号"
                  clearable
                  @keyup.enter="handleSearch"
                  @clear="handleSearch"
                />
              </el-form-item>
            </el-col>
            <el-col v-show="expanded" :span="6">
              <el-form-item label="所属院系">
                <el-select
                  v-model="searchForm.departmentId"
                  placeholder="全部"
                  clearable
                  filterable
                  @change="handleDepartmentChange"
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
            <el-col :span="6" :offset="expanded ? 0 : 12">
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
              <el-form-item label="所属专业">
                <el-select
                  v-model="searchForm.majorId"
                  placeholder="全部"
                  clearable
                  filterable
                  @change="handleSearch"
                >
                  <el-option
                    v-for="item in majorOptions"
                    :key="item.id"
                    :label="item.name"
                    :value="item.id"
                  />
                </el-select>
              </el-form-item>
            </el-col>
            <el-col v-show="expanded" :span="6">
              <el-form-item label="所属班级">
                <el-select
                  v-model="searchForm.classId"
                  placeholder="全部"
                  clearable
                  filterable
                  @change="handleSearch"
                >
                  <el-option
                    v-for="item in classOptions"
                    :key="item.id"
                    :label="item.name"
                    :value="item.id"
                  />
                </el-select>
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
          <el-icon><Plus /></el-icon>新增学生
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
    <StudentFormDrawer
      v-model="drawerVisible"
      :mode="drawerMode"
      :row="currentRow"
      @success="handleDrawerSuccess"
    />
  </div>
</template>

<style scoped lang="scss">
.student-page {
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
