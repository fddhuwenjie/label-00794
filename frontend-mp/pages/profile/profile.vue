<template>
  <view class="profile-page">
    <!-- 用户信息卡片 -->
    <view class="user-card">
      <view class="user-info">
        <image class="avatar" :src="userInfo?.avatar || '/static/images/default-avatar.png'" />
        <view class="info">
          <text class="name">{{ userInfo?.realName || '司机' }}</text>
          <text class="phone">{{ userInfo?.phone || '' }}</text>
        </view>
      </view>
      <view class="verify-status" :class="{ verified: userInfo?.verified }">
        <text>{{ userInfo?.verified ? '已认证' : '待审核' }}</text>
      </view>
    </view>
    
    <!-- 数据统计 -->
    <view class="stats-card">
      <view class="stat-item" @click="goOrders">
        <text class="value">{{ stats.totalOrders }}</text>
        <text class="label">总订单</text>
      </view>
      <view class="stat-item" @click="goIncome">
        <text class="value">¥{{ stats.totalIncome }}</text>
        <text class="label">总收入</text>
      </view>
      <view class="stat-item">
        <text class="value">{{ stats.rating }}</text>
        <text class="label">评分</text>
      </view>
    </view>
    
    <!-- 功能菜单 -->
    <view class="menu-list">
      <view class="menu-item" @click="goVehicleInfo">
        <view class="menu-left">
          <text class="icon">🚕</text>
          <text class="title">车辆信息</text>
        </view>
        <text class="arrow">›</text>
      </view>
      
      <view class="menu-item" @click="goDriverInfo">
        <view class="menu-left">
          <text class="icon">📋</text>
          <text class="title">司机资料</text>
        </view>
        <text class="arrow">›</text>
      </view>
      
      <view class="menu-item" @click="goSettings">
        <view class="menu-left">
          <text class="icon">⚙️</text>
          <text class="title">设置</text>
        </view>
        <text class="arrow">›</text>
      </view>
      
      <view class="menu-item" @click="goHelp">
        <view class="menu-left">
          <text class="icon">❓</text>
          <text class="title">帮助中心</text>
        </view>
        <text class="arrow">›</text>
      </view>
      
      <view class="menu-item" @click="goAbout">
        <view class="menu-left">
          <text class="icon">ℹ️</text>
          <text class="title">关于我们</text>
        </view>
        <text class="arrow">›</text>
      </view>
    </view>
    
    <!-- 退出登录 -->
    <view class="logout-btn" @click="handleLogout">
      <text>退出登录</text>
    </view>
  </view>
</template>

<script setup>
import { ref, computed } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { useUserStore } from '../../stores/user'
import { get } from '../../utils/request'

const userStore = useUserStore()
const userInfo = computed(() => userStore.userInfo)

const stats = ref({
  totalOrders: 0,
  totalIncome: '0.00',
  rating: '5.0'
})

const loadStats = async () => {
  try {
    const res = await get('/api/driver/profile-stats')
    if (res.code === 200) {
      stats.value = {
        totalOrders: res.data.totalOrders || 0,
        totalIncome: res.data.totalIncome?.toFixed(2) || '0.00',
        rating: res.data.rating?.toFixed(1) || '5.0'
      }
    }
  } catch (e) {
    console.error('加载统计数据失败', e)
  }
}

const goOrders = () => {
  uni.switchTab({ url: '/pages/orders/orders' })
}

const goIncome = () => {
  uni.switchTab({ url: '/pages/income/income' })
}

const goVehicleInfo = () => {
  uni.showToast({ title: '功能开发中', icon: 'none' })
}

const goDriverInfo = () => {
  uni.showToast({ title: '功能开发中', icon: 'none' })
}

const goSettings = () => {
  uni.showToast({ title: '功能开发中', icon: 'none' })
}

const goHelp = () => {
  uni.showToast({ title: '功能开发中', icon: 'none' })
}

const goAbout = () => {
  uni.showModal({
    title: '关于我们',
    content: '湛江市出租车管理系统 v1.0.0\n\n为司机提供便捷的接单、导航、收入统计等服务。',
    showCancel: false
  })
}

const handleLogout = () => {
  uni.showModal({
    title: '提示',
    content: '确定要退出登录吗？',
    success: (res) => {
      if (res.confirm) {
        userStore.logout()
      }
    }
  })
}

onShow(() => {
  if (!userStore.isLoggedIn) {
    uni.reLaunch({ url: '/pages/login/login' })
    return
  }
  loadStats()
})
</script>

<style scoped>
.profile-page {
  min-height: 100vh;
  background: #f1f5f9;
  padding-bottom: 120rpx;
}

.user-card {
  display: flex;
  justify-content: space-between;
  align-items: center;
  background: linear-gradient(135deg, #6366f1 0%, #8b5cf6 100%);
  padding: 48rpx 40rpx;
  color: #ffffff;
}

.user-info {
  display: flex;
  align-items: center;
}

.avatar {
  width: 120rpx;
  height: 120rpx;
  border-radius: 50%;
  margin-right: 24rpx;
  border: 4rpx solid rgba(255, 255, 255, 0.3);
}

.info .name {
  display: block;
  font-size: 36rpx;
  font-weight: 600;
  margin-bottom: 8rpx;
}

.info .phone {
  font-size: 28rpx;
  opacity: 0.9;
}

.verify-status {
  padding: 12rpx 24rpx;
  background: rgba(255, 255, 255, 0.2);
  border-radius: 24rpx;
  font-size: 24rpx;
}

.verify-status.verified {
  background: rgba(34, 197, 94, 0.3);
}

.stats-card {
  display: flex;
  background: #ffffff;
  margin: 20rpx;
  border-radius: 16rpx;
  padding: 32rpx;
  box-shadow: 0 2rpx 12rpx rgba(0, 0, 0, 0.05);
}

.stat-item {
  flex: 1;
  text-align: center;
  border-right: 1rpx solid #f3f4f6;
}

.stat-item:last-child {
  border-right: none;
}

.stat-item .value {
  display: block;
  font-size: 36rpx;
  font-weight: 600;
  color: #6366f1;
  margin-bottom: 8rpx;
}

.stat-item .label {
  font-size: 24rpx;
  color: #6b7280;
}

.menu-list {
  background: #ffffff;
  margin: 20rpx;
  border-radius: 16rpx;
  overflow: hidden;
  box-shadow: 0 2rpx 12rpx rgba(0, 0, 0, 0.05);
}

.menu-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 32rpx;
  border-bottom: 1rpx solid #f3f4f6;
}

.menu-item:last-child {
  border-bottom: none;
}

.menu-left {
  display: flex;
  align-items: center;
}

.icon {
  font-size: 40rpx;
  margin-right: 20rpx;
}

.title {
  font-size: 30rpx;
  color: #374151;
}

.arrow {
  font-size: 36rpx;
  color: #9ca3af;
}

.logout-btn {
  margin: 40rpx 20rpx;
  padding: 28rpx;
  background: #ffffff;
  border-radius: 16rpx;
  text-align: center;
  color: #ef4444;
  font-size: 32rpx;
  box-shadow: 0 2rpx 12rpx rgba(0, 0, 0, 0.05);
}

.logout-btn:active {
  background: #fef2f2;
}
</style>
