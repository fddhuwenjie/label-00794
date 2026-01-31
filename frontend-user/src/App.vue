<template>
  <div class="app">
    <router-view />
    
    <!-- 自定义 Tabbar -->
    <div v-if="showTabbar" class="custom-tabbar">
      <div 
        class="tab-item" 
        :class="{ active: activeTab === 0 }"
        @click="goTo('/', 0)"
      >
        <div class="tab-icon">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <path d="M3 9l9-7 9 7v11a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2z"/>
            <polyline points="9,22 9,12 15,12 15,22"/>
          </svg>
        </div>
        <span class="tab-label">首页</span>
      </div>
      <div 
        class="tab-item" 
        :class="{ active: activeTab === 1 }"
        @click="goTo('/profile', 1)"
      >
        <div class="tab-icon">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2"/>
            <circle cx="12" cy="7" r="4"/>
          </svg>
        </div>
        <span class="tab-label">我的</span>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'

const route = useRoute()
const router = useRouter()
const activeTab = ref(0)

// 是否显示 tabbar
const showTabbar = computed(() => {
  return !route.meta.hideTabbar
})

// 跳转
const goTo = (path, index) => {
  activeTab.value = index
  router.push(path)
}

// 根据路由更新选中状态
watch(() => route.path, (path) => {
  if (path === '/' || path === '/home') {
    activeTab.value = 0
  } else if (path === '/profile') {
    activeTab.value = 1
  }
}, { immediate: true })
</script>

<style>
html, body, #app {
  width: 100%;
  height: 100%;
  margin: 0;
  padding: 0;
}

.app {
  min-height: 100vh;
}

/* 自定义 Tabbar 样式 */
.custom-tabbar {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  height: 65px;
  background: #fff;
  display: flex;
  box-shadow: 0 -4px 20px rgba(0, 0, 0, 0.06);
  z-index: 999;
  padding-bottom: env(safe-area-inset-bottom);
}

.tab-item {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 4px;
  cursor: pointer;
  transition: all 0.2s ease;
  color: #9ca3af;
}

.tab-item.active {
  color: #6366f1;
}

.tab-icon {
  width: 26px;
  height: 26px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.tab-icon svg {
  width: 100%;
  height: 100%;
}

.tab-item.active .tab-icon svg {
  stroke-width: 2.5;
}

.tab-label {
  font-size: 12px;
  font-weight: 500;
}

.tab-item.active .tab-label {
  font-weight: 600;
}
</style>
