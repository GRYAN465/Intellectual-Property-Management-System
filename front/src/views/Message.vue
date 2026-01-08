<template>
  <DashboardLayout pageTitle="消息中心">
    <div class="msg-center">
      <!-- ===========================
           1. 顶部统计卡片区域
           =========================== -->
      <div class="cards">
        <div
            v-for="c in visibleCards"
            :key="c.key"
            class="card"
            :class="{ active: filters.quick === c.key }"
            @click="onClickCard(c.key)"
        >
          <div class="card-top">
            <div class="card-title">{{ c.title }}</div>
            <div class="card-badge" :class="`badge-${c.level}`">{{ c.badge }}</div>
          </div>
          <div class="card-count">{{ c.count }}</div>
          <div class="card-sub">{{ c.sub }}</div>
        </div>

        <div v-if="visibleCards.length === 0" class="card tip">
          <div class="card-top">
            <div class="card-title">暂无待办</div>
            <div class="card-badge badge-info">提示</div>
          </div>
          <div class="card-sub">你当前没有未处理的事件提醒</div>
        </div>
      </div>

      <!-- ===========================
           2. 工具栏区域 (筛选与搜索)
           =========================== -->
      <div class="toolbar">
        <div class="tabs">
          <button class="tab" :class="{ active: filters.tab === 'all' }" @click="setTab('all')">全部</button>

          <button class="tab" :class="{ active: filters.tab === 'unread' }" @click="setTab('unread')">
            未读
            <span v-if="summary.unreadTotal" class="pill">{{ summary.unreadTotal }}</span>
          </button>

          <button class="tab" :class="{ active: filters.tab === 'todo' }" @click="setTab('todo')">
            待处理
            <span v-if="todoTotal" class="pill">{{ todoTotal }}</span>
          </button>
        </div>

        <div class="filters">
          <select v-model="filters.eventType" class="select">
            <option value="">全部类型</option>
            <option value="LEADER_TODO">组长待审批</option>
            <option value="ADMIN_TODO">管理员待审批</option>
            <option value="APP_SUBMIT_SUCCESS">申请提交成功</option>
            <option value="EMP_LEADER_APPROVED">组长通过</option>
            <option value="EMP_LEADER_REJECTED">组长驳回</option>
            <option value="EMP_ADMIN_APPROVED">管理员通过</option>
            <option value="EMP_ADMIN_REJECTED">管理员驳回</option>
            <option value="FEE_CONFIRM">缴费确认</option>
            <option value="FEE_PAID">已缴费</option>
          </select>

          <input
              v-model="filters.keyword"
              class="input"
              placeholder="搜索：标题/摘要…"
              @keyup.enter="reload()"
          />

          <button class="btn" @click="reload()">搜索</button>
          <button class="btn ghost" @click="clearFilters()">重置</button>
        </div>
      </div>

      <!-- ===========================
           3. 主体内容区域 (左右分栏)
           =========================== -->
      <div class="body">
        <!-- 左侧：消息列表 -->
        <div class="list">
          <div class="list-head">
            <div class="left">
              <label class="check">
                <input type="checkbox" :checked="isAllChecked" @change="toggleAll($event)" />
                <span>全选</span>
              </label>

              <button class="mini" :disabled="checkedIds.length === 0" @click="batchMarkRead()">标记已读</button>

              <!-- ✅ 批量删除二次确认 -->
              <button class="mini" :disabled="checkedIds.length === 0" @click="openDeleteConfirm(checkedIds)">
                删除
              </button>
            </div>

            <div class="right">
              <span class="hint">共 {{ total }} 条</span>
            </div>
          </div>

          <div v-if="loading" class="empty">加载中…</div>
          <div v-else-if="messages.length === 0" class="empty">暂无消息</div>

          <div v-else class="items">
            <div
                v-for="m in messages"
                :key="m.message_id"
                class="item"
                :class="{
                active: selected?.message_id === m.message_id,
                unread: m.read_status === 0
              }"
                @click="openMessage(m)"
            >
              <div class="item-left" @click.stop>
                <input
                    type="checkbox"
                    :checked="checkedIds.includes(m.message_id)"
                    @change="toggleOne(m.message_id, $event)"
                />
              </div>

              <div class="item-main">
                <div class="row1">
                  <span class="tag" :class="`tag-${tagLevel(m.event_type)}`">
                    {{ eventTypeLabel(m.event_type) }}
                  </span>
                  <span class="title">{{ m.title }}</span>
                </div>

                <div class="row2">
                  <span class="content">{{ m.content || '（无摘要）' }}</span>
                </div>

                <div class="row3">
                  <span class="time">{{ formatTime(m.create_time) }}</span>
                  <span v-if="m.handle_status === 0 && isTodoType(m.event_type)" class="todo">待处理</span>
                  <span v-else-if="m.handle_status === 1 && isTodoType(m.event_type)" class="done">已处理</span>
                </div>
              </div>

              <div class="item-actions" @click.stop>
                <button
                    v-if="isTodoType(m.event_type)"
                    class="icon"
                    title="标记已处理"
                    @click="markHandled(m)"
                >
                  ✅
                </button>

                <!-- ✅ 单条删除二次确认 -->
                <button class="icon" title="删除" @click="openDeleteConfirm([m.message_id])">🗑️</button>
              </div>
            </div>
          </div>

          <div class="pager">
            <button class="btn ghost" :disabled="page === 1" @click="goPage(page - 1)">上一页</button>
            <span class="page">第 {{ page }} / {{ totalPages }} 页</span>
            <button class="btn ghost" :disabled="page >= totalPages" @click="goPage(page + 1)">下一页</button>
          </div>
        </div>

        <!-- 右侧：消息详情 -->
        <div class="detail">
          <div v-if="!selected" class="detail-empty">
            <div class="emoji">📩</div>
            <div class="text">点击左侧消息查看详情</div>
          </div>

          <div v-else class="detail-panel">
            <div class="detail-head">
              <div class="detail-title">
                <span class="tag" :class="`tag-${tagLevel(selected.event_type)}`">
                  {{ eventTypeLabel(selected.event_type) }}
                </span>
                <h3>{{ selected.title }}</h3>
              </div>
              <button class="close" @click="selected = null">✕</button>
            </div>

            <div class="detail-meta">
              <div class="meta-item">
                <span class="k">时间</span>
                <span class="v">{{ formatTime(selected.create_time, true) }}</span>
              </div>
              <div class="meta-item">
                <span class="k">业务</span>
                <span class="v">{{ selected.biz_type }} / {{ selected.biz_id }}</span>
              </div>
              <div class="meta-item">
                <span class="k">状态</span>
                <span class="v">
                  <b>{{ selected.read_status === 0 ? '未读' : '已读' }}</b>
                  <span v-if="isTodoType(selected.event_type)">
                    · {{ selected.handle_status === 0 ? '待处理' : '已处理' }}
                  </span>
                </span>
              </div>
            </div>

            <div class="detail-body">
              <div class="section">
                <div class="section-title">内容</div>
                <div class="section-content">
                  {{ selected.content || '（无摘要）' }}
                </div>
              </div>

              <div class="section" v-if="showApprovalFlow">
                <div class="section-title">申请流程</div>

                <div v-if="flowLoading" class="flow-loading">流程加载中…</div>
                <div v-else-if="!approvalFlow" class="flow-loading">暂无流程数据</div>
                <div v-else class="stepper">
                  <div v-for="(node, idx) in approvalFlow.nodes" :key="node.key" class="step" :class="stepClass(node)">
                    <div class="dot">{{ idx + 1 }}</div>
                    <div class="info">
                      <div class="line1">
                        <span class="label">{{ node.label }}</span>
                        <span class="state" :class="stateClass(node.state)">{{ node.stateText }}</span>
                      </div>
                      <div class="line2">
                        <span v-if="node.actor" class="muted">操作人：{{ node.actor }}</span>
                        <span v-if="node.time" class="muted">时间：{{ formatTime(node.time, true) }}</span>
                      </div>
                      <div v-if="node.opinion" class="opinion">原因：{{ node.opinion }}</div>
                    </div>
                  </div>
                </div>
              </div>

              <div class="section" v-if="selected.payload">
                <div class="section-title">扩展信息</div>
                <pre class="payload">{{ prettyJson(selected.payload) }}</pre>
              </div>
            </div>

            <div class="detail-actions">
              <button v-if="isTodoType(selected.event_type)" class="btn" @click="markHandled(selected)">标记已处理</button>
              <button
                  v-if="selected?.deep_link"
                  class="btn ghost"
                  @click="goBiz(selected)"
              >
                {{ primaryActionText(selected) }}
              </button>
              <!-- ✅ 详情页删除二次确认 -->
              <button class="btn danger" @click="openDeleteConfirm([selected.message_id])">删除</button>
            </div>
          </div>
        </div>
      </div>

      <!-- ===========================
           Confirm Dialog（二次确认删除）
           =========================== -->
      <div v-if="confirmOpen" class="modal-mask" @click.self="closeConfirm()">
        <div class="modal">
          <div class="modal-title">{{ confirmTitle }}</div>
          <div class="modal-desc">{{ confirmDesc }}</div>

          <div class="modal-actions">
            <button class="btn ghost" :disabled="confirmLoading" @click="closeConfirm()">取消</button>
            <button class="btn danger" :disabled="confirmLoading" @click="confirmDelete()">
              {{ confirmLoading ? '处理中…' : confirmOkText }}
            </button>
          </div>
        </div>
      </div>
    </div>
  </DashboardLayout>
