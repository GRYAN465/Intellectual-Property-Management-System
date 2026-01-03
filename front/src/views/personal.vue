<template>
  <div class="ip-dashboard">
    <!-- 侧边栏（复用原有样式） -->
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
        <a class="nav-item" href="javascript:;"><span class="icon">🔍</span>搜索页</a>
        <a class="nav-item" href="javascript:;"><span class="icon">📒</span>撤销记录页</a>
        <a class="nav-item" href="javascript:;"><span class="icon">➕</span>更多</a>
      </nav>

      <div class="nav-section">个人中心</div>
      <nav class="nav-list">
        <a class="nav-item active" href="javascript:;"><span class="icon">👤</span>个人中心</a>
      </nav>
    </aside>

    <!-- 主内容区 -->
    <main class="main">
      <!-- 顶部栏（调整标题为个人中心） -->
      <header class="topbar">
        <div class="topbar-left">
          <div class="crumb">首页 / 个人中心</div>
          <h2 class="page-title">个人中心</h2>
        </div>
        <div class="topbar-right">
          <button class="icon-btn" aria-label="search">
            <span>🔍</span>
          </button>
          <button class="icon-btn" aria-label="notification">
            <span>🔔</span>
          </button>
          <div class="user">
            <div class="user-avatar">
              <!-- 模拟用户头像（可替换为真实头像） -->
              <img src="https://picsum.photos/200/200?random=1" alt="头像" style="width:100%;height:100%;border-radius:8px;" />
            </div>
            <div class="user-name">{{ userInfo.real_name }}</div>
          </div>
        </div>
      </header>

      <!-- 内容区（替换为个人中心结构） -->
      <section class="content">
        <!-- 欢迎栏 -->
        <div class="welcome-bar">
          <span>Hi, {{ userInfo.real_name }}</span>
          <span class="welcome-desc">下午好，今天是你加入公司的第 100 天～</span>
        </div>

        <!-- 个人信息卡片 -->
        <div class="info-card">
          <div class="card-header">
            <h3>个人信息</h3>
            <button class="edit-btn" aria-label="编辑信息">✏️</button>
          </div>
          <div class="info-grid">
            <div class="info-item">
              <label>真实姓名</label>
              <span>{{ userInfo.real_name }}</span>
            </div>
            <div class="info-item">
              <label>职位</label>
              <span>{{ userInfo.position }}</span>
            </div>
            <div class="info-item">
              <label>手机号码</label>
              <span>{{ userInfo.phone || '未填写' }}</span>
            </div>
            <div class="info-item">
              <label>办公邮箱</label>
              <span>{{ userInfo.email || '未填写' }}</span>
            </div>
            <div class="info-item">
              <label>账号权限</label>
              <span>{{ userInfo.role_code === 1 ? '管理员' : '普通用户' }}</span>
            </div>
            <div class="info-item">
              <label>所属团队</label>
              <span>{{ userInfo.teams.join('、') }}</span>
            </div>
          </div>
          <button class="pwd-btn">修改密码</button>
        </div>

        <!-- 团队已申请专利模块 -->
        <div class="patent-card">
          <div class="card-header">
            <h3>团队已申请专利</h3>
            <div ref="teamSelect" class="select" @click.stop="toggleTeamDropdown">
              <span>选择团队</span>
              <span class="caret">▾</span>
              <div v-if="teamDropdownVisible" class="select-menu">
                <div
                    v-for="option in teamOptions"
                    :key="option.value"
                    class="select-item"
                    @click.stop="setTeam(option.value)"
                >
                  {{ option.label }}
                </div>
              </div>
            </div>
          </div>
          <div class="table-card">
            <table>
              <thead>
              <tr>
                <th>专利名称</th>
                <th>申请人</th>
                <th>申请团队</th>
                <th class="align-right">操作</th>
              </tr>
              </thead>
              <tbody>
              <tr v-for="patent in teamPatents" :key="patent.id">
                <td>{{ patent.name }}</td>
                <td>{{ patent.applicant }}</td>
                <td>{{ patent.team }}</td>
                <td class="align-right">
                  <a href="javascript:;" class="link">详情</a>
                </td>
              </tr>
              </tbody>
            </table>
            <!-- 分页（复用原有样式） -->
            <div class="table-footer">
              <div class="pagination">
                <button class="pager" :disabled="currentPage === 1" @click="jumpTo(currentPage - 1)">‹</button>
                <button class="pager" :class="{ active: p === currentPage }" v-for="p in [1,50,51,52,53,54]" :key="p" @click="jumpTo(p)">{{ p }}</button>
                <button class="pager" @click="jumpTo(currentPage + 1)" :disabled="currentPage === 90">›</button>
                <span class="pager ghost">...</span>
                <button class="pager">90</button>
              </div>
            </div>
          </div>
        </div>

        <!-- 右侧团队成员卡片（复用原有样式） -->
        <div class="team-card">
          <div class="card-header">
            <h3>My Account</h3>
            <button class="add-btn" aria-label="添加">+</button>
          </div>
          <div class="account-desc">
            {{ userInfo.real_name }} {{ userInfo.position }} 直属销售
          </div>
          <div class="member-list">
            <div class="member-item" v-for="member in teamMembers" :key="member.id">
              <div class="member-avatar">
                <img :src="`https://picsum.photos/200/200?random=${member.id}`" alt="头像" />
              </div>
              <div class="member-info">
                <div class="member-name">{{ member.name }}</div>
                <div class="member-role">{{ member.role }}</div>
              </div>
            </div>
          </div>
          <div class="team-actions">
            <button class="team-btn">加入团队</button>
            <button class="team-btn">退出团队</button>
            <button class="team-btn">邀请新成员</button>
          </div>
        </div>
      </section>
    </main>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import request from '../utils/request'

