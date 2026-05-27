<template>
  <div class="register-container">
    <div class="register-box">
      <div class="register-header">
        <h2>注册账号</h2>
        <p>创建您的账户，开始使用健康管理平台</p>
      </div>

      <el-form ref="registerFormRef" :model="registerForm" :rules="registerRules" label-width="0" size="large"
        @submit.prevent="handleSubmit">
        <el-form-item prop="username">
          <el-input v-model="registerForm.username" placeholder="用户名" prefix-icon="User" />
        </el-form-item>

        <el-form-item prop="mail">
          <el-input v-model="registerForm.mail" placeholder="电子邮箱" prefix-icon="Message" />
        </el-form-item>

        <el-form-item prop="phone">
          <el-input v-model="registerForm.phone" placeholder="手机号码" prefix-icon="Phone" />
        </el-form-item>

        <el-form-item prop="password">
          <el-input 
            v-model="registerForm.password" 
            type="password" 
            placeholder="密码" 
            prefix-icon="Lock" 
            show-password />
        </el-form-item>

        <el-form-item prop="confirmPassword">
          <el-input 
            v-model="registerForm.confirmPassword" 
            type="password" 
            placeholder="确认密码" 
            prefix-icon="Lock" 
            show-password />
        </el-form-item>

        <el-form-item>
          <div class="agreement-check">
            <el-checkbox v-model="registerForm.agreement">我已阅读并同意</el-checkbox>
            <el-link type="primary" :underline="false" href="#terms">用户协议</el-link>
            <span>和</span>
            <el-link type="primary" :underline="false" href="#privacy">隐私政策</el-link>
          </div>
        </el-form-item>

        <el-form-item>
          <el-button type="primary" native-type="submit" :loading="loading" class="submit-button"
            :disabled="!registerForm.agreement">
            注册
          </el-button>
        </el-form-item>
      </el-form>

      <!-- 开发环境快速注册选项 -->
      <div v-if="isDev" class="dev-register-options">
        <div class="divider">
          <span>开发环境快速填充</span>
        </div>
        <div class="quick-register-buttons">
          <el-button type="success" plain @click="fillRandomUser" :disabled="loading">
            <el-icon><UserFilled /></el-icon> 随机生成用户信息
          </el-button>
        </div>
      </div>

      <div class="register-footer">
        <p>已有账号? <router-link to="/login">立即登录</router-link></p>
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
import { User, Message, Lock, UserFilled, Phone } from '@element-plus/icons-vue';
import request from '@/service/api/request'; // 导入请求实例

const router = useRouter();
const route = useRoute();
const loading = ref(false);
const registerFormRef = ref(null);

// 判断是否为开发环境
const isDev = computed(() => import.meta.env.DEV);

// 获取重定向地址（如果有）
const redirect = computed(() => route.query.redirect || '/');

// 表单数据，更新为与API匹配的字段
const registerForm = reactive({
  username: '',
  mail: '',
  phone: '',
  password: '',
  confirmPassword: '',
  agreement: false
});

// 校验两次密码是否一致
const validatePass = (rule, value, callback) => {
  if (value === '') {
    callback(new Error('请再次输入密码'));
  } else if (value !== registerForm.password) {
    callback(new Error('两次输入密码不一致!'));
  } else {
    callback();
  }
};

// 校验手机号
const validatePhone = (rule, value, callback) => {
  if (value === '') {
    callback();
    return;
  }
  const reg = /^1[3-9]\d{9}$/;
  if (!reg.test(value)) {
    callback(new Error('请输入正确的手机号码'));
  } else {
    callback();
  }
};

// 表单验证规则
const registerRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '长度在 3 到 20 个字符', trigger: 'blur' }
  ],
  mail: [
    { required: true, message: '请输入电子邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }
  ],
  phone: [
    { validator: validatePhone, trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '长度在 6 到 20 个字符', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, validator: validatePass, trigger: 'blur' }
  ]
};

// 提交注册表单
const handleSubmit = async () => {
  if (!registerForm.agreement) {
    ElMessage.warning('请阅读并同意用户协议和隐私政策');
    return;
  }

  if (!registerFormRef.value) return;

  await registerFormRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true;

      try {
        // 开发环境可以选择是否使用模拟注册
        if (isDev.value && import.meta.env.VITE_USE_MOCK_API === 'true') {
          await simulateRegister();
        } else {
          // 调用实际的注册API
          const registerData = {
            username: registerForm.username,
            password: registerForm.password,
            phone: registerForm.phone || null,
            mail: registerForm.mail,
            verifyState: 0 // 默认审核状态
          };
          
          const result = await request.post('/user-service/register', registerData);
          
          console.log('注册成功:', result);
          ElMessage.success('注册成功，即将为您跳转到登录页面');
          
          // 延迟跳转到登录页
          setTimeout(() => {
            router.push('/login');
          }, 1500);
        }
      } catch (error) {
        console.error("注册失败:", error);
        ElMessage.error(error.message || '注册失败，请重试');
      } finally {
        loading.value = false;
      }
    }
  });
};

// 模拟注册过程（仅开发环境使用）
const simulateRegister = async () => {
  return new Promise((resolve) => {
    setTimeout(() => {
      // 模拟注册成功
      ElMessage.success('注册成功，即将为您跳转到登录页面');
      
      // 延迟跳转到登录页
      setTimeout(() => {
        router.push('/login');
      }, 1500);

      resolve();
    }, 1000);
  });
};

// 开发环境：随机生成用户信息
const fillRandomUser = () => {
  if (!isDev.value) return;
  
  const randomString = Math.random().toString(36).substring(2, 10);
  
  registerForm.username = `user_${randomString}`;
  registerForm.mail = `${randomString}@example.com`;
  registerForm.phone = `13${Math.floor(Math.random() * 900000000 + 100000000)}`;
  registerForm.password = `password${randomString}`;
  registerForm.confirmPassword = registerForm.password;
  registerForm.agreement = true;
  
  ElMessage.info('已自动填充随机用户信息');
};
</script>

<style scoped>
.register-container {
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

.register-container::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  z-index: 1;
}

.register-box {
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

.register-header {
  text-align: center;
  margin-bottom: 30px;
}

.register-header h2 {
  font-size: 24px;
  color: var(--text-primary);
  margin-bottom: 10px;
}

.register-header p {
  color: var(--text-secondary);
  font-size: 14px;
}

.agreement-check {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 5px;
  margin-bottom: 24px;
  color: var(--text-secondary);
}

.agreement-check .el-link {
  font-size: 14px;
  margin: 0 4px;
}

.submit-button {
  width: 100%;
  height: 44px;
  border-radius: var(--border-radius-sm);
  font-size: 16px;
}

.register-footer {
  margin-top: 20px;
  text-align: center;
  color: var(--text-secondary);
}

.register-footer a {
  color: var(--primary-color);
  font-weight: 500;
}

/* 开发环境快速注册样式 */
.dev-register-options {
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

.quick-register-buttons {
  display: flex;
  justify-content: center;
  gap: 10px;
  margin-top: 16px;
}

.quick-register-buttons .el-button {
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
  .register-container {
    background-size: 85% auto;
  }
  
  .register-box {
    margin-right: 45%;
  }
}

@media (max-width: 768px) {
  .register-container {
    background-size: cover;
    background-position: center;
  }
  
  .register-box {
    margin-right: 0;
    background-color: rgba(255, 255, 255, 0.95);
  }
}

@media (max-width: 576px) {
  .register-box {
    padding: 30px 20px;
  }
  
  .register-header h2 {
    font-size: 20px;
  }
}
</style>