</template>

<script setup>
import { computed, onMounted, onBeforeUnmount, ref, reactive, watch } from 'vue'
import { useRouter } from 'vue-router'
import DashboardLayout from '../components/DashboardLayout.vue'
import { useUserStore } from '@/store/userStore'
import {
  apiFetchSummary,
  apiFetchMessages,
  apiMarkRead,
  apiMarkHandled,
  apiDeleteMessage,
  apiFetchApprovalTimeline
} from '@/api/messages'

const router = useRouter()
const userStore = useUserStore()

const currentUser = {
  user_id: userStore.userInfo.userId,
  real_name: userStore.userInfo.name
}
console.log('当前用户：', currentUser)

if (!currentUser.user_id) {
  router.push({ path: '/auth', query: { type: 'login' } })
}

// ===========================
// 核心状态
// ===========================
const loading = ref(false)
const messages = ref([])
const total = ref(0)
const page = ref(1)
const pageSize = ref(10)
const selected = ref(null)
const checkedIds = ref([])

const filters = reactive({
  tab: 'all',
  eventType: '',
  keyword: '',
  quick: ''
})

const summary = reactive({
  leaderTodo: 0,
  adminTodo: 0,
  rejected: 0,
  feeConfirm: 0,
  feePaid: 0,
  submitted: 0,
  unreadTotal: 0
})

