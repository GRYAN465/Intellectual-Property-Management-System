<template>
  <DashboardLayout pageTitle="搜索页">
    <div class="toolbar">
      <div class="search-group">
        <div class="search-box">
          <span class="search-icon">🆔</span>
          <input v-model="searchCode" placeholder="通过申请编号搜索" @keyup.enter="fetchData" />
        </div>
        <div class="search-box wide">
          <span class="search-icon">🔍</span>
          <input v-model="globalSearch" placeholder="搜索专利名称、申请人或关键词" @keyup.enter="fetchData" />
        </div>
        <button class="primary-search-btn" @click="fetchData">立即搜索</button>
      </div>
      <div class="toolbar-actions">
        <button class="ai-button" @click="openAiDialog">
          <span class="ai-icon-small">🤖</span>
          AI 智能助手
        </button>
      </div>
    </div>

    <!-- AI Dialog -->
    <div v-if="aiDialogVisible" class="ai-dialog-overlay" @click="closeAiDialog">
      <div class="ai-dialog" @click.stop>
        <div class="ai-dialog-header">
          <div class="ai-title-group">
            <span class="ai-icon">🤖</span>
            <span class="ai-title">AI 智能助手</span>
          </div>
          <button class="close-btn" @click="closeAiDialog">×</button>
        </div>
        
        <div class="ai-dialog-body" ref="chatBody">
          <div v-if="chatMessages.length === 0" class="ai-welcome">
            <p>你好！我是你的专利智能助手。</p>
            <p>你可以问我关于专利检索、分析或相关法律法规的问题。</p>
          </div>
          
          <div v-for="(msg, index) in chatMessages" :key="index" class="chat-message" :class="msg.role">
            <div class="message-avatar">{{ msg.role === 'user' ? '👤' : '🤖' }}</div>
            <div class="message-content">{{ msg.content }}</div>
          </div>
          
          <div v-if="aiLoading" class="chat-message ai">
            <div class="message-avatar">🤖</div>
            <div class="message-content loading">正在思考中...</div>
          </div>
        </div>

        <div class="ai-dialog-footer">
          <input 
            v-model="aiInput" 
            placeholder="输入你的问题..." 
            @keyup.enter="handleAiSearch"
            :disabled="aiLoading"
          />
          <button class="send-btn" @click="handleAiSearch" :disabled="aiLoading || !aiInput.trim()">
            发送
          </button>
        </div>
      </div>
    </div>

    <div class="table-card">
      <table>
        <thead>
          <tr>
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
            <td>{{ row.name }}</td>
            <td>{{ row.code }}</td>
            <td>{{ row.applicant }}</td>
            <td>{{ row.team }}</td>
            <td>{{ row.date }}</td>
            <td class="actions align-right">
              <a href="javascript:;" class="link" @click="viewDetail(row)">详情</a>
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
  </DashboardLayout>
</template>

