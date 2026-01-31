<template>
  <div class="profile-page">

    <!-- 顶部用户卡片 -->
    <div class="profile-header">
      <div class="user-card">
        <div class="card-left">
          <div class="avatar">
            <span>{{ avatarText }}</span>
          </div>
        </div>
        <div class="card-center">
          <h2 class="user-name">{{ displayName }}</h2>
          <p class="user-phone">{{ userStore.userInfo?.phone || '暂无手机号' }}</p>
        </div>
        <div class="card-right">
          <div class="level-badge">
            <svg viewBox="0 0 24 24" fill="currentColor">
              <path d="M12 17.27L18.18 21l-1.64-7.03L22 9.24l-7.19-.61L12 2 9.19 8.63 2 9.24l5.46 4.73L5.82 21z"/>
            </svg>
            <span>VIP</span>
          </div>
        </div>
      </div>
    </div>

    <!-- 数据统计 -->
    <div class="stats-section">
      <div class="stat-item">
        <div class="stat-icon">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <path d="M12 2L2 7l10 5 10-5-10-5z"/>
            <path d="M2 17l10 5 10-5"/>
            <path d="M2 12l10 5 10-5"/>
          </svg>
        </div>
        <div class="stat-content">
          <div class="stat-value">{{ tripCount }}</div>
          <div class="stat-label">行程次数</div>
        </div>
      </div>
      <div class="stat-divider"></div>
      <div class="stat-item">
        <div class="stat-icon">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <circle cx="12" cy="12" r="10"/>
            <path d="M12 6v6l4 2"/>
          </svg>
        </div>
        <div class="stat-content">
          <div class="stat-value">{{ totalMiles }}</div>
          <div class="stat-label">总里程(km)</div>
        </div>
      </div>
      <div class="stat-divider"></div>
      <div class="stat-item">
        <div class="stat-icon">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <path d="M12 8v4l3 3"/>
            <circle cx="12" cy="12" r="10"/>
          </svg>
        </div>
        <div class="stat-content">
          <div class="stat-value">{{ savedTime }}</div>
          <div class="stat-label">节省(小时)</div>
        </div>
      </div>
    </div>

    <!-- 功能菜单 -->
    <div class="menu-section">
      <div class="menu-card">
        <div class="menu-item" @click="router.push('/orders')">
          <div class="menu-icon blue">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M9 5H7a2 2 0 00-2 2v12a2 2 0 002 2h10a2 2 0 002-2V7a2 2 0 00-2-2h-2"/>
              <rect x="9" y="3" width="6" height="4" rx="1"/>
              <path d="M9 12h6M9 16h6"/>
            </svg>
          </div>
          <div class="menu-content">
            <span class="menu-title">我的行程</span>
            <span class="menu-desc">查看历史订单</span>
          </div>
          <div class="menu-arrow">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M9 18l6-6-6-6"/>
            </svg>
          </div>
        </div>

        <div class="menu-item" @click="handleCallService">
          <div class="menu-icon green">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M22 16.92v3a2 2 0 01-2.18 2 19.79 19.79 0 01-8.63-3.07 19.5 19.5 0 01-6-6 19.79 19.79 0 01-3.07-8.67A2 2 0 014.11 2h3a2 2 0 012 1.72 12.84 12.84 0 00.7 2.81 2 2 0 01-.45 2.11L8.09 9.91a16 16 0 006 6l1.27-1.27a2 2 0 012.11-.45 12.84 12.84 0 002.81.7A2 2 0 0122 16.92z"/>
            </svg>
          </div>
          <div class="menu-content">
            <span class="menu-title">客服热线</span>
            <span class="menu-desc">400-123-4567</span>
          </div>
          <div class="menu-arrow">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M9 18l6-6-6-6"/>
            </svg>
          </div>
        </div>

      </div>
    </div>

    <!-- 退出登录按钮 -->
    <div class="logout-section">
      <button class="logout-btn" @click="handleLogout">
        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
          <path d="M9 21H5a2 2 0 01-2-2V5a2 2 0 012-2h4"/>
          <polyline points="16,17 21,12 16,7"/>
          <line x1="21" y1="12" x2="9" y2="12"/>
        </svg>
        退出登录
      </button>
    </div>

    <!-- 版本信息 -->
    <div class="version-info">
      <p>湛江出租车 v1.0.0</p>
    </div>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useRouter } from 'vue-router'
import { showConfirmDialog, showToast } from 'vant'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()

// 模拟统计数据
const tripCount = ref(12)
const totalMiles = ref(156)
const savedTime = ref(8)

// 显示名称
const displayName = computed(() => {
  return userStore.userInfo?.realName || userStore.userInfo?.username || '未登录用户'
})

// 头像文字
const avatarText = computed(() => {
  const name = userStore.userInfo?.realName || userStore.userInfo?.username || '用'
  return name.slice(0, 2)
})

const handleCallService = () => {
  window.location.href = 'tel:4001234567'
}

async function handleLogout() {
  try {
    await showConfirmDialog({ 
      title: '退出登录', 
      message: '确定要退出当前账号吗？',
      confirmButtonColor: '#6366f1'
    })
    userStore.logout()
    showToast('已退出登录')
    router.push('/login')
  } catch (error) {
    // 用户取消
  }
}
</script>

<style scoped>
.profile-page {
  min-height: 100vh;
  background: #f5f5f7;
  padding-bottom: 100px;
}

/* 顶部区域 */
.profile-header {
  padding: 20px;
  padding-top: calc(20px + env(safe-area-inset-top));
}