const flowLoading = ref(false)
const approvalFlow = ref(null)

// ===========================
// ✅ 二次确认删除弹窗状态
// ===========================
const confirmOpen = ref(false)
const confirmTitle = ref('确认删除')
const confirmDesc = ref('删除后无法恢复，确定要删除吗？')
const confirmOkText = ref('删除')
const confirmLoading = ref(false)
const pendingDeleteIds = ref([])

function openDeleteConfirm(ids = [], opts = {}) {
  pendingDeleteIds.value = Array.isArray(ids) ? ids : [ids]

  confirmTitle.value = opts.title ?? '确认删除'
  confirmDesc.value =
      opts.desc ??
      (pendingDeleteIds.value.length > 1
          ? `确定要删除这 ${pendingDeleteIds.value.length} 条消息吗？删除后无法恢复。`
          : '删除后无法恢复，确定要删除吗？')
  confirmOkText.value = opts.okText ?? '删除'

  confirmOpen.value = true
}

// ✅ 支持强制关闭：删除成功后用 closeConfirm(true) 关弹窗
function closeConfirm(force = false) {
  if (confirmLoading.value && !force) return
  confirmOpen.value = false
  pendingDeleteIds.value = []
}

async function confirmDelete() {
  if (!pendingDeleteIds.value.length) return
  confirmLoading.value = true
  try {
    // ✅ 后端不支持批量：循环删除（只删当前页选中的）
    const ids = [...pendingDeleteIds.value]

    for (const id of ids) {
      const m = messages.value.find((x) => x.message_id === id)
      if (m) {
        // silent=true：避免每条都 loadSummary；最后统一刷新
        await deleteOne(m, true)
      } else {
        // 防御：理论上不会发生（选中的来自当前页）
        await apiDeleteMessage(id)
      }
    }

    checkedIds.value = []
    await loadSummary()

    closeConfirm(true) // ✅ 强制关闭（不受 confirmLoading 限制）
  } finally {
    confirmLoading.value = false
  }
}

function onKeydown(e) {
  if (e.key === 'Escape' && confirmOpen.value) closeConfirm()
}

