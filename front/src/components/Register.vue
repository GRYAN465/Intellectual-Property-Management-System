<template>
  <div class="register-container">
    <!-- 注册类型切换标签 -->
    <div class="tab-group">
      <button
          class="tab-btn"
          :class="{ active: regType === 'phone' }"
          @click="switchRegType('phone')"
      >
        手机注册
      </button>
      <button
          class="tab-btn"
          :class="{ active: regType === 'email' }"
          @click="switchRegType('email')"
      >
        邮箱注册
      </button>
    </div>

    <form @submit.prevent="handleRegister">
      <!-- 手机号/邮箱输入框（根据类型切换） -->
      <div class="form-group">
        <label>{{ regType === 'phone' ? '手机号' : '邮箱' }}</label>
        <div class="account-wrapper">
          <input
              :type="regType === 'phone' ? 'tel' : 'email'"
              v-model.trim="form.account"
              :placeholder="regType === 'phone' ? '请输入11位手机号' : '请输入邮箱地址'"
              class="form-input"
              :class="{ error: accountError }"
              @input="validateAccount"
          >
          <button
              type="button"
              class="send-code-btn"
              @click="sendCode"
              :disabled="!canSendCode || countdown > 0"
          >
            {{ countdown > 0 ? `${countdown}s后重发` : '获取验证码' }}
          </button>
        </div>
        <div class="error-tip" v-if="accountError">{{ accountErrorText }}</div>
      </div>

      <!-- 验证码输入框 -->
      <div class="form-group">
        <label>验证码</label>
        <input
            type="text"
            v-model.trim="form.code"
            placeholder="请输入6位数字验证码"
            class="form-input"
            :class="{ error: codeError }"
            @input="validateCode"
        >
        <div class="error-tip" v-if="codeError">{{ codeErrorText }}</div>
      </div>

      <!-- 设置密码输入框 -->
      <div class="form-group">
        <label>设置密码</label>
        <div class="password-wrapper">
          <input
              :type="showPassword ? 'text' : 'password'"
              v-model.trim="form.password"
              placeholder="请输入6-20位密码"
              class="form-input"
              :class="{ error: passwordError }"
              @input="validatePassword"
          >
          <!-- 密码显隐切换图标 -->
          <span class="password-icon" @click="showPassword = !showPassword">
            <i :class="showPassword ? 'fa-solid fa-eye-slash' : 'fa-solid fa-eye'"></i>
          </span>
        </div>
        <div class="error-tip" v-if="passwordError">{{ passwordErrorText }}</div>
      </div>

      <!-- 确认密码输入框 -->
      <div class="form-group">
        <label>确认密码</label>
        <div class="password-wrapper">
          <input
              :type="showConfirmPwd ? 'text' : 'password'"
              v-model.trim="form.confirmPwd"
              placeholder="请再次输入密码"
              class="form-input"
              :class="{ error: confirmPwdError }"
              @input="validateConfirmPwd"
          >
          <!-- 确认密码显隐切换图标 -->
          <span class="password-icon" @click="showConfirmPwd = !showConfirmPwd">
            <i :class="showConfirmPwd ? 'fa-solid fa-eye-slash' : 'fa-solid fa-eye'"></i>
          </span>
        </div>
        <div class="error-tip" v-if="confirmPwdError">{{ confirmPwdErrorText }}</div>
      </div>

      <!-- 注册按钮（根据校验结果控制状态） -->
      <button
          type="submit"
          class="register-btn"
          :class="{ disabled: !canRegister }"
          :disabled="!canRegister"
      >
        注册
      </button>

      <!-- 登录引导 -->
      <div class="login-tip">
        已有账号？<a @click="goToLogin">立即登录</a>
      </div>
    </form>
  </div>
</template>

<script setup>
import {ref, computed, onMounted, onUnmounted, watch} from 'vue'
import {useRouter} from 'vue-router'
import {ElMessage} from 'element-plus'
import request from '../utils/request'

const router = useRouter()

// 1. 初始状态：默认手机号注册
const regType = ref('phone')
const countdown = ref(0)
let countdownTimer = null

