<template>
  <div class="container">
    <!-- 页面标题 -->
    <el-page-header content="续费记录查询" />

    <!-- 搜索栏 -->
    <el-form :inline="true" :model="searchForm" class="search-form" label-width="100px">
      <el-form-item label="知识产权名称" class="search-item">
        <el-input v-model="searchForm.ipName" placeholder="请输入名称模糊查询" clearable class="search-input" />
      </el-form-item>
      <el-form-item label="知识产权ID" class="search-item">
        <el-input v-model="searchForm.ipId" placeholder="请输入ID精确查询" clearable class="search-input" />
      </el-form-item>
      <el-form-item label="续费日期" class="search-item">
        <el-date-picker
            v-model="searchForm.renewTime"
            type="date"
            value-format="YYYY-MM-DD"
            format="YYYY-MM-DD"
            placeholder="选择续费日期"
            clearable
            class="search-input"
        />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" icon="Search" @click="onSearch">查询</el-button>
        <el-button icon="Refresh" @click="resetSearch">重置</el-button>
        <el-button type="success" icon="Download" @click="exportRenewRecord">导出Excel</el-button>
      </el-form-item>
    </el-form>

    <!-- 续费记录列表 -->
    <el-table :data="tableData" border stripe style="width: 100%; margin-top: 10px" v-loading="listLoading">
      <el-table-column prop="renewId" label="续费ID" align="center" width="100" />
      <el-table-column prop="ipId" label="知识产权ID" align="center" width="140" />
      <el-table-column prop="ipName" label="知识产权名称" align="center" />

      <el-table-column label="续费年限（年）" align="center" width="140">
        <template #default="scope">
          {{ calcRenewYears(scope.row) }}
        </template>
      </el-table-column>

      <el-table-column prop="renewTime" label="续费日期" align="center" width="180">
        <template #default="scope">
          {{ formatYmd(scope.row.renewTime) }}
        </template>
      </el-table-column>
      <el-table-column prop="validUntil" label="续费后到期时间" align="center" width="180">
        <template #default="scope">
          {{ formatYmd(scope.row.validUntil) }}
        </template>
      </el-table-column>
      <el-table-column prop="renewStatus" label="续费备注" align="center" />
    </el-table>

    <!-- 分页组件 -->
    <el-pagination
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
        :current-page="pageNum"
        :page-sizes="[10, 20, 50, 100]"
        :page-size="pageSize"
        layout="total, sizes, prev, pager, next, jumper"
        :total="total"
        style="margin-top: 15px; text-align: right"
    />
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { exportRenewRecordUrl, getRenewRecordPage } from '../api/ipRenew'

// 1. 分页参数
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)
const tableData = ref([])
const listLoading = ref(false)
const exportLoading = ref(false)

// 2. 搜索表单
const searchForm = reactive({
  ipName: '',
  ipId: '',
  renewTime: '' // 格式YYYY-MM-DD
})

// 3. 页面加载时查询续费记录
const getRenewRecordPageList = async () => {
  listLoading.value = true
  try {
    const data = await getRenewRecordPage({
      pageNum: pageNum.value,
      pageSize: pageSize.value,
      ipName: searchForm.ipName,
      ipId: searchForm.ipId,
      renewTime: searchForm.renewTime || ''
    })

    tableData.value = data?.records || []
    total.value = data?.total || 0
  } catch (e) {
    // http 层已统一提示
  } finally {
    listLoading.value = false
  }
}

onMounted(() => {
  getRenewRecordPageList()
})

const onSearch = () => {
  pageNum.value = 1
  getRenewRecordPageList()
}

// 4. 重置搜索表单
const resetSearch = () => {
  searchForm.ipName = ''
  searchForm.ipId = ''
  searchForm.renewTime = ''
  pageNum.value = 1
  getRenewRecordPageList()
}

// 5. 分页事件：每页条数变化
const handleSizeChange = (val) => {
  pageSize.value = val
  pageNum.value = 1
  getRenewRecordPageList()
}

// 6. 分页事件：当前页码变化
const handleCurrentChange = (val) => {
  pageNum.value = val
  getRenewRecordPageList()
}

// 7. 导出续费记录Excel
const exportRenewRecord = async () => {
  try {
    exportLoading.value = true
    const url = exportRenewRecordUrl({
      ipName: searchForm.ipName,
      ipId: searchForm.ipId,
      renewTime: searchForm.renewTime
    })
    window.open(url, '_blank')
    ElMessage.success('已发起导出，请稍候下载…')
  } finally {
    exportLoading.value = false
  }
}

const toYmd = (d) => {
  const pad = (n) => String(n).padStart(2, '0')
  return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())}`
}

// 用于表格展示：兼容 Date/ISO 字符串/时间戳，输出 YYYY-MM-DD
const formatYmd = (val) => {
  if (!val) return ''
  if (typeof val === 'string' && val.length >= 10) {
    // 优先截取，避免时区导致“日期偏一天”
    const head = val.slice(0, 10)
    if (/^\d{4}-\d{2}-\d{2}$/.test(head)) return head
  }
  const d = new Date(val)
  return Number.isNaN(d.getTime()) ? '' : toYmd(d)
}

// 续费年限计算：按 (validUntil - renewTime) 的年数“四舍五入”到最近整数，只展示整数年
const calcRenewYears = (row) => {
  const rt = row?.renewTime ? new Date(row.renewTime) : null
  const vu = row?.validUntil ? new Date(row.validUntil) : null
  if (!rt || !vu || Number.isNaN(rt.getTime()) || Number.isNaN(vu.getTime())) return ''

  const days = (vu.getTime() - rt.getTime()) / (1000 * 60 * 60 * 24)
  const years = days / 365.25
  const rounded = Math.round(years)

  // 兜底：如果数据异常导致为负，则显示空
  if (!Number.isFinite(rounded) || rounded < 0) return ''
  return String(rounded)
}
</script>

<style scoped>
.container {
  padding: 20px;
}
.search-form {
  margin-bottom: 15px;
}
.search-item {
  display: flex;
  align-items: center;
}
.search-input {
  width: 200px;
}
</style>