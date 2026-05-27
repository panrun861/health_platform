<template>
  <div class="feature-not-available-container">
    <div class="content-card">
      <el-icon class="warning-icon"><WarningFilled /></el-icon>
      <h1>功能开发中</h1>
      <p>此功能正在建设中，敬请期待。👌</p>
      <div class="action-buttons">
        <el-button type="primary" @click="$router.back()" :icon="ArrowLeft">返回</el-button>
        <el-button @click="$router.push('/')" :icon="HomeFilled">首页</el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { WarningFilled, ArrowLeft, HomeFilled } from '@element-plus/icons-vue';
</script>

<style scoped>
.feature-not-available-container {
  height: 100vh;
  width: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(145deg, #f9fafb 0%, #f1f5f9 100%);
}

.content-card {
  background: white;
  border-radius: 12px;
  box-shadow: 0 10px 25px rgba(0, 0, 0, 0.05);
  padding: 3rem 2.5rem;
  text-align: center;
  width: 100%;
  max-width: 400px;
  animation: fadeIn 0.5s ease-out;
}

.warning-icon {
  font-size: 4rem;
  color: #f59e0b;
  margin-bottom: 1.5rem;
}

h1 {
  font-size: 1.75rem;
  font-weight: 600;
  color: #1f2937;
  margin: 0 0 0.75rem 0;
}

p {
  color: #6b7280;
  font-size: 1rem;
  line-height: 1.5;
  margin-bottom: 2rem;
}

.action-buttons {
  display: flex;
  justify-content: center;
  gap: 1rem;
}

@keyframes fadeIn {
  from {
    opacity: 0;
    transform: translateY(10px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

@media (max-width: 480px) {
  .content-card {
    padding: 2rem 1.5rem;
    max-width: 320px;
  }
  
  .warning-icon {
    font-size: 3rem;
    margin-bottom: 1rem;
  }
  
  h1 {
    font-size: 1.5rem;
  }
}
</style>