/* 用户卡片 */
.user-card {
  display: flex;
  align-items: center;
  padding: 20px;
  background: linear-gradient(135deg, #6366f1 0%, #8b5cf6 100%);
  border-radius: 20px;
  box-shadow: 0 10px 40px rgba(99, 102, 241, 0.3);
  position: relative;
  overflow: hidden;
}

.user-card::before {
  content: '';
  position: absolute;
  top: -50%;
  right: -20%;
  width: 200px;
  height: 200px;
  background: rgba(255, 255, 255, 0.1);
  border-radius: 50%;
}

.user-card::after {
  content: '';
  position: absolute;
  bottom: -30%;
  left: -10%;
  width: 150px;
  height: 150px;
  background: rgba(255, 255, 255, 0.08);
  border-radius: 50%;
}

.card-left {
  position: relative;
  z-index: 1;
}

.avatar {
  width: 64px;
  height: 64px;
  background: #fff;
  border-radius: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.1);
}

.avatar span {
  font-size: 22px;
  font-weight: 700;
  color: #6366f1;
}

.card-center {
  flex: 1;
  margin-left: 16px;
  position: relative;
  z-index: 1;
}

.user-name {
  font-size: 20px;
  font-weight: 700;
  color: #fff;
  margin: 0 0 6px;
}

.user-phone {
  font-size: 14px;
  color: rgba(255, 255, 255, 0.85);
  margin: 0;
}

.card-right {
  position: relative;
  z-index: 1;
}

.level-badge {
  display: flex;
  align-items: center;
  gap: 4px;
  padding: 6px 12px;
  background: rgba(255, 255, 255, 0.2);
  backdrop-filter: blur(10px);
  border-radius: 20px;
  border: 1px solid rgba(255, 255, 255, 0.3);
}

.level-badge svg {
  width: 14px;
  height: 14px;
  color: #fbbf24;
}

.level-badge span {
  font-size: 12px;
  font-weight: 600;
  color: #fff;
}

/* 数据统计 */
.stats-section {
  display: flex;
  align-items: center;
  justify-content: space-around;
  margin: 0 20px 20px;
  padding: 20px 12px;
  background: #fff;
  border-radius: 20px;
  box-shadow: 0 4px 24px rgba(0, 0, 0, 0.06);
}

.stat-item {
  display: flex;
  align-items: center;
  gap: 10px;
  flex: 1;
  justify-content: center;
}

.stat-icon {
  width: 36px;
  height: 36px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #f0f4ff, #e0e7ff);
  border-radius: 10px;
  color: #6366f1;
}

.stat-icon svg {
  width: 18px;
  height: 18px;
}

.stat-content {
  text-align: left;
}

.stat-value {
  font-size: 20px;
  font-weight: 800;
  color: #1e293b;
  line-height: 1.2;
}

.stat-label {
  font-size: 11px;
  color: #94a3b8;
  margin-top: 2px;
}

.stat-divider {
  width: 1px;
  height: 36px;
  background: linear-gradient(180deg, transparent, #e2e8f0, transparent);
}

/* 功能菜单 */
.menu-section {
  padding: 0 20px;
}

.menu-card {
  background: #fff;
  border-radius: 20px;
  overflow: hidden;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.04);
}

.menu-item {
  display: flex;
  align-items: center;
  padding: 18px 20px;
  cursor: pointer;
  transition: background 0.2s;
}

.menu-item:not(:last-child) {
  border-bottom: 1px solid #f1f5f9;
}

.menu-item:active {
  background: #f8fafc;
}

.menu-icon {
  width: 46px;
  height: 46px;
  border-radius: 14px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 16px;
}

.menu-icon svg {
  width: 22px;
  height: 22px;
}

.menu-icon.blue {
  background: linear-gradient(135deg, #eff6ff 0%, #dbeafe 100%);
  color: #3b82f6;
}

.menu-icon.green {
  background: linear-gradient(135deg, #f0fdf4 0%, #dcfce7 100%);
  color: #22c55e;
}

.menu-icon.purple {
  background: linear-gradient(135deg, #faf5ff 0%, #f3e8ff 100%);
  color: #a855f7;
}

.menu-icon.orange {
  background: linear-gradient(135deg, #fff7ed 0%, #ffedd5 100%);
  color: #f97316;
}

.menu-content {
  flex: 1;
}

.menu-title {
  display: block;
  font-size: 16px;
  font-weight: 600;
  color: #1e293b;
  margin-bottom: 4px;
}

.menu-desc {
  display: block;
  font-size: 13px;
  color: #94a3b8;
}

.menu-arrow {
  width: 20px;
  height: 20px;
  color: #cbd5e1;
}

.menu-arrow svg {
  width: 100%;
  height: 100%;
}

/* 退出登录 */
.logout-section {
  padding: 30px 20px 0;
}

.logout-btn {
  width: 100%;
  height: 52px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  background: #fff;
  border: 2px solid #fee2e2;
  border-radius: 14px;
  font-size: 16px;
  font-weight: 600;
  color: #ef4444;
  cursor: pointer;
  transition: all 0.2s;
}

.logout-btn svg {
  width: 20px;
  height: 20px;
}

.logout-btn:active {
  background: #fef2f2;
  transform: scale(0.98);
}

/* 版本信息 */
.version-info {
  text-align: center;
  padding: 24px;
}

.version-info p {
  font-size: 13px;
  color: #94a3b8;
  margin: 0;
}
</style>
