# 健康管理平台 - 前端项目

<div align="center">
  <img src="./public/favicon.ico" alt="Health Platform Logo" width="40"/>
  <h3>基于 Vue 3 + Vite 的医学影像智能分析平台</h3>
  <p>专注于胰腺疾病的AI辅助诊断与分割系统</p>
</div>

---

## 📋 目录

- [项目简介](#项目简介)
- [技术栈](#技术栈)
- [项目结构](#项目结构)
- [核心功能模块](#核心功能模块)
- [快速开始](#快速开始)
- [环境配置](#环境配置)
- [开发指南](#开发指南)
- [主要文件说明](#主要文件说明)
- [路由配置](#路由配置)
- [API服务](#api服务)
- [注意事项](#注意事项)

---

## 🎯 项目简介

健康管理平台前端是一个基于 **Vue 3** 和 **Vite** 构建的现代化医疗影像分析系统。该平台主要面向医学影像的智能分析，提供胰腺分割、胰腺癌诊断、治疗反应预测等多种AI辅助诊断功能。

### 主要特性

- 🏥 **医学影像分割**：支持胰腺、胰腺癌等器官的精准分割
- 🔬 **AI辅助诊断**：基于深度学习的智能诊断系统
- 📊 **预后预测**：治疗反应与生存期预测
- 🧬 **生物标志物分析**：TP53突变、脂肪分数等预测
- 📱 **响应式设计**：支持多终端访问
- 🌓 **主题切换**：支持深色/浅色主题模式

---

## 🛠 技术栈

### 核心框架

| 技术 | 版本 | 说明 |
|------|------|------|
| **Vue** | ^3.5.13 | 渐进式JavaScript框架 |
| **Vite** | ^6.2.1 | 下一代前端构建工具 |
| **Vue Router** | ^4.5.0 | Vue.js官方路由管理器 |

### UI组件库

| 技术 | 版本 | 说明 |
|------|------|------|
| **Element Plus** | ^2.4.5 | Vue 3组件库 |
| **@element-plus/icons-vue** | ^2.3.1 | Element Plus图标库 |
| **Swiper** | ^11.0.6 | 现代化触摸滑块 |

### 工具库

| 技术 | 版本 | 说明 |
|------|------|------|
| **Axios** | ^1.6.5 | HTTP客户端 |
| **@vitejs/plugin-vue** | ^5.2.1 | Vite的Vue插件 |
| **vite-plugin-vue-devtools** | ^7.7.2 | Vue开发者工具 |

---

## 📁 项目结构

```
health-platform-frontend/
├── public/                          # 静态资源目录
│   ├── images/                      # 图片资源
│   │   ├── about/                   # 关于页面图片
│   │   ├── carouselItems/           # 轮播图图片
│   │   ├── partner01.png            # 合作伙伴图片
│   │   └── teamMembers.jpg          # 团队成员图片
│   └── favicon.ico                  # 网站图标
│
├── src/                             # 源代码目录
│   ├── assets/                      # 资源文件
│   │   ├── image/                   # 组件级图片
│   │   ├── base.css                 # 基础样式
│   │   ├── logo.png                 # Logo图片
│   │   └── main.css                 # 主样式文件
│   │
│   ├── components/                  # 公共组件
│   │   ├── Carousel.vue             # 轮播图组件
│   │   ├── Features.vue             # 功能展示组件
│   │   ├── Header.vue               # 头部导航组件
│   │   └── SideMenu.vue             # 侧边菜单组件
│   │
│   ├── layout/                      # 布局组件
│   │   └── MainLayout.vue           # 主布局（首页布局）
│   │
│   ├── router/                      # 路由配置
│   │   └── index.js                 # 路由定义和守卫
│   │
│   ├── service/                     # 服务层
│   │   ├── api/                     # API接口
│   │   │   └── request.js           # Axios封装与拦截器
│   │   ├── index.js                 # 服务导出
│   │   └── mockService.js           # Mock数据服务（测试环境）
│   │
│   ├── store/                       # 状态管理（预留）
│   │   └── index.js                 # Vuex/Pinia配置（当前为空）
│   │
│   ├── styles/                      # 全局样式
│   │   └── variables.css            # CSS变量定义
│   │
│   ├── views/                       # 页面组件
│   │   ├── AboutView.vue            # 关于我们页面
│   │   ├── FeatureNotAvailable.vue  # 功能未开放提示页
│   │   ├── FeaturesView.vue         # 功能列表页面
│   │   ├── LoginView.vue            # 登录页面
│   │   ├── RegisterView.vue         # 注册页面
│   │   ├── SegmentationView.vue     # 胰腺分割页面
│   │   ├── PancreasCancerDiagnosisView.vue  # 胰腺癌诊断页面
│   │   ├── TasksView.vue            # 任务列表页面
│   │   └── TaskDetailView.vue       # 任务详情页面
│   │
│   ├── App.vue                      # 根组件
│   └── main.js                      # 应用入口
│
├── docs/                            # 文档目录
│   └── PROJECT_STRUCTURE.md         # 项目结构文档（待完善）
│
├── .env.development                 # 开发环境配置
├── .env.production                  # 生产环境配置
├── .gitignore                       # Git忽略文件配置
├── index.html                       # HTML入口文件
├── jsconfig.json                    # JavaScript配置
├── package.json                     # 项目依赖配置
├── package-lock.json                # 依赖锁定文件
├── vite.config.js                   # Vite配置文件
└── README.md                        # 项目说明文档
```

---

## 🎨 核心功能模块

### 1. 用户认证模块
- **登录/注册**：用户账号管理系统
- **权限控制**：基于Token的路由守卫
- **自动登录**：开发环境可配置自动登录

### 2. 胰腺分割模块 (`SegmentationView.vue`)
- **胰腺分割**：基于深度学习的胰腺器官分割
- **胰腺癌分割**：肿瘤区域的精准分割
- **图像上传**：支持医学影像（DICOM/NIfTI等）上传
- **可视化展示**：分割结果的实时可视化

### 3. 胰腺癌诊断模块 (`PancreasCancerDiagnosisView.vue`)
- **CT诊断**：基于CT影像的癌症诊断
- **MRI诊断**：基于MRI影像的癌症诊断
- **诊断报告**：生成详细的诊断分析报告

### 4. 预后预测模块（规划中）
- 淋巴结节转移状态预测
- 神经侵犯状态评估
- 脉管侵犯状态分析
- 患者生存期预测

### 5. 生物标志物预测（规划中）
- TP53突变预测
- 脂肪分数评估

### 6. 任务管理模块
- **任务列表** (`TasksView.vue`)：查看所有诊断任务
- **任务详情** (`TaskDetailView.vue`)：查看单个任务的详细信息
- **状态跟踪**：实时跟踪任务处理状态

---

## 🚀 快速开始

### 环境要求

- **Node.js**: >= 16.0.0
- **npm**: >= 8.0.0 或 **yarn**: >= 1.22.0

### 安装依赖

```bash
# 使用 npm
npm install

# 或使用 yarn
yarn install
```

### 开发环境运行

```bash
# 启动开发服务器
npm run dev

# 或
yarn dev
```

访问: `http://localhost:5173` （默认端口）

### 生产环境构建

```bash
# 构建生产环境
npm run build

# 构建开发模式的生产包（用于测试）
npm run build:dev

# 预览生产构建
npm run preview
```

---

## ⚙️ 环境配置

### 开发环境 (`.env.development`)

```env
# API基础路径
VITE_API_BASE_URL=/health-platform/api

# 静态资源路径
VITE_STATIC_URL=/static

# 是否启用自动登录（开发便利）
VITE_AUTO_LOGIN=false

# 开发环境标识
NODE_ENV=development

# 是否使用Mock数据
VITE_IS_TEST=false
```

### 生产环境 (`.env.production`)

```env
# API基础路径
VITE_API_BASE_URL=/health-platform/api

# 静态资源路径
VITE_STATIC_URL=/health-platform/static
```

### Vite配置重点 (`vite.config.js`)

```javascript
{
  // 生产环境基础路径
  base: isProduction ? '/health-platform/' : '/',
  
  // 开发服务器配置
  server: {
    proxy: {
      // 用户服务代理
      '/health-platform/api/user-service/': {
        target: 'http://172.18.144.9:20281',
        changeOrigin: true
      },
      // 文件服务代理
      '/health-platform/api/file-service/': {
        target: 'http://172.18.144.9:20281',
        changeOrigin: true
      }
    }
  },
  
  // 路径别名
  resolve: {
    alias: {
      '@': fileURLToPath(new URL('./src', import.meta.url))
    }
  }
}
```

---

## 💻 开发指南

### 代码规范

1. **组件命名**：采用大驼峰命名（PascalCase）
   - 页面组件：`XxxView.vue`
   - 公共组件：`XxxComponent.vue`

2. **路由命名**：采用小写短横线（kebab-case）
   ```javascript
   { path: '/pancreas-cancer', name: 'pancreas-cancer' }
   ```

3. **样式作用域**：所有组件样式使用 `scoped`
   ```vue
   <style scoped>
   /* 组件样式 */
   </style>
   ```

### 新增页面步骤

1. 在 `src/views/` 创建页面组件
2. 在 `src/router/index.js` 添加路由配置
3. 在 `MainLayout.vue` 的 `menuItems` 添加菜单项（如需要）
4. 配置路由守卫（如需要认证）

示例：
```javascript
// router/index.js
{
  path: '/new-feature',
  name: 'new-feature',
  component: () => import('../views/NewFeatureView.vue'),
  meta: { requiresAuth: true } // 需要登录
}
```

### API调用规范

使用封装的 `request` 实例：

```javascript
import request from '@/service/api/request'

// GET请求
const getData = async () => {
  const result = await request.get('/api/endpoint')
  return result
}

// POST请求
const postData = async (data) => {
  const result = await request.post('/api/endpoint', data)
  return result
}
```

---

## 📄 主要文件说明

### 1. `main.js` - 应用入口
- 创建Vue应用实例
- 注册Element Plus组件和图标
- 配置Axios默认设置
- 设置请求/响应拦截器
- 条件启用Mock服务（测试环境）

### 2. `router/index.js` - 路由配置
- 路由定义和懒加载配置
- 路由守卫实现（认证检查）
- 开发环境自动登录逻辑
- Hash/History模式切换（生产/开发）

### 3. `service/api/request.js` - HTTP封装
- Axios实例创建与配置
- 请求拦截器（自动添加Token）
- 响应拦截器（统一错误处理）
- 业务状态码处理

### 4. `layout/MainLayout.vue` - 首页布局
- 头部导航栏
- 侧边快速菜单（支持二级菜单）
- 轮播图展示
- 功能特性展示
- 页脚信息
- 主题切换功能

### 5. `components/Header.vue` - 导航头
- Logo展示
- 主导航菜单
- 用户登录/退出
- 主题切换按钮

### 6. 核心视图组件

#### `SegmentationView.vue` - 分割功能页
- 图像上传（支持多种格式）
- 分割类型选择（胰腺/胰腺癌）
- 分割结果展示
- 结果下载

#### `PancreasCancerDiagnosisView.vue` - 诊断页
- 影像上传
- 诊断类型选择
- 诊断结果展示
- 报告生成

#### `TasksView.vue` - 任务管理
- 任务列表展示
- 任务状态筛选
- 任务详情跳转

#### `LoginView.vue` / `RegisterView.vue` - 认证页
- 用户登录/注册表单
- 表单验证
- Token存储

---

## 🛣 路由配置

### 主要路由

| 路径 | 名称 | 组件 | 认证 | 说明 |
|------|------|------|------|------|
| `/` | home | MainLayout | ❌ | 首页 |
| `/login` | login | LoginView | ❌ | 登录页 |
| `/register` | register | RegisterView | ❌ | 注册页 |
| `/about` | about | AboutView | ❌ | 关于我们 |
| `/features` | features | FeaturesView | ❌ | 功能列表 |
| `/segmentation/:type?` | segmentation | SegmentationView | ❌ | 分割功能 |
| `/diagnosis/pancreas-cancer` | pancreas-cancer-diagnosis | PancreasCancerDiagnosisView | ✅ | 胰腺癌诊断 |
| `/tasks` | tasks | TasksView | ✅ | 任务列表 |
| `/task-detail/:id` | TaskDetail | TaskDetailView | ❌ | 任务详情 |
| `/feature-not-available` | - | FeatureNotAvailable | ❌ | 功能未开放 |

### 路由守卫逻辑

```javascript
router.beforeEach((to, from, next) => {
  const requiresAuth = to.matched.some(record => record.meta.requiresAuth)
  const token = localStorage.getItem('token')
  
  if (requiresAuth && !token) {
    // 未登录，重定向到登录页
    next({
      path: '/login',
      query: { redirect: to.fullPath }
    })
  } else {
    next()
  }
})
```

---

## 🔌 API服务

### 请求拦截器

```javascript
// 自动添加Token
request.interceptors.request.use(config => {
  const token = localStorage.getItem('token')
  if (token) {
    config.headers['Authorization'] = `Bearer ${token}`
  }
  return config
})
```

### 响应拦截器

```javascript
// 统一错误处理
request.interceptors.response.use(
  response => {
    // 成功响应处理
    return response.data
  },
  error => {
    // 错误处理：401/403/404/500
    if (error.response?.status === 401) {
      localStorage.removeItem('token')
      window.location.href = '/login'
    }
    return Promise.reject(error)
  }
)
```

### 代理配置

开发环境通过Vite代理转发API请求：

```
前端请求: /health-platform/api/user-service/xxx
↓
Vite代理转发
↓
后端服务: http://172.18.144.9:20281/health-platform/api/user-service/xxx
```

---

## ⚠️ 注意事项

### 开发注意事项

1. **环境变量**：
   - 确保 `.env.development` 和 `.env.production` 配置正确
   - 环境变量必须以 `VITE_` 开头才能在代码中访问

2. **路由模式**：
   - 生产环境使用 `createWebHashHistory()`（避免刷新404）
   - 开发环境使用 `createWebHistory()`

3. **静态资源路径**：
   - 使用相对路径：`./favicon.ico` 而不是 `/favicon.ico`
   - 生产环境base路径：`/health-platform/`

4. **Mock数据**：
   - 测试环境可通过 `VITE_IS_TEST=true` 启用Mock服务
   - 避免在生产环境启用Mock

5. **跨域问题**：
   - 开发环境通过Vite proxy解决
   - 生产环境需要后端配置CORS或Nginx反向代理

### 部署注意事项

1. **Nginx配置**：
   ```nginx
   location /health-platform/ {
     root /var/www/html;
     try_files $uri $uri/ /health-platform/index.html;
   }
   ```

2. **构建输出**：
   - 构建产物位于 `dist/` 目录
   - 确保资源路径与Nginx配置匹配

3. **环境变量**：
   - 生产环境API地址需要配置为真实后端地址
   - 检查 `.env.production` 配置

### 性能优化建议

1. **路由懒加载**：所有页面组件使用动态导入
   ```javascript
   component: () => import('./views/XxxView.vue')
   ```

2. **图片优化**：
   - 压缩大图片
   - 使用合适的图片格式（WebP优先）

3. **代码分割**：
   - Vite自动进行代码分割
   - 合理使用动态导入

4. **缓存策略**：
   - 静态资源使用长期缓存
   - HTML文件使用协商缓存

### 常见问题

**Q: 刷新页面出现404？**
A: 确保使用Hash路由模式或配置服务器重定向到index.html

**Q: API请求失败？**
A: 检查环境变量配置和代理配置，确保后端服务可访问

**Q: 图片资源加载失败？**
A: 检查图片路径是否正确，生产环境注意base路径

**Q: 开发环境如何跳过登录？**
A: 设置 `VITE_AUTO_LOGIN=true` 并确保路由守卫支持



## 📝 更新日志

### v0.0.1 (当前版本)
- ✅ 完成基础框架搭建
- ✅ 实现用户认证系统
- ✅ 完成胰腺分割功能
- ✅ 完成胰腺癌诊断功能
- ✅ 实现任务管理模块
- 🚧 预后预测功能开发中
- 🚧 生物标志物预测规划中

---

<div align="center">
  <p>Made with ❤️ by AGI-FBHC Health Platform Team</p>
  <p>© 2024 健康管理平台. All rights reserved.</p>
</div>

