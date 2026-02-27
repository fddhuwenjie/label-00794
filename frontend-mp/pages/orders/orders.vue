<template>
  <view class="orders-page">
    <!-- 订单筛选 -->
    <view class="filter-bar">
      <view 
        v-for="tab in tabs" 
        :key="tab.value" 
        class="filter-item"
        :class="{ active: currentTab === tab.value }"
        @click="currentTab = tab.value"
      >
        <text>{{ tab.label }}</text>
      </view>
    </view>
    
    <!-- 订单列表 -->
    <scroll-view 
      scroll-y 
      class="order-list"
      @scrolltolower="loadMore"
    >
      <view v-if="orders.length === 0 && !loading" class="empty">
        <image src="/static/images/empty.png" class="empty-img" />
        <text>暂无订单</text>
      </view>
      
      <view 
        v-for="order in orders" 
        :key="order.id" 
        class="order-card"
        @click="goDetail(order.id)"
      >
        <view class="order-header">
          <text class="order-no">订单号：{{ order.orderNo }}</text>
          <text class="order-status" :class="getStatusClass(order.status)">
            {{ getStatusText(order.status) }}
          </text>
        </view>
        
        <view class="order-body">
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
        </view>
        
        <view class="order-footer">
          <view class="info">
            <text class="time">{{ formatTime(order.createTime) }}</text>
            <text class="distance">{{ order.distance }}km</text>
          </view>
          <text class="price">¥{{ order.actualPrice || order.estimatedPrice }}</text>
        </view>
      </view>
      
      <view v-if="loading" class="loading">
        <text>加载中...</text>
      </view>
      
      <view v-if="!hasMore && orders.length > 0" class="no-more">
        <text>没有更多了</text>
      </view>
    </scroll-view>
  </view>
</template>

<script setup>
import { ref, watch } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { get } from '../../utils/request'

const tabs = [
  { label: '全部', value: '' },
  { label: '待接单', value: 'PENDING' },
  { label: '进行中', value: 'IN_PROGRESS' },
  { label: '已完成', value: 'COMPLETED' },
  { label: '已取消', value: 'CANCELLED' }
]

const currentTab = ref('')
const orders = ref([])
const loading = ref(false)
const hasMore = ref(true)
const page = ref(1)
const pageSize = 10

const loadOrders = async (reset = false) => {
  if (loading.value) return
  if (reset) {
    page.value = 1
    hasMore.value = true
  }
  if (!hasMore.value) return
  
  loading.value = true
  try {
    const res = await get('/api/driver/orders', {
      status: currentTab.value,
      page: page.value,
      pageSize
    })
    
    if (res.code === 200) {
      const list = res.data.records || res.data || []
      if (reset) {
        orders.value = list
      } else {
        orders.value = [...orders.value, ...list]
      }
      hasMore.value = list.length >= pageSize
      page.value++
    }
  } catch (e) {
    console.error('加载订单失败', e)
  } finally {
    loading.value = false
  }
}

const loadMore = () => {
  if (hasMore.value && !loading.value) {
    loadOrders()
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
  if (!time) return ''
  const d = new Date(time)
  return `${d.getMonth() + 1}-${d.getDate()} ${d.getHours()}:${String(d.getMinutes()).padStart(2, '0')}`
}

const goDetail = (id) => {
  uni.navigateTo({ url: `/pages/order-detail/order-detail?id=${id}` })
}

watch(currentTab, () => {
  loadOrders(true)
})

onShow(() => {
  loadOrders(true)
})
</script>

<style scoped>
.orders-page {
  min-height: 100vh;
  background: #f1f5f9;
  display: flex;
  flex-direction: column;
}

.filter-bar {
  display: flex;
  background: #ffffff;
  padding: 20rpx;
  gap: 16rpx;
  position: sticky;
  top: 0;
  z-index: 10;
}

.filter-item {
  flex: 1;
  text-align: center;
  padding: 16rpx 0;
  font-size: 26rpx;
  color: #6b7280;
  background: #f3f4f6;
  border-radius: 8rpx;
}

.filter-item.active {
  background: #6366f1;
  color: #ffffff;
}

.order-list {
  flex: 1;
  padding: 20rpx;
}

.empty {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 120rpx 0;
  color: #9ca3af;
}

.empty-img {
  width: 200rpx;
  height: 200rpx;
  margin-bottom: 24rpx;
  opacity: 0.5;
}

.order-card {
  background: #ffffff;
  border-radius: 16rpx;
  padding: 28rpx;
  margin-bottom: 20rpx;
  box-shadow: 0 2rpx 12rpx rgba(0, 0, 0, 0.05);
}

.order-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20rpx;
  padding-bottom: 20rpx;
  border-bottom: 1rpx solid #f3f4f6;
}

.order-no {
  font-size: 24rpx;
  color: #9ca3af;
}

.order-status {
  font-size: 24rpx;
  padding: 6rpx 16rpx;
  border-radius: 6rpx;
}

.order-status.pending {
  background: #fef3c7;
  color: #d97706;
}

.order-status.accepted {
  background: #dbeafe;
  color: #2563eb;
}

.order-status.progress {
  background: #eef2ff;
  color: #6366f1;
}

.order-status.completed {
  background: #dcfce7;
  color: #16a34a;
}

.order-status.cancelled {
  background: #f3f4f6;
  color: #6b7280;
}

.location {
  margin-bottom: 16rpx;
}

.from, .to {
  display: flex;
  align-items: center;
  margin-bottom: 16rpx;
}

.to {
  margin-bottom: 0;
}

.dot {
  width: 16rpx;
  height: 16rpx;
  border-radius: 50%;
  margin-right: 16rpx;
  flex-shrink: 0;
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
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.order-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 16rpx;
  border-top: 1rpx solid #f3f4f6;
}

.info {
  display: flex;
  gap: 24rpx;
}

.time, .distance {
  font-size: 24rpx;
  color: #9ca3af;
}

.price {
  font-size: 36rpx;
  font-weight: 600;
  color: #6366f1;
}

.loading, .no-more {
  text-align: center;
  padding: 32rpx;
  color: #9ca3af;
  font-size: 26rpx;
}
</style>
