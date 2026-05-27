<template>
  <header class="header">
    <div class="header-container">
      <!-- 左侧Logo区域 -->
      <div class="logo-section">
        <router-link to="/" class="logo-link">
          <img src="../assets/logo.png" alt="Logo" class="logo-img" />
          <!-- <h1 class="logo-text">AI for Health</h1> -->
        </router-link>
      </div>

      <!-- 右侧导航菜单 -->
      <div class="nav-section">
        <el-menu
          :default-active="activeIndex"
          mode="horizontal"
          background-color="transparent"
          text-color="var(--text-primary)"
          active-text-color="var(--primary-color)"
          :ellipsis="false"
          @select="handleSelect"
        >
          <el-menu-item index="/" class="home-menu-item">
            <el-icon><HomeFilled /></el-icon>AI for Health
          </el-menu-item>

          <!-- 资源中心下拉菜单 -->
          <el-sub-menu index="resources">
            <template #title>
              <el-icon><Files /></el-icon>资源中心
            </template>
            <el-menu-item index="/feature-not-available">
              <el-icon><DataBoard /></el-icon>数据集
            </el-menu-item>
            <el-menu-item index="/feature-not-available">
              <el-icon><Connection /></el-icon>模型库
            </el-menu-item>
            <el-menu-item index="/feature-not-available">
              <el-icon><Reading /></el-icon>学术论文
            </el-menu-item>
          </el-sub-menu>

          <!-- <el-menu-item index="/tasks">
            <el-icon><List /></el-icon>任务管理
          </el-menu-item> -->

          <el-menu-item index="/about">
            <el-icon><InfoFilled /></el-icon>关于我们
          </el-menu-item>
        </el-menu>
      </div>

      <!-- 用户认证区域 -->
      <div class="auth-section">
        <!-- 任务管理入口按钮 - 仅登录用户可见 -->
        <el-tooltip
          v-if="isLoggedIn"
          :content="unreadTasks ? `有${unreadTasks}个任务待查看` : '任务管理'"
          placement="bottom"
          :effect="isDarkMode ? 'light' : 'dark'"
        >
          <div class="tasks-container">
            <el-button
              class="tasks-btn"
              @click="goToTasks"
              :type="unreadTasks ? 'primary' : ''"
              :plain="!unreadTasks"
            >
              <div class="tasks-btn-content">
                <el-icon :size="25"><Clock /></el-icon>
                <span class="tasks-label">任务管理</span>
                <el-badge
                  v-if="unreadTasks"
                  :value="unreadTasks"
                  :max="99"
                  class="tasks-badge"
                />
              </div>
            </el-button>
          </div>
        </el-tooltip>

        <div class="auth-buttons" v-if="!isLoggedIn">
          <el-button type="primary" @click="goToLogin" round>登录</el-button>
          <el-button @click="goToRegister" round>注册</el-button>
        </div>

        <!-- 已登录用户头像 -->
        <el-dropdown v-else trigger="click">
          <div class="user-profile">
            <el-avatar
              :size="18"
              src="https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png"
            />
            <span class="username">用户名</span>
            <el-icon :size="14"><ArrowDown /></el-icon>
          </div>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item @click="goToProfile">
                <el-icon><User /></el-icon> 个人中心
              </el-dropdown-item>
              <el-dropdown-item @click="goToTasks">
                <div class="task-dropdown-item">
                  <el-icon><Clock /></el-icon> 任务管理
                  <el-badge
                    v-if="unreadTasks"
                    :value="unreadTasks"
                    :max="99"
                    class="task-badge-small"
                  />
                </div>
              </el-dropdown-item>
              <!-- <el-dropdown-item @click="goToSetting">
                <el-icon><Setting /></el-icon> 设置
              </el-dropdown-item> -->
              <el-dropdown-item divided @click="logout">
                <el-icon><SwitchButton /></el-icon> 退出登录
              </el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </div>
    </div>
  </header>
</template>

<script setup>
import { ref, computed, onMounted, onBeforeUnmount } from "vue";
import { useRouter, useRoute } from "vue-router";
import {
  Menu,
  HomeFilled,
  Files,
  DataBoard,
  List,
  Reading,
  Connection,
  Sunny,
  Moon,
  ArrowDown,
  User,
  Setting,
  SwitchButton,
  Clock,
  InfoFilled,
} from "@element-plus/icons-vue";
import { ElMessageBox, ElMessage } from "element-plus";

// 定义props
const props = defineProps({
  isDarkMode: {
    type: Boolean,
    required: true,
  },
});

const emit = defineEmits(["toggle-menu", "toggle-theme"]);
const router = useRouter();
const route = useRoute();
// 修改为响应式引用，而不是计算属性
const isLoggedIn = ref(!!localStorage.getItem("token"));
const activeIndex = ref("/");
const unreadTasks = ref(0);

