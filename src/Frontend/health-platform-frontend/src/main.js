import './assets/main.css'
import './styles/variables.css'

import { createApp } from 'vue'
import ElementPlus from 'element-plus'
import * as ElementPlusIconsVue from '@element-plus/icons-vue'
import 'element-plus/dist/index.css'
import App from './App.vue'
import router from './router'
import axios from 'axios'

// 导入模拟服务（用于测试环境）
import { setupMockService } from './service/mockService'

const app = createApp(App)

// 注册所有Element Plus图标
for (const [key, component] of Object.entries(ElementPlusIconsVue)) {
  app.component(key, component)
}

// 配置axios默认设置
// 确保baseURL在生产环境中也能正常工作
const baseUrl = import.meta.env.VITE_API_BASE_URL || '/api'
axios.defaults.baseURL = baseUrl
axios.defaults.timeout = 10000
axios.interceptors.response.use(
  response => response,
  error => {
    if (error.response && error.response.status === 401) {
      // 清除token并重定向到登录页面
      localStorage.removeItem('token')
      router.push('/login')
    }
    return Promise.reject(error)
  }
)

// 如果是测试环境，设置模拟服务
if (import.meta.env.VITE_IS_TEST === 'true') {
  console.log('启用模拟服务')
  setupMockService()
} else {
  console.log('使用真实后端API')
}

// 在开发环境输出基础配置信息，方便调试
if (import.meta.env.DEV) {
  console.log('API Base URL:', baseUrl)
  console.log('Environment:', import.meta.env.MODE)
  console.log('Is Test Environment:', import.meta.env.VITE_IS_TEST === 'true')
}

app.use(router)
app.use(ElementPlus)

app.mount('#app')
