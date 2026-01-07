<template>
  <DashboardLayout pageTitle="续费记录查询">
    <div class="page">
      <!-- 页面标题（去掉 el-page-header 的 back 区域） -->
      <div class="page-head">
        <div class="page-head__title">续费记录查询</div>
        <div class="page-head__sub">按名称 / ID / 续费日期筛选，并支持导出 Excel</div>
      </div>

      <!-- 搜索栏 -->
      <div class="card search-card">
        <el-form :model="searchForm" class="search-form" label-width="100px">
          <!-- 第一行：搜索条件 -->
          <el-row :gutter="14" class="search-row">
            <el-col :xs="24" :sm="24" :md="8" :lg="8" :xl="8">
              <el-form-item label="知识产权名称" class="search-item">
                <el-input v-model="searchForm.ipName" placeholder="请输入名称模糊查询" clearable class="search-input" />
              </el-form-item>
            </el-col>
            <el-col :xs="24" :sm="24" :md="8" :lg="8" :xl="8">
              <el-form-item label="知识产权ID" class="search-item">
                <el-input v-model="searchForm.ipId" placeholder="请输入ID精确查询" clearable class="search-input" />
              </el-form-item>
            </el-col>
            <el-col :xs="24" :sm="24" :md="8" :lg="8" :xl="8">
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
            </el-col>
          </el-row>

          <!-- 第二行：按钮（左对齐到 label 文本起点） -->
          <el-row :gutter="14" class="search-row">
            <el-col :xs="24" :sm="24" :md="24" :lg="24" :xl="24">
              <el-form-item label-width="0" class="search-actions search-actions--label-left">
                <el-button type="primary" icon="Search" @click="onSearch">查询</el-button>
                <el-button icon="Refresh" @click="resetSearch">重置</el-button>

                <div class="excel-actions">
                  <el-button type="success" :loading="exportLoading" @click="exportRenewRecord">
                    <el-icon><Download /></el-icon>
                    导出Excel
                  </el-button>

                  <!-- 仅管理员：上传金额 Excel -->
                  <el-upload
                    v-if="isAdmin"
                    :show-file-list="false"
                    :before-upload="beforeUpload"
                    :http-request="onUpload"
                    accept=".xlsx,.xls"
                  >
                    <el-button type="warning" :loading="importLoading">
                      <el-icon><Upload /></el-icon>
                      上传Excel
                    </el-button>
                  </el-upload>
                </div>
              </el-form-item>
            </el-col>
          </el-row>
        </el-form>
      </div>

      <!-- 续费记录列表 -->
      <div class="card table-card">
        <el-table :data="tableData" border stripe style="width: 100%" v-loading="listLoading">
          <el-table-column prop="renewId" label="续费ID" align="center" width="100" />
          <el-table-column prop="ipId" label="知识产权ID" align="center" width="140" />
          <el-table-column prop="ipType" label="类型" align="center" width="100">
            <template #default="scope">
              {{ scope.row.ipType === 1 ? '专利' : (scope.row.ipType === 2 ? '商标' : '') }}
            </template>
          </el-table-column>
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
          class="pager"
        />
      </div>
    </div>
  </DashboardLayout>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { Upload, Download } from '@element-plus/icons-vue'
import DashboardLayout from '../components/DashboardLayout.vue'
import { getRenewRecordPage, importRenewAmountExcel, downloadRenewRecordExcel } from '../api/ipRenew'
import { useUserStore } from '../store/userStore'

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

// 3. 续费年限（年）按“用户选择的续费年限”展示：应以原到期日(renewUntil)为基准。
// 即：续费年限 = validUntil - renewUntil。
// 兼容旧数据：若 renewUntil 缺失，则回退为 validUntil - renewTime。
const calcRenewYears = (row) => {
  try {
    const base = row?.renewUntil || row?.renewTime
    const vu = row?.validUntil
    if (!base || !vu) return ''

    const d1 = new Date(base)
    const d2 = new Date(vu)
    if (Number.isNaN(d1.getTime()) || Number.isNaN(d2.getTime())) return ''

    // 用“日历年差”优先：同月同日则直接取年份差，否则退化到按天数/365.25 四舍五入
    const yDiff = d2.getFullYear() - d1.getFullYear()
    if (yDiff >= 0 && d2.getMonth() === d1.getMonth() && d2.getDate() === d1.getDate()) {
      return String(yDiff)
    }

    const days = (d2.getTime() - d1.getTime()) / (1000 * 60 * 60 * 24)
    const years = days / 365.25
    const rounded = Math.round(years)
    return String(Math.max(rounded, 0))
  } catch (e) {
    return ''
  }
}

