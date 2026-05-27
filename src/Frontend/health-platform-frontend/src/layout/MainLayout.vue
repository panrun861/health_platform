<template>
  <div class="main-layout" :class="{ 'dark-mode': isDarkMode }">
    <Header @toggle-theme="toggleTheme" :is-dark-mode="isDarkMode" />

    <main class="main-content">
      <div class="hero-container">
        <div class="hero-section">
          <el-row :gutter="30" justify="centor">
            <el-col :span="6" class="navigation-col">
              <div class="floating-menu">
                <div class="floating-menu-inner">
                  <div class="menu-header">
                    <h3>快速导航</h3>
                  </div>
                  <ul class="menu-items">
                    <li
                      v-for="item in menuItems"
                      :key="item.path"
                      class="menu-item"
                      :class="{
                        'has-submenu':
                          item.children && item.children.length > 0,
                      }"
                    >
                      <a
                        @click="navigateTo(item.path)"
                        :class="{ 'requires-auth': item.requiresAuth }"
                      >
                        <el-icon>
                          <component :is="item.icon" />
                        </el-icon>
                        <span class="menu-item-text">{{ item.title }}</span>
                        <el-icon v-if="item.requiresAuth" class="auth-icon"
                          ><Lock
                        /></el-icon>
                        <el-icon
                          v-if="item.children && item.children.length > 0"
                          class="submenu-indicator"
                          ><ArrowRight
                        /></el-icon>
                      </a>

                      <!-- 二级菜单项的图标渲染 - 确保它能正确显示 -->
                      <ul
                        v-if="item.children && item.children.length > 0"
                        class="submenu"
                      >
                        <li
                          v-for="subItem in item.children"
                          :key="subItem.path"
                          class="submenu-item"
                        >
                          <a
                            @click="navigateTo(subItem.path)"
                            :class="{ 'requires-auth': subItem.requiresAuth }"
                          >
                            <el-icon v-if="subItem.icon">
                              <component :is="subItem.icon" />
                            </el-icon>
                            <span class="menu-item-text">{{
                              subItem.title
                            }}</span>
                            <el-icon
                              v-if="subItem.requiresAuth"
                              class="auth-icon"
                              ><Lock
                            /></el-icon>
                          </a>
                        </li>
                      </ul>
                    </li>
                  </ul>
                </div>
              </div>
            </el-col>

            <el-col :span="18" class="carousel-col">
              <Carousel :items="carouselItems" />
            </el-col>
          </el-row>
        </div>
      </div>

      <div class="features-section">
        <Features :items="featuresItems" />
      </div>
    </main>

    <footer class="site-footer">
      <div class="footer-content">
        <div class="footer-logo">
          <h3>AI for Health</h3>
          <p>专业的医学影像诊断分析解决方法</p>
        </div>

        <div class="footer-links">
          <div class="link-group">
            <h4>产品</h4>
            <a
              @click="navigateTo('/feature-not-available')"
              style="cursor: pointer"
              >功能介绍</a
            >
            <a
              @click="navigateTo('/feature-not-available')"
              style="cursor: pointer"
              >价格方案</a
            >
            <a
              @click="navigateTo('/feature-not-available')"
              style="cursor: pointer"
              >在线演示</a
            >
          </div>

          <div class="link-group">
            <h4>资源</h4>
            <a
              @click="navigateTo('/feature-not-available')"
              style="cursor: pointer"
              >文档中心</a
            >
            <a
              @click="navigateTo('/feature-not-available')"
              style="cursor: pointer"
              >API参考</a
            >
            <a
              @click="navigateTo('/feature-not-available')"
              style="cursor: pointer"
              >教程</a
            >
          </div>

          <div class="link-group">
            <h4>关于</h4>
            <a @click="navigateTo('/about')" style="cursor: pointer"
              >关于我们</a
            >
            <a
              @click="navigateTo('/feature-not-available')"
              style="cursor: pointer"
              >联系我们</a
            >
            <a
              @click="navigateTo('/feature-not-available')"
              style="cursor: pointer"
              >加入我们</a
            >
          </div>
        </div>
      </div>

      <div class="footer-bottom">
        <p>
          © {{ new Date().getFullYear() }} 健康管理平台. All rights reserved.
        </p>
      </div>
    </footer>
  </div>
