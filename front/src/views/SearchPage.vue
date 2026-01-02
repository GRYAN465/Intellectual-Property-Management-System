<template>
  <div class="ip-dashboard">
    <aside class="sidebar">
      <div class="logo">
        <div class="logo-mark">IP</div>
        <div class="logo-text">
          <p>智慧办公</p>
          <small>知识产权管理系统</small>
        </div>
      </div>

      <div class="nav-section">主导航</div>
      <nav class="nav-list">
        <a class="nav-item" href="javascript:;"><span class="icon">🏠</span>仪表盘</a>
        <a class="nav-item" href="javascript:;"><span class="icon">📄</span>专利处理页</a>
        <a class="nav-item active" href="javascript:;"><span class="icon">🔍</span>搜索页</a>
        <a class="nav-item" href="javascript:;"><span class="icon">📒</span>撤销记录页</a>
        <a class="nav-item" href="javascript:;"><span class="icon">➕</span>更多</a>
      </nav>

      <div class="nav-section">个人中心</div>
      <nav class="nav-list">
        <a class="nav-item" href="javascript:;"><span class="icon">👤</span>个人中心</a>
      </nav>
    </aside>

    <main class="main">
      <header class="topbar">
        <div class="topbar-left">
          <div class="crumb">首页 / 搜索页</div>
          <h2 class="page-title">搜索页</h2>
        </div>
        <div class="topbar-right">
          <button class="icon-btn" aria-label="search">
            <span>🔍</span>
          </button>
          <button class="icon-btn" aria-label="notification">
            <span>🔔</span>
          </button>
          <div class="user">
            <div class="user-avatar">U</div>
            <div class="user-name">User</div>
          </div>
        </div>
      </header>

      <section class="content">
        <div class="toolbar">
          <div class="toolbar-left">
            <button class="pill active">导出专利</button>
            <button class="pill ghost">已选 {{ selectedCount }} 项</button>
          </div>
          <div class="toolbar-right">
            <div class="search-box">
              <input v-model="searchCode" placeholder="输入专利编号" @keyup.enter="fetchData" />
              <span class="search-icon" @click="fetchData" style="cursor: pointer;">🔍</span>
            </div>
            <div ref="teamSelect" class="select" @click.stop="toggleTeamDropdown">
              <span>{{ currentTeamLabel }}</span>
              <span class="caret">▾</span>
              <div v-if="teamDropdownVisible" class="select-menu">
                <div
                  v-for="option in teamOptions"
                  :key="option.value"
                  class="select-item"
                  :class="{ selected: option.value === teamFilter }"
                  @click.stop="setTeam(option.value)"
                >
                  {{ option.label }}
                </div>
              </div>
            </div>
            <div class="search-box wide">
              <input v-model="globalSearch" placeholder="输入你需要搜索的专利" @keyup.enter="fetchData" />
              <span class="search-icon" @click="fetchData" style="cursor: pointer;">🔍</span>
            </div>
          </div>
        </div>

        <div class="table-card">
          <table>
            <thead>
              <tr>
                <th><input type="checkbox" :checked="allSelected" @change="toggleAll" /></th>
                <th>专利名称</th>
                <th>专利编号</th>
                <th>专利申请人</th>
                <th>类型</th>
                <th>申请日期</th>
                <th class="align-right">操作</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="row in pagedRows" :key="row.id">
                <td><input type="checkbox" :checked="isSelected(row.id)" @change="toggleRow(row.id)" /></td>
                <td>{{ row.name }}</td>
                <td>{{ row.code }}</td>
                <td>{{ row.applicant }}</td>
                <td>{{ row.team }}</td>
                <td>{{ row.date }}</td>
                <td class="actions align-right">
                  <a href="javascript:;" class="link">详情</a>
                  <a href="javascript:;" class="link danger">删除</a>
                </td>
              </tr>
            </tbody>
          </table>

          <div class="table-footer">
            <div class="info">共 {{ totalItems }} 项数据</div>
            <div class="pagination">
              <button class="pager" :disabled="currentPage === 1" @click="jumpTo(currentPage - 1)">‹</button>
              <button class="pager" :class="{ active: p === currentPage }" v-for="p in visiblePages" :key="p" @click="jumpTo(p)">{{ p }}</button>
              <button class="pager" @click="jumpTo(currentPage + 1)" :disabled="currentPage === totalPages">›</button>
              <span class="pager ghost">...</span>
              <button class="pager">90</button>
              <button class="pager">+</button>
            </div>
          </div>
        </div>
      </section>
    </main>
  </div>
</template>

<script setup>
import { computed, onMounted, onUnmounted, ref } from 'vue'
import request from '../utils/request'

const teamOptions = [
  { label: '所属团队', value: 'all' },
  { label: '一级选项', value: '一级选项' },
  { label: '二级选项', value: '二级选项' },
  { label: '三级选项', value: '三级选项' }
]

const rows = ref([])

const searchCode = ref('')
const globalSearch = ref('')
const teamFilter = ref('all')
const teamDropdownVisible = ref(false)
const teamSelect = ref(null)
const selected = ref(new Set())

