<script setup>
import { computed, nextTick, onBeforeUnmount, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import Sortable from 'sortablejs'

import BaseDataTable from '@/components/BaseDataTable.vue'
import ClassFormDrawer from './ClassFormDrawer.vue'
import { loadDepartmentOptions } from '@/api/department'
import { loadClassList, deleteClass, loadMajorOptions, saveClassSort } from '@/api/class'

// 拖拽排序需要完整的全局顺序，列表直接展示全部，不进行分页
const ALL_PAGE_SIZE = 10000

// ---------- 搜索条件 ----------
const searchForm = reactive({
  classNameFuzzy: '',
  classCodeFuzzy: '',
  departmentId: '',
  majorId: '',
  grade: '',
  status: ''
})

// 是否有搜索条件：有过滤时不提供拖拽排序（避免子集重排打乱全局顺序）
const hasQuery = computed(() => {
  const { classNameFuzzy, classCodeFuzzy, departmentId, majorId, grade, status } = searchForm
  const hasDepartment = departmentId !== '' && departmentId !== null && departmentId !== undefined
  const hasMajor = majorId !== '' && majorId !== null && majorId !== undefined
  const hasGrade = grade !== '' && grade !== null && grade !== undefined
  const hasStatus = status !== '' && status !== null && status !== undefined
  return Boolean(classNameFuzzy || classCodeFuzzy || hasDepartment || hasMajor || hasGrade || hasStatus)
})

// ---------- 搜索区展开状态 ----------
// 默认收起只显示"班级名称"，点击展开显示全部搜索条件
const expanded = ref(false)

function toggleExpand() {
  expanded.value = !expanded.value
}

// ---------- 下拉选项 ----------
const departmentOptions = ref([])
const majorOptions = ref([])

// ---------- 年级选项：当前年份向前 10 年 ----------
const currentYear = new Date().getFullYear()
const gradeOptions = computed(() => {
  const years = []
  for (let year = currentYear; year > currentYear - 10; year--) {
    years.push(String(year))
  }
  return years
})

// ---------- 列表数据（全部展示，无分页） ----------
const pageData = ref({ totalCount: 0, pageSize: ALL_PAGE_SIZE, pageNo: 1, pageTotal: 0, list: [] })
const loading = ref(false)

// ---------- 表格拖拽排序 ----------
const tableCardRef = ref(null)
let sortableInstance = null

function initSortable() {
  destroySortable()
  if (hasQuery.value) return
  const tbody = tableCardRef.value?.querySelector('.el-table__body-wrapper tbody')
  if (!tbody) return
  sortableInstance = Sortable.create(tbody, {
    handle: '.drag-handle',
    animation: 150,
    ghostClass: 'drag-ghost',
    onEnd: handleDragEnd
  })
}

function destroySortable() {
  sortableInstance?.destroy()
  sortableInstance = null
}

function setDragDisabled(disabled) {
  sortableInstance?.option('disabled', disabled)
}

async function handleDragEnd(evt) {
  const oldIndex = evt.oldIndex
  const newIndex = evt.newIndex
  if (oldIndex == null || newIndex == null || oldIndex === newIndex) return
  setDragDisabled(true)
  try {
    // 按拖拽后的位置重排本地数据，并把整个顺序提交后端（排序从 1 递增）
    const list = [...pageData.value.list]
    const [moved] = list.splice(oldIndex, 1)
    list.splice(newIndex, 0, moved)
    pageData.value.list = list
    await saveClassSort(list.map((item) => item.classId))
    ElMessage.success('排序已保存')
  } catch (e) {
    // 保存失败回到服务端顺序
    loadList()
  } finally {
    setDragDisabled(false)
  }
}

const columns = [
  { prop: 'drag', label: '排序', width: 60, align: 'center', slot: 'drag' },
  { prop: 'classCode', label: '班级编码', width: 120 },
  { prop: 'className', label: '班级名称', minWidth: 160 },
  { prop: 'departmentName', label: '所属院系', width: 150 },
  { prop: 'majorName', label: '所属专业', minWidth: 160 },
  { prop: 'grade', label: '年级', width: 90, align: 'center' },
  { prop: 'headTeacherName', label: '班主任', width: 110 },
  { prop: 'monitorName', label: '班长', width: 110 },
  { prop: 'status', label: '状态', width: 90, align: 'center', slot: 'status' },
  { prop: 'createTime', label: '创建时间', width: 170 },
  { prop: 'operation', label: '操作', width: 180, slot: 'operation', fixed: 'right' }
]

async function loadList() {
  loading.value = true
  try {
    pageData.value = await loadClassList({
      ...searchForm,
      pageNo: 1,
      pageSize: ALL_PAGE_SIZE
    })
  } finally {
    loading.value = false
    await nextTick()
    initSortable()
  }
}

function handleSearch() {
  loadList()
}

async function handleReset() {
  searchForm.classNameFuzzy = ''
  searchForm.classCodeFuzzy = ''
  searchForm.departmentId = ''
  searchForm.majorId = ''
  searchForm.grade = ''
  searchForm.status = ''
  // 院系清空后专业恢复为全量选项
  majorOptions.value = await loadMajorOptions()
  handleSearch()
}

// 切换院系时联动刷新专业下拉，并清空已选专业
async function handleDepartmentFilterChange() {
  searchForm.majorId = ''
  majorOptions.value = await loadMajorOptions(searchForm.departmentId)
  handleSearch()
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
    await ElMessageBox.confirm(`确定删除班级「${row.className}」吗？`, '删除确认', {
      type: 'warning',
      confirmButtonText: '确定',
      cancelButtonText: '取消'
    })
  } catch (e) {
    return
  }
  await deleteClass(row.classId)
  ElMessage.success('删除成功')
  loadList()
}

