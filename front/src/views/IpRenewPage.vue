<template>
  <DashboardLayout pageTitle="知识产权续费">
    <div class="page">
      <!-- 页面标题（去掉 el-page-header 的 back 区域） -->
      <div class="page-head">
        <div class="page-head__title">知识产权续费</div>
        <div class="page-head__sub">对即将到期的知识产权进行续费处理</div>
      </div>

      <!-- 搜索栏 -->
      <div class="card search-card">
        <el-form :model="searchForm" class="search-form" label-width="100px">
          <!-- 第一行：搜索条件 -->
          <el-row :gutter="14" class="search-row">
            <el-col :xs="24" :sm="24" :md="12" :lg="12" :xl="12">
              <el-form-item label="知识产权名称" class="search-item">
                <el-input v-model="searchForm.ipName" placeholder="请输入名称模糊查询" clearable class="search-input" />
              </el-form-item>
            </el-col>

            <el-col :xs="24" :sm="24" :md="12" :lg="12" :xl="12">
              <el-form-item label="知识产权ID" class="search-item">
                <el-input v-model="searchForm.ipId" placeholder="请输入ID精确查询" clearable class="search-input" />
              </el-form-item>
            </el-col>
          </el-row>

          <!-- 第二行：按钮（左对齐到 label 文本起点） -->
          <el-row :gutter="14" class="search-row">
            <el-col :xs="24" :sm="24" :md="24" :lg="24" :xl="24">
              <el-form-item label-width="0" class="search-actions search-actions--label-left">
                <el-button type="primary" icon="Search" @click="onSearch">查询</el-button>
                <el-button icon="Refresh" @click="resetSearch">重置</el-button>
              </el-form-item>
            </el-col>
          </el-row>
        </el-form>
      </div>

      <!-- 待续费列表 -->
      <div class="card table-card">
        <el-table :data="tableData" border stripe style="width: 100%" v-loading="listLoading">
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

        <!-- 分页组件 -->
        <el-pagination
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
          :current-page="pageNum"
          :page-sizes="[10, 20, 50, 100]"
          :page-size="pageSize"
          layout="total, sizes, prev, pager, next, jumper"
          :total="total"
          class="pager"
        />
      </div>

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
    </div>
  </DashboardLayout>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import DashboardLayout from '../components/DashboardLayout.vue'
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
    const res = await getPendingRenewIp({
      pageNum: pageNum.value,
      pageSize: pageSize.value,
      ipName: searchForm.ipName,
      ipId: searchForm.ipId
    })

    // service 拦截器返回结构：{ code, msg, data, ... }
    const data = res?.data
    tableData.value = data?.records || []
    total.value = data?.total || 0

    // 调试：确认前端实际拿到的 records
    // eslint-disable-next-line no-console
    console.log('[IpRenewPage] pending response:', res)
  } catch (e) {
    // eslint-disable-next-line no-console
    console.error('[IpRenewPage] pending load failed:', e)
    ElMessage.error(e?.message || '加载待续费列表失败')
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

// 纯日期字符串工具（避免 Date/时区导致的偏移）
const parseYmd = (ymd) => {
  const m = String(ymd || '').match(/^(\d{4})-(\d{2})-(\d{2})$/)
  if (!m) return null
  const y = Number(m[1])
  const mo = Number(m[2])
  const d = Number(m[3])
  if (!Number.isFinite(y) || !Number.isFinite(mo) || !Number.isFinite(d)) return null
  return { y, mo, d }
}

const daysInMonth = (y, mo) => {
  // mo: 1-12
  return new Date(y, mo, 0).getDate()
}

const addYearsYmd = (ymd, years) => {
  const p = parseYmd(ymd)
  if (!p) return ''
  const y2 = p.y + Number(years)
  const maxDay = daysInMonth(y2, p.mo)
  const d2 = Math.min(p.d, maxDay)
  const pad = (n) => String(n).padStart(2, '0')
  return `${y2}-${pad(p.mo)}-${pad(d2)}`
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

  // 后端返回 expirationTime 通常是 YYYY-MM-DD；这里强制用字符串运算避免时区偏移
  const expirationYmd = formatYmd(row?.expirationTime)
  if (!expirationYmd) {
    ElMessage.error('到期时间无效，无法续费')
    return
  }

  const renewUntil = expirationYmd
  const validUntil = addYearsYmd(expirationYmd, years)
  if (!validUntil) {
    ElMessage.error('续费到期时间计算失败')
    return
  }

  renewSubmitting.value = true
  try {
    await doRenew({
      ipId: row.ipId,
      renewAmount: 0,
      renewUntil,
      validUntil,
      renewProofUrl: '',
      renewStatus: ''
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
.page {
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.page-head {
  display: flex;
  flex-direction: column;
  gap: 6px;
  padding: 2px 2px 0;
}

.page-head__title {
  font-size: 18px;
  font-weight: 700;
  color: #111827;
}

.page-head__sub {
  font-size: 13px;
  color: #6b7280;
}

.card {
  background: #ffffff;
  border: 1px solid #eef2f7;
  border-radius: 14px;
  padding: 14px;
}

.search-form {
  margin: 0;
}

.search-row {
  align-items: stretch;
}

.search-input {
  width: 100%;
}

.search-actions {
  display: flex;
  justify-content: flex-start;
  gap: 10px;
}

/* 按钮行：对齐到 label 文本起点，并微向右移动一点（可按需微调 8~20px） */
.search-actions--label-left {
  justify-content: flex-start;
  padding-left: 16px;
}

/* 让“空 label”不占视觉空间，但保持 form-item 结构一致 */

/* 空 label 不占空间 */
.search-card :deep(.el-form-item__label) {
  padding-right: 0;
}

/* 统一 Element Plus 表单项的视觉对齐 */
.search-card :deep(.el-form-item) {
  margin-bottom: 12px;
}

.search-card :deep(.el-form-item__label) {
  line-height: 32px;
  color: #374151;
  font-weight: 500;
}

.search-card :deep(.el-form-item__content) {
  line-height: 32px;
}

.search-card :deep(.el-input__wrapper),
.search-card :deep(.el-date-editor.el-input__wrapper) {
  height: 32px;
}

.table-card :deep(.el-table) {
  border-radius: 10px;
  overflow: hidden;
}

.pager {
  margin-top: 12px;
  display: flex;
  justify-content: flex-end;
}

/* ========== SearchPage 风格：按钮更“pill”、更紧凑 ========== */
.search-actions :deep(.el-button) {
  border-radius: 12px;
  height: 36px;
  padding: 0 18px;
  font-weight: 600;
}

.search-actions :deep(.el-button--primary) {
  background: #2563eb;
  border-color: #2563eb;
}

.search-actions :deep(.el-button--default) {
  background: #ffffff;
  border-color: #e5e7eb;
  color: #111827;
}

.search-actions :deep(.el-button--default:hover) {
  border-color: #cbd5e1;
  color: #111827;
}

/* 搜索框更像 SearchPage：圆角、轻边框 */
.search-card :deep(.el-input__wrapper) {
  border-radius: 12px;
  box-shadow: none;
  border: 1px solid #e5e7eb;
}

.search-card :deep(.el-input__wrapper.is-focus) {
  border-color: #93c5fd;
}

/* 分页更紧凑一点 */
.pager :deep(.el-pagination) {
  --el-font-size-base: 14px;
}

.pager :deep(.btn-next),
.pager :deep(.btn-prev) {
  border-radius: 10px;
}

@media (max-width: 860px) {

  .search-actions {
    justify-content: flex-start;
    flex-wrap: wrap;
  }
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