const pageSize = 17
const totalItems = ref(0)
const currentPage = ref(1)

const currentTeamLabel = computed(() => teamOptions.find(item => item.value === teamFilter.value)?.label || '所属团队')

const fetchData = async () => {
  try {
    const res = await request.get('/api/ip-documents/search', {
      params: {
        keyword: globalSearch.value,
        code: searchCode.value
      }
    })
    
    let allItems = []
    const data = res.data || res

    if (data && typeof data === 'object' && !Array.isArray(data)) {
      // Handle new map structure
      const { documents, patents, trademarks, copyrights } = data
      
      if (Array.isArray(documents)) {
        allItems = allItems.concat(documents.map(item => ({
          id: 'doc_' + item.docId,
          name: item.docName,
          code: item.ipId,
          applicant: item.userId,
          team: '文档',
          date: item.uploadTime ? new Date(item.uploadTime).toLocaleString() : ''
        })))
      }
      
      if (Array.isArray(patents)) {
        allItems = allItems.concat(patents.map(item => ({
          id: 'pat_' + item.applicationId,
          name: item.ipName,
          code: item.patentCode,
          applicant: item.rightSubject,
          team: '专利',
          date: item.authorizationDate
        })))
      }
      
      if (Array.isArray(trademarks)) {
        allItems = allItems.concat(trademarks.map(item => ({
          id: 'tm_' + item.applicationId,
          name: item.ipName,
          code: item.trademarkNo,
          applicant: item.rightSubject,
          team: '商标',
          date: item.approvalRegDate
        })))
      }
      
      if (Array.isArray(copyrights)) {
        allItems = allItems.concat(copyrights.map(item => ({
          id: 'cpy_' + item.applicationId,
          name: item.ipName,
          code: String(item.applicationId),
          applicant: item.copyrightOwner,
          team: '著作权',
          date: item.publishDate
        })))
      }
    } else if (Array.isArray(data)) {
      // Fallback for array format
      allItems = data.map(item => ({
        id: item.docId,
        name: item.docName,
        code: item.ipId,
        applicant: item.userId,
        team: '文档',
        date: item.uploadTime ? new Date(item.uploadTime).toLocaleString() : ''
      }))
    }

    rows.value = allItems
    totalItems.value = rows.value.length
  } catch (error) {
    console.error(error)
  }
}

const pagedRows = computed(() => {
  // Client-side pagination for now since backend search returns all results
  const start = (currentPage.value - 1) * pageSize
  const end = start + pageSize
  return rows.value.slice(start, end)
})

const selectedCount = computed(() => selected.value.size)
const allSelected = computed(() => pagedRows.value.length > 0 && pagedRows.value.every(row => selected.value.has(row.id)))

const totalPages = computed(() => Math.ceil(totalItems.value / pageSize))
const visiblePages = computed(() => {
  const start = Math.max(1, currentPage.value - 2)
  const end = Math.min(totalPages.value, currentPage.value + 2)
  const pages = []
  for (let i = start; i <= end; i++) pages.push(i)
  return pages
})

const toggleTeamDropdown = () => {
  teamDropdownVisible.value = !teamDropdownVisible.value
}

const setTeam = value => {
  teamFilter.value = value
  teamDropdownVisible.value = false
}

const toggleRow = id => {
  const next = new Set(selected.value)
  if (next.has(id)) next.delete(id)
  else next.add(id)
  selected.value = next
}

const toggleAll = event => {
  const checked = event.target.checked
  const next = new Set(selected.value)
  if (checked) pagedRows.value.forEach(row => next.add(row.id))
  else pagedRows.value.forEach(row => next.delete(row.id))
  selected.value = next
}

const isSelected = id => selected.value.has(id)

const jumpTo = page => {
  if (page < 1 || page > totalPages.value) return
  currentPage.value = page
}

const handleOutside = event => {
  if (!teamSelect.value) return
  const isInside = teamSelect.value.contains(event.target)
  if (!isInside) teamDropdownVisible.value = false
}

onMounted(() => {
  fetchData()
  document.addEventListener('click', handleOutside)
})

onUnmounted(() => {
  document.removeEventListener('click', handleOutside)
})
</script>

<style lang="less" scoped>
.ip-dashboard {
  display: grid;
  grid-template-columns: 230px 1fr;
  min-height: 100vh;
  background: #f5f7fa;
  color: #1f2937;
}