</template>

<script setup>
import { ref, onMounted, nextTick } from "vue";
import { useRouter } from "vue-router";
import axios from "axios";
import Header from "../components/Header.vue";
import Carousel from "../components/Carousel.vue";
import Features from "../components/Features.vue";
// import {
//   ArrowRight,
//   ArrowLeft,
//   Document,
//   HomeFilled,
//   PieChart,
//   Grid,
//   User,
//   Lock,
//   DataAnalysis,
//   Clock,
//   Timer,
//   Histogram,
//   TrendCharts,
//   TopRight,
//   Connection,
//   Share,
//   InfoFilled,
//   More,
//   Plus,
//   Opportunity,
//   DataLine,
//   Crop,
//   ScaleToOriginal
// } from "@element-plus/icons-vue";

const router = useRouter();
const isDarkMode = ref(false);
const carouselItems = ref([]);
const featuresItems = ref([]);

// 左侧悬浮菜单项（仅包含二级菜单）
const menuItems = [
  // { title: "首页", path: "/", icon: "HomeFilled", requiresAuth: false },
  {
    title: "胰腺分割",
    path: "/segmentation",
    icon: "PieChart",
    requiresAuth: false,
    children: [
      {
        title: "胰腺分割",
        path: "/segmentation/pancreas",
        icon: "Crop",
        requiresAuth: false,
      },
      {
        title: "胰腺癌分割",
        path: "/segmentation/pancreas-cancer",
        icon: "ScaleToOriginal",
        requiresAuth: false,
      },
    ],
  },
  {
    title: "胰腺癌诊断",
    // 更新路径以匹配路由配置
    path: "/diagnosis/pancreas-cancer",
    icon: "DataAnalysis",
    // 标记为需要认证
    requiresAuth: false,
    children: [
      {
        title: "基于CT的诊断",
        path: "/diagnosis/ct",
        icon: "SetUp",
        requiresAuth: false,
      },
      {
        title: "基于MRI的诊断",
        path: "/diagnosis/mri",
        icon: "Document",
        requiresAuth: false,
      },
    ],
  },
  {
    title: "治疗反应与预后预测",
    path: "/prognosis",
    icon: "TrendCharts",
    requiresAuth: false,
    children: [
      {
        title: "淋巴结节转移状态",
        path: "/prognosis/lymph-node",
        icon: "TopRight",
        requiresAuth: false,
      },
      {
        title: "神经侵犯状态",
        path: "/prognosis/neural-invasion",
        icon: "Connection",
        requiresAuth: false,
      },
      {
        title: "脉管侵犯状态",
        path: "/prognosis/vascular-invasion",
        icon: "Share",
        requiresAuth: false,
      },
      {
        title: "患者生存期",
        path: "/prognosis/survival",
        icon: "Timer",
        requiresAuth: false,
      },
    ],
  },
  {
    title: "生物标志物预测",
    path: "/biomarkers",
    icon: "Histogram",
    requiresAuth: false,
    children: [
      {
        title: "TP53突变",
        path: "/biomarkers/tp53-mutation",
        icon: "Opportunity",
        requiresAuth: false,
      },
      {
        title: "脂肪分数评估",
        path: "/biomarkers/fat-score",
        icon: "DataLine",
        requiresAuth: false,
      },
    ],
  },
  {
    title: "其他任务",
    path: "/other-tasks",
    icon: "More",
    requiresAuth: false,
    children: [
      {
        title: "待补充",
        path: "/other-tasks/more",
        icon: "Plus",
        requiresAuth: false,
      },
    ],
  },
  {
    title: "关于我们",
    path: "/about",
    icon: "InfoFilled",
    requiresAuth: false,
  },
];