// ===========================
// 兼容：后端字段 camelCase/snake_case
// ===========================
function normalizeMsg(raw = {}) {
  return {
    ...raw,
    message_id: raw.message_id ?? raw.messageId,
    biz_type: raw.biz_type ?? raw.bizType,
    biz_id: raw.biz_id ?? raw.bizId,
    event_type: raw.event_type ?? raw.eventType,
    deep_link: raw.deep_link ?? raw.deepLink,
    create_time: raw.create_time ?? raw.createTime,
    read_status: raw.read_status ?? raw.readStatus ?? 0,
    handle_status: raw.handle_status ?? raw.handleStatus ?? 0,
    payload: raw.payload ?? null
  }
}

function normalizeSummary(s = {}) {
  return {
    leaderTodo: s.leaderTodo ?? s.leader_todo ?? 0,
    adminTodo: s.adminTodo ?? s.admin_todo ?? 0,
    rejected: s.rejected ?? 0,
    feeConfirm: s.feeConfirm ?? s.fee_confirm ?? 0,
    feePaid: s.feePaid ?? s.fee_paid ?? 0,
    submitted: s.submitted ?? 0,
    unreadTotal: s.unreadTotal ?? s.unread_total ?? 0
  }
}

function normalizeTimeline(t = null) {
  if (!t) return null
  return {
    ...t,
    application_id: t.application_id ?? t.applicationId,
    applicant_id: t.applicant_id ?? t.applicantId,
    nodes: Array.isArray(t.nodes) ? t.nodes : []
  }
}

// ===========================
// Computed
// ===========================
const cards = computed(() => [
  { key: 'leaderTodo', title: '组长待审批', badge: '待办', level: 'warn', count: summary.leaderTodo, sub: '你需要处理的组长审批' },
  { key: 'adminTodo', title: '管理员待审批', badge: '待办', level: 'warn', count: summary.adminTodo, sub: '你需要处理的管理员审批' },
  { key: 'submitted', title: '已申请', badge: '记录', level: 'info', count: summary.submitted, sub: '你已成功提交的申请通知' },
  { key: 'rejected', title: '被驳回', badge: '关注', level: 'danger', count: summary.rejected, sub: '需要修改后再提交' },
  { key: 'feeConfirm', title: '缴费确认', badge: '待确认', level: 'warn', count: summary.feeConfirm, sub: '确认你申报项目是否缴费' },
  { key: 'feePaid', title: '已缴费', badge: '完成', level: 'ok', count: summary.feePaid, sub: '财务已完成缴费' }
])

const visibleCards = computed(() => cards.value.filter((c) => c.count > 0))
const totalPages = computed(() => Math.max(1, Math.ceil(total.value / pageSize.value)))

const isAllChecked = computed(() => {
  if (!messages.value.length) return false
  return messages.value.every((m) => checkedIds.value.includes(m.message_id))
})

const showApprovalFlow = computed(() => {
  if (!selected.value) return false
  if (selected.value.biz_type !== 'APPROVAL') return false
  if (!approvalFlow.value) return false
  return approvalFlow.value.applicant_id === currentUser.user_id
})

const todoTotal = computed(() => {
  return (summary.leaderTodo || 0) + (summary.adminTodo || 0) + (summary.feeConfirm || 0)
})

// ===========================
// Helpers
// ===========================
function isTodoType(eventType) {
  return ['LEADER_TODO', 'ADMIN_TODO', 'FEE_CONFIRM'].includes(eventType)
}

function eventTypeLabel(eventType) {
  const map = {
    LEADER_TODO: '组长待审批',
    ADMIN_TODO: '管理员待审批',
    APP_SUBMIT_SUCCESS: '申请提交成功',
    EMP_LEADER_APPROVED: '组长通过',
    EMP_LEADER_REJECTED: '组长驳回',
    EMP_ADMIN_APPROVED: '管理员通过',
    EMP_ADMIN_REJECTED: '管理员驳回',
    FEE_CONFIRM: '缴费确认',
    FEE_PAID: '已缴费'
  }
  return map[eventType] || eventType
}

function tagLevel(eventType) {
  if (String(eventType || '').includes('REJECTED')) return 'danger'
  if (String(eventType || '').includes('TODO')) return 'warn'
  if (eventType === 'FEE_CONFIRM') return 'warn'
  if (eventType === 'FEE_PAID') return 'ok'
  if (eventType === 'APP_SUBMIT_SUCCESS') return 'info'
  return 'info'
}

