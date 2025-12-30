<template>
  <div>
    <!-- 找回类型切换 -->
    <div class="tab-group">
      <button
          class="tab-btn"
          :class="{ active: resetType === 'phone' }"
          @click="resetType = 'phone'"
      >
        手机找回
      </button>
      <button
          class="tab-btn"
          :class="{ active: resetType === 'email' }"
          @click="resetType = 'email'"
      >
        邮箱找回
      </button>
    </div>

    <!-- 找回密码表单 -->
    <form @submit.prevent="handleReset">
      <div class="form-group">
        <label>{{ resetType === 'phone' ? '手机号' : '邮箱' }}</label>
        <div style="display: flex; gap: 10px; align-items: center;">
          <input
              :type="resetType === 'phone' ? 'tel' : 'email'"
              v-model.trim="form.account"
              placeholder="请输入{{ resetType === 'phone' ? '手机号' : '邮箱' }}"
              required
              style="flex: 1;"
          >
          <button
              type="button"
              class="btn btn-primary"
              @click="sendCode"
              :disabled="countdown > 0"
              style="white-space: nowrap; padding: 12px 16px;"
          >
            {{ countdown > 0 ? `${countdown}s后重发` : '发送验证码' }}
          </button>
        </div>
      </div>

      <div class="form-group">
        <label>验证码</label>
        <input
            type="text"
            v-model.trim="form.code"
            placeholder="请输入验证码"
            required
        >
      </div>

      <div class="form-group">
        <label>新密码</label>
        <input
            type="password"
            v-model.trim="form.password"
            placeholder="请输入6-16位新密码"
            required
        >
      </div>

      <div class="form-group">
        <label>确认新密码</label>
        <input
            type="password"
            v-model.trim="form.confirmPwd"
            placeholder="请再次输入新密码"
            required
        >
      </div>

      <!-- 重置按钮 -->
      <button type="submit" class="btn btn-primary" style="width: 100%;">重置密码</button>

      <!-- 登录链接 -->
      <div style="margin-top: 20px; text-align: center; font-size: 14px; color: #6b7280;">
        想起密码了？<a style="color: #4299e1; cursor: pointer;" @click="goToLogin">立即登录</a>
      </div>
    </form>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import request from '../utils/request'

const router = useRouter()
const resetType = ref('phone')
const countdown = ref(0)
const form = ref({
  account: '',
  code: '',
  password: '',
  confirmPwd: ''
})

// 发送验证码（复用注册逻辑）
const sendCode = () => {
  const account = form.value.account
  if (!account) {
    alert(`请输入${resetType.value === 'phone' ? '手机号' : '邮箱'}`)
    return
  }

  request.post('/send-code', {
    type: resetType.value,
    account: account
  }).then(() => {
    alert('验证码已发送！')
    countdown.value = 60
    const timer = setInterval(() => {
      countdown.value--
      if (countdown.value <= 0) clearInterval(timer)
    }, 1000)
  }).catch(err => {
    alert('发送失败：' + err.message)
  })
}

// 重置密码逻辑
const handleReset = async () => {
  const { password, confirmPwd } = form.value
  if (password !== confirmPwd) {
    alert('两次密码不一致！')
    return
  }

  try {
    // 模拟重置接口（真实项目：await request.post('/reset-password', form.value)）
    await new Promise(resolve => setTimeout(resolve, 500))
    alert('密码重置成功！请登录')
    goToLogin()
  } catch (err) {
    alert('重置失败：' + err.message)
  }
}

// 跳登录页
const goToLogin = () => {
  router.push('/auth?type=login')
}
</script>