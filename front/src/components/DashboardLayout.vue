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
        <router-link to="/" class="nav-item" active-class="active">
          <span class="icon">🏠</span>仪表盘
        </router-link>
        <router-link to="/manager" class="nav-item" active-class="active">
          <span class="icon">📄</span>专利处理页
        </router-link>

        <router-link to="/PatentApplication" class="nav-item" active-class="active">
          <span class="icon">📝</span>专利申请页
        </router-link>
        <router-link to="/TrademarkApplication" class="nav-item" active-class="active">
          <span class="icon">📝</span>商标申请页
        </router-link>
        <router-link to="/CopyrightApplication" class="nav-item" active-class="active">
          <span class="icon">📝</span>著作权申请页
        </router-link>
        <router-link to="/ipRenew" class="nav-item" active-class="active">
          <span class="icon">🔁</span>知识产权续费
        </router-link>
        <router-link to="/ipRenewRecord" class="nav-item" active-class="active">
          <span class="icon">📜</span>续费记录
        </router-link>
        <router-link to="/search" class="nav-item" active-class="active">
          <span class="icon">🔍</span>搜索页
        </router-link>
        <router-link to="/userShow" class="nav-item" active-class="active">
          <span class="icon">📒</span>撤销记录页
        </router-link>
        <router-link to="/message" class="nav-item" active-class="active">
          <span class="icon">🔔</span>消息中心
        </router-link>
        <a class="nav-item" href="javascript:"><span class="icon">➕</span>更多</a>
      </nav>

      <div class="nav-section">个人中心</div>
      <nav class="nav-list">
        <router-link to="/personal" class="nav-item" active-class="active">
          <span class="icon">👤</span>个人中心
        </router-link>
      </nav>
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
          <div class="user">
            <div class="user-avatar">U</div>
            <div class="user-name">User</div>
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
defineProps({
  pageTitle: {
    type: String,
    default: '页面'
  }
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
  min-height: 0; /* 防止内容溢出 */
  flex: 1;
}

@media (max-width: 1200px) {
  .ip-dashboard {
    grid-template-columns: 1fr;
  }

  .sidebar {
    display: none;
  }
}
</style>
