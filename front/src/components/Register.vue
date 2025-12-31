<template>
  <!-- 模板部分不变 -->
  <div>
    <div class="tab-group">
      <button class="tab-btn" :class="{ active: regType === 'phone' }" @click="regType = 'phone'">
        手机注册
      </button>
      <button class="tab-btn" :class="{ active: regType === 'email' }" @click="regType = 'email'">
        邮箱注册
      </button>
    </div>

    <form @submit.prevent="handleRegister">
      <div class="form-group">
        <label>{{ regType === 'phone' ? '手机号' : '邮箱' }}</label>
        <div style="display: flex; gap: 10px; align-items: center;">
          <input
              :type="regType === 'phone' ? 'tel' : 'email'"
              v-model.trim="form.account"
              :placeholder="regType === 'phone' ? '请输入手机号' : '请输入邮箱'"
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

      <button type="submit" class="btn btn-primary" style="width: 100%;">注册</button>

      <div style="margin-top: 20px; text-align: center; font-size: 14px; color: #6b7280;">
        已有账号？<a style="color: #4299e1; cursor: pointer;" @click="goToLogin">立即登录</a>
      </div>
    </form>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import request from '../utils/request'

const router = useRouter()
const regType = ref('phone')
const countdown = ref(0)
const form = ref({
  account: '',
  code: '',
  password: '',
  confirmPwd: ''
})

// 发送验证码：调用后端 /auth/send-code 接口
const sendCode = async () => {
  const account = form.value.account
  if (!account) {
    ElMessage.error(`请输入${regType.value === 'phone' ? '手机号' : '邮箱'}`)
    return
  }

  try {
    // 调用后端发送验证码接口（type=1表示注册）
    await request.post('/auth/send-code', {
      target: account,
      type: 1
    })
    ElMessage.success('验证码已发送，请注意查收！')
    // 60秒倒计时
    countdown.value = 60
    const timer = setInterval(() => {
      countdown.value--
      if (countdown.value <= 0) clearInterval(timer)
    }, 1000)
  } catch (err) {
    ElMessage.error('发送验证码失败：', err)
  }
}

// 注册逻辑：调用后端 /auth/register 接口
const handleRegister = async () => {
  const { password, confirmPwd } = form.value
  if (password !== confirmPwd) {
    ElMessage.error('两次密码输入不一致！')
    return
  }
  if (password.length < 6 || password.length > 16) {
    ElMessage.error('密码长度需为6-16位！')
    return
  }

  try {
    // 调用后端注册接口
    await request.post('/auth/register', {
      account: form.value.account,
      code: form.value.code,
      password: form.value.password,
      confirmPwd: form.value.confirmPwd
    })
    alert('注册成功！请登录')
    goToLogin()
  } catch (err) {
    console.error('注册失败：', err)
  }
}

const goToLogin = () => {
  router.push('/auth?type=login')
}
</script>