// 导航处理
const navigateTo = (path) => {
  // 检查用户是否已登录
  const isLoggedIn = localStorage.getItem("token");

  if (
    !isLoggedIn &&
    path !== "/login" &&
    path !== "/register" &&
    path !== "/" &&
    path !== "/about" &&
    path !== "/features"
  ) {
    router.push("/login");
    return;
  }

  // 获取所有已定义的路由路径
  const definedRoutes = router.getRoutes().map(route => route.path);
  
  // 检查路径是否存在于定义的路由中
  // 特殊处理带参数的路由，如 /segmentation/:type?
  const pathExists = definedRoutes.some(route => {
    // 处理精确匹配
    if (route === path) return true;
    
    // 处理带参数的路由
    // 例如将 /segmentation/pancreas 匹配到 /segmentation/:type?
    const routeParts = route.split('/');
    const pathParts = path.split('/');
    
    if (routeParts.length !== pathParts.length) return false;
    
    return routeParts.every((part, idx) => {
      // 如果路由部分以 : 开头或包含 ?，则视为参数
      return part.startsWith(':') || part.includes('?') || part === pathParts[idx];
    });
  });
  
  if (!pathExists) {
    console.log(`路由 ${path} 尚未实现，跳转至功能暂未开放页面`);
    router.push('/feature-not-available');
  } else {
    router.push(path);
  }
};

// 切换主题模式
const toggleTheme = () => {
  isDarkMode.value = !isDarkMode.value;
  document.documentElement.classList.toggle("dark-mode", isDarkMode.value);
  localStorage.setItem("darkMode", isDarkMode.value ? "true" : "false");
};

// 初始化主题
onMounted(() => {
  // 初始化主题
  const savedDarkMode = localStorage.getItem("darkMode") === "true";
  if (savedDarkMode) {
    isDarkMode.value = true;
    document.documentElement.classList.add("dark-mode");
  }

  // 调整子菜单位置
  nextTick(() => {
    adjustSubmenuPosition();
  });
});

// 轮播图静态数据
carouselItems.value = [
  {
    id: 1,
    title: "医疗影像分割系统",
    description: "基于深度学习的医疗影像智能分割解决方案",
    imageUrl: "images/carouselItems/carousel-1.jpg",
    link: "/segmentation/pancreas", // 新增
  },
  {
    id: 2,
    title: "胰腺癌诊断系统",
    description: "支持多种医疗影像模态的智能分析",
    imageUrl: "images/carouselItems/carousel-2.jpg",
    link: "/diagnosis/pancreas-cancer", // 新增
  },
  {
    id: 3,
    title: "实时处理",
    description: "快速准确的医疗影像分割处理能力",
    imageUrl: "images/carouselItems/carousel-3.jpg",
    link: "/feature-not-available", // 新增
  },
];

// 功能介绍静态数据
// featuresItems.value = [
//   {
//     id: 1,
//     title: "智能分割",
//     description: "基于深度学习的医学影像精准分割",
//     icon: "Crop",
//   },
//   {
//     id: 2,
//     title: "多器官支持",
//     description: "支持胰腺、肝脏等多种器官分割",
//     icon: "Connection",
//   },
//   {
//     id: 3,
//     title: "高效处理",
//     description: "快速高效的医学影像处理流程",
//     icon: "SetUp",
//   },
//   {
//     id: 4,
//     title: "AI辅助诊断",
//     description: "结合分割结果进行辅助诊断",
//     icon: "DataAnalysis",
//   },
//   {
//     id: 5,
//     title: "安全存储",
//     description: "医疗数据安全加密存储与管理",
//     icon: "Lock",
//   },
//   {
//     id: 6,
//     title: "3D可视化",
//     description: "分割结果的三维立体可视化展示",
//     icon: "View",
//   },
// ];

