import {
  createRouter,
  createWebHistory,
  createWebHashHistory,
} from "vue-router";
import MainLayout from "../layout/MainLayout.vue";

// 使用环境变量或默认值设置基础路径
// const BASE_URL = import.meta.env.VITE_ROUTER_BASE || ''

// 在生产环境中推荐使用hash模式，避免刷新404问题
const isProd = import.meta.env.PROD;
const router = createRouter({
  // 根据环境使用不同的路由模式：直接进行依赖于vite.config.js的配置
  // history: isProd ? createWebHashHistory(BASE_URL) : createWebHistory(BASE_URL),
  history: isProd ? createWebHashHistory() : createWebHistory(),

  // history: createWebHistory(import.meta.env.VITE_ROUTER_BASE),
  routes: [
    {
      path: "/",
      name: "home",
      component: MainLayout,
    },
    {
      path: "/about",
      name: "about",
      component: () => import("../views/AboutView.vue"),
    },
    {
      path: "/features",
      name: "features",
      component: () => import("../views/FeaturesView.vue"),
      // 暂时移除权限验证
      // meta: { requiresAuth: true }
    },
    {
      path: "/feature-not-available",
      component: () => import("@/views/FeatureNotAvailable.vue"),
    },
    // 修改分割模型路由，使用参数化方式
    {
      path: "/segmentation/:type?",
      name: "segmentation",
      component: () => import("../views/SegmentationView.vue"),
      props: true,
      // meta: { requiresAuth: true }
    },
    // 添加胰腺癌诊断路由
    {
      path: "/diagnosis/pancreas-cancer",
      name: "pancreas-cancer-diagnosis",
      component: () => import("../views/PancreasCancerDiagnosisView.vue"),
      meta: { requiresAuth: true }, // 假设需要登录
    },
    {
      path: "/login",
      name: "login",
      component: () => import("../views/LoginView.vue"),
    },
    // 添加注册页面路由
    {
      path: "/register",
      name: "register",
      component: () => import("../views/RegisterView.vue"),
    },
    // 添加任务管理路由
    {
      path: "/tasks",
      name: "tasks",
      component: () => import("../views/TasksView.vue"),
      meta: { requiresAuth: true },
    },
    // 添加任务详情路由
    {
      path: "/task-detail/:id",
      name: "TaskDetail",
      component: () => import("../views/TaskDetailView.vue"),
    },
    // {
    //   path: '/feature/:id',
    //   name: 'feature-detail',
    //   component: () => import('../views/FeatureDetailView.vue'),
    //   // meta: { requiresAuth: true }
    // },
    // {
    //   path: '/register',
    //   name: 'register',
    //   component: () => import('../views/RegisterView.vue'),
    // },
    // {
    //   path: '/profile',
    //   name: 'profile',
    //   component: () => import('../views/ProfileView.vue'),
    //   // meta: { requiresAuth: true }
    // },
    // {
    //   path: '/setting',
    //   name: 'setting',
    //   component: () => import('../views/SettingView.vue'),
    //   // meta: { requiresAuth: true }
    // },
    // {
    //   path: '/contact',
    //   name: 'contact',
    //   component: () => import('../views/ContactView.vue'),
    // },
    {
      path: '/:pathMatch(.*)*',
      name: 'not-found',
      component: () => import('@/views/FeatureNotAvailable.vue'),
    }
  ],
});

// 添加全局路由守卫以保护需要登录的路由
router.beforeEach((to, from, next) => {
  const requiresAuth = to.matched.some((record) => record.meta.requiresAuth);
  const token = localStorage.getItem("token");
  const isDev = import.meta.env.DEV;

  // 如果需要登录但没有token
  if (requiresAuth && !token) {
    // 开发环境可以自动创建一个临时token (模拟登录)
    if (isDev && import.meta.env.VITE_AUTO_LOGIN === "true") {
      console.warn("开发环境: 自动创建临时登录令牌");
      localStorage.setItem("token", "dev_auto_token_" + Date.now());
      localStorage.setItem("userRole", "user");
      localStorage.setItem("loginTime", new Date().toISOString());
      next();
      return;
    }

    // 记录想要访问的路由，以便登录后跳转回来
    next({
      path: "/login",
      query: { redirect: to.fullPath },
    });
  } else {
    // 已登录或不需要登录验证的页面直接通过
    next();
  }
});

export default router;
