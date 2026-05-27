<template>
  <section class="features-section">
    <div class="container">
      <h2 class="section-title">核心功能</h2>
      <p class="section-subtitle">我们提供全方位的企业级管理解决方案</p>
      
      <div class="features-grid">
        <el-card
          v-for="item in items"
          :key="item.id"
          class="feature-card"
          shadow="hover"
          @click="navigateToFeature(item)"
        >
          <el-icon class="feature-icon" :size="48">
            <component :is="item.icon" />
          </el-icon>
          <h3>{{ item.title }}</h3>
          <p>{{ item.description }}</p>
          <el-button text>了解更多 <el-icon><ArrowRight /></el-icon></el-button>
        </el-card>
      </div>
    </div>
  </section>
</template>

<script setup>
import { useRouter } from 'vue-router'
import { ArrowRight } from '@element-plus/icons-vue'

const router = useRouter()

// 定义props
const props = defineProps({
  items: {
    type: Array,
    required: true,
    validator(value) {
      return value.every(item => 
        typeof item.id === 'number' &&
        typeof item.title === 'string' &&
        typeof item.description === 'string' &&
        typeof item.icon === 'string'
      )
    }
  }
})

// 导航到功能详情页
const navigateToFeature = (item) => {
  // 检查是否登录
  const isLoggedIn = localStorage.getItem('token')
  if (!isLoggedIn) {
    router.push('/login')
    return
  }
  
  // 已登录则导航到对应功能页面
  const path = item.path || `/feature/${item.id}`
  router.push(path)
}
</script>

<style scoped>
.features-section {
  padding: 60px 0;
  background-color: var(--bg-color);
}

.container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 20px;
}

.section-title {
  text-align: center;
  font-size: 36px;
  margin-bottom: 16px;
  color: var(--text-color);
}

.section-subtitle {
  text-align: center;
  font-size: 18px;
  color: #666;
  margin-bottom: 48px;
}

.features-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 30px;
}

.feature-card {
  border-radius: 16px;
  height: 100%;
  transition: all 0.3s cubic-bezier(0.215, 0.61, 0.355, 1);
  cursor: pointer;
  background-color: var(--card-bg);
  overflow: hidden;
  box-shadow: var(--card-shadow);
}

.feature-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 30px rgba(0, 0, 0, 0.12);
}

.feature-icon {
  display: flex;
  justify-content: center;
  align-items: center;
  width: 70px;
  height: 70px;
  border-radius: 12px;
  background-color: rgba(64, 158, 255, 0.1);
  color: var(--primary-color);
  margin-bottom: 20px;
}

.feature-card h3 {
  font-size: 20px;
  margin-bottom: 12px;
  color: var(--text-color);
}

.feature-card p {
  color: #666;
  margin-bottom: 20px;
  line-height: 1.6;
}

/* 响应式布局 */
@media (max-width: 1200px) {
  .features-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 768px) {
  .features-grid {
    grid-template-columns: 1fr;
  }
  
  .section-title {
    font-size: 28px;
  }
  
  .features-section {
    padding: 60px 0;
  }
}
</style>