function primaryActionText(m) {
  if (m.event_type === 'FEE_CONFIRM') return '去确认缴费'
  if (m.event_type === 'FEE_PAID') return '查看缴费详情'
  if (m.event_type === 'LEADER_TODO' || m.event_type === 'ADMIN_TODO') return '去审批'
  if (m.event_type === 'APP_SUBMIT_SUCCESS') return '查看申请进度'
  return '前往业务页面'
}

function formatTime(dt, full = false) {
  const d = new Date(dt)
  if (Number.isNaN(d.getTime())) return String(dt || '')
  const y = d.getFullYear()
  const m = String(d.getMonth() + 1).padStart(2, '0')
  const day = String(d.getDate()).padStart(2, '0')
  const hh = String(d.getHours()).padStart(2, '0')
  const mm = String(d.getMinutes()).padStart(2, '0')
  return full ? `${y}-${m}-${day} ${hh}:${mm}` : `${m}-${day} ${hh}:${mm}`
}

function prettyJson(obj) {
  try {
    return JSON.stringify(obj, null, 2)
  } catch (e) {
    return String(obj)
  }
}

function stateClass(state) {
  if (state === 'DONE') return 'st-done'
  if (state === 'REJECTED') return 'st-rejected'
  if (state === 'PENDING') return 'st-pending'
  return ''
}
function stepClass(node) {
  return {
    done: node.state === 'DONE',
    pending: node.state === 'PENDING',
    rejected: node.state === 'REJECTED'
  }
}

// ===========================
// Actions
// ===========================
function onClickCard(key) {
  filters.quick = key
  if (key === 'leaderTodo') {
    filters.tab = 'todo'
    filters.eventType = 'LEADER_TODO'
  } else if (key === 'adminTodo') {
    filters.tab = 'todo'
    filters.eventType = 'ADMIN_TODO'
  } else if (key === 'submitted') {
    filters.tab = 'all'
    filters.eventType = 'APP_SUBMIT_SUCCESS'
  } else if (key === 'rejected') {
    filters.tab = 'all'
    filters.eventType = ''
    filters.keyword = ''
  } else if (key === 'feeConfirm') {
    filters.tab = 'todo'
    filters.eventType = 'FEE_CONFIRM'
  } else if (key === 'feePaid') {
    filters.tab = 'all'
    filters.eventType = 'FEE_PAID'
  }
  page.value = 1
  reload()
}

function setTab(t) {
  filters.tab = t
  page.value = 1
  reload()
}

function clearFilters() {
  filters.tab = 'all'
  filters.eventType = ''
  filters.keyword = ''
  filters.quick = ''
  page.value = 1
  reload()
}

function toggleAll(e) {
  const checked = e.target.checked
  checkedIds.value = checked ? messages.value.map((m) => m.message_id) : []
}

function toggleOne(id, e) {
  const checked = e.target.checked
  if (checked) checkedIds.value = Array.from(new Set([...checkedIds.value, id]))
  else checkedIds.value = checkedIds.value.filter((x) => x !== id)
}

async function openMessage(m) {
  selected.value = m
  if (m.read_status === 0) await markRead(m)

  if (m.biz_type === 'APPROVAL') {
    await loadApprovalFlow(m.biz_id)
  } else {
    approvalFlow.value = null
  }
}

async function batchMarkRead() {
  const ids = [...checkedIds.value]
  for (const id of ids) {
    const m = messages.value.find((x) => x.message_id === id)
    if (m) await markRead(m, true)
  }
  checkedIds.value = []
  await loadSummary()
}

// （保留原函数：现在 UI 不直接调用它了）
async function batchDelete() {
  const ids = [...checkedIds.value]
  for (const id of ids) {
    const m = messages.value.find((x) => x.message_id === id)
    if (m) await deleteOne(m, true)
  }
  checkedIds.value = []
  await loadSummary()
}

function goPage(p) {
  page.value = p
  reload()
}

function goBiz(m) {
  if (m.biz_type === 'APPROVAL') {
    router.push({ path: '/manager', query: { application_id: m.biz_id } })
    return
  }
  if (m.biz_type === 'RENEW') {
    router.push({ path: '/renew', query: { renew_id: m.biz_id } })
    return
  }
  router.push('/')
}

// ===========================
// Data loading
// ===========================
async function reload() {
  await Promise.all([loadSummary(), loadMessages()])
}

async function loadSummary() {
  const s = await apiFetchSummary()
  Object.assign(summary, normalizeSummary(s))
}

