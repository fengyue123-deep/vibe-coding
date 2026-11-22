<script setup>
import { computed, nextTick, onBeforeUnmount, onMounted, ref, watch } from 'vue'

/**
 * 管理后台标准数据表格组件
 * 封装 el-table + el-pagination，内置多选、插槽、行内滚动、动态高度。
 *
 * 用法示例：
 * <BaseDataTable
 *   :columns="columns"
 *   :data="pageData"
 *   :loading="loading"
 *   @page-change="handlePageChange"
 *   @selection-change="handleSelectionChange"
 * >
 *   <template #status="{ row }">
 *     <el-tag>{{ row.status }}</el-tag>
 *   </template>
 * </BaseDataTable>
 *
 * columns 每项：{ prop, label, width, minWidth, align, headerAlign, fixed, sortable, showOverflowTooltip, slot, formatter }
 * - prop：字段 key；label：列标题；width / minWidth：列宽
 * - slot：插槽名，页面通过同名插槽自定义单元格内容
 * - formatter(row, column, cellValue, index)：格式化文本
 *
 * 注意：页面根节点需为 height: 100%，表格会自动撑满可见区域，高度随容器动态计算。
 */
const props = defineProps({
  // 列配置
  columns: {
    type: Array,
    default: () => []
  },
  // 分页数据源：{ totalCount, pageSize, pageNo, pageTotal, list }
  data: {
    type: Object,
    default: () => ({
      totalCount: 0,
      pageSize: 15,
      pageNo: 1,
      pageTotal: 0,
      list: []
    })
  },
  loading: {
    type: Boolean,
    default: false
  },
  // 表格外边框，默认无边框
  border: {
    type: Boolean,
    default: false
  },
  // 是否显示多选列
  selection: {
    type: Boolean,
    default: true
  },
  // 唯一主键字段；填写后支持跨页保留选中
  rowKey: {
    type: String,
    default: ''
  },
  // 是否显示分页
  showPagination: {
    type: Boolean,
    default: true
  },
  pageSizes: {
    type: Array,
    default: () => [15, 20, 30, 50, 100]
  },
  pagerCount: {
    type: Number,
    default: 7
  },
  // 树形表格配置：{ children: 'children', hasChildren: 'hasChildren' }，配置后 rowKey 必填
  treeProps: {
    type: Object,
    default: null
  },
  // 树形表格默认展开全部节点
  defaultExpandAll: {
    type: Boolean,
    default: false
  }
})

const emit = defineEmits(['page-change', 'selection-change'])

const tableRef = ref(null)
const rootRef = ref(null)
const paginationRef = ref(null)

const tableList = computed(() => (Array.isArray(props.data?.list) ? props.data.list : []))
const totalCount = computed(() => props.data?.totalCount ?? 0)

// ---------- 动态计算表格高度：撑满可见区域 ----------
const tableHeight = ref(0)

function calcTableHeight() {
  const rootEl = rootRef.value
  if (!rootEl) return
  const paginationEl = paginationRef.value
  const paginationHeight = paginationEl ? paginationEl.offsetHeight : 0
  tableHeight.value = Math.max(rootEl.clientHeight - paginationHeight, 0)
}

let resizeObserver = null

onMounted(() => {
  calcTableHeight()
  resizeObserver = new ResizeObserver(() => calcTableHeight())
  if (rootRef.value) {
    resizeObserver.observe(rootRef.value)
  }
})

onBeforeUnmount(() => {
  resizeObserver?.disconnect()
  resizeObserver = null
})

// 分页出现 / 消失时（totalCount 变化）重新计算高度
watch(totalCount, async () => {
  await nextTick()
  calcTableHeight()
})

// ---------- 分页状态 ----------
const currentPage = ref(props.data?.pageNo || 1)
const pageSize = ref(props.data?.pageSize || 15)

watch(
  () => props.data?.pageNo,
  (val) => {
    currentPage.value = val || 1
  }
)

watch(
  () => props.data?.pageSize,
  (val) => {
    pageSize.value = val || 15
  }
)

function handleCurrentChange(page) {
  currentPage.value = page
  emit('page-change', { pageNo: page, pageSize: pageSize.value })
}

function handleSizeChange(size) {
  pageSize.value = size
  currentPage.value = 1
  emit('page-change', { pageNo: 1, pageSize: size })
}

function handleSelectionChange(rows) {
  emit('selection-change', rows)
}

// 清空多选（批量操作后调用）
function clearSelection() {
  tableRef.value?.clearSelection()
}

defineExpose({ clearSelection })
</script>

<template>
  <div ref="rootRef" class="base-data-table">
    <div class="table-container">
      <el-table
        ref="tableRef"
        v-loading="loading"
        :data="tableList"
        :row-key="rowKey || undefined"
        :tree-props="treeProps || undefined"
        :default-expand-all="defaultExpandAll"
        :height="tableHeight"
        :border="border"
        class="table-body"
        empty-text="暂无数据"
        @selection-change="handleSelectionChange"
      >
        <el-table-column
          v-if="selection"
          type="selection"
          width="48"
          align="center"
          :reserve-selection="!!rowKey"
        />
        <el-table-column
          v-for="col in columns"
          :key="col.prop"
          :prop="col.prop"
          :label="col.label"
          :width="col.width"
          :min-width="col.minWidth"
          :align="col.align || 'left'"
          :header-align="col.headerAlign"
          :fixed="col.fixed"
          :sortable="col.sortable"
          :show-overflow-tooltip="col.slot === undefined ? col.showOverflowTooltip !== false : col.showOverflowTooltip === true"
        >
          <template v-if="col.slot" #default="scope">
            <slot :name="col.slot" v-bind="scope" />
          </template>
          <template v-else-if="col.formatter" #default="scope">
            {{ col.formatter(scope.row, scope.column, scope.row[col.prop], scope.$index) }}
          </template>
        </el-table-column>
      </el-table>
    </div>

    <div
      v-if="showPagination && totalCount > 0"
      ref="paginationRef"
      class="pagination-container"
    >
      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :total="totalCount"
        :page-sizes="pageSizes"
        :pager-count="pagerCount"
        background
        layout="total, sizes, prev, pager, next, jumper"
        @current-change="handleCurrentChange"
        @size-change="handleSizeChange"
      />
    </div>
  </div>
</template>

<style scoped lang="scss">
.base-data-table {
  display: flex;
  flex-direction: column;
  width: 100%;
  height: 100%;
  flex: 1;
  min-height: 0;

  .table-container {
    flex: 1;
    min-height: 0;
    overflow: hidden;
  }

  .pagination-container {
    display: flex;
    justify-content: flex-end;
    flex-shrink: 0;
    padding-top: 14px;
  }
}
</style>
