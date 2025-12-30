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


const handleLogin = async () => {
  try {
    // 1. 调用登录接口
    const res = await request.post('/auth/login', {
      account: form.value.account,
      password: form.value.password,
      remember: form.value.remember
    })

    // 2. 保存Token
    const token = res.data
    // 给request实例配置默认Token请求头
    request.defaults.headers.common['Authorization'] = 'Bearer ' + token

    // 3. 调用用户信息接口
    const userRes = await request.get('/auth/user-info')
    const userInfo = userRes.data

    // 4. 保存登录状态（原有逻辑）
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