// 用户信息（模拟，实际从接口获取）
const userInfo = ref({
  real_name: "朱一新",
  position: "产品经理",
  phone: "+86 13923734567",
  email: "Account@tencent.com",
  role_code: 0,
  teams: ["李四团队", "王五团队"],
})

// 团队选项
const teamOptions = [
  { label: "一级选项", value: "1" },
  { label: "二级选项", value: "2" },
  { label: "三级选项", value: "3" }
]
const teamDropdownVisible = ref(false)
const teamSelect = ref(null)

// 团队专利数据
const teamPatents = ref([
  { id: 1, name: "专利二", applicant: "张三", team: "李四团队" },
  { id: 2, name: "专利三", applicant: "张三", team: "李四团队" },
  { id: 3, name: "专利四", applicant: "张三", team: "李四团队" },
  { id: 4, name: "专利四", applicant: "张三", team: "李四团队" },
])

// 团队成员数据
const teamMembers = ref([
  { id: 1, name: "lemonli", role: "直客销售 港澳业务拓展" },
  { id: 2, name: "michaeltan", role: "前端开发 前台研发组员工" },
  { id: 3, name: "jacoyang", role: "技术产品 产品组员工" },
  { id: 4, name: "ponyma", role: "产品运营 港澳业务拓展组员工" },
])

// 分页
const currentPage = ref(52)

// 团队下拉菜单
const toggleTeamDropdown = () => {
  teamDropdownVisible.value = !teamDropdownVisible.value
}
const setTeam = (value) => {
  teamDropdownVisible.value = false
}

// 分页跳转
const jumpTo = (page) => {
  if (page < 1 || page > 90) return
  currentPage.value = page
}

// 点击外部关闭下拉菜单
const handleOutside = (event) => {
  if (!teamSelect.value) return
  const isInside = teamSelect.value.contains(event.target)
  if (!isInside) teamDropdownVisible.value = false
}

onMounted(() => {
  document.addEventListener('click', handleOutside)
})
onUnmounted(() => {
  document.removeEventListener('click', handleOutside)
})
</script>

<style lang="less" scoped>
/* 复用原有基础样式 */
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
  overflow: hidden;
}

.content {
  background: #fff;
  border-radius: 16px;
  padding: 18px;
  box-shadow: 0 10px 24px rgba(0, 0, 0, 0.04);
  display: grid;
  grid-template-columns: 1fr 280px;
  grid-template-areas:
    "welcome welcome"
    "info team"
    "patent team";
  gap: 20px;
}

/* 个人中心新增样式 */
.welcome-bar {
  grid-area: welcome;
  padding: 16px 20px;
  background: #f9fafb;
  border-radius: 12px;
  display: flex;
  align-items: center;
  gap: 10px;
}
.welcome-desc {
  color: #6b7280;
  font-size: 14px;
}

