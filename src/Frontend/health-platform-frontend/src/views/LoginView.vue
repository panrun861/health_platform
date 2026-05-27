<template>
  <div class="login-container">
    <div class="login-box">
      <div class="login-header">
        <h2>登录</h2>
        <p>欢迎回来，请登录您的账户</p>
      </div>

      <el-form ref="loginFormRef" :model="loginForm" :rules="loginRules" label-width="0" size="large"
        @submit.prevent="handleSubmit">
        <el-form-item prop="username">
          <el-input v-model="loginForm.username" placeholder="用户名/邮箱" prefix-icon="User" />
        </el-form-item>

        <el-form-item prop="password">
          <el-input v-model="loginForm.password" type="password" placeholder="密码" prefix-icon="Lock" show-password />
        </el-form-item>

        <div class="login-options">
          <el-checkbox v-model="loginForm.remember">记住我</el-checkbox>
          <el-link type="primary" :underline="false" href="#forgot">忘记密码?</el-link>
        </div>

        <el-form-item>
          <el-button type="primary" native-type="submit" :loading="loading" class="submit-button">
            登录
          </el-button>
        </el-form-item>
      </el-form>

      <!-- 开发环境快速登录选项 -->
      <div v-if="isDev" class="dev-login-options">
        <div class="divider">
          <span>开发环境快速登录</span>
        </div>
        <div class="quick-login-buttons">
          <el-button type="success" plain @click="devQuickLogin('admin')" :disabled="loading">
            <el-icon><UserFilled /></el-icon> 管理员登录
          </el-button>
          <el-button type="info" plain @click="devQuickLogin('user')" :disabled="loading">
            <el-icon><Avatar /></el-icon> 普通用户登录
          </el-button>
        </div>
      </div>

      <div class="login-footer">
        <p>还没有账号? <router-link to="/register">立即注册</router-link></p>
      </div>
      
      <div v-if="isDev" class="env-indicator">
        <el-tag type="success">开发环境</el-tag>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed } from 'vue';
import { useRouter, useRoute } from 'vue-router';
import { ElMessage } from 'element-plus';
import { User, Lock, UserFilled, Avatar } from '@element-plus/icons-vue';
import request from '@/service/api/request'; // 导入请求实例

const router = useRouter();
const route = useRoute();
const loading = ref(false);
const loginFormRef = ref(null);

// 判断是否为开发环境
const isDev = computed(() => import.meta.env.DEV);

// 获取重定向地址（如果有）
const redirect = computed(() => route.query.redirect || '/' );

const loginForm = reactive({
  username: '',
  password: '',
  remember: false
});

const loginRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '长度在 3 到 20 个字符', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '长度在 6 到 20 个字符', trigger: 'blur' }
  ]
};

// 模拟登录过程（只在开发环境中使用）
const simulateLogin = async (username, password) => {
  if (!isDev.value) {
    throw new Error('非开发环境不能使用模拟登录');
  }
  
  return new Promise((resolve) => {
    setTimeout(() => {
      // 简单的账号密码验证逻辑
      if (username === 'admin' && password === 'admin123') {
        saveLoginState('1', 'admin_token_sample', 'admin');
        ElMessage.success('管理员登录成功（开发环境）');
        router.push(redirect.value);
        resolve();
      } else if (username === 'user' && password === 'user123') {
        saveLoginState('2', 'user_token_sample', 'user');
        ElMessage.success('用户登录成功（开发环境）');
        router.push(redirect.value);
        resolve();
      } else {
        // 开发环境下，任何账号密码都可以登录
        saveLoginState('3', 'dev_token_' + Date.now(), username);
        ElMessage.success('开发环境测试登录成功');
        router.push(redirect.value);
        resolve();
      }
      loading.value = false;
    }, 1000);
  });
};

