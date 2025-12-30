<template>
  <div>
    <!-- 注册类型切换 -->
    <div class="tab-group">
      <button
          class="tab-btn"
          :class="{ active: regType === 'phone' }"
          @click="regType = 'phone'"
      >
        手机注册
      </button>
      <button
          class="tab-btn"
          :class="{ active: regType === 'email' }"
          @click="regType = 'email'"
      >
        邮箱注册
      </button>
    </div>

    <!-- 注册表单 -->
    <form @submit.prevent="handleRegister">
      <div class="form-group">
        <label>{{ regType === 'phone' ? '手机号' : '邮箱' }}</label>
        <div style="display: flex; gap: 10px; align-items: center;">
          <input
              :type="regType === 'phone' ? 'tel' : 'email'"
              v-model.trim="form.account"
              placeholder="请输入{{ regType === 'phone' ? '手机号' : '邮箱' }}"
              required
              style="flex: 1;"
          >
          <!-- 发送验证码按钮 -->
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
        <label>设置密码</label>
        <input
            type="password"
            v-model.trim="form.password"
            placeholder="请输入6-16位密码"
            required
        >
      </div>

      <div class="form-group">
        <label>确认密码</label>
        <input
            type="password"
            v-model.trim="form.confirmPwd"
            placeholder="请再次输入密码"
            required
        >
      </div>

      <!-- 注册按钮 -->
      <button type="submit" class="btn btn-primary" style="width: 100%;">注册</button>

      <!-- 登录链接 -->
      <div style="margin-top: 20px; text-align: center; font-size: 14px; color: #6b7280;">
        已有账号？<a style="color: #4299e1; cursor: pointer;" @click="goToLogin">立即登录</a>
      </div>
    </form>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import request from '../utils/request'

const router = useRouter()
const regType = ref('phone') // 注册类型：phone/email
const countdown = ref(0) // 验证码倒计时
const form = ref({
  account: '', // 手机号/邮箱
  code: '',
  password: '',
  confirmPwd: ''
})

// 发送验证码（模拟接口）
const sendCode = () => {
  const account = form.value.account
  if (!account) {
    alert(`请输入${regType.value === 'phone' ? '手机号' : '邮箱'}`)
    return
  }

  // 模拟后端发送验证码接口
  request.post('/send-code', {
    type: regType.value,
    account: account
  }).then(() => {
    alert('验证码已发送，请注意查收！')
    // 60秒倒计时
    countdown.value = 60
    const timer = setInterval(() => {
      countdown.value--
      if (countdown.value <= 0) clearInterval(timer)
    }, 1000)
  }).catch(err => {
    alert('验证码发送失败：' + (err.message || '请检查账号是否正确'))
  })
}

// 注册逻辑
const handleRegister = async () => {
  const { password, confirmPwd } = form.value
  if (password !== confirmPwd) {
    alert('两次密码输入不一致！')
    return
  }
  if (password.length < 6 || password.length > 16) {
    alert('密码长度需为6-16位！')
    return
  }

  try {
    // 模拟注册接口（真实项目：await request.post('/register', form.value)）
    await new Promise(resolve => setTimeout(resolve, 500))
    alert('注册成功！请登录')
    goToLogin() // 跳登录页
  } catch (err) {
    alert('注册失败：' + (err.message || '网络异常'))
  }
}

// 跳登录页
const goToLogin = () => {
  router.push('/auth?type=login')
}
</script>