.sidebar {
  background: #171c26;
  color: #e5e7eb;
  padding: 24px 16px;
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.logo {
  display: flex;
  align-items: center;
  gap: 12px;
}

.logo-mark {
  width: 44px;
  height: 44px;
  background: linear-gradient(135deg, #1f8ff4, #56d2ff);
  border-radius: 12px;
  display: grid;
  place-items: center;
  font-weight: 800;
  color: #fff;
  letter-spacing: 1px;
}

.logo-text p {
  font-size: 15px;
  font-weight: 700;
}

.logo-text small {
  color: #9ca3af;
}

.nav-section {
  font-size: 12px;
  color: #6b7280;
  letter-spacing: 1px;
}

.nav-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.nav-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 12px;
  border-radius: 10px;
  color: #d1d5db;
  text-decoration: none;
  transition: background 0.2s ease, color 0.2s ease;
}

.nav-item:hover {
  background: #232b3a;
}

.nav-item.active {
  background: #1f8ff4;
  color: #fff;
}

.icon {
  width: 20px;
  text-align: center;
}

.main {
  display: flex;
  flex-direction: column;
  padding: 20px 26px;
  gap: 18px;
}

.topbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.crumb {
  font-size: 13px;
  color: #6b7280;
  margin-bottom: 4px;
}

.page-title {
  font-size: 22px;
  font-weight: 700;
}

.topbar-right {
  display: flex;
  align-items: center;
  gap: 12px;
}

.icon-btn {
  width: 38px;
  height: 38px;
  border: 1px solid #e5e7eb;
  border-radius: 10px;
  background: #fff;
  cursor: pointer;
}

.user {
  display: flex;
  align-items: center;
  gap: 8px;
  background: #fff;
  padding: 6px 10px;
  border-radius: 10px;
  border: 1px solid #e5e7eb;
}

.user-avatar {
  width: 28px;
  height: 28px;
  border-radius: 8px;
  background: linear-gradient(135deg, #1f8ff4, #56d2ff);
  color: #fff;
  display: grid;
  place-items: center;
  font-weight: 700;
}

.content {
  background: #fff;
  border-radius: 16px;
  padding: 18px;
  box-shadow: 0 10px 24px rgba(0, 0, 0, 0.04);
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}

.toolbar-left {
  display: flex;
  align-items: center;
  gap: 10px;
}

.pill {
  padding: 8px 16px;
  border-radius: 18px;
  border: none;
  background: #eef2ff;
  color: #4f46e5;
  font-weight: 600;
  cursor: pointer;
}

.pill.ghost {
  background: #f3f4f6;
  color: #4b5563;
}

.pill.active {
  background: #2563eb;
  color: #fff;
}

.toolbar-right {
  display: flex;
  align-items: center;
  gap: 12px;
}

.search-box {
  position: relative;
  display: flex;
  align-items: center;
  background: #f9fafb;
  border: 1px solid #e5e7eb;
  border-radius: 12px;
  padding: 0 10px;
  min-width: 200px;
}

.search-box.wide {
  min-width: 260px;
}

.search-box input {
  border: none;
  outline: none;
  background: transparent;
  padding: 10px 6px;
  width: 100%;
  font-size: 14px;
}

.search-icon {
  color: #9ca3af;
  font-size: 16px;
}

.select {
  position: relative;
  min-width: 140px;
  padding: 10px 12px;
  background: #f9fafb;
  border: 1px solid #e5e7eb;
  border-radius: 12px;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
  color: #374151;
}

.select-menu {
  position: absolute;
  top: calc(100% + 8px);
  left: 0;
  right: 0;
  background: #fff;
  border: 1px solid #e5e7eb;
  border-radius: 12px;
  box-shadow: 0 10px 24px rgba(0, 0, 0, 0.08);
  z-index: 10;
  overflow: hidden;
}

.select-item {
  padding: 10px 12px;
  cursor: pointer;
}

.select-item:hover,
.select-item.selected {
  background: #eef2ff;
  color: #4338ca;
}

.table-card {
  border: 1px solid #e5e7eb;
  border-radius: 12px;
  overflow: hidden;
}

table {
  width: 100%;
  border-collapse: collapse;
  table-layout: fixed; /* 固定表格布局，避免列宽抖动 */
}

thead {
  background: #f9fafb;
}

th,
 td {
  padding: 12px 16px;
  font-size: 14px;
  border-bottom: 1px solid #f1f5f9;
  color: #374151;
  vertical-align: middle; /* 垂直居中 */
  text-overflow: ellipsis;
  overflow: hidden;
  white-space: nowrap;
}

th:first-child,
 td:first-child {
  width: 56px;
}

tbody tr:hover {
  background: #f8fafc;
}

.actions {
  display: flex;
  gap: 10px;
  justify-content: flex-end;
}

.link {
  color: #2563eb;
  text-decoration: none;
}

.link.danger {
  color: #ef4444;
}

.align-right {
  text-align: right;
}

.table-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 12px 16px;
  background: #fff;
}

.info {
  color: #6b7280;
  font-size: 13px;
}

.pagination {
  display: flex;
  align-items: center;
  gap: 6px;
}

.pager {
  min-width: 32px;
  height: 32px;
  border-radius: 8px;
  border: 1px solid #e5e7eb;
  background: #fff;
  cursor: pointer;
}

.pager.ghost {
  border: none;
  background: transparent;
  cursor: default;
}

.pager.active {
  background: #2563eb;
  color: #fff;
  border-color: #2563eb;
}

.pager:disabled {
  cursor: not-allowed;
  color: #9ca3af;
}

@media (max-width: 1200px) {
  .ip-dashboard {
    grid-template-columns: 1fr;
  }

  .sidebar {
    display: none;
  }

  .toolbar,
  .toolbar-right {
    flex-wrap: wrap;
  }
}
</style>