// 监听路由变化更新当前激活的菜单项
onMounted(() => {
  activeIndex.value = route.path;

  // 手动触发一次状态更新，确保初始状态正确
  updateLoginStatus();

  // 添加自定义事件监听器，用于组件间通信
  window.addEventListener("login-status-changed", updateLoginStatus);

  // 如果已登录，则获取未读任务
  if (isLoggedIn.value) {
    fetchUnreadTasks();
    taskCheckInterval.value = setInterval(fetchUnreadTasks, 60000);
  }
});

// 清除定时器
const taskCheckInterval = ref(null);
onBeforeUnmount(() => {
  window.removeEventListener("login-status-changed", updateLoginStatus);

  if (taskCheckInterval.value) {
    clearInterval(taskCheckInterval.value);
  }
});

// 获取未读任务数量
const fetchUnreadTasks = () => {
  // 这里应该是API调用，暂时模拟随机数
  setTimeout(() => {
    const randomCount = Math.floor(Math.random() * 5);
    unreadTasks.value = randomCount > 0 ? randomCount : 0;
  }, 500);
};

// 菜单选择处理
const handleSelect = (index) => {
  router.push(index);
};

// 导航方法
const goToLogin = () => router.push("/login");
const goToRegister = () => router.push("/register");
const goToProfile = () => router.push("/profile");
const goToSetting = () => router.push("/setting");
const goToTasks = () => router.push("/tasks");

// 退出登录
const logout = () => {
  ElMessageBox.confirm("确定要退出登录吗?", "提示", {
    confirmButtonText: "确定",
    cancelButtonText: "取消",
    type: "warning",
  })
    .then(() => {
      // 清除所有与登录相关的本地存储
      localStorage.removeItem("token");
      localStorage.removeItem("userRole");
      localStorage.removeItem("loginTime");
      localStorage.removeItem("rememberMe");

      // 更新登录状态
      isLoggedIn.value = false;

      // 清除未读任务数量
      unreadTasks.value = 0;

      // 如果有任务检查定时器，清除它
      if (taskCheckInterval.value) {
        clearInterval(taskCheckInterval.value);
        taskCheckInterval.value = null;
      }

      // 显示退出成功提示
      ElMessage({
        type: "success",
        message: "已成功退出登录",
      });

      // 跳转到首页
      router.push("/");
    })
    .catch(() => {});
};

// 监听存储变化，更新登录状态
const updateLoginStatus = () => {
  isLoggedIn.value = !!localStorage.getItem("token");
};

// 监听localStorage的变化
window.addEventListener("storage", (e) => {
  if (e.key === "token") {
    updateLoginStatus();
  }
});
</script>

<style scoped>
.header {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 64px; /* 从70px调整为64px，使头部不那么高 */
  background-color: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(10px);
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
  z-index: 1000;
  transition: all 0.3s;
}

.header-container {
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 100%;
  padding: 0 20px;
  max-width: 1400px;
  margin: 0 auto;
}

/* Logo样式 */
.logo-section {
  display: flex;
  align-items: center;
}

.logo-link {
  display: flex;
  align-items: center;
  text-decoration: none;
}

.logo-img {
  height: 42px; /* 从49px调整为更合适的42px */
  margin-right: 12px; /* 略微增加与文字的间距 */
}

.logo-text {
  margin: 0;
  font-size: 20px; /* 从22px调整为20px，使其与整体更协调 */
  font-weight: 600;
  color: #000000;
  transition: color 0.3s;
  letter-spacing: 0.5px;
}

/* 导航菜单 - 修改为左对齐 */
.nav-section {
  flex: 1;
  display: flex;
  justify-content: flex-start;
  margin-left: 10px; /* 增加与logo的间距，从40px增加到60px */
}

:deep(.el-menu) {
  background-color: transparent !important;
  border-bottom: none;
  display: flex;
  justify-content: flex-start;
}

:deep(.el-menu--horizontal > .el-menu-item),
:deep(.el-menu--horizontal > .el-sub-menu .el-sub-menu__title) {
  height: 64px;
  line-height: 64px;
  border-bottom: 3px solid transparent;
  font-weight: 500;
  font-size: 16px;
  padding: 0 24px; /* 从20px增加到24px，增加菜单项之间的间距 */
}

/* 为菜单项添加图标间距 */
:deep(.el-menu--horizontal .el-menu-item .el-icon),
:deep(.el-menu--horizontal .el-sub-menu .el-icon) {
  margin-right: 8px;
  font-size: 18px;
  vertical-align: middle;
}

/* 修复子菜单箭头位置显示重叠的问题 */
:deep(
    .el-menu--horizontal
      > .el-sub-menu
      .el-sub-menu__title
      .el-sub-menu__icon-arrow
  ) {
  position: static;
  margin-left: 8px;
  margin-top: 0;
  vertical-align: middle;
}