function handleDrawerSuccess() {
  drawerVisible.value = false
  loadList()
}

onMounted(async () => {
  const [departments, majors] = await Promise.all([loadDepartmentOptions(), loadMajorOptions()])
  departmentOptions.value = departments
  majorOptions.value = majors
  loadList()
})

onBeforeUnmount(() => {
  destroySortable()
})
</script>

<template>
  <div class="class-page">
    <!-- 搜索卡片（el-row / el-col 栅格布局） -->
    <div class="card search-card">
      <div class="search-bar">
        <el-form :model="searchForm" label-width="80px" class="search-form" @submit.prevent>
          <el-row :gutter="16">
            <el-col :span="6">
              <el-form-item label="班级名称">
                <el-input
                  v-model="searchForm.classNameFuzzy"
                  placeholder="请输入班级名称"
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
                  @change="handleDepartmentFilterChange"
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
              <el-form-item label="班级编码">
                <el-input
                  v-model="searchForm.classCodeFuzzy"
                  placeholder="请输入班级编码"
                  clearable
                  @keyup.enter="handleSearch"
                  @clear="handleSearch"
                />
              </el-form-item>
            </el-col>
            <el-col v-show="expanded" :span="6">
              <el-form-item label="年级">
                <el-select
                  v-model="searchForm.grade"
                  placeholder="全部"
                  clearable
                  filterable
                  @change="handleSearch"
                >
                  <el-option v-for="year in gradeOptions" :key="year" :label="`${year}级`" :value="year" />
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
          <el-icon><Plus /></el-icon>新增班级
        </el-button>
      </div>
    </div>

    <!-- 表格卡片（全部展示，无分页） -->
    <div class="card table-card" ref="tableCardRef">
      <BaseDataTable
        :columns="columns"
        :data="pageData"
        :loading="loading"
        :selection="false"
        :show-pagination="false"
        row-key="classId"
      >
        <template #drag>
          <span
            class="iconfont icon-drag_sort-copy drag-handle"
            :class="{ 'is-disabled': hasQuery }"
            :title="hasQuery ? '请清空搜索条件后再拖拽排序' : '拖拽排序'"
          />
        </template>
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
    <ClassFormDrawer
      v-model="drawerVisible"
      :mode="drawerMode"
      :row="currentRow"
      @success="handleDrawerSuccess"
    />
  </div>
</template>

<style scoped lang="scss">
.class-page {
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

  .drag-handle {
    font-size: 18px;
    cursor: grab;
    color: var(--color-text-regular);

    &:hover {
      color: var(--color-primary);
    }

    &.is-disabled {
      cursor: not-allowed;
      opacity: 0.35;

      &:hover {
        color: var(--color-text-regular);
      }
    }
  }

  :deep(.drag-ghost) {
    opacity: 0.6;
  }
}
</style>