// 密码显隐状态
const showPassword = ref(false)
const showConfirmPwd = ref(false)

// 表单数据
const form = ref({
  account: '',    // 手机号/邮箱
  code: '',       // 验证码
  password: '',   // 密码
  confirmPwd: ''  // 确认密码
})

// 校验错误状态
const accountError = ref(false)
const accountErrorText = ref('')
const codeError = ref(false)
const codeErrorText = ref('')
const passwordError = ref(false)
const passwordErrorText = ref('')
const confirmPwdError = ref(false)
const confirmPwdErrorText = ref('')

// 2. 渠道切换逻辑
const switchRegType = (type) => {
  regType.value = type
  // 切换类型后清空账号和校验状态
  form.value.account = ''
  accountError.value = false
  accountErrorText.value = ''
  // 重置倒计时
  if (countdownTimer) clearInterval(countdownTimer)
  countdown.value = 0
}

// 3. 账号校验（手机号/邮箱）
const validateAccount = () => {
  const account = form.value.account.trim()
  accountError.value = false
  accountErrorText.value = ''

  if (!account) {
    accountError.value = true
    accountErrorText.value = `请输入${regType.value === 'phone' ? '手机号' : '邮箱'}`
    return
  }

  // 手机号校验
  if (regType.value === 'phone') {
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

// 验证码校验
const validateCode = () => {
  const code = form.value.code.trim()
  codeError.value = false
  codeErrorText.value = ''

  if (!code) {
    codeError.value = true
    codeErrorText.value = '请输入验证码'
    return
  }

  if (!/^\d{6}$/.test(code)) {
    codeError.value = true
    codeErrorText.value = '请输入6位数字验证码'
  }
}

// 密码校验：6-20位长度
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

// 确认密码校验
const validateConfirmPwd = () => {
  const confirmPwd = form.value.confirmPwd.trim()
  const password = form.value.password.trim()
  confirmPwdError.value = false
  confirmPwdErrorText.value = ''

  if (!confirmPwd) {
    confirmPwdError.value = true
    confirmPwdErrorText.value = '请确认密码'
    return
  }

  if (confirmPwd !== password) {
    confirmPwdError.value = true
    confirmPwdErrorText.value = '两次输入的密码不一致'
  }
}

// 监听密码变化，实时校验确认密码
watch(() => form.value.password, () => {
  if (form.value.confirmPwd) {
    validateConfirmPwd()
  }
})

// 可发送验证码的条件：账号格式正确且非空、未在倒计时
const canSendCode = computed(() => {
  return !accountError.value && form.value.account.trim() !== ''
})

// 可注册的条件：所有字段校验通过
const canRegister = computed(() => {
  return !accountError.value && form.value.account.trim() !== ''
      && !codeError.value && form.value.code.trim() !== ''
      && !passwordError.value && form.value.password.trim() !== ''
      && !confirmPwdError.value && form.value.confirmPwd.trim() !== ''
})

// 4. 发送验证码逻辑
const sendCode = async () => {
  // 二次校验
  validateAccount()
  if (accountError.value) return

  try {
    // 先进行60秒倒计时，防止调用接口的那几秒被用户多次点击
    countdown.value = 60
    if (countdownTimer) clearInterval(countdownTimer)
    countdownTimer = setInterval(() => {
      countdown.value--
      if (countdown.value <= 0) {
        clearInterval(countdownTimer)
        countdownTimer = null
      }
    }, 1000)

    // 调用后端发送验证码接口（type=1表示注册）
    await request.post('/auth/send-code', {
      target: form.value.account,
      type: 1
    })
    ElMessage.success(`${regType.value === 'phone' ? '短信' : '邮件'}验证码已发送，请注意查收！`)
  } catch (err) {
    console.error('发送验证码失败：', err)
    const errorMsg = err.message || '发送验证码失败，请稍后重试'
    ElMessage.error(errorMsg)
  }
}

// 5. 注册逻辑
const handleRegister = async () => {
  // 全量校验
  validateAccount()
  validateCode()
  validatePassword()
  validateConfirmPwd()

  if (accountError.value || codeError.value || passwordError.value || confirmPwdError.value) {
    ElMessage.warning('请完善并修正表单错误后再提交')
    return
  }

  try {
    await request.post('/auth/register', {
      account: form.value.account,
      code: form.value.code,
      password: form.value.password,
      confirmPwd: form.value.confirmPwd,
      regType: regType.value
    })

    ElMessage.success('注册成功！即将跳转到登录页')
    setTimeout(() => {
      goToLogin()
    }, 1500)
  } catch (err) {
    console.error('注册失败：', err)
    const errorMsg = err.message || '注册失败，请稍后重试'
    ElMessage.error(errorMsg)
  }
}

// 跳转到登录页
const goToLogin = () => {
  router.push('/auth?type=login')
}

// 初始化：默认选中手机号注册，按钮置灰
onMounted(() => {
  validateAccount()
  validateCode()
  validatePassword()
  validateConfirmPwd()
})

// 组件卸载清理定时器
onUnmounted(() => {
  if (countdownTimer) clearInterval(countdownTimer)
})
</script>

<style scoped>
.register-container {
  max-width: 450px;
  margin: 0 auto;
  padding: 30px 20px;
}

/* 标签切换样式 */
.tab-group {
  display: flex;
  margin-bottom: 30px;
  border-bottom: 1px solid #e5e7eb;
}

.tab-btn {
  flex: 1;
  padding: 12px 0;
  background: transparent;
  border: none;
  font-size: 16px;
  color: #6b7280;
  cursor: pointer;
  position: relative;
  transition: color 0.2s;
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

/* 表单样式 */
.form-group {
  margin-bottom: 20px;
}

.form-group label {
  display: block;
  margin-bottom: 8px;
  font-size: 14px;
  color: #374151;
  font-weight: 500;
}

.account-wrapper {
  display: flex;
  gap: 10px;
  align-items: center;
}

.form-input {
  flex: 1;
  width: 100%;
  padding: 12px 16px;
  border: 1px solid #d1d5db;
  border-radius: 8px;
  font-size: 14px;
  box-sizing: border-box;
  transition: border-color 0.2s;
}

.form-input.error {
  border-color: #ef4444;
}

.form-input:focus {
  outline: none;
  border-color: #4299e1;
  box-shadow: 0 0 0 2px rgba(66, 153, 225, 0.1);
}

/* 密码输入框容器（带图标） */
.password-wrapper {
  position: relative;
}

/* 密码显隐图标样式 */
.password-icon {
  position: absolute;
  right: 16px;
  top: 50%;
  transform: translateY(-50%);
  cursor: pointer;
  font-size: 16px;
  color: #6b7280;
  transition: color 0.2s;
}

.password-icon:hover {
  color: #4299e1;
}

.password-icon i {
  pointer-events: none; /* 防止点击图标内部无响应 */
}

/* 错误提示 */
.error-tip {
  margin-top: 6px;
  font-size: 12px;
  color: #ef4444;
  line-height: 1.4;
}

/* 发送验证码按钮 */
.send-code-btn {
  white-space: nowrap;
  padding: 12px 20px;
  background: #4299e1;
  color: #fff;
  border: none;
  border-radius: 8px;
  font-size: 14px;
  cursor: pointer;
  transition: background 0.2s;
}

.send-code-btn:disabled {
  background: #94a3b8;
  cursor: not-allowed;
}

/* 注册按钮 */
.register-btn {
  width: 100%;
  padding: 14px 0;
  background: #4299e1;
  color: #fff;
  border: none;
  border-radius: 8px;
  font-size: 16px;
  cursor: pointer;
  transition: background 0.2s;
  margin-top: 10px;
}

.register-btn.disabled {
  background: #94a3b8;
  cursor: not-allowed;
}

.register-btn:not(.disabled):hover {
  background: #3182ce;
}

/* 登录提示 */
.login-tip {
  margin-top: 20px;
  text-align: center;
  font-size: 14px;
  color: #6b7280;
}

.login-tip a {
  color: #4299e1;
  cursor: pointer;
  text-decoration: none;
}

.login-tip a:hover {
  text-decoration: underline;
}
</style>