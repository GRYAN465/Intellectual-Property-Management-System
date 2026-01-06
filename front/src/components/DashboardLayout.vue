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
        <!-- 动态仪表盘 -->
        <router-link
            :to="userStore.userInfo.role === 'admin' ? '/manager' : '/userShow'"
            class="nav-item"
            active-class="active"
        >
          <span class="icon">🏠</span>{{ userStore.userInfo.role === 'admin' ? '管理员仪表盘' : '个人仪表盘' }}
        </router-link>

        <!-- 管理员可见：专利处理页 -->
        <router-link v-if="isAdmin" to="/manager" class="nav-item" active-class="active">
          <span class="icon">📄</span>专利处理页
        </router-link>

        <!-- 普通用户可见区域：申请页+续费+续费记录 -->
        <template v-if="!isAdmin">
          <!-- 一级菜单：知识产权申请页 -->
          <div class="nav-group" :class="{ open: isApplyOpen }">
            <div class="nav-item nav-item-parent" :class="{ active: isApplyActive }" @click="toggleApply">
              <span class="icon">📝</span>
              <span class="nav-text">知识产权申请页</span>
              <span class="chev">{{ isApplyOpen ? '▾' : '▸' }}</span>
            </div>
            <!-- 二级菜单 -->
            <div class="nav-sublist">
              <router-link to="/PatentApplication" class="nav-subitem" active-class="active">
                <span class="dot"></span>专利申请
              </router-link>
              <router-link to="/TrademarkApplication" class="nav-subitem" active-class="active">
                <span class="dot"></span>商标申请
              </router-link>
              <router-link to="/CopyrightApplication" class="nav-subitem" active-class="active">
                <span class="dot"></span>著作权申请
              </router-link>
            </div>
          </div>
          <!-- 知识产权续费 -->
          <router-link to="/ipRenew" class="nav-item" active-class="active">
            <span class="icon">🔁</span>知识产权续费
          </router-link>
        </template>

        <!-- 续费记录 -->
        <router-link to="/ipRenewRecord" class="nav-item" active-class="active">
          <span class="icon">📜</span>续费记录
        </router-link>
        <!-- 所有角色可见：搜索页 -->
        <router-link to="/search" class="nav-item" active-class="active">
          <span class="icon">🔍</span>搜索页
        </router-link>

        <!-- 所有角色可见：消息中心 -->
        <router-link to="/message" class="nav-item" active-class="active">
          <span class="icon">🔔</span>消息中心
        </router-link>
      </nav>

      <!-- 普通用户可见：个人中心导航组 -->
      <template v-if="!isAdmin">
        <div class="nav-section">个人中心</div>
        <nav class="nav-list">
          <router-link to="/personal" class="nav-item" active-class="active">
            <span class="icon">👤</span>个人中心
          </router-link>
        </nav>
      </template>
    </aside>

    <main class="main">
      <header class="topbar">
        <div class="topbar-left">
          <div class="crumb">首页 / {{ pageTitle }}</div>
          <h2 class="page-title">{{ pageTitle }}</h2>
        </div>
        <div class="topbar-right">
          <button class="icon-btn" aria-label="search">
            <span>🔍</span>
          </button>
          <button class="icon-btn" aria-label="notification">
            <span>🔔</span>
          </button>
          <!-- 改造用户区域：新增退出登录下拉菜单 -->
          <div class="user" @click="toggleLogoutMenu">
            <div class="user-avatar">U</div>
            <div class="user-name">{{ userStore.userInfo.name || 'User' }}</div>
            <!-- 退出登录菜单（默认隐藏） -->
            <div class="logout-menu" v-show="showLogoutMenu">
              <button class="logout-btn" @click.stop="handleLogout">退出登录</button>
            </div>
          </div>
        </div>
      </header>

      <section class="content">
        <slot></slot>
      </section>
    </main>
  </div>
</template>

<script setup>
import {computed, ref, watch} from 'vue'
import {useRoute, useRouter} from 'vue-router'
import {useUserStore} from '@/store/userStore' // 引入用户仓库

defineProps({
  pageTitle: {
    type: String,
    default: '页面'
  }
})

const route = useRoute()
const router = useRouter()
const userStore = useUserStore() // 实例化用户仓库

// 核心：管理员判断计算属性
const isAdmin = computed(() => userStore.userInfo.role === 'admin')

// 二级路由集合：用于自动高亮父级、自动展开
const applyRoutes = ['/PatentApplication', '/TrademarkApplication', '/CopyrightApplication']