featuresItems.value = [
  {
    id: 1,
    title: "智能分割 (开发中)",
    description: "基于深度学习的医学影像精准分割 [待实现]",
    icon: "Crop",
    status: "pending",
  },
  {
    id: 2,
    title: "多器官支持 (规划中)",
    description: "支持胰腺、肝脏等多种器官分割 [待开发]",
    icon: "Connection",
    status: "pending",
  },
  {
    id: 3,
    title: "高效处理 (优化中)",
    description: "快速高效的医学影像处理流程 [开发中]",
    icon: "SetUp",
    status: "pending",
  },
  {
    id: 4,
    title: "AI辅助诊断 (研发中)",
    description: "结合分割结果进行辅助诊断 [待实现]",
    icon: "DataAnalysis",
    status: "pending",
  },
  {
    id: 5,
    title: "安全存储 (规划中)",
    description: "医疗数据安全加密存储与管理 [待开发]",
    icon: "Lock",
    status: "pending",
  },
  {
    id: 6,
    title: "规划中 (规划中)",
    description: "规划中[计划中]",
    icon: "View",
    status: "pending",
  },
];

// 添加新函数处理二级菜单位置
// 优化二级菜单位置函数
function adjustSubmenuPosition() {
  const menuItems = document.querySelectorAll(".menu-item.has-submenu");

  menuItems.forEach((item) => {
    const submenu = item.querySelector(".submenu");
    if (!submenu) return;

    submenu.style.opacity = "0";
    submenu.style.visibility = "hidden";

    item.addEventListener("mouseenter", () => {
      const rect = item.getBoundingClientRect();
      const viewportHeight = window.innerHeight;
      const submenuHeight = submenu.offsetHeight;
      const viewportWidth = window.innerWidth;
      const expectedRight = rect.right + submenu.offsetWidth;

      // 垂直位置调整
      if (rect.top + submenuHeight > viewportHeight) {
        const topOffset = Math.min(
          rect.height - submenuHeight,
          viewportHeight - submenuHeight - rect.top + rect.height
        );
        submenu.style.top = `${Math.max(-10, topOffset)}px`;
      } else {
        submenu.style.top = "0";
      }

      // 水平位置调整 - 如果菜单会超出视口右侧
      if (expectedRight > viewportWidth) {
        submenu.style.left = "auto";
        submenu.style.right = "100%";
      } else {
        submenu.style.left = "100%";
        submenu.style.right = "auto";
      }

      submenu.style.opacity = "1";
      submenu.style.visibility = "visible";
      submenu.style.transform = "translateX(0)";
    });

    item.addEventListener("mouseleave", () => {
      submenu.style.opacity = "0";
      submenu.style.visibility = "hidden";
      submenu.style.transform = "translateX(10px)";
    });
  });
}

onMounted(() => {
  // 初始化主题
  const savedDarkMode = localStorage.getItem("darkMode") === "true";
  if (savedDarkMode) {
    isDarkMode.value = true;
    document.documentElement.classList.add("dark-mode");
  }

  // 延迟执行以确保DOM已完全加载
  setTimeout(() => {
    adjustSubmenuPosition();
  }, 100);
});
</script>

<style scoped>
.main-layout {
  min-height: 100vh;
  transition: background-color 0.3s;
  background-color: var(--bg-color);
  color: var(--text-color);
  display: flex;
  flex-direction: column;
  width: 100%;
}

.main-content {
  padding-top: 90px;
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 50px;
  width: 100%;
}

.main-content > * {
  margin: 0 auto;
  padding-left: 20px;
  padding-right: 20px;
}

.hero-container {
  width: 100%;
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 15px;
}

.hero-section {
  width: 100%;
  margin: 0 auto;
  background-color: transparent;
  border-radius: 24px;
  overflow: visible;
  padding: 10px 0;
}

.navigation-col {
  height: 500px;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 10px;
}

.carousel-col {
  height: 500px;
  padding: 10px;
  display: flex;
  justify-content: center;
}

.floating-menu {
  width: 100%;
  max-width: 240px;
  height: 100%;
  max-height: 460px;
  border-radius: 12px;
  overflow: visible;
  background: var(--bg-color);
  box-shadow: 0 4px 20px 0 rgba(0, 0, 0, 0.1);
  display: flex;
  position: relative;
}

.floating-menu-inner {
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: column;
  overflow: visible; /* 修改为 visible，避免内容被截断 */
}

.menu-header {
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 16px;
  background: var(--primary-color);
  color: white;
  min-height: 56px;
  flex-shrink: 0;
  border-radius: 12px 12px 0 0; /* 添加顶部圆角，与父容器一致 */
}

