<template>
  <div class="features-page">
    <el-page-header @back="goBack" title="返回" content="功能列表" />
    
    <div class="features-container">
      <h1>全部功能</h1>
      
      <el-row :gutter="24">
        <el-col 
          v-for="feature in featureList" 
          :key="feature.id" 
          :xs="24" 
          :sm="12" 
          :md="8" 
          :lg="6"
        >
          <el-card class="feature-card" shadow="hover">
            <div class="feature-icon">
              <el-icon :size="36">
                <component :is="feature.icon" />
              </el-icon>
            </div>
            <h2>{{ feature.title }}</h2>
            <p>{{ feature.description }}</p>
            <el-button 
              type="primary" 
              :icon="ArrowRight"
              @click="viewFeatureDetail(feature.id)"
            >
              查看详情
            </el-button>
          </el-card>
        </el-col>
      </el-row>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import { ArrowRight } from '@element-plus/icons-vue';
import axios from 'axios';

const router = useRouter();
const featureList = ref([]);

// 返回上一页
const goBack = () => {
  router.back();
};

// 查看功能详情
const viewFeatureDetail = (id) => {
  router.push(`/feature/${id}`);
};

// 获取功能列表数据
onMounted(async () => {
  try {
    // 实际项目中替换为真实API调用
    // const response = await axios.get('/api/features/list');
    // featureList.value = response.data;
    
    // 使用模拟数据
    featureList.value = [
      {
        id: 1,
        title: '数据分析',
        description: '全方位数据分析，助您洞察业务走向',
        icon: 'DataAnalysis'
      },
      {
        id: 2,
        title: '用户管理',
        description: '高效的用户权限与角色管理方案',
        icon: 'User'
      },
      {
        id: 3,
        title: '内容管理',
        description: '便捷高效的内容创建与管理工具',
        icon: 'Document'
      },
      {
        id: 4,
        title: '系统监控',
        description: '实时监控系统运行状态',
        icon: 'Monitor'
      },
      {
        id: 5,
        title: '任务调度',
        description: '灵活配置的任务自动化处理',
        icon: 'Calendar'
      },
      {
        id: 6,
        title: '消息通知',
        description: '多渠道的消息推送系统',
        icon: 'Message'
      },
      {
        id: 7,
        title: '日志审计',
        description: '完整的操作日志与安全审计',
        icon: 'Notebook'
      },
      {
        id: 8,
        title: '工作流程',
        description: '可视化的业务流程设计工具',
        icon: 'SetUp'
      }
    ];
  } catch (error) {
    console.error('获取功能列表失败:', error);
  }
});
</script>

<style scoped>
.features-page {
  padding: 80px 24px 40px;
  background-color: var(--bg-secondary);
  min-height: 100vh;
}

.features-container {
  max-width: 1200px;
  margin: 30px auto 0;
}

.features-container h1 {
  font-size: 28px;
  margin-bottom: 30px;
  color: var(--text-color);
}

.feature-card {
  height: 100%;
  margin-bottom: 24px;
  display: flex;
  flex-direction: column;
  border-radius: var(--border-radius-md);
  transition: all 0.3s cubic-bezier(0.215, 0.61, 0.355, 1);
}

.feature-card:hover {
  transform: translateY(-5px);
}

.feature-icon {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 64px;
  height: 64px;
  border-radius: 12px;
  background-color: rgba(64, 158, 255, 0.1);
  margin-bottom: 16px;
  color: var(--primary-color);
}

.feature-card h2 {
  font-size: 18px;
  margin-bottom: 10px;
  color: var(--text-color);
}

.feature-card p {
  color: var(--text-secondary);
  margin-bottom: 20px;
  flex-grow: 1;
}

.el-page-header {
  padding: 16px 0;
  margin-bottom: 20px;
}
</style>