.info-card {
  grid-area: info;
  background: #fff;
  border: 1px solid #e5e7eb;
  border-radius: 12px;
  padding: 20px;
}
.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 16px;
}
.card-header h3 {
  font-size: 16px;
  font-weight: 700;
}
.edit-btn {
  background: transparent;
  border: none;
  cursor: pointer;
  font-size: 16px;
}
.info-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16px 24px;
  margin-bottom: 20px;
}
.info-item {
  display: flex;
  flex-direction: column;
  gap: 4px;
}
.info-item label {
  font-size: 13px;
  color: #6b7280;
}
.info-item span {
  font-size: 14px;
  color: #1f2937;
}
.pwd-btn {
  padding: 8px 16px;
  border: none;
  background: #eef2ff;
  color: #2563eb;
  border-radius: 8px;
  cursor: pointer;
}

.patent-card {
  grid-area: patent;
  background: #fff;
  border: 1px solid #e5e7eb;
  border-radius: 12px;
  padding: 20px;
}
.table-card {
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  overflow: hidden;
  margin-top: 12px;
}
table {
  width: 100%;
  border-collapse: collapse;
}
thead {
  background: #f9fafb;
}
th, td {
  padding: 12px 16px;
  font-size: 14px;
  border-bottom: 1px solid #f1f5f9;
}
.align-right {
  text-align: right;
}
.link {
  color: #2563eb;
  text-decoration: none;
}
.table-footer {
  display: flex;
  justify-content: flex-end;
  padding: 12px 16px;
}

.team-card {
  grid-area: team;
  background: #2563eb;
  color: #fff;
  border-radius: 12px;
  padding: 20px;
  height: fit-content;
}
.team-card .card-header {
  margin-bottom: 12px;
}
.team-card .card-header h3 {
  color: #fff;
}
.add-btn {
  background: rgba(255,255,255,0.2);
  border: none;
  color: #fff;
  width: 24px;
  height: 24px;
  border-radius: 6px;
  cursor: pointer;
}
.account-desc {
  font-size: 13px;
  opacity: 0.8;
  margin-bottom: 20px;
}
.member-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
  margin-bottom: 20px;
}
.member-item {
  display: flex;
  align-items: center;
  gap: 10px;
}
.member-avatar {
  width: 32px;
  height: 32px;
  border-radius: 8px;
  overflow: hidden;
}
.member-info {
  display: flex;
  flex-direction: column;
  gap: 2px;
}
.member-name {
  font-size: 14px;
  font-weight: 500;
}
.member-role {
  font-size: 12px;
  opacity: 0.8;
}
.team-actions {
  display: flex;
  flex-direction: column;
  gap: 8px;
}
.team-btn {
  padding: 6px 12px;
  background: rgba(255,255,255,0.2);
  border: none;
  color: #fff;
  border-radius: 6px;
  cursor: pointer;
  font-size: 12px;
}

.select {
  position: relative;
  min-width: 100px;
  padding: 6px 10px;
  background: #f9fafb;
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 8px;
  color: #374151;
  font-size: 14px;
}
.select-menu {
  position: absolute;
  top: calc(100% + 8px);
  left: 0;
  right: 0;
  background: #fff;
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
  z-index: 10;
  overflow: hidden;
}
.select-item {
  padding: 8px 10px;
  cursor: pointer;
  font-size: 14px;
}
.select-item:hover {
  background: #eef2ff;
  color: #4338ca;
}

.pagination {
  display: flex;
  align-items: center;
  gap: 6px;
}
.pager {
  min-width: 28px;
  height: 28px;
  border-radius: 6px;
  border: 1px solid #e5e7eb;
  background: #fff;
  cursor: pointer;
  font-size: 13px;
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
.pager.ghost {
  border: none;
  background: transparent;
  cursor: default;
}

/* 响应式适配 */
@media (max-width: 1200px) {
  .ip-dashboard {
    grid-template-columns: 1fr;
  }
  .sidebar {
    display: none;
  }
  .content {
    grid-template-columns: 1fr;
    grid-template-areas:
      "welcome"
      "info"
      "patent"
      "team";
  }
}
</style>