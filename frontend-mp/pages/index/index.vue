<template>
  <view class="index-page">
    <!-- 顶部状态栏 -->
    <view class="status-bar" :class="{ online: isOnline }">
      <view class="driver-info">
        <image class="avatar" :src="userInfo?.avatar || '/static/images/default-avatar.png'" />
        <view class="info">
          <text class="name">{{ userInfo?.realName || '司机' }}</text>
          <text class="status">{{ isOnline ? '在线接单中' : '离线休息中' }}</text>
        </view>
      </view>
      <view class="switch-btn" @click="toggleOnline">
        <text>{{ isOnline ? '下线' : '上线' }}</text>
      </view>
    </view>
    
    <!-- 今日数据 -->
    <view class="today-stats card">
      <view class="stats-header">
        <text class="title">今日数据</text>
        <text class="date">{{ today }}</text>
      </view>
      <view class="stats-grid">
        <view class="stat-item">
          <text class="value">{{ todayStats.orderCount }}</text>
          <text class="label">接单数</text>
        </view>
        <view class="stat-item">
          <text class="value">¥{{ todayStats.income }}</text>
          <text class="label">收入</text>
        </view>
        <view class="stat-item">
          <text class="value">{{ todayStats.distance }}km</text>
          <text class="label">行驶里程</text>
        </view>
        <view class="stat-item">
          <text class="value">{{ todayStats.duration }}h</text>
          <text class="label">在线时长</text>
        </view>
      </view>
    </view>
    
    <!-- 待接订单 -->
    <view class="pending-orders card">
      <view class="section-header">
        <text class="title">附近订单</text>
        <text class="more" @click="goOrders">查看全部</text>
      </view>
      
      <view v-if="pendingOrders.length === 0" class="empty">
        <text>暂无待接订单</text>
      </view>
      
      <view v-for="order in pendingOrders" :key="order.id" class="order-item" @click="handleOrder(order)">
        <view class="order-info">
          <view class="location">
            <view class="from">
              <text class="dot start"></text>
              <text class="address">{{ order.startAddress }}</text>
            </view>
            <view class="to">
              <text class="dot end"></text>
              <text class="address">{{ order.endAddress }}</text>
            </view>
          </view>
          <view class="order-meta">
            <text class="distance">{{ order.distance }}km</text>
            <text class="price">¥{{ order.estimatedPrice }}</text>
          </view>
        </view>
        <button class="btn-accept" @click.stop="acceptOrder(order)">接单</button>
      </view>
    </view>
    
    <!-- 当前订单 -->
    <view v-if="currentOrder" class="current-order card">
      <view class="section-header">
        <text class="title">当前订单</text>
        <text class="status-tag">{{ getOrderStatusText(currentOrder.status) }}</text>
      </view>
      <view class="order-detail" @click="goOrderDetail(currentOrder.id)">
        <view class="location">
          <view class="from">
            <text class="dot start"></text>
            <text class="address">{{ currentOrder.startAddress }}</text>
          </view>
          <view class="to">
            <text class="dot end"></text>
            <text class="address">{{ currentOrder.endAddress }}</text>
          </view>
        </view>
        <view class="actions">
          <button v-if="currentOrder.status === 'ACCEPTED'" class="btn-action" @click.stop="startTrip">开始行程</button>
          <button v-if="currentOrder.status === 'IN_PROGRESS'" class="btn-action" @click.stop="completeTrip">完成行程</button>
          <button class="btn-nav" @click.stop="openNavigation">导航</button>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { useUserStore } from '../../stores/user'
import { get, post } from '../../utils/request'

const userStore = useUserStore()
const userInfo = computed(() => userStore.userInfo)

const isOnline = ref(false)
const todayStats = ref({ orderCount: 0, income: 0, distance: 0, duration: 0 })
const pendingOrders = ref([])
const currentOrder = ref(null)

const today = computed(() => {
  const d = new Date()
  return `${d.getMonth() + 1}月${d.getDate()}日`
})

const toggleOnline = async () => {
  try {
    await post('/api/driver/toggle-status', { online: !isOnline.value })
    isOnline.value = !isOnline.value
    uni.showToast({ title: isOnline.value ? '已上线' : '已下线', icon: 'success' })
  } catch (e) {
    uni.showToast({ title: '操作失败', icon: 'none' })
  }
}

const loadTodayStats = async () => {
  try {
    const res = await get('/api/driver/today-stats')
    if (res.code === 200) {
      todayStats.value = res.data
    }
  } catch (e) {
    console.error('加载今日数据失败', e)
  }
}

const loadPendingOrders = async () => {
  try {
    const res = await get('/api/driver/pending-orders')
    if (res.code === 200) {
      pendingOrders.value = res.data.slice(0, 5)
    }
  } catch (e) {
    console.error('加载待接订单失败', e)
  }
}

const loadCurrentOrder = async () => {
  try {
    const res = await get('/api/driver/current-order')
    if (res.code === 200) {
      currentOrder.value = res.data
    }
  } catch (e) {
    console.error('加载当前订单失败', e)
  }
}

const acceptOrder = async (order) => {
  try {
    const res = await post(`/api/driver/accept-order/${order.id}`)
    if (res.code === 200) {
      uni.showToast({ title: '接单成功', icon: 'success' })
      loadPendingOrders()
      loadCurrentOrder()
    }
  } catch (e) {
    uni.showToast({ title: '接单失败', icon: 'none' })
  }
}

