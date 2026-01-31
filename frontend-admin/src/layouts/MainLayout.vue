<template>
  <div class="layout">
    <!-- Sidebar -->
    <aside class="sidebar" :class="{ collapsed: isCollapsed }">
      <div class="logo">
        <div class="logo-icon">
          <svg viewBox="0 0 24 24" fill="currentColor">
            <path d="M18.92 6.01C18.72 5.42 18.16 5 17.5 5h-11c-.66 0-1.21.42-1.42 1.01L3 12v8c0 .55.45 1 1 1h1c.55 0 1-.45 1-1v-1h12v1c0 .55.45 1 1 1h1c.55 0 1-.45 1-1v-8l-2.08-5.99zM6.5 16c-.83 0-1.5-.67-1.5-1.5S5.67 13 6.5 13s1.5.67 1.5 1.5S7.33 16 6.5 16zm11 0c-.83 0-1.5-.67-1.5-1.5s.67-1.5 1.5-1.5 1.5.67 1.5 1.5-.67 1.5-1.5 1.5zM5 11l1.5-4.5h11L19 11H5z"/>
          </svg>
        </div>
        <span class="logo-text" v-show="!isCollapsed">出租车管理</span>
      </div>
      
      <el-menu
        :default-active="$route.path"
        :collapse="isCollapsed"
        router
        class="sidebar-menu"
      >
        <el-menu-item index="/dashboard">
          <el-icon><DataLine /></el-icon>
          <span>控制台</span>
        </el-menu-item>
        
        <el-sub-menu index="dispatch">
          <template #title>
            <el-icon><Location /></el-icon>
            <span>调度中心</span>
          </template>
          <el-menu-item index="/dispatch/map">实时地图</el-menu-item>
          <el-menu-item index="/dispatch/orders">订单调度</el-menu-item>
        </el-sub-menu>
        
        <el-sub-menu index="map">
          <template #title>
            <el-icon><MapLocation /></el-icon>
            <span>地图服务</span>
          </template>
          <el-menu-item index="/map/heatmap">热力图</el-menu-item>
          <el-menu-item index="/map/track">车辆轨迹</el-menu-item>
        </el-sub-menu>
        
        <el-sub-menu index="driver">
          <template #title>
            <el-icon><User /></el-icon>
            <span>司机管理</span>
          </template>
          <el-menu-item index="/driver/list">司机列表</el-menu-item>
          <el-menu-item index="/driver/audit">资质审核</el-menu-item>
        </el-sub-menu>
        
        <el-menu-item index="/vehicle/list">
          <el-icon><Van /></el-icon>
          <span>车辆管理</span>
        </el-menu-item>
        
        <el-menu-item index="/order/list">
          <el-icon><List /></el-icon>
          <span>订单管理</span>
        </el-menu-item>
        
        <el-menu-item index="/statistics">
          <el-icon><TrendCharts /></el-icon>
          <span>数据统计</span>
        </el-menu-item>
        
        <el-menu-item index="/system/config" v-if="userStore.isAdmin">
          <el-icon><Setting /></el-icon>
          <span>系统设置</span>
        </el-menu-item>
      </el-menu>
    </aside>

    <!-- Main Content -->
    <div class="main-wrapper" :class="{ collapsed: isCollapsed }">
      <!-- Header -->
      <header class="header">
        <div class="header-left">
          <el-button 
            class="collapse-btn" 
            :icon="isCollapsed ? Expand : Fold" 
            @click="isCollapsed = !isCollapsed"
            text
          />
          <el-breadcrumb separator="/">
            <el-breadcrumb-item :to="{ path: '/dashboard' }">首页</el-breadcrumb-item>
            <el-breadcrumb-item v-if="$route.meta.title">{{ $route.meta.title }}</el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        
        <div class="header-right">
          <el-dropdown trigger="click" @command="handleCommand">
            <div class="user-info">
              <el-avatar :size="36" class="user-avatar">
                {{ userStore.userInfo?.realName?.[0] || 'A' }}
              </el-avatar>
              <div class="user-detail">
                <span class="user-name">{{ userStore.userInfo?.realName || '管理员' }}</span>
                <span class="user-role">{{ roleText }}</span>
              </div>
              <el-icon><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">个人中心</el-dropdown-item>
                <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </header>

      <!-- Page Content -->
      <main class="main-content">
        <router-view v-slot="{ Component }">
          <transition name="fade" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </main>
    </div>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { 
  DataLine, Location, User, Van, List, TrendCharts, Setting,
  Expand, Fold, ArrowDown, MapLocation
} from '@element-plus/icons-vue'
import { ElMessageBox } from 'element-plus'

