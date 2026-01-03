<template>
  <DashboardLayout pageTitle="个人中心">
    <div class="personal-grid">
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

      <!-- 右侧区域 -->
      <div class="right-section">
        <!-- 蓝色个人卡片 -->
        <div class="user-profile-card">
          <div class="profile-header-actions">
            <button class="icon-btn-transparent">⋮</button>
          </div>
          <div class="avatar-container">
            <img src="https://picsum.photos/200/200?random=1" alt="头像" class="big-avatar" />
            <button class="avatar-add-btn">+</button>
          </div>
          <div class="profile-name">My Account</div>
          <div class="profile-desc">XXXG 港澳业务拓展组员工 直客销售</div>
        </div>

        <!-- 团队成员列表 -->
        <div class="team-members-list">
          <div class="list-header">
            <h3>团队成员</h3>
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
          <div class="members">
            <div class="member-item" v-for="member in teamMembers" :key="member.id">
              <img :src="`https://picsum.photos/200/200?random=${member.id}`" alt="头像" class="member-avatar" />
              <div class="member-info">
                <div class="member-name">{{ member.name }}</div>
                <div class="member-role">{{ member.role }}</div>
              </div>
            </div>
          </div>
        </div>

        <!-- 底部按钮 -->
        <div class="bottom-actions">
          <button class="action-btn">加入团队</button>
          <button class="action-btn">退出团队</button>
          <button class="action-btn">邀请新成员</button>
        </div>
      </div>
    </div>
  </DashboardLayout>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import request from '../utils/request'
import DashboardLayout from '../components/DashboardLayout.vue'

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
.personal-grid {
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

.right-section {
  grid-area: team;
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.user-profile-card {
  background: #0052d9; /* 腾讯蓝风格 */
  color: #fff;
  border-radius: 12px;
  padding: 20px;
  display: flex;
  flex-direction: column;
  align-items: center;
  position: relative;
  min-height: 200px;
}

.profile-header-actions {
  position: absolute;
  top: 16px;
  right: 16px;
}

.icon-btn-transparent {
  background: transparent;
  border: none;
  color: #fff;
  font-size: 20px;
  cursor: pointer;
}

.avatar-container {
  position: relative;
  margin-bottom: 16px;
  margin-top: 10px;
}

.big-avatar {
  width: 80px;
  height: 80px;
  border-radius: 50%;
  border: 2px solid rgba(255, 255, 255, 0.2);
}

.avatar-add-btn {
  position: absolute;
  bottom: 0;
  right: 0;
  width: 24px;
  height: 24px;
  background: #2563eb; /* 稍微亮一点的蓝 */
  border: 2px solid #fff;
  border-radius: 50%;
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 16px;
  cursor: pointer;
}

.profile-name {
  font-size: 18px;
  font-weight: 600;
  margin-bottom: 8px;
}

.profile-desc {
  font-size: 12px;
  opacity: 0.8;
  text-align: center;
  line-height: 1.4;
}

.team-members-list {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  flex: 1; /* 占据剩余空间 */
}

.list-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.list-header h3 {
  font-size: 16px;
  color: #333;
  font-weight: 600;
}

.members {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.member-item {
  display: flex;
  align-items: center;
  gap: 12px;
}

.member-avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
}

.member-info {
  display: flex;
  flex-direction: column;
}

.member-name {
  font-size: 14px;
  color: #333;
  font-weight: 500;
}

.member-role {
  font-size: 12px;
  color: #999;
}

.bottom-actions {
  display: flex;
  gap: 10px;
}

.action-btn {
  flex: 1;
  background: #0052d9;
  color: #fff;
  border: none;
  padding: 10px 0;
  border-radius: 4px;
  font-size: 12px;
  cursor: pointer;
  text-align: center;
}

.action-btn:hover {
  background: #003bb3;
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
  .personal-grid {
    grid-template-columns: 1fr;
    grid-template-areas:
      "welcome"
      "info"
      "patent"
      "team";
  }
}
</style>