<script setup>
import { computed, onMounted, onUnmounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import request from '../utils/request'
import axios from 'axios'
import DashboardLayout from '../components/DashboardLayout.vue'

const router = useRouter()

const rows = ref([])

const searchCode = ref('')
const globalSearch = ref('')

// AI Dialog State
const aiDialogVisible = ref(false)
const aiInput = ref('')
const chatMessages = ref([])
const aiLoading = ref(false)
const chatBody = ref(null)

const pageSize = 17
const totalItems = ref(0)
const currentPage = ref(1)

// 所属团队筛选已删除，保留占位计算（不再使用）
const currentTeamLabel = computed(() => '所属团队')

const openAiDialog = () => {
  aiDialogVisible.value = true
  // 如果有全局搜索词且没有聊天记录，自动带入
  if (globalSearch.value && chatMessages.value.length === 0) {
    aiInput.value = globalSearch.value
  }
}

const closeAiDialog = () => {
  aiDialogVisible.value = false
}

const scrollToBottom = () => {
  setTimeout(() => {
    if (chatBody.value) {
      chatBody.value.scrollTop = chatBody.value.scrollHeight
    }
  }, 100)
}

const handleAiSearch = async () => {
  const query = aiInput.value.trim()
  if (!query || aiLoading.value) return

  // Add user message
  chatMessages.value.push({ role: 'user', content: query })
  aiInput.value = ''
  aiLoading.value = true
  scrollToBottom()

  try {
    const aiRes = await axios.post('http://localhost:8000/query', {
      query: query
    })
    // Add AI response
    chatMessages.value.push({ role: 'ai', content: aiRes.data })
  } catch (error) {
    console.error('AI Search Error:', error)
    chatMessages.value.push({ role: 'ai', content: '抱歉，AI 服务暂时不可用，请稍后再试。' })
  } finally {
    aiLoading.value = false
    scrollToBottom()
  }
}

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
      const { documents, patents, trademarks, copyrights, applicantName, applicantNamesMap } = data
      
      const getApplicant = (appId, fallback) => {
        return (applicantNamesMap && applicantNamesMap[appId]) || applicantName || fallback
      }

      if (Array.isArray(documents)) {
        allItems = allItems.concat(documents.map(item => ({
          id: 'doc_' + item.docId,
          name: item.docName,
          code: item.ipId,
          applicant: getApplicant(item.ipId, item.userId),
          team: '文档',
          date: item.uploadTime ? new Date(item.uploadTime).toLocaleString() : ''
        })))
      }
      
      if (Array.isArray(patents)) {
        allItems = allItems.concat(patents.map(item => ({
          id: 'pat_' + item.applicationId,
          name: item.ipName,
          code: item.applicationId,
          applicant: getApplicant(item.applicationId, item.rightSubject),
          team: '专利',
          date: item.publicationDate
        })))
      }
      
      if (Array.isArray(trademarks)) {
        allItems = allItems.concat(trademarks.map(item => ({
          id: 'tm_' + item.applicationId,
          name: item.ipName,
          code: item.applicationId,
          applicant: getApplicant(item.applicationId, item.rightSubject),
          team: '商标',
          date: item.approvalRegDate
        })))
      }
      
      if (Array.isArray(copyrights)) {
        allItems = allItems.concat(copyrights.map(item => ({
          id: 'cpy_' + item.applicationId,
          name: item.ipName,
          code: String(item.applicationId),
          applicant: getApplicant(item.applicationId, item.copyrightOwner),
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

const totalPages = computed(() => Math.ceil(totalItems.value / pageSize))
const visiblePages = computed(() => {
  const start = Math.max(1, currentPage.value - 2)
  const end = Math.min(totalPages.value, currentPage.value + 2)
  const pages = []
  for (let i = start; i <= end; i++) pages.push(i)
  return pages
})

// 已移除所属团队下拉，相关方法不再需要

const jumpTo = page => {
  if (page < 1 || page > totalPages.value) return
  currentPage.value = page
}

const handleOutside = event => {
  // 所属团队下拉已删除，暂不处理全局点击
}

const viewDetail = (row) => {
  let path = ''
  switch (row.team) {
    case '专利':
      path = `/patent/detail/${row.code}`
      break
    case '商标':
      path = `/trademark/detail/${row.code}`
      break
    case '著作权':
      path = `/copyright/detail/${row.code}`
      break
    default:
      return
  }
  router.push(path)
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
.toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  background: #fff;
  padding: 16px 20px;
  border-radius: 16px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.05);
  margin-bottom: 20px;
}

.search-group {
  display: flex;
  align-items: center;
  gap: 12px;
  flex: 1;
}

.search-box {
  position: relative;
  display: flex;
  align-items: center;
  background: #f3f4f6;
  border: 1px solid transparent;
  border-radius: 12px;
  padding: 0 14px;
  transition: all 0.2s;
  flex: 1;
  max-width: 300px;
}

.search-box:focus-within {
  background: #fff;
  border-color: #3b82f6;
  box-shadow: 0 0 0 4px rgba(59, 130, 246, 0.1);
}

.search-box.wide {
  max-width: 450px;
}

.search-box input {
  border: none;
  outline: none;
  background: transparent;
  padding: 12px 8px;
  width: 100%;
  font-size: 14px;
  color: #1f2937;
}

.search-box input::placeholder {
  color: #9ca3af;
}

.search-icon {
  font-size: 16px;
  flex-shrink: 0;
}

.primary-search-btn {
  padding: 10px 24px;
  background: #2563eb;
  color: #fff;
  border: none;
  border-radius: 10px;
  font-weight: 500;
  cursor: pointer;
  transition: background 0.2s;
}

.primary-search-btn:hover {
  background: #1d4ed8;
}

.toolbar-actions {
  display: flex;
  align-items: center;
  gap: 12px;
}

.ai-button {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 20px;
  background: linear-gradient(135deg, #6366f1, #8b5cf6);
  color: white;
  border: none;
  border-radius: 10px;
  font-weight: 600;
  cursor: pointer;
  transition: transform 0.2s, box-shadow 0.2s;
  box-shadow: 0 4px 12px rgba(99, 102, 241, 0.2);
}

.ai-button:hover {
  transform: translateY(-1px);
  box-shadow: 0 6px 16px rgba(99, 102, 241, 0.3);
}

.ai-icon-small {
  font-size: 18px;
}

.ai-dialog-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
  backdrop-filter: blur(4px);
}

.ai-dialog {
  width: 600px;
  height: 70vh;
  background: #fff;
  border-radius: 16px;
  display: flex;
  flex-direction: column;
  box-shadow: 0 20px 25px -5px rgba(0, 0, 0, 0.1), 0 10px 10px -5px rgba(0, 0, 0, 0.04);
  overflow: hidden;
  animation: slideIn 0.3s ease-out;
}

@keyframes slideIn {
  from { opacity: 0; transform: translateY(20px); }
  to { opacity: 1; transform: translateY(0); }
}

.ai-dialog-header {
  padding: 16px 20px;
  border-bottom: 1px solid #e5e7eb;
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: #f9fafb;
}

.ai-title-group {
  display: flex;
  align-items: center;
  gap: 8px;
  font-weight: 600;
  color: #1f2937;
  font-size: 16px;
}

.close-btn {
  background: transparent;
  border: none;
  font-size: 24px;
  color: #9ca3af;
  cursor: pointer;
  line-height: 1;
}

.close-btn:hover {
  color: #4b5563;
}

.ai-dialog-body {
  flex: 1;
  padding: 20px;
  overflow-y: auto;
  background: #f8fafc;
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.ai-welcome {
  text-align: center;
  color: #64748b;
  margin-top: 40px;
}

.chat-message {
  display: flex;
  gap: 12px;
  max-width: 85%;
}

.chat-message.user {
  align-self: flex-end;
  flex-direction: row-reverse;
}

.message-avatar {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  background: #e2e8f0;
  display: grid;
  place-items: center;
  font-size: 18px;
  flex-shrink: 0;
}

.chat-message.ai .message-avatar {
  background: #e0e7ff;
}

.chat-message.user .message-avatar {
  background: #dbeafe;
}

.message-content {
  padding: 10px 14px;
  border-radius: 12px;
  font-size: 14px;
  line-height: 1.5;
  white-space: pre-wrap;
}

.chat-message.ai .message-content {
  background: #fff;
  border: 1px solid #e5e7eb;
  color: #334155;
  border-top-left-radius: 2px;
}

.chat-message.user .message-content {
  background: #3b82f6;
  color: #fff;
  border-top-right-radius: 2px;
}

.message-content.loading {
  color: #94a3b8;
  font-style: italic;
}

.ai-dialog-footer {
  padding: 16px 20px;
  border-top: 1px solid #e5e7eb;
  background: #fff;
  display: flex;
  gap: 10px;
}

.ai-dialog-footer input {
  flex: 1;
  padding: 10px 14px;
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  outline: none;
  font-size: 14px;
}

.ai-dialog-footer input:focus {
  border-color: #3b82f6;
  box-shadow: 0 0 0 2px rgba(59, 130, 246, 0.1);
}

.send-btn {
  padding: 0 20px;
  background: #3b82f6;
  color: #fff;
  border: none;
  border-radius: 8px;
  font-weight: 500;
  cursor: pointer;
  transition: background 0.2s;
}

.send-btn:hover:not(:disabled) {
  background: #2563eb;
}

.send-btn:disabled {
  background: #93c5fd;
  cursor: not-allowed;
}

.table-card {
  border: 1px solid #e5e7eb;
  border-radius: 12px;
  overflow: hidden;
}

table {
  width: 100%;
  border-collapse: collapse;
  table-layout: auto; /* 使用自动布局，让浏览器根据内容计算列宽 */
}

/* 统一 box-sizing 并设置默认左对齐，解决表头（默认居中）与数据不对齐的问题 */
table, th, td {
  box-sizing: border-box;
  text-align: left;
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
  .toolbar,
  .toolbar-right {
    flex-wrap: wrap;
  }
}
</style>