.menu-header h3 {
  margin: 0;
  font-size: 16px;
  font-weight: 500;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  display: flex;
  align-items: center;
}

.menu-items {
  list-style: none;
  padding: 0;
  margin: 0;
  overflow-y: visible; /* 修改为 visible，移除滚动条 */
  flex-grow: 1;
  position: relative;
  display: flex; /* 新增：使用弹性布局 */
  flex-direction: column; /* 新增：垂直排列项目 */
  justify-content: flex-start; /* 新增：从顶部开始排列 */
}

.menu-items li a {
  display: flex;
  align-items: center;
  padding: 14px 16px;
  color: var(--text-primary);
  text-decoration: none;
  cursor: pointer;
  transition: background-color 0.2s;
  position: relative;
  white-space: nowrap;
}

.menu-items li a:hover {
  background-color: rgba(64, 158, 255, 0.1);
  color: var(--primary-color);
}

.menu-items li a.active {
  background-color: rgba(64, 158, 255, 0.1);
  color: var(--primary-color);
}

.menu-item-text {
  margin-left: 10px;
  flex-grow: 1;
}

.requires-auth .auth-icon {
  color: #e6a23c;
  margin-left: 4px;
}

/* 二级菜单样式 */
.menu-item {
  position: relative;
}

.has-submenu > a .submenu-indicator {
  margin-left: 5px;
  transition: transform 0.3s;
}

.has-submenu:hover > a .submenu-indicator {
  transform: rotate(90deg);
}

.submenu {
  position: absolute; /* 改回绝对定位 */
  top: 0;
  left: 100%;
  min-width: 180px;
  background-color: var(--bg-color);
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.15);
  border-radius: 8px;
  padding: 5px 0;
  margin: 0;
  list-style: none;
  z-index: 9999;
  opacity: 0;
  visibility: hidden;
  transform: translateX(10px);
  transition: all 0.3s ease;
  pointer-events: none; /* 添加此属性防止鼠标事件触发闪现 */
}

.menu-item:hover > .submenu {
  opacity: 1;
  visibility: visible;
  transform: translateX(0);
  pointer-events: auto; /* 悬停时恢复鼠标事件 */
}

.submenu-item a {
  padding: 10px 15px;
  display: flex;
  align-items: center;
  color: var(--text-primary);
  text-decoration: none;
  transition: background-color 0.2s;
  white-space: nowrap; /* 防止文本换行 */
}

/* 确保二级菜单在深色模式下依然可见并在轮播图上层显示 */
.dark-mode .submenu {
  background-color: var(--bg-secondary);
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.3);
  border: 1px solid var(--border-color);
}

.features-section {
  width: 100%;
  max-width: 1200px;
  margin: 0 auto;
}

.site-footer {
  background-color: var(--bg-secondary);
  padding: 50px 0 20px;
  margin-top: auto;
}

.footer-content {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 20px;
  display: flex;
  justify-content: space-between;
}

.footer-logo {
  flex: 1;
  max-width: 300px;
}

.footer-logo h3 {
  font-size: 20px;
  font-weight: 600;
  margin: 0 0 10px;
  color: var(--primary-color);
}

.footer-logo p {
  color: var(--text-secondary);
  font-size: 14px;
  line-height: 1.6;
}

.footer-links {
  flex: 2;
  display: flex;
  justify-content: flex-end;
  gap: 60px;
}

.link-group h4 {
  font-size: 16px;
  font-weight: 600;
  margin-bottom: 16px;
  color: var(--text-primary);
}

.link-group a {
  display: block;
  margin-bottom: 10px;
  color: var(--text-secondary);
  text-decoration: none;
  transition: color 0.2s;
}

.link-group a:hover {
  color: var(--primary-color);
}

.footer-bottom {
  max-width: 1200px;
  margin: 40px auto 0;
  padding: 20px 20px 0;
  border-top: 1px solid var(--border-color);
  text-align: center;
}

.footer-bottom p {
  color: var(--text-light);
  font-size: 14px;
}
</style>
