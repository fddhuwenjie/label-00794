<template>
  <view class="order-detail-page">
    <view v-if="loading" class="loading">
      <text>加载中...</text>
    </view>
    
    <template v-else-if="order">
      <!-- 订单状态 -->
      <view class="status-card" :class="getStatusClass(order.status)">
        <text class="status-text">{{ getStatusText(order.status) }}</text>
        <text class="status-desc">{{ getStatusDesc(order.status) }}</text>
      </view>
      
      <!-- 路线信息 -->
      <view class="route-card">
        <view class="location-item">
          <view class="dot start"></view>
          <view class="location-info">
            <text class="label">起点</text>
            <text class="address">{{ order.startAddress }}</text>
          </view>
        </view>
        <view class="route-line"></view>
        <view class="location-item">
          <view class="dot end"></view>
          <view class="location-info">
            <text class="label">终点</text>
            <text class="address">{{ order.endAddress }}</text>
          </view>
        </view>
      </view>
      
      <!-- 订单信息 -->
      <view class="info-card">
        <view class="info-header">
          <text class="title">订单信息</text>
        </view>
        <view class="info-list">
          <view class="info-item">
            <text class="label">订单号</text>
            <text class="value">{{ order.orderNo }}</text>
          </view>
          <view class="info-item">
            <text class="label">下单时间</text>
            <text class="value">{{ formatTime(order.createTime) }}</text>
          </view>
          <view class="info-item">
            <text class="label">行驶距离</text>
            <text class="value">{{ order.distance }} km</text>
          </view>
          <view class="info-item">
            <text class="label">行驶时长</text>
            <text class="value">{{ order.duration || '-' }} 分钟</text>
          </view>
        </view>
      </view>
      
      <!-- 费用明细 -->
      <view class="fee-card">
        <view class="info-header">
          <text class="title">费用明细</text>
        </view>
        <view class="fee-list">
          <view class="fee-item">
            <text class="label">起步价</text>
            <text class="value">¥{{ order.baseFee || '10.00' }}</text>
          </view>
          <view class="fee-item">
            <text class="label">里程费</text>
            <text class="value">¥{{ order.distanceFee || '0.00' }}</text>
          </view>
          <view class="fee-item">
            <text class="label">时长费</text>
            <text class="value">¥{{ order.timeFee || '0.00' }}</text>
          </view>
        </view>
        <view class="fee-total">
          <text class="label">订单金额</text>
          <text class="value">¥{{ order.actualPrice || order.estimatedPrice }}</text>
        </view>
      </view>
      
      <!-- 乘客信息 -->
      <view class="passenger-card">
        <view class="info-header">
          <text class="title">乘客信息</text>
        </view>
        <view class="passenger-info">
          <view class="info-item">
            <text class="label">乘客</text>
            <text class="value">{{ order.passengerName || '匿名用户' }}</text>
          </view>
          <view class="info-item" v-if="order.passengerPhone">
            <text class="label">电话</text>
            <text class="value phone" @click="callPassenger">{{ order.passengerPhone }}</text>
          </view>
        </view>
      </view>
      
      <!-- 操作按钮 -->
      <view class="action-bar" v-if="showActions">
        <button v-if="order.status === 'ACCEPTED'" class="btn-primary" @click="startTrip">
          开始行程
        </button>
        <button v-if="order.status === 'IN_PROGRESS'" class="btn-primary" @click="completeTrip">
          完成行程
        </button>
        <button class="btn-nav" @click="openNavigation">
          导航前往
        </button>
      </view>
    </template>
    
    <view v-else class="empty">
      <text>订单不存在</text>
    </view>
  </view>
</template>

<script setup>
import { ref, computed } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { get, post } from '../../utils/request'

const loading = ref(true)
const order = ref(null)
const orderId = ref('')

const showActions = computed(() => {
  return order.value && ['ACCEPTED', 'IN_PROGRESS'].includes(order.value.status)
})

const loadOrder = async () => {
  loading.value = true
  try {
    const res = await get(`/api/driver/order/${orderId.value}`)
    if (res.code === 200) {
      order.value = res.data
    }
  } catch (e) {
    console.error('加载订单详情失败', e)
  } finally {
    loading.value = false
  }
}

const getStatusText = (status) => {
  const map = {
    PENDING: '待接单',
    ACCEPTED: '已接单',
    IN_PROGRESS: '行程中',
    COMPLETED: '已完成',
    CANCELLED: '已取消'
  }
  return map[status] || status
}

const getStatusDesc = (status) => {
  const map = {
    PENDING: '等待司机接单',
    ACCEPTED: '请前往乘客上车点',
    IN_PROGRESS: '正在前往目的地',
    COMPLETED: '感谢您的服务',
    CANCELLED: '订单已取消'
  }
  return map[status] || ''
}

const getStatusClass = (status) => {
  const map = {
    PENDING: 'pending',
    ACCEPTED: 'accepted',
    IN_PROGRESS: 'progress',
    COMPLETED: 'completed',
    CANCELLED: 'cancelled'
  }
  return map[status] || ''
}

const formatTime = (time) => {
  if (!time) return '-'
  const d = new Date(time)
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')} ${String(d.getHours()).padStart(2, '0')}:${String(d.getMinutes()).padStart(2, '0')}`
}

