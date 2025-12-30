<template>
  <div>
    <!-- 登录类型切换 -->
    <div class="tab-group">
      <button
          class="tab-btn"
          :class="{ active: loginType === 'phone' }"
          @click="loginType = 'phone'"
      >
        手机登录
      </button>
      <button
          class="tab-btn"
          :class="{ active: loginType === 'email' }"
          @click="loginType = 'email'"
      >
        邮箱登录
      </button>
    </div>

    <!-- 登录表单 -->
    <form @submit.prevent="handleLogin">
      <div class="form-group">
        <label>{{ loginType === 'phone' ? '手机号' : '邮箱' }}</label>
        <input
            :type="loginType === 'phone' ? 'tel' : 'email'"
            v-model.trim="form.account"
            placeholder="请输入{{ loginType === 'phone' ? '手机号' : '邮箱' }}"
            required
        >
      </div>

      <div class="form-group">
        <label>密码</label>
        <input
            type="password"
            v-model.trim="form.password"
            placeholder="请输入密码"
            required
        >
      </div>

      <!-- 记住密码 + 忘记密码 -->
      <div style="display: flex; justify-content: space-between; margin-bottom: 25px; font-size: 13px;">
        <label style="color: #6b7280; cursor: pointer;">
          <input type="checkbox" v-model="form.remember"> 记住密码
        </label>
        <a style="color: #4299e1; cursor: pointer;" @click="goToReset">忘记密码？</a>
      </div>

      <!-- 登录按钮 -->
      <button type="submit" class="btn btn-primary" style="width: 100%;">登录</button>

      <!-- 注册链接 -->
      <div style="margin-top: 20px; text-align: center; font-size: 14px; color: #6b7280;">
        没有账号？<a style="color: #4299e1; cursor: pointer;" @click="goToRegister">立即注册</a>
      </div>
    </form>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/store/userStore'
import request from '../utils/request'

const router = useRouter()
const userStore = useUserStore()
const loginType = ref('phone') // 登录类型：phone/email
const form = ref({
  account: '', // 手机号/邮箱
  password: '',
  remember: false
})

// 登录逻辑（模拟接口，真实项目替换为后端接口）
const handleLogin = async () => {
  try {
    // 模拟接口请求（真实项目：await request.post('/login', form.value)）
    const mockToken = 'eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJ1c2VySWQiOjEsInJvbGUiOiJhZG1pbiIsIm5hbWUiOiLnlLXnlLXnlLXnlLXniLciLCJpYXQiOjE3MDYwMDAwMDAsImV4cCI6MTcwNjYwNDgwMH0.SflKxwRJSMeKKF2QT4fwpMeJf36POk6yJV_adQssw5c'
    const mockUser = {
      id: 1,
      name: '测试用户',
      role: 'admin', // 写死管理员权限
      phone: loginType.value === 'phone' ? form.value.account : '13800138000',
      email: loginType.value === 'email' ? form.value.account : 'test@example.com'
    }

    // 保存登录状态
    userStore.loginSuccess(mockToken, mockUser)
    alert('登录成功！')
    router.push('/') // 跳首页
  } catch (err) {
    alert('登录失败：' + (err.message || '账号或密码错误'))
  }
}

// 跳注册页
const goToRegister = () => {
  router.push('/auth?type=register')
}

// 跳找回密码页
const goToReset = () => {
  router.push('/auth?type=reset')
}
</script>