// 日期工具：将后端返回的 LocalDate/Date 字符串格式化为 YYYY-MM-DD
const toYmd = (d) => {
  const pad = (n) => String(n).padStart(2, '0')
  return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())}`
}

const formatYmd = (dateValue) => {
  if (!dateValue) return ''
  const d = new Date(dateValue)
  return Number.isNaN(d.getTime()) ? '' : toYmd(d)
}

// 3. 页面加载时查询续费记录
const getRenewRecordPageList = async () => {
  listLoading.value = true
  try {
    const res = await getRenewRecordPage({
      pageNum: pageNum.value,
      pageSize: pageSize.value,
      ipName: searchForm.ipName,
      ipId: searchForm.ipId,
      renewTime: searchForm.renewTime || ''
    })

    const data = res?.data
    tableData.value = data?.records || []
    total.value = data?.total || 0

    // eslint-disable-next-line no-console
    console.log('[IpRenewRecordPage] record response:', res)
  } catch (e) {
    // eslint-disable-next-line no-console
    console.error('[IpRenewRecordPage] record load failed:', e)
    ElMessage.error(e?.message || '加载续费记录失败')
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

    const params = {
      ipName: searchForm.ipName,
      ipId: searchForm.ipId,
      renewTime: searchForm.renewTime
    }

    // 用 axios 下载 blob，确保携带 Authorization 头（window.open 无法带自定义 header）
    const blob = await downloadRenewRecordExcel(params)

    const ts = new Date()
    const pad = (n) => String(n).padStart(2, '0')
    const fileName = `知识产权续费记录_${ts.getFullYear()}${pad(ts.getMonth() + 1)}${pad(ts.getDate())}_${pad(ts.getHours())}${pad(ts.getMinutes())}${pad(ts.getSeconds())}.xlsx`

    const url = window.URL.createObjectURL(blob)
    const a = document.createElement('a')
    a.href = url
    a.download = fileName
    document.body.appendChild(a)
    a.click()
    a.remove()
    window.URL.revokeObjectURL(url)

    ElMessage.success('已开始下载…')
  } catch (e) {
    // 401 等错误会在 request 拦截器/ElMessage 里提示，这里兜底
    ElMessage.error(e?.message || '导出失败')
  } finally {
    exportLoading.value = false
  }
}

const userStore = useUserStore()

const parseJwtPayload = (token) => {
  try {
    if (!token) return null
    const parts = String(token).split('.')
    if (parts.length < 2) return null
    let payload = parts[1]
    payload = payload.replace(/-/g, '+').replace(/_/g, '/')
    // base64 padding
    while (payload.length % 4) payload += '='
    const json = decodeURIComponent(
      atob(payload)
        .split('')
        .map((c) => '%' + ('00' + c.charCodeAt(0).toString(16)).slice(-2))
        .join('')
    )
    return JSON.parse(json)
  } catch (e) {
    return null
  }
}

const isAdmin = computed(() => {
  const payload = parseJwtPayload(userStore?.token)
  // 后端 SysUser.roleCode: 0/1
  const roleCode = payload?.roleCode ?? payload?.role_code
  if (roleCode !== undefined && roleCode !== null) {
    return Number(roleCode) === 1
  }
  // 兜底：兼容旧前端 userInfo.role
  return userStore?.userInfo?.role === 'admin'
})

const importLoading = ref(false)

const beforeUpload = (file) => {
  const name = file?.name || ''
  const ok = name.endsWith('.xlsx') || name.endsWith('.xls')
  if (!ok) {
    ElMessage.error('请上传 .xlsx 或 .xls 文件')
  }
  return ok
}

const onUpload = async (uploadRequest) => {
  // element-plus el-upload 的自定义上传
  try {
    importLoading.value = true
    const res = await importRenewAmountExcel(uploadRequest.file)
    const data = res?.data
    const okMsg = `导入完成：成功 ${data?.successRows || 0} 条，失败 ${data?.failedRows || 0} 条`
    ElMessage.success(okMsg)

    // 如果有错误明细，给一个简短提示（详细可后续弹窗增强）
    const errs = data?.errors || []
    if (errs.length) {
      ElMessage.warning(`存在 ${errs.length} 条错误（例如：${errs[0]}）`)
    }

    // 刷新页面（金额更新在专利/商标页面展示，这里不强制刷新表格也行）
    getRenewRecordPageList()

    uploadRequest.onSuccess && uploadRequest.onSuccess(res)
  } catch (e) {
    uploadRequest.onError && uploadRequest.onError(e)
  } finally {
    importLoading.value = false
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

/* 让“重置”与“导出/上传”之间拉开一点距离 */
.excel-actions {
  display: inline-flex;
  align-items: center;
  gap: 10px;
  margin-left: 8px;
}

/* 第二行按钮：对齐到 label 文本起点，并微向右移动一点（与续费页一致） */
.search-actions--label-left {
  padding-left: 16px;
}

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

.search-actions :deep(.el-button--success) {
  background: #16a34a;
  border-color: #16a34a;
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

/* 搜索框/日期选择器：圆角、轻边框 */
.search-card :deep(.el-input__wrapper),
.search-card :deep(.el-date-editor.el-input__wrapper) {
  border-radius: 12px;
  box-shadow: none;
  border: 1px solid #e5e7eb;
}

.search-card :deep(.el-input__wrapper.is-focus),
.search-card :deep(.el-date-editor.el-input__wrapper.is-focus) {
  border-color: #93c5fd;
}

/* 分页更紧凑一点 */
.pager :deep(.btn-next),
.pager :deep(.btn-prev) {
  border-radius: 10px;
}

.search-actions--label-left :deep(.el-form-item__content) {
  margin-left: 0 !important;
}

/* 导出/上传 这两个按钮稍微分开一点点 */
.excel-actions {
  display: inline-flex;
  align-items: center;
  gap: 10px;
  margin-left: 8px;
}

@media (max-width: 860px) {
  .search-actions {
    flex-wrap: wrap;
  }

  .search-actions--left {
    padding-left: 0;
  }
}
</style>
