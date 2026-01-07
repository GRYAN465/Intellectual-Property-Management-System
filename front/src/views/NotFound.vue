<template>
  <div class="not-found-container">
    <div class="content">
      <h1 class="error-code">404</h1>
      <h2 class="error-message">抱歉，您访问的页面不存在</h2>
      <p class="description">您访问的页面可能已被移动、删除或从未存在过。</p>
      <button class="btn btn-primary" @click="goHome">返回首页</button>
    </div>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'

const router = useRouter()

const goHome = () => {
  router.push('/')
}
</script>

<style scoped lang="less">
.not-found-container {
  display: flex;
  justify-content: center;
  align-items: center;
  height: 100vh;
  background-color: #f5f7fa;
  text-align: center;
}

.content {
  max-width: 500px;
  padding: 40px;
  background: white;
  border-radius: 12px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.05);
}

.error-code {
  font-size: 80px;
  font-weight: 800;
  color: #4299e1;
  margin-bottom: 10px;
}

.error-message {
  font-size: 24px;
  color: #2d3748;
  margin-bottom: 16px;
}

.description {
  color: #718096;
  margin-bottom: 30px;
  font-size: 16px;
}
</style>
