<template>
  <div class="container">
    <!-- 页面标题 -->
    <el-page-header content="知识产权续费" />

    <!-- 搜索栏 -->
    <el-form :inline="true" :model="searchForm" class="search-form" label-width="100px">
      <el-form-item label="知识产权名称" class="search-item">
        <el-input v-model="searchForm.ipName" placeholder="请输入名称模糊查询" clearable class="search-input" />
      </el-form-item>
      <el-form-item label="知识产权ID" class="search-item">
        <el-input v-model="searchForm.ipId" placeholder="请输入ID精确查询" clearable class="search-input" />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" icon="Search" @click="onSearch">查询</el-button>
        <el-button icon="Refresh" @click="resetSearch">重置</el-button>
      </el-form-item>
    </el-form>

    <!-- 待续费列表 -->
    <el-table :data="tableData" border stripe style="width: 100%; margin-top: 10px" v-loading="listLoading">
      <el-table-column prop="ipId" label="知识产权ID" align="center" width="140" />
      <el-table-column prop="ipName" label="知识产权名称" align="center" />
      <el-table-column prop="ipType" label="类型" align="center" width="120">
        <template #default="scope">
          <span>{{ ipTypeMap[scope.row.ipType] }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="expirationTime" label="到期时间" align="center" width="180">
        <template #default="scope">
          {{ formatYmd(scope.row.expirationTime) }}
        </template>
      </el-table-column>
      <el-table-column prop="deptName" label="所属部门" align="center" width="150" />
      <el-table-column prop="applicantName" label="申请人" align="center" width="120" />
      <el-table-column label="操作" align="center" width="120">
        <template #default="scope">
          <el-button type="success" size="small" :loading="renewSubmitting" @click="openRenewDialog(scope.row)">确认续费</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 续费年限弹窗 -->
    <el-dialog v-model="renewDialogVisible" title="是否确认续费" width="420px" :close-on-click-modal="false">
      <div class="renew-dialog-row">
        <span class="renew-dialog-label">续费年限：</span>
        <el-input-number v-model="renewYears" :min="1" :max="50" controls-position="right" />
        <span class="renew-dialog-suffix">年</span>
      </div>

      <template #footer>
        <el-button @click="renewDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="renewSubmitting" @click="submitRenew">确定</el-button>
      </template>
    </el-dialog>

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
import { doRenew, getPendingRenewIp } from '../api/ipRenew'

// -------------------- 列表 + 查询 --------------------
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)
const tableData = ref([])

const listLoading = ref(false)
const renewSubmitting = ref(false)

const searchForm = reactive({
  ipName: '',
  ipId: ''
})

const ipTypeMap = reactive({
  1: '专利',
  2: '商标'
})

const getPendingRenewIpList = async () => {
  listLoading.value = true
  try {
    const data = await getPendingRenewIp({
      pageNum: pageNum.value,
      pageSize: pageSize.value,
      ipName: searchForm.ipName,
      ipId: searchForm.ipId
    })
    tableData.value = data?.records || []
    total.value = data?.total || 0
  } finally {
    listLoading.value = false
  }
}

onMounted(() => {
  getPendingRenewIpList()
})

const onSearch = () => {
  pageNum.value = 1
  getPendingRenewIpList()
}

const resetSearch = () => {
  searchForm.ipName = ''
  searchForm.ipId = ''
  pageNum.value = 1
  getPendingRenewIpList()
}

const handleSizeChange = (val) => {
  pageSize.value = val
  pageNum.value = 1
  getPendingRenewIpList()
}

const handleCurrentChange = (val) => {
  pageNum.value = val
  getPendingRenewIpList()
}

// 日期工具：YYYY-MM-DD
const toYmd = (d) => {
  const pad = (n) => String(n).padStart(2, '0')
  return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())}`
}

const formatYmd = (dateString) => {
  if (!dateString) return ''
  const d = new Date(dateString)
  return isNaN(d.getTime()) ? '' : toYmd(d)
}

// -------------------- 续费弹窗 + 提交 --------------------
const renewDialogVisible = ref(false)
const renewYears = ref(1)
const selectedRow = ref(null)

const openRenewDialog = (row) => {
  selectedRow.value = row
  renewYears.value = 1
  renewDialogVisible.value = true
}

const submitRenew = async () => {
  const row = selectedRow.value
  if (!row) return

  const years = Number(renewYears.value)
  if (!Number.isFinite(years) || years <= 0) {
    ElMessage.error('请输入正确的续费年限')
    return
  }

  const exp = row?.expirationTime ? new Date(row.expirationTime) : null
  if (!exp || Number.isNaN(exp.getTime())) {
    ElMessage.error('到期时间无效，无法续费')
    return
  }

  const renewUntil = toYmd(exp)
  const valid = new Date(exp)
  valid.setFullYear(valid.getFullYear() + years)
  const validUntil = toYmd(valid)

  renewSubmitting.value = true
  try {
    await doRenew({
      ipId: row.ipId,
      renewAmount: 0,
      renewUntil,
      validUntil,
      renewProofUrl: '',
      renewStatus: '',
      renewUserId: 1,
      renewDeptId: 1
    })

    ElMessage.success('续费成功')
    renewDialogVisible.value = false
    getPendingRenewIpList()
  } catch (error) {
    const msg = error?.response?.data?.message || error?.response?.data?.msg
    if (msg) ElMessage.error(msg)
  } finally {
    renewSubmitting.value = false
  }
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

.renew-dialog-row {
  display: flex;
  align-items: center;
}
.renew-dialog-label {
  width: 90px;
  text-align: right;
  margin-right: 10px;
}
.renew-dialog-suffix {
  margin-left: 8px;
}
</style>

