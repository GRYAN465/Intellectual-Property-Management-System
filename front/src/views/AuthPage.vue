<template>
  <div class="auth-container">
    <div class="auth-card">
      <h2 class="auth-title">
        {{ currentType === 'login' ? '账号登录' : currentType === 'register' ? '账号注册' : '密码找回' }}
      </h2>
      <component :is="currentComponent" />
    </div>
  </div>
</template>

<script setup>
import {ref, watch, computed} from 'vue'
import {useRoute, useRouter} from 'vue-router'
import Login from '../components/Login.vue'
import Register from '../components/Register.vue'
import ResetPassword from '../components/ResetPassword.vue'

const route = useRoute()
const router = useRouter()

// 用ref存储当前类型，保证响应式
const currentType = ref(route.query.type || 'login')
// 用computed根据currentType返回组件
const currentComponent = computed(() => {
  switch (currentType.value) {
    case 'register':
      return Register
    case 'reset':
      return ResetPassword
    default:
      return Login
  }
})

// 监听路由变化，实时更新currentType（关键修复）
watch(
    () => route.query.type,
    (newType) => {
      currentType.value = newType || 'login'
    }
)
</script>

<style lang="less" scoped>
/* 样式不变，保留之前的 */
.auth-container {
  min-height: 100vh;
  background: linear-gradient(135deg, #4299e1 0%, #38f9d7 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 20px;
}

.auth-card {
  width: 100%;
  max-width: 420px;
  background: #fff;
  border-radius: 16px;
  box-shadow: 0 8px 32px rgba(31, 38, 135, 0.15);
  padding: 30px;
}

.auth-title {
  text-align: center;
  color: #2d3748;
  margin-bottom: 30px;
  font-size: 24px;
  font-weight: 600;
}
</style>