async function loadMessages() {
  loading.value = true
  try {
    const res = await apiFetchMessages({
      page: page.value,
      pageSize: pageSize.value,
      tab: filters.tab,
      eventType: filters.eventType,
      keyword: filters.keyword
    })
    messages.value = (res?.list || []).map(normalizeMsg)
    total.value = res?.total ?? 0
    checkedIds.value = []

    if (selected.value && !messages.value.find((x) => x.message_id === selected.value.message_id)) {
      selected.value = null
      approvalFlow.value = null
    }
  } finally {
    loading.value = false
  }
}

async function loadApprovalFlow(applicationId) {
  flowLoading.value = true
  try {
    const t = await apiFetchApprovalTimeline(applicationId)
    approvalFlow.value = normalizeTimeline(t)
  } finally {
    flowLoading.value = false
  }
}

async function markRead(m, silent = false) {
  if (m.read_status === 1) return
  await apiMarkRead(m.message_id)
  m.read_status = 1
  if (!silent) await loadSummary()
}

async function markHandled(m) {
  if (m.handle_status === 1) return
  await apiMarkHandled(m.message_id)
  m.handle_status = 1
  m.read_status = 1
  await loadSummary()
}

async function deleteOne(m, silent = false) {
  await apiDeleteMessage(m.message_id)
  messages.value = messages.value.filter((x) => x.message_id !== m.message_id)
  total.value = Math.max(0, total.value - 1)

  if (selected.value?.message_id === m.message_id) {
    selected.value = null
    approvalFlow.value = null
  }
  if (!silent) await loadSummary()
}

watch(
    () => selected.value?.biz_type,
    (v) => {
      if (v !== 'APPROVAL') approvalFlow.value = null
    }
)

onMounted(() => {
  window.addEventListener('keydown', onKeydown)
  reload()
})

onBeforeUnmount(() => {
  window.removeEventListener('keydown', onKeydown)
})
</script>

<style lang="less" scoped>
/* ====== 样式与你提供的一致 ====== */
.msg-center {
  display: flex;
  flex-direction: column;
  gap: 14px;
  min-height: 0;
}

.cards {
  display: grid;
  grid-template-columns: repeat(6, minmax(0, 1fr));
  gap: 12px;
}

.card {
  border: 1px solid #e5e7eb;
  border-radius: 14px;
  padding: 14px 14px 12px;
  background: #fff;
  cursor: pointer;
  transition: transform 0.12s ease, border-color 0.12s ease, box-shadow 0.12s ease;
  user-select: none;
}
.card.tip {
  cursor: default;
}
.card:hover {
  transform: translateY(-1px);
  box-shadow: 0 10px 22px rgba(0, 0, 0, 0.05);
}
.card.active {
  border-color: #1f8ff4;
  box-shadow: 0 0 0 3px rgba(31, 143, 244, 0.12);
}

.card-top {
  display: flex;
  align-items: center;
  justify-content: space-between;
}
.card-title {
  font-weight: 700;
  color: #111827;
}
.card-badge {
  font-size: 12px;
  padding: 3px 8px;
  border-radius: 999px;
  border: 1px solid #e5e7eb;
  background: #f9fafb;
  color: #374151;
}
.badge-info {
  background: #eef6ff;
  border-color: #cfe6ff;
  color: #1f5fbf;
}
.badge-warn {
  background: #fff7ed;
  border-color: #fed7aa;
  color: #9a3412;
}
.badge-danger {
  background: #fef2f2;
  border-color: #fecaca;
  color: #991b1b;
}
.badge-ok {
  background: #ecfdf5;
  border-color: #bbf7d0;
  color: #166534;
}

.card-count {
  margin-top: 10px;
  font-size: 26px;
  font-weight: 800;
}
.card-sub {
  margin-top: 6px;
  font-size: 12px;
  color: #6b7280;
}

.toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 12px;
  flex-wrap: wrap;
}
.tabs {
  display: flex;
  align-items: center;
  gap: 8px;
}
.tab {
  padding: 8px 12px;
  border-radius: 10px;
  border: 1px solid #e5e7eb;
  background: #fff;
  cursor: pointer;
  font-weight: 600;
}
.tab.active {
  border-color: #1f8ff4;
  background: rgba(31, 143, 244, 0.08);
}
.pill {
  margin-left: 6px;
  padding: 2px 8px;
  border-radius: 999px;
  background: #111827;
  color: #fff;
  font-size: 12px;
}

