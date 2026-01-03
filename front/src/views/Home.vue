<template>
  <DashboardLayout pageTitle="仪表盘">
    <div style="padding: 20px;">
      <!-- 顶部导航 -->
      <header style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 30px;">
        <h1 style="color: #2d3748;">欢迎回来，{{ userStore.userInfo.name }}！</h1>
        <button class="btn btn-secondary" @click="handleLogout">退出登录</button>
      </header>

      <!-- 用户信息卡片 -->
      <div style="background: #fff; border-radius: 12px; padding: 24px; box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);">
        <h3 style="color: #2d3748; margin-bottom: 16px; font-size: 18px;">用户信息</h3>
        <div style="display: grid; gap: 12px; font-size: 14px;">
          <p><span style="color: #6b7280;">权限：</span>{{ userStore.userInfo.role === 'admin' ? '管理员' : '普通用户' }}</p>
          <p><span style="color: #6b7280;">手机号：</span>{{ userStore.userInfo.phone }}</p>
          <p><span style="color: #6b7280;">邮箱：</span>{{ userStore.userInfo.email }}</p>
        </div>
      </div>
    </div>
  </DashboardLayout>
</template>

<script setup>
import { useUserStore } from '../store/userStore'
import { useRouter } from 'vue-router'
import DashboardLayout from '../components/DashboardLayout.vue'

const userStore = useUserStore()
const router = useRouter()

// 退出登录
const handleLogout = () => {
  userStore.logout()
  router.push('/auth?type=login')
  alert('退出登录成功！')
}
</script>