const startTrip = async () => {
  try {
    await post(`/api/driver/start-trip/${orderId.value}`)
    uni.showToast({ title: '行程已开始', icon: 'success' })
    loadOrder()
  } catch (e) {
    uni.showToast({ title: '操作失败', icon: 'none' })
  }
}

const completeTrip = async () => {
  try {
    await post(`/api/driver/complete-trip/${orderId.value}`)
    uni.showToast({ title: '行程已完成', icon: 'success' })
    loadOrder()
  } catch (e) {
    uni.showToast({ title: '操作失败', icon: 'none' })
  }
}

const openNavigation = () => {
  if (!order.value) return
  const { endLat, endLng, endAddress } = order.value
  uni.openLocation({
    latitude: endLat || 21.2707,
    longitude: endLng || 110.3594,
    name: endAddress,
    address: endAddress
  })
}

const callPassenger = () => {
  if (order.value?.passengerPhone) {
    uni.makePhoneCall({
      phoneNumber: order.value.passengerPhone
    })
  }
}

onLoad((options) => {
  orderId.value = options.id
  if (orderId.value) {
    loadOrder()
  } else {
    loading.value = false
  }
})
</script>

<style scoped>
.order-detail-page {
  min-height: 100vh;
  background: #f1f5f9;
  padding-bottom: 180rpx;
}

.loading, .empty {
  display: flex;
  justify-content: center;
  align-items: center;
  height: 400rpx;
  color: #9ca3af;
  font-size: 28rpx;
}

.status-card {
  padding: 48rpx 40rpx;
  color: #ffffff;
  background: linear-gradient(135deg, #6366f1 0%, #8b5cf6 100%);
}

.status-card.completed {
  background: linear-gradient(135deg, #22c55e 0%, #16a34a 100%);
}

.status-card.cancelled {
  background: linear-gradient(135deg, #6b7280 0%, #4b5563 100%);
}

.status-text {
  display: block;
  font-size: 40rpx;
  font-weight: 600;
  margin-bottom: 12rpx;
}

.status-desc {
  font-size: 28rpx;
  opacity: 0.9;
}

.route-card {
  background: #ffffff;
  margin: 20rpx;
  border-radius: 16rpx;
  padding: 32rpx;
  box-shadow: 0 2rpx 12rpx rgba(0, 0, 0, 0.05);
}

.location-item {
  display: flex;
  align-items: flex-start;
}

.dot {
  width: 24rpx;
  height: 24rpx;
  border-radius: 50%;
  margin-right: 20rpx;
  margin-top: 8rpx;
  flex-shrink: 0;
}

.dot.start {
  background: #22c55e;
}

.dot.end {
  background: #ef4444;
}

.location-info {
  flex: 1;
}

.location-info .label {
  display: block;
  font-size: 24rpx;
  color: #9ca3af;
  margin-bottom: 8rpx;
}

.location-info .address {
  font-size: 30rpx;
  color: #1f2937;
  line-height: 1.5;
}

.route-line {
  width: 2rpx;
  height: 40rpx;
  background: #e5e7eb;
  margin-left: 11rpx;
  margin: 16rpx 0 16rpx 11rpx;
}

.info-card, .fee-card, .passenger-card {
  background: #ffffff;
  margin: 20rpx;
  border-radius: 16rpx;
  overflow: hidden;
  box-shadow: 0 2rpx 12rpx rgba(0, 0, 0, 0.05);
}

.info-header {
  padding: 24rpx 32rpx;
  border-bottom: 1rpx solid #f3f4f6;
}

.info-header .title {
  font-size: 30rpx;
  font-weight: 600;
  color: #1f2937;
}

.info-list, .fee-list, .passenger-info {
  padding: 16rpx 32rpx;
}

.info-item, .fee-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16rpx 0;
}

.info-item .label, .fee-item .label {
  font-size: 28rpx;
  color: #6b7280;
}

.info-item .value, .fee-item .value {
  font-size: 28rpx;
  color: #1f2937;
}

.phone {
  color: #6366f1;
}

.fee-total {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 24rpx 32rpx;
  background: #f8fafc;
  border-top: 1rpx solid #f3f4f6;
}

.fee-total .label {
  font-size: 30rpx;
  color: #1f2937;
  font-weight: 500;
}

.fee-total .value {
  font-size: 40rpx;
  color: #6366f1;
  font-weight: 600;
}

.action-bar {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  display: flex;
  gap: 20rpx;
  padding: 24rpx 40rpx;
  background: #ffffff;
  box-shadow: 0 -4rpx 16rpx rgba(0, 0, 0, 0.05);
}

.btn-primary {
  flex: 1;
  height: 88rpx;
  background: linear-gradient(135deg, #6366f1 0%, #8b5cf6 100%);
  color: #ffffff;
  font-size: 32rpx;
  border-radius: 12rpx;
  border: none;
}

.btn-nav {
  width: 200rpx;
  height: 88rpx;
  background: #f3f4f6;
  color: #374151;
  font-size: 32rpx;
  border-radius: 12rpx;
  border: none;
}
</style>
