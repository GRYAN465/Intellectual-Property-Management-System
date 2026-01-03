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
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from "element-plus";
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

// 登录页加载时清空旧Token
onMounted(() => {
  localStorage.removeItem('token')
  // 清空request默认头中的旧Token
  delete request.defaults.headers.common['Authorization']
})

const handleLogin = async () => {
  try {
    if (!form.value.account || !form.value.password) {
      ElMessage.warning('请输入账号和密码！')
      return
    }
    // 1. 调用登录接口 未成功作为通用异常已由拦截器处理
    const res = await request.post('/auth/login', {
      account: form.value.account,
      password: form.value.password,
      remember: form.value.remember
    })
    // 2. Token有效性校验
    const token = res.data
    if (!token) {
      ElMessage.error('未获取到有效Token')
      return
    }
    // 配置request默认头
    request.defaults.headers.common['Authorization'] = `Bearer ${token}`

    // 调用用户信息接口
    const userRes = await request.get('/auth/user-info')
    const userInfo = userRes.data
    // 保存登录状态
    userStore.loginSuccess(token, userInfo)
    ElMessage.success('登录成功！')
    router.push('/Personal')
  } catch (err) {
    // 完善异常处理
    console.error('登录异常：', err)
    // 异常时清空Token，避免脏数据
    localStorage.removeItem('token')
    delete request.defaults.headers.common['Authorization']

    // 登录异常提示
    if (!err.response) {
      ElMessage.error('登录请求发送失败，请检查网络')
  }
  }
}

const goToRegister = () => {
  router.push('/auth?type=register')
}

const goToReset = () => {
  router.push('/auth?type=reset')
}
</script>