<template>
  <div class="login-container">
    <div class="tab-group">
      <button class="tab-btn" :class="{ active: loginType === 'phone' }" @click="loginType = 'phone'">
        手机登录
      </button>
      <button class="tab-btn" :class="{ active: loginType === 'email' }" @click="loginType = 'email'">
        邮箱登录
      </button>
    </div>

    <form @submit.prevent="handleLogin">
      <!-- 账号/手机号/邮箱输入框 -->
      <div class="form-group">
        <label>{{ loginType === 'phone' ? '手机号' : '邮箱' }}</label>
        <input
            :type="loginType === 'phone' ? 'tel' : 'email'"
            v-model.trim="form.account"
            :placeholder="loginType === 'phone' ? '请输入手机号' : '请输入邮箱'"
            class="form-input"
            :class="{ error: accountError }"
            @input="validateAccount"
        >
        <!-- 格式错误提示 -->
        <div class="error-tip" v-if="accountError">{{ accountErrorText }}</div>
      </div>

      <!-- 密码输入框（带显隐切换） -->
      <div class="form-group">
        <label>密码</label>
        <div class="password-wrapper">
          <input
              :type="showPassword ? 'text' : 'password'"
              v-model.trim="form.password"
              placeholder="请输入密码"
              class="form-input"
              :class="{ error: passwordError }"
              @input="validatePassword"
          >
          <!-- 替换为 Font Awesome 图标 -->
          <span class="password-icon" @click="showPassword = !showPassword">
        <i :class="showPassword ? 'fa-solid fa-eye-slash' : 'fa-solid fa-eye'"></i>
      </span>
        </div>
        <!-- 密码错误提示 -->
        <div class="error-tip" v-if="passwordError">{{ passwordErrorText }}</div>
      </div>

      <div class="form-footer">
        <label class="remember-label">
          <input type="checkbox" v-model="form.remember"> 记住密码
        </label>
        <a class="forgot-link" @click="goToReset">忘记密码？</a>
      </div>

      <!-- 登录按钮（根据校验结果控制可点击状态） -->
      <button
          type="submit"
          class="login-btn"
          :class="{ disabled: !canLogin }"
          :disabled="!canLogin"
      >
        登录
      </button>

      <!-- 注册引导 -->
      <div class="register-tip">
        没有账号？<a @click="goToRegister">立即注册</a>
      </div>
    </form>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch,onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from "element-plus";
import { useUserStore } from '@/store/userStore'
import request from '../utils/request'

const router = useRouter()
const userStore = useUserStore()

// 登录类型（手机/邮箱）
const loginType = ref('phone')
// 表单数据
const form = ref({
  account: '',
  password: '',
  remember: false
})
// 密码显隐状态
const showPassword = ref(false)
// 账号校验状态
const accountError = ref(false)
const accountErrorText = ref('')
// 密码校验状态
const passwordError = ref(false)
const passwordErrorText = ref('')
// 错误次数（累计5次锁定）
const errorCount = ref(0)
// 账号锁定状态
const isLocked = ref(false)
// 锁定剩余时间（秒）
const lockRemainingTime = ref(1800) // 30分钟 = 1800秒
// 定时器（用于倒计时）
let lockTimer = null

// 登录按钮可点击状态（账号和密码都校验通过，且未锁定）
const canLogin = computed(() => {
  return !accountError.value && !passwordError.value
      && form.value.account && form.value.password
      && !isLocked.value
})

// 登录页加载时初始化
onMounted(() => {
  // 清空旧Token
  localStorage.removeItem('token')
  delete request.defaults.headers.common['Authorization']

  // 检查是否有锁定记录（从本地存储恢复）
  const lockInfo = localStorage.getItem('loginLockInfo')
  if (lockInfo) {
    const { lockTime, count } = JSON.parse(lockInfo)
    const now = Date.now()
    const diff = now - lockTime
    if (diff < 180 * 1000) { // 3分钟内
      isLocked.value = true
      errorCount.value = count
      lockRemainingTime.value = Math.ceil((1800 * 1000 - diff) / 1000)
      startLockTimer()
      ElMessage.warning(`账号已锁定，请${formatLockTime(lockRemainingTime.value)}后再试`)
    } else {
      // 锁定超时，清空记录
      localStorage.removeItem('loginLockInfo')
    }
  }
})

// 监听登录类型切换，重新校验账号
watch(loginType, () => {
  validateAccount()
})

// 格式化锁定时间（分:秒）
const formatLockTime = (seconds) => {
  const min = Math.floor(seconds / 60)
  const sec = seconds % 60
  return `${min}分${sec < 10 ? '0' + sec : sec}秒`
}

// 启动锁定倒计时
const startLockTimer = () => {
  if (lockTimer) clearInterval(lockTimer)
  lockTimer = setInterval(() => {
    lockRemainingTime.value--
    if (lockRemainingTime.value <= 0) {
      clearInterval(lockTimer)
      isLocked.value = false
      errorCount.value = 0
      localStorage.removeItem('loginLockInfo')
      ElMessage.success('账号已解锁，可重新登录')
    }
  }, 1000)
}

// 校验手机号/邮箱格式
const validateAccount = () => {
  const account = form.value.account.trim()
  accountError.value = false
  accountErrorText.value = ''

  if (!account) return

  // 手机号校验
  if (loginType.value === 'phone') {
    const phoneReg = /^1[3-9]\d{9}$/
    if (!phoneReg.test(account)) {
      accountError.value = true
      accountErrorText.value = '请输入正确的11位手机号'
    }
  }
  // 邮箱校验
  else {
    const emailReg = /^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$/
    if (!emailReg.test(account)) {
      accountError.value = true
      accountErrorText.value = '请输入正确的邮箱格式'
    }
  }
}