.filters {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;
}
.select,
.input {
  height: 36px;
  border-radius: 10px;
  border: 1px solid #e5e7eb;
  padding: 0 10px;
  outline: none;
}
.input {
  width: 240px;
}

.btn {
  height: 36px;
  border-radius: 10px;
  border: 1px solid #e5e7eb;
  background: #111827;
  color: #fff;
  padding: 0 12px;
  cursor: pointer;
  font-weight: 600;
}
.btn.ghost {
  background: #fff;
  color: #111827;
}
.btn.danger {
  background: #ef4444;
  border-color: #ef4444;
}
.btn:disabled {
  opacity: 0.55;
  cursor: not-allowed;
}

.body {
  display: grid;
  grid-template-columns: 1.4fr 1fr;
  gap: 14px;
  min-height: 0;
  flex: 1;
}

.list {
  border: 1px solid #e5e7eb;
  border-radius: 14px;
  overflow: hidden;
  min-height: 0;
  display: flex;
  flex-direction: column;
}
.list-head {
  padding: 10px 12px;
  border-bottom: 1px solid #eef2f7;
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: #fafafa;
}
.list-head .left {
  display: flex;
  align-items: center;
  gap: 10px;
}
.check {
  display: flex;
  align-items: center;
  gap: 6px;
  user-select: none;
  color: #374151;
}
.mini {
  height: 30px;
  border-radius: 10px;
  border: 1px solid #e5e7eb;
  background: #fff;
  padding: 0 10px;
  cursor: pointer;
}
.mini:disabled {
  opacity: 0.55;
  cursor: not-allowed;
}
.hint {
  font-size: 12px;
  color: #6b7280;
}
.empty {
  padding: 22px;
  text-align: center;
  color: #6b7280;
}

.items {
  overflow: auto;
  min-height: 0;
}
.item {
  display: grid;
  grid-template-columns: 34px 1fr 120px;
  gap: 10px;
  padding: 12px;
  border-bottom: 1px solid #f1f5f9;
  cursor: pointer;
  transition: background 0.12s ease;
}
.item:hover {
  background: #fafafa;
}
.item.active {
  background: rgba(31, 143, 244, 0.08);
}
.item.unread .title {
  font-weight: 800;
}
.item-left {
  display: grid;
  place-items: start center;
  padding-top: 4px;
}

.item-main .row1 {
  display: flex;
  align-items: center;
  gap: 10px;
  min-width: 0;
}
.title {
  color: #111827;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}
.row2 .content {
  font-size: 13px;
  color: #6b7280;
  margin-top: 6px;
  display: -webkit-box;
  -webkit-line-clamp: 1;
  -webkit-box-orient: vertical;
  overflow: hidden;
}
.row3 {
  margin-top: 8px;
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 12px;
  color: #6b7280;
}
.todo {
  padding: 2px 8px;
  border-radius: 999px;
  background: #fff7ed;
  color: #9a3412;
}
.done {
  padding: 2px 8px;
  border-radius: 999px;
  background: #ecfdf5;
  color: #166534;
}

.item-actions {
  display: flex;
  justify-content: flex-end;
  gap: 8px;
  align-items: center;
}
.icon {
  width: 34px;
  height: 34px;
  border-radius: 10px;
  border: 1px solid #e5e7eb;
  background: #fff;
  cursor: pointer;
}

.tag {
  font-size: 12px;
  padding: 2px 8px;
  border-radius: 999px;
  border: 1px solid #e5e7eb;
  background: #f9fafb;
  color: #374151;
  flex: none;
}
.tag-info {
  background: #eef6ff;
  border-color: #cfe6ff;
  color: #1f5fbf;
}
.tag-warn {
  background: #fff7ed;
  border-color: #fed7aa;
  color: #9a3412;
}
.tag-danger {
  background: #fef2f2;
  border-color: #fecaca;
  color: #991b1b;
}
.tag-ok {
  background: #ecfdf5;
  border-color: #bbf7d0;
  color: #166534;
}

.pager {
  padding: 10px 12px;
  border-top: 1px solid #eef2f7;
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: #fafafa;
}
.page {
  font-size: 12px;
  color: #6b7280;
}

.detail {
  border: 1px solid #e5e7eb;
  border-radius: 14px;
  overflow: hidden;
  min-height: 0;
  background: #fff;
  display: flex;
}
.detail-empty {
  flex: 1;
  display: grid;
  place-items: center;
  padding: 24px;
  color: #6b7280;
  gap: 10px;
}
.detail-empty .emoji {
  font-size: 40px;
}

.detail-panel {
  flex: 1;
  display: flex;
  flex-direction: column;
  min-height: 0;
}
.detail-head {
  padding: 14px 14px 10px;
  border-bottom: 1px solid #eef2f7;
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 10px;
}
.detail-title {
  display: flex;
  flex-direction: column;
  gap: 8px;
  min-width: 0;
}
.detail-title h3 {
  margin: 0;
  font-size: 16px;
  color: #111827;
  line-height: 1.3;
}
.close {
  width: 36px;
  height: 36px;
  border-radius: 10px;
  border: 1px solid #e5e7eb;
  background: #fff;
  cursor: pointer;
}

.detail-meta {
  padding: 10px 14px;
  display: grid;
  grid-template-columns: 1fr;
  gap: 8px;
  border-bottom: 1px solid #eef2f7;
  background: #fafafa;
}
.meta-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
  font-size: 13px;
}
.meta-item .k {
  color: #6b7280;
}
.meta-item .v {
  color: #111827;
  font-weight: 600;
}

