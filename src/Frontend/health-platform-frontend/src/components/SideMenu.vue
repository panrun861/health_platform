<template>
  <div class="side-menu">
    <div class="menu-header">
      <h2>菜单导航</h2>
    </div>
    
    <div class="menu-items">
      <div 
        v-for="item in menuItems" 
        :key="item.path" 
        class="menu-item"
        @click="$emit('menu-click', item.path)"
      >
        <el-icon :size="24">
          <component :is="item.icon" />
        </el-icon>
        <span>{{ item.name }}</span>
      </div>
    </div>
  </div>
</template>

<script setup>
import { 
  HomeFilled,
  Document,
  Histogram,
  Setting,
  User,
  InfoFilled,
  ChatDotRound
} from '@element-plus/icons-vue'

// 定义事件
const emit = defineEmits(['menu-click'])

// 菜单项数据
const menuItems = [
  { name: '首页', path: '/', icon: 'HomeFilled' },
  { name: '功能列表', path: '/features', icon: 'Document' },
  { name: '数据统计', path: '/stats', icon: 'Histogram' },
  { name: '用户中心', path: '/user', icon: 'User' },
  { name: '系统设置', path: '/settings', icon: 'Setting' },
  { name: '关于我们', path: '/about', icon: 'InfoFilled' },
  { name: '联系我们', path: '/contact', icon: 'ChatDotRound' }
]
</script>

<style scoped>
.side-menu {
  height: 100%;
  background-color: var(--card-bg);
  padding: 20px 0;
  display: flex;
  flex-direction: column;
  width: 240px; /* 固定宽度 */
}

.menu-header {
  padding: 0 20px 20px;
  border-bottom: 1px solid rgba(125, 125, 125, 0.2);
  margin-bottom: 20px;
}

.menu-header h2 {
  margin: 0;
  font-size: 20px;
  color: var(--text-color);
  font-weight: 500;
}

.menu-items {
  display: flex;
  flex-direction: column;
  flex: 1;
}

.menu-item {
  display: flex;
  align-items: center;
  padding: 16px 24px;
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.215, 0.61, 0.355, 1);
  border-left: 3px solid transparent;
  color: var(--text-color);
}

.menu-item:hover {
  background-color: rgba(64, 158, 255, 0.1);
  border-left-color: var(--primary-color);
}

.menu-item .el-icon {
  margin-right: 16px;
}

.menu-item span {
  font-size: 16px;
}
</style>
