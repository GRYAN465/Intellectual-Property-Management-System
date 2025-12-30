<template>
  <div>
    <div class="tab-group">
      <button class="tab-btn" :class="{ active: loginType === 'phone' }" @click="loginType = 'phone'">
        手机登录
      </button>
      <button class="tab-btn" :class="{ active: loginType === 'email' }" @click="loginType = 'email'">
        邮箱登录
      </button>
    </div>

    <form @submit.prevent="handleLogin">
      <div class="form-group">
        <label>{{ loginType === 'phone' ? '手机号' : '邮箱' }}</label>
        <input
            :type="loginType === 'phone' ? 'tel' : 'email'"
            v-model.trim="form.account"
            :placeholder="loginType === 'phone' ? '请输入手机号' : '请输入邮箱'"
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

      <div style="display: flex; justify-content: space-between; margin-bottom: 25px; font-size: 13px;">
        <label style="color: #6b7280; cursor: pointer;">
          <input type="checkbox" v-model="form.remember"> 记住密码
        </label>
        <a style="color: #4299e1; cursor: pointer;" @click="goToReset">忘记密码？</a>
      </div>

      <button type="submit" class="btn btn-primary" style="width: 100%;">登录</button>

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
const loginType = ref('phone')
const form = ref({
  account: '',
  password: '',
  remember: false
})

// 真实登录逻辑：调用后端接口
const handleLogin = async () => {
  try {
    // 调用后端 /auth/login 接口
    const res = await request.post('/auth/login', {
      account: form.value.account,
      password: form.value.password,
      remember: form.value.remember
    })
    // 后端返回的token在res.data中
    const token = res.data
    // 调用后端接口获取用户信息（可选，也可在登录接口直接返回）
    const userRes = await request.get('/auth/user-info') // 需后端新增该接口
    const userInfo = userRes.data

    // 保存登录状态
    userStore.loginSuccess(token, userInfo)
    alert('登录成功！')
    router.push('/')
  } catch (err) {
    console.error('登录失败：', err)
  }
}

const goToRegister = () => {
  router.push('/auth?type=register')
}

const goToReset = () => {
  router.push('/auth?type=reset')
}
</script>