.detail-body {
  padding: 14px;
  overflow: auto;
  min-height: 0;
  display: flex;
  flex-direction: column;
  gap: 14px;
}
.section-title {
  font-weight: 800;
  color: #111827;
  margin-bottom: 8px;
}
.section-content {
  color: #374151;
  line-height: 1.6;
  font-size: 14px;
}
.payload {
  background: #0b1220;
  color: #e5e7eb;
  padding: 12px;
  border-radius: 12px;
  overflow: auto;
  font-size: 12px;
}

.detail-actions {
  padding: 12px 14px;
  border-top: 1px solid #eef2f7;
  display: flex;
  gap: 10px;
  justify-content: flex-end;
  flex-wrap: wrap;
}

.flow-loading {
  padding: 10px 0;
  color: #6b7280;
  font-size: 13px;
}
.stepper {
  display: flex;
  flex-direction: column;
  gap: 10px;
}
.step {
  display: grid;
  grid-template-columns: 26px 1fr;
  gap: 10px;
  align-items: start;
  padding: 10px;
  border: 1px solid #eef2f7;
  border-radius: 12px;
  background: #fff;
}
.step.done {
  border-color: #bbf7d0;
  background: #ecfdf5;
}
.step.pending {
  border-color: #fed7aa;
  background: #fff7ed;
}
.step.rejected {
  border-color: #fecaca;
  background: #fef2f2;
}
.dot {
  width: 26px;
  height: 26px;
  border-radius: 10px;
  display: grid;
  place-items: center;
  background: #111827;
  color: #fff;
  font-weight: 700;
  font-size: 12px;
}
.step.done .dot {
  background: #16a34a;
}
.step.pending .dot {
  background: #f97316;
}
.step.rejected .dot {
  background: #ef4444;
}
.info .line1 {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
}
.label {
  font-weight: 800;
  color: #111827;
}
.state {
  font-size: 12px;
  padding: 2px 8px;
  border-radius: 999px;
  border: 1px solid #e5e7eb;
  background: #fff;
}
.st-done {
  border-color: #bbf7d0;
  color: #166534;
}
.st-pending {
  border-color: #fed7aa;
  color: #9a3412;
}
.st-rejected {
  border-color: #fecaca;
  color: #991b1b;
}
.info .line2 {
  margin-top: 6px;
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
}
.muted {
  color: #6b7280;
  font-size: 12px;
}
.opinion {
  margin-top: 8px;
  color: #991b1b;
  font-size: 13px;
  font-weight: 600;
}

/* ===== Confirm Modal ===== */
.modal-mask {
  position: fixed;
  inset: 0;
  background: rgba(17, 24, 39, 0.45);
  display: grid;
  place-items: center;
  z-index: 999;
}
.modal {
  width: min(420px, calc(100vw - 24px));
  background: #fff;
  border-radius: 14px;
  border: 1px solid #e5e7eb;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.18);
  padding: 16px;
}
.modal-title {
  font-weight: 800;
  color: #111827;
  font-size: 16px;
}
.modal-desc {
  margin-top: 8px;
  color: #6b7280;
  font-size: 13px;
  line-height: 1.6;
}
.modal-actions {
  margin-top: 14px;
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}

@media (max-width: 1200px) {
  .cards {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
  .body {
    grid-template-columns: 1fr;
  }
}
</style>