const isApplyActive = computed(() => applyRoutes.includes(route.path))

// 展开状态：若当前在申请相关页面，自动保持展开
const isApplyOpen = ref(false)

// 控制退出登录菜单显隐
const showLogoutMenu = ref(false)

// 仅普通用户时监听申请页路由展开
watch(
    () => route.path,
    (p) => {
      if (!isAdmin.value && applyRoutes.includes(p)) isApplyOpen.value = true
    },
    {immediate: true}
)

const toggleApply = () => {
  isApplyOpen.value = !isApplyOpen.value
}

// 切换退出登录菜单显示/隐藏
const toggleLogoutMenu = () => {
  showLogoutMenu.value = !showLogoutMenu.value
}

// 退出登录逻辑
const handleLogout = () => {
  try {
    userStore.logout() // 调用仓库的退出方法
    router.push('/auth?type=login') // 跳转到登录页
    alert('退出登录成功！') // 提示用户
    showLogoutMenu.value = false // 关闭下拉菜单
  } catch (error) {
    console.error('退出登录失败：', error)
    alert('退出登录失败，请重试！')
  }
}

// 监听角色变化，防止管理员进入普通用户页面
watch(isAdmin, () => {
  if (isAdmin.value && applyRoutes.includes(route.path)) {
    router.push('/manager')
  }
})
</script>

<style lang="less" scoped>
.ip-dashboard {
  display: grid;
  grid-template-columns: 230px 1fr;
  height: 100vh; /* ✅ 关键：固定视口高度 */
  overflow: hidden; /* ✅ 关键：整体不滚动，滚动交给右侧 main */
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

  position: sticky; /* ✅ 关键：侧边栏固定 */
  top: 0;
  height: 100vh; /* ✅ 关键：填满视口 */
  overflow-y: auto; /* ✅ 侧边栏内容多时自己滚 */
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

/* ✅ 申请页父级 + 子级样式 */
.nav-group {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.nav-item-parent {
  cursor: pointer;
  user-select: none;
}

.chev {
  margin-left: auto;
  opacity: 0.85;
  font-size: 12px;
}

.nav-sublist {
  display: none;
  padding-left: 12px;
  margin-top: -2px;
  gap: 8px;
  flex-direction: column;
}

.nav-group.open .nav-sublist {
  display: flex;
}

.nav-subitem {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 9px 12px;
  border-radius: 10px;
  color: #cbd5e1;
  text-decoration: none;
  transition: background 0.2s ease, color 0.2s ease;
  background: rgba(255, 255, 255, 0.02);
}

.nav-subitem:hover {
  background: #232b3a;
}

.nav-subitem.active {
  background: rgba(31, 143, 244, 0.22);
  color: #fff;
  border: 1px solid rgba(31, 143, 244, 0.35);
}

.dot {
  width: 6px;
  height: 6px;
  border-radius: 999px;
  background: #6b7280;
}

.main {
  display: flex;
  flex-direction: column;
  padding: 20px 26px;
  gap: 18px;

  height: 100vh; /* ✅ 关键：右侧固定高度 */
  overflow-y: auto; /* ✅ 关键：右侧滚动 */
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
  cursor: pointer;
  position: relative; /* 为下拉菜单定位 */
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

/* 新增：退出登录菜单样式 */
.logout-menu {
  position: absolute;
  top: 100%;
  right: 0;
  margin-top: 8px;
  width: 120px;
  background: #fff;
  border-radius: 10px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
  z-index: 100;
  border: 1px solid #e5e7eb;
}

.logout-btn {
  width: 100%;
  padding: 8px 12px;
  border: none;
  background: transparent;
  text-align: left;
  cursor: pointer;
  font-size: 14px;
  color: #1f2937;
  border-radius: 8px;
  margin: 2px;
  box-sizing: border-box;
}

.logout-btn:hover {
  background: #f5f7fa;
}

.content {
  background: #fff;
  border-radius: 16px;
  padding: 18px;
  box-shadow: 0 10px 24px rgba(0, 0, 0, 0.04);
  display: flex;
  flex-direction: column;
  gap: 14px;
  min-height: 0; /* 防止内容溢出 */
  flex: 1;
}

@media (max-width: 1200px) {
  .ip-dashboard {
    grid-template-columns: 1fr;
    height: auto;
    overflow: visible;
  }

  .sidebar {
    display: none;
    position: static;
    height: auto;
    overflow: visible;
  }

  .main {
    height: auto;
    overflow: visible;
  }
}
</style>