const router = useRouter()
const userStore = useUserStore()
const isCollapsed = ref(false)

const roleText = computed(() => {
  const map = {
    'SUPER_ADMIN': '超级管理员',
    'COMPANY_ADMIN': '公司管理员'
  }
  return map[userStore.userInfo?.role] || '管理员'
})

const handleCommand = (command) => {
  if (command === 'logout') {
    ElMessageBox.confirm('确定要退出登录吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }).then(() => {
      userStore.logout()
      router.push('/login')
    })
  }
}
</script>

<style lang="scss" scoped>
.layout {
  display: flex;
  min-height: 100vh;
}

.sidebar {
  width: 260px;
  background: linear-gradient(180deg, #1e293b 0%, #0f172a 100%);
  transition: width 0.3s ease;
  position: fixed;
  left: 0;
  top: 0;
  bottom: 0;
  z-index: 100;
  
  &.collapsed {
    width: 64px;
    
    .logo-text {
      display: none;
    }
  }
}

.logo {
  height: 64px;
  display: flex;
  align-items: center;
  padding: 0 20px;
  gap: 12px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
  
  .logo-icon {
    width: 36px;
    height: 36px;
    background: linear-gradient(135deg, #6366f1 0%, #8b5cf6 100%);
    border-radius: 10px;
    display: flex;
    align-items: center;
    justify-content: center;
    flex-shrink: 0;
    
    svg {
      width: 22px;
      height: 22px;
      color: #fff;
    }
  }
  
  .logo-text {
    font-size: 18px;
    font-weight: 700;
    color: #fff;
    white-space: nowrap;
  }
}

.sidebar-menu {
  border-right: none;
  background: transparent;
  padding: 12px 8px;
  
  :deep(.el-menu-item),
  :deep(.el-sub-menu__title) {
    color: rgba(255, 255, 255, 0.65);
    border-radius: 8px;
    margin: 4px 0;
    height: 44px;
    line-height: 44px;
    
    &:hover {
      background: rgba(255, 255, 255, 0.08);
      color: #fff;
    }
  }
  
  :deep(.el-menu-item.is-active) {
    background: linear-gradient(90deg, #6366f1 0%, #8b5cf6 100%);
    color: #fff;
  }
  
  :deep(.el-sub-menu.is-opened > .el-sub-menu__title) {
    color: #fff;
  }
  
  :deep(.el-menu--inline) {
    background: rgba(0, 0, 0, 0.2);
    border-radius: 8px;
    padding: 4px;
    
    .el-menu-item {
      height: 40px;
      line-height: 40px;
      padding-left: 48px !important;
      
      &.is-active {
        background: linear-gradient(90deg, #6366f1 0%, #8b5cf6 100%);
      }
    }
  }
}

.main-wrapper {
  flex: 1;
  margin-left: 260px;
  transition: margin-left 0.3s ease;
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  
  &.collapsed {
    margin-left: 64px;
  }
}

.header {
  height: 64px;
  background: #fff;
  border-bottom: 1px solid var(--gray-200);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 24px;
  position: sticky;
  top: 0;
  z-index: 50;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 16px;
}

.collapse-btn {
  font-size: 20px;
  color: var(--gray-500);
}

.header-right {
  display: flex;
  align-items: center;
  gap: 16px;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 12px;
  cursor: pointer;
  padding: 8px 12px;
  border-radius: 10px;
  transition: background 0.2s;
  
  &:hover {
    background: var(--gray-100);
  }
}

.user-avatar {
  background: linear-gradient(135deg, #6366f1 0%, #8b5cf6 100%);
  color: #fff;
  font-weight: 600;
  flex-shrink: 0;
}

.user-detail {
  display: flex;
  flex-direction: column;
  min-width: 80px;
  line-height: 1.3;
}

.user-name {
  font-size: 14px;
  font-weight: 600;
  color: var(--gray-800);
  white-space: nowrap;
}

.user-role {
  font-size: 11px;
  color: var(--gray-500);
  white-space: nowrap;
}

.main-content {
  flex: 1;
  background: var(--gray-50);
}

.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.2s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}
</style>