// 校验密码长度（6-20位）
const validatePassword = () => {
  const password = form.value.password.trim()
  passwordError.value = false
  passwordErrorText.value = ''

  if (!password) return

  if (password.length < 6 || password.length > 20) {
    passwordError.value = true
    passwordErrorText.value = '密码长度需在6-20位之间'
  }
}

//登录
const handleLogin = async () => {
  // 二次校验（防止绕过前端校验）
  validateAccount()
  validatePassword()
  if (accountError.value || passwordError.value) return

  try {
    // 调用登录接口
    const res = await request.post('/auth/login', {
      account: form.value.account,
      password: form.value.password,
      remember: form.value.remember
    })

    // Token有效性校验
    const token = res.data
    if (!token) {
      ElMessage.error('未获取到有效Token')
      return
    }

    // 登录成功：重置错误次数，保存登录状态
    errorCount.value = 0
    localStorage.removeItem('loginLockInfo')
    request.defaults.headers.common['Authorization'] = `Bearer ${token}`

    // 获取用户信息
    const userRes = await request.get('/auth/user-info')
    const userInfo = userRes.data
    userStore.loginSuccess(token, userInfo)

    ElMessage.success('登录成功！')
    router.push('/auth') // 登录成功跳转到首页

  } catch (err) {
    console.error('登录异常：', err)

    // 清空Token，避免脏数据
    localStorage.removeItem('token')
    delete request.defaults.headers.common['Authorization']

    // 识别密码错误/账号错误
    const isPwdError = err.message === '密码错误' || err.message.includes('账号') || err.message.includes('密码');

    if (isPwdError) {
      // 仅处理密码/账号错误的次数累计和锁定逻辑
      errorCount.value++

      // 累计5次错误，锁定账号
      if (errorCount.value >= 5) {
        isLocked.value = true
        const lockTime = Date.now()
        localStorage.setItem('loginLockInfo', JSON.stringify({
          lockTime,
          count: errorCount.value
        }))
        startLockTimer()
        // 显示锁定提示（覆盖拦截器的默认提示）
        ElMessage.error(`账号已锁定，请${formatLockTime(lockRemainingTime.value)}后再试`)
      } else {
        // 补充剩余次数提示
        ElMessage.warning(`还有${5 - errorCount.value}次尝试机会`)
      }
    }
  }
}

// 跳转到注册页
const goToRegister = () => {
  router.push('/auth?type=register')
}

// 跳转到重置密码页
const goToReset = () => {
  router.push('/auth?type=reset')
}

// 组件卸载时清除定时器
onUnmounted(() => {
  if (lockTimer) clearInterval(lockTimer)
})
</script>

<style scoped>
.login-container {
  max-width: 400px;
  margin: 0 auto;
  padding: 20px;
}

.tab-group {
  display: flex;
  margin-bottom: 30px;
  border-bottom: 1px solid #e5e7eb;
}

.tab-btn {
  flex: 1;
  padding: 10px 0;
  background: transparent;
  border: none;
  font-size: 16px;
  color: #6b7280;
  cursor: pointer;
  position: relative;
}

.tab-btn.active {
  color: #4299e1;
  font-weight: 600;
}

.tab-btn.active::after {
  content: '';
  position: absolute;
  bottom: -1px;
  left: 0;
  width: 100%;
  height: 2px;
  background: #4299e1;
}

.form-group {
  margin-bottom: 20px;
}

.form-group label {
  display: block;
  margin-bottom: 8px;
  font-size: 14px;
  color: #374151;
}

.form-input {
  width: 100%;
  padding: 12px 16px;
  border: 1px solid #d1d5db;
  border-radius: 8px;
  font-size: 14px;
  box-sizing: border-box;
}

.form-input.error {
  border-color: #ef4444;
}

.password-wrapper {
  position: relative;
}

.password-icon {
  position: absolute;
  right: 16px;
  top: 50%;
  transform: translateY(-50%);
  cursor: pointer;
  font-size: 16px; /* 图标大小 */
  color: #6b7280; /* 图标颜色 */
  transition: color 0.2s;
}

.password-icon:hover {
  color: #4299e1; /* hover 时变色 */
}

.error-tip {
  margin-top: 6px;
  font-size: 12px;
  color: #ef4444;
  line-height: 1.4;
}

.form-footer {
  display: flex;
  justify-content: space-between;
  margin-bottom: 25px;
  font-size: 13px;
}

.remember-label {
  color: #6b7280;
  cursor: pointer;
  display: flex;
  align-items: center;
  gap: 4px;
}

.forgot-link {
  color: #4299e1;
  cursor: pointer;
  text-decoration: none;
}

.login-btn {
  width: 100%;
  padding: 12px 0;
  background: #4299e1;
  color: #fff;
  border: none;
  border-radius: 8px;
  font-size: 16px;
  cursor: pointer;
  transition: background 0.2s;
}

.login-btn.disabled {
  background: #94a3b8;
  cursor: not-allowed;
}

.login-btn:not(.disabled):hover {
  background: #3182ce;
}

.register-tip {
  margin-top: 20px;
  text-align: center;
  font-size: 14px;
  color: #6b7280;
}

.register-tip a {
  color: #4299e1;
  cursor: pointer;
  text-decoration: none;
}
</style>