/* 修改激活状态样式 - 移除蓝色下边框 */
:deep(.el-menu--horizontal > .el-menu-item.is-active),
:deep(.el-menu--horizontal > .el-sub-menu.is-active .el-sub-menu__title) {
  border-bottom-color: transparent; /* 改为透明边框 */
  color: var(--primary-color); /* 保留文字颜色变化 */
}

/* 子菜单背景颜色 */
:deep(.el-menu--horizontal .el-menu .el-menu-item),
:deep(.el-menu--horizontal .el-menu .el-sub-menu__title) {
  background-color: var(--card-bg);
  color: var(--text-primary);
}

/* 子菜单悬停效果 */
:deep(.el-menu--horizontal .el-menu .el-menu-item:hover),
:deep(.el-menu--horizontal .el-sub-menu .el-menu-item:hover) {
  background-color: var(--primary-color);
  color: white;
}

/* 移除菜单项悬停时的背景色 - 只针对顶级菜单项 */
:deep(.el-menu--horizontal > .el-menu-item:hover) {
  background-color: transparent;
}

/* 保持子菜单标题的悬停效果，但移除顶级菜单的悬停背景色 */
:deep(.el-menu--horizontal > .el-sub-menu:hover .el-sub-menu__title) {
  background-color: transparent;
}

/* 为首页菜单项添加黑色文字样式 */
:deep(.home-menu-item) {
  color: #000000 !important; /* 使用!important覆盖el-menu的默认样式 */
}

/* 确保悬停和激活状态不改变文字颜色和背景色 */
:deep(.home-menu-item:hover),
:deep(.home-menu-item.is-active) {
  color: #000000 !important;
  background-color: transparent !important;
  border-bottom-color: transparent !important; /* 确保没有底部边框 */
}

/* 用户认证区域 */
.auth-section {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-left: 20px; /* 增加与导航菜单的间距 */
}

/* 任务管理按钮样式 - 优化版 */
.tasks-container {
  position: relative;
}

.tasks-btn {
  position: relative;
  height: 40px;
  padding: 0 16px;
  transition: all 0.3s;
  font-weight: 500;
  border-radius: 20px;
  background-color: transparent;
  border: 1px solid rgba(0, 0, 0, 0.08);
  color: var(--text-primary);
}

.tasks-btn:hover {
  transform: translateY(-1px);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  background-color: rgba(0, 0, 0, 0.03);
}

.tasks-btn-content {
  display: flex;
  align-items: center;
  gap: 8px;
  height: 100%; /* 确保内容垂直居中 */
}

.tasks-label {
  margin: 0;
  font-size: 14px;
  font-weight: 500;
  letter-spacing: 0.02em;
}

.tasks-badge {
  position: absolute;
  top: -6px;
  right: -6px;
  scale: 0.9;
}

.task-dropdown-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  width: 100%;
}

.task-badge-small {
  scale: 0.8;
}

/* 其他按钮样式 */
.auth-buttons {
  display: flex;
  gap: 12px;
}

.auth-buttons button {
  transition: transform 0.3s, box-shadow 0.3s;
  height: 40px;
  font-weight: 500;
}

.auth-buttons button:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

/* 用户头像区域 */
.user-profile {
  display: flex;
  align-items: center;
  cursor: pointer;
  padding: 0 16px; /* 与任务管理按钮保持一致的内边距 */
  height: 40px; /* 与任务管理按钮保持一致的高度 */
  border-radius: 20px;
  transition: all 0.3s;
  background-color: transparent;
  border: 1px solid rgba(0, 0, 0, 0.08);
}

.user-profile:hover {
  background-color: rgba(0, 0, 0, 0.03);
  transform: translateY(-1px);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.username {
  margin: 0 8px;
  font-size: 14px; /* 与任务管理按钮文字大小保持一致 */
  font-weight: 500;
  letter-spacing: 0.02em;
  color: var(--text-primary);
  line-height: 1; /* 确保文字垂直居中 */
}

/* 有未读任务时的样式 - 移除背景色变化，只保留徽标 */
:deep(.el-button--primary.tasks-btn) {
  background-color: transparent;
  border-color: rgba(0, 0, 0, 0.08);
  color: var(--text-primary);
}

:deep(.el-button--primary.tasks-btn:hover) {
  background-color: rgba(0, 0, 0, 0.03);
}
/* 暗色模式适配 */
:root.dark-mode .tasks-btn,
:root.dark-mode .user-profile {
  border-color: rgba(255, 255, 255, 0.1);
  background-color: transparent;
}

:root.dark-mode .tasks-btn:hover,
:root.dark-mode .user-profile:hover {
  background-color: rgba(255, 255, 255, 0.05);
}

:root.dark-mode :deep(.el-button--primary.tasks-btn) {
  background-color: transparent;
  border-color: rgba(255, 255, 255, 0.1);
}

:root.dark-mode :deep(.el-button--primary.tasks-btn:hover) {
  background-color: rgba(255, 255, 255, 0.05);
}
</style>