const startTrip = async () => {
  try {
    await post(`/api/driver/start-trip/${currentOrder.value.id}`)
    uni.showToast({ title: '行程已开始', icon: 'success' })
    loadCurrentOrder()
  } catch (e) {
    uni.showToast({ title: '操作失败', icon: 'none' })
  }
}

const completeTrip = async () => {
  try {
    await post(`/api/driver/complete-trip/${currentOrder.value.id}`)
    uni.showToast({ title: '行程已完成', icon: 'success' })
    currentOrder.value = null
    loadTodayStats()
  } catch (e) {
    uni.showToast({ title: '操作失败', icon: 'none' })
  }
}

const openNavigation = () => {
  if (!currentOrder.value) return
  const { endLat, endLng, endAddress } = currentOrder.value
  uni.openLocation({
    latitude: endLat || 21.2707,
    longitude: endLng || 110.3594,
    name: endAddress,
    address: endAddress
  })
}

const getOrderStatusText = (status) => {
  const map = { ACCEPTED: '已接单', IN_PROGRESS: '行程中', COMPLETED: '已完成' }
  return map[status] || status
}

const goOrders = () => {
  uni.switchTab({ url: '/pages/orders/orders' })
}

const goOrderDetail = (id) => {
  uni.navigateTo({ url: `/pages/order-detail/order-detail?id=${id}` })
}

const handleOrder = (order) => {
  goOrderDetail(order.id)
}

onShow(() => {
  if (!userStore.isLoggedIn) {
    uni.reLaunch({ url: '/pages/login/login' })
    return
  }
  loadTodayStats()
  loadPendingOrders()
  loadCurrentOrder()
})

onMounted(() => {
  // 获取位置权限
  uni.authorize({
    scope: 'scope.userLocation',
    success: () => console.log('位置授权成功'),
    fail: () => console.log('位置授权失败')
  })
})
</script>

<style scoped>
.index-page {
  min-height: 100vh;
  background: #f1f5f9;
  padding-bottom: 120rpx;
}

.status-bar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 40rpx;
  background: linear-gradient(135deg, #64748b 0%, #475569 100%);
  color: #ffffff;
}

.status-bar.online {
  background: linear-gradient(135deg, #6366f1 0%, #8b5cf6 100%);
}

.driver-info {
  display: flex;
  align-items: center;
}

.avatar {
  width: 96rpx;
  height: 96rpx;
  border-radius: 50%;
  margin-right: 20rpx;
  border: 4rpx solid rgba(255, 255, 255, 0.3);
}

.info .name {
  display: block;
  font-size: 34rpx;
  font-weight: 600;
}

.info .status {
  font-size: 26rpx;
  opacity: 0.9;
}

.switch-btn {
  padding: 16rpx 32rpx;
  background: rgba(255, 255, 255, 0.2);
  border-radius: 32rpx;
  font-size: 28rpx;
}

.card {
  background: #ffffff;
  margin: 20rpx;
  border-radius: 16rpx;
  padding: 28rpx;
  box-shadow: 0 2rpx 12rpx rgba(0, 0, 0, 0.05);
}

.stats-header, .section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24rpx;
}

.stats-header .title, .section-header .title {
  font-size: 32rpx;
  font-weight: 600;
  color: #1f2937;
}

.stats-header .date {
  font-size: 26rpx;
  color: #6b7280;
}

.section-header .more {
  font-size: 26rpx;
  color: #6366f1;
}

.status-tag {
  font-size: 24rpx;
  color: #6366f1;
  background: #eef2ff;
  padding: 8rpx 16rpx;
  border-radius: 8rpx;
}

.stats-grid {
  display: flex;
  justify-content: space-between;
}

.stat-item {
  text-align: center;
  flex: 1;
}

.stat-item .value {
  display: block;
  font-size: 40rpx;
  font-weight: 600;
  color: #6366f1;
}

.stat-item .label {
  font-size: 24rpx;
  color: #6b7280;
}

.empty {
  text-align: center;
  padding: 40rpx;
  color: #9ca3af;
  font-size: 28rpx;
}

.order-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 24rpx 0;
  border-bottom: 1rpx solid #f3f4f6;
}

.order-item:last-child {
  border-bottom: none;
}

.location {
  flex: 1;
}

.from, .to {
  display: flex;
  align-items: center;
  margin-bottom: 12rpx;
}

.to {
  margin-bottom: 0;
}

.dot {
  width: 16rpx;
  height: 16rpx;
  border-radius: 50%;
  margin-right: 16rpx;
}

.dot.start {
  background: #22c55e;
}

.dot.end {
  background: #ef4444;
}

.address {
  font-size: 28rpx;
  color: #374151;
  flex: 1;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.order-meta {
  display: flex;
  gap: 20rpx;
  margin-top: 12rpx;
  margin-left: 32rpx;
}

.distance, .price {
  font-size: 24rpx;
  color: #6b7280;
}

.price {
  color: #6366f1;
  font-weight: 500;
}

.btn-accept {
  padding: 16rpx 32rpx;
  background: #6366f1;
  color: #ffffff;
  font-size: 26rpx;
  border-radius: 8rpx;
  border: none;
}

.actions {
  display: flex;
  gap: 16rpx;
  margin-top: 24rpx;
}

.btn-action {
  flex: 1;
  padding: 20rpx;
  background: #6366f1;
  color: #ffffff;
  font-size: 28rpx;
  border-radius: 8rpx;
  border: none;
}

.btn-nav {
  padding: 20rpx 32rpx;
  background: #f3f4f6;
  color: #374151;
  font-size: 28rpx;
  border-radius: 8rpx;
  border: none;
}
</style>