// 修改handleSubmit方法中的API请求路径
const handleSubmit = async () => {
  if (!loginFormRef.value) return;

  await loginFormRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true;

      try {
        // 开发环境可以选择是否使用模拟登录
        if (import.meta.env.VITE_IS_TEST === 'true') {
          await simulateLogin(loginForm.username, loginForm.password);
        } else {
          // 调用实际的登录API
          const userData = await request.post('/user-service/v1/login', {
            usernameOrMailOrPhone: loginForm.username,
            password: loginForm.password
          });
          
          // userData已经是解包后的数据，直接使用
          if (userData && userData.userId) {
            const { userId, username, accessToken } = userData;
            
            // 保存登录状态
            saveLoginState(userId, accessToken, username);
            
            ElMessage.success('登录成功');
            router.push(redirect.value);
          } else {
            throw new Error('用户数据不完整');
          }
        }
      } catch (error) {
        console.error("登录失败:", error);
        ElMessage.error(error.message || '登录失败，请重试');
      } finally {
        loading.value = false;
      }
    }
  });
};

// 保存登录状态函数
const saveLoginState = (userId, token, username) => {
  localStorage.setItem('token', token);
  localStorage.setItem('userId', userId);
  localStorage.setItem('username', username);
  localStorage.setItem('loginTime', new Date().toISOString());
  
  // 如果勾选了"记住我"，则设置更长的过期时间
  if (loginForm.remember) {
    localStorage.setItem('rememberMe', 'true');
  } else {
    localStorage.removeItem('rememberMe');
  }
  
  // 触发自定义事件，通知其他组件登录状态已更改
  window.dispatchEvent(new Event('login-status-changed'));
};

// 保留开发环境快速登录功能
const devQuickLogin = (role) => {
  loading.value = true;
  
  setTimeout(() => {
    if (role === 'admin') {
      saveLoginState('1', 'dev_admin_token_' + Date.now(), 'admin');
      ElMessage.success('管理员身份登录成功');
    } else {
      saveLoginState('2', 'dev_user_token_' + Date.now(), 'user');
      ElMessage.success('普通用户身份登录成功');
    }
    
    router.push(redirect.value);
    loading.value = false;
  }, 800);
};
</script>

<style scoped>
.login-container {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: var(--bg-secondary);
  background-image: url('@/assets/image/login-bg.png');
  background-size: 60% auto;
  background-position: right center;
  background-repeat: no-repeat;
  padding: 20px;
  max-width: 100%;
  box-sizing: border-box;
  overflow-x: hidden;
  position: relative;
}

.login-container::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  /* background-color: rgba(247, 245, 245, 0.4); */
  z-index: 1;
}

.login-box {
  width: 100%;
  max-width: 400px;
  background-color: var(--card-bg);
  border-radius: var(--border-radius-lg);
  box-shadow: var(--card-shadow);
  padding: 40px;
  position: relative;
  z-index: 2;
  backdrop-filter: blur(5px);
  background-color: rgba(255, 255, 255, 0.9);
  box-sizing: border-box;
  margin-right: 55%;
}

.login-header {
  text-align: center;
  margin-bottom: 30px;
}

.login-header h2 {
  font-size: 24px;
  color: var(--text-primary);
  margin-bottom: 10px;
}

.login-header p {
  color: var(--text-secondary);
  font-size: 14px;
}

.login-options {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}

.submit-button {
  width: 100%;
  height: 44px;
  border-radius: var(--border-radius-sm);
  font-size: 16px;
}

.login-footer {
  margin-top: 20px;
  text-align: center;
  color: var(--text-secondary);
}

.login-footer a {
  color: var(--primary-color);
  font-weight: 500;
}

/* 开发环境快速登录样式 */
.dev-login-options {
  margin-top: 30px;
}

.divider {
  position: relative;
  text-align: center;
  margin: 20px 0;
}

.divider::before {
  content: "";
  position: absolute;
  top: 50%;
  left: 0;
  width: 100%;
  height: 1px;
  background-color: var(--border-color);
}

.divider span {
  position: relative;
  background-color: var(--card-bg);
  padding: 0 10px;
  color: var(--text-secondary);
  font-size: 14px;
}

.quick-login-buttons {
  display: flex;
  justify-content: space-between;
  gap: 10px;
  margin-top: 16px;
}

.quick-login-buttons .el-button {
  flex: 1;
}

/* 环境指示标签 */
.env-indicator {
  position: absolute;
  top: 10px;
  right: 10px;
}

/* 添加媒体查询以适应不同屏幕尺寸 */
@media (max-width: 1200px) {
  .login-container {
    background-size: 85% auto;
  }
}

@media (max-width: 768px) {
  .login-container {
    background-size: cover;
    background-position: center;
  }
}
</style>
