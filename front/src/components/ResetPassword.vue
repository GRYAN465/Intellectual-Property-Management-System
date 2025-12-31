<template>
  <!-- 模板部分不变 -->
  <div>
    <div class="tab-group">
      <button class="tab-btn" :class="{ active: resetType === 'phone' }" @click="resetType = 'phone'">
        手机找回
      </button>
      <button class="tab-btn" :class="{ active: resetType === 'email' }" @click="resetType = 'email'">
        邮箱找回
      </button>
    </div>

    <form @submit.prevent="handleReset">
      <div class="form-group">
        <label>{{ resetType === 'phone' ? '手机号' : '邮箱' }}</label>
        <div style="display: flex; gap: 10px; align-items: center;">
          <input
              :type="resetType === 'phone' ? 'tel' : 'email'"
              v-model.trim="form.account"
              :placeholder="resetType === 'phone' ? '请输入手机号' : '请输入邮箱'"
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

      <button type="submit" class="btn btn-primary" style="width: 100%;">重置密码</button>

      <div style="margin-top: 20px; text-align: center; font-size: 14px; color: #6b7280;">
        想起密码了？<a style="color: #4299e1; cursor: pointer;" @click="goToLogin">立即登录</a>
      </div>
    </form>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from "element-plus";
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

// 发送验证码：调用后端接口（type=2表示找回密码）
const sendCode = async () => {
  const account = form.value.account
  if (!account) {
    ElMessage.error(`请输入${resetType.value === 'phone' ? '手机号' : '邮箱'}`)
    return
  }

  try {
    await request.post('/auth/send-code', {
      target: account,
      type: 2
    })
    ElMessage.success('验证码已发送！')
    countdown.value = 60
    const timer = setInterval(() => {
      countdown.value--
      if (countdown.value <= 0) clearInterval(timer)
    }, 1000)
  } catch (err) {
    ElMessage.error('发送验证码失败：', err)
  }
}

// 重置密码：调用后端 /auth/reset-pwd 接口
const handleReset = async () => {
  const { password, confirmPwd } = form.value
  if (password !== confirmPwd) {
    ElMessage.error('两次密码不一致！')
    return
  }

  try {
    await request.post('/auth/reset-pwd', {
      account: form.value.account,
      code: form.value.code,
      newPwd: form.value.password,
      confirmPwd: form.value.confirmPwd
    })
    alert('密码重置成功！请登录')
    goToLogin()
  } catch (err) {
    console.error('重置密码失败：', err)
  }
}

const goToLogin = () => {
  router.push('/auth?type=login')
}
</script>