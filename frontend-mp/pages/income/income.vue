<template>
  <view class="income-page">
    <!-- 收入概览 -->
    <view class="income-header">
      <view class="period-tabs">
        <view 
          v-for="tab in periodTabs" 
          :key="tab.value"
          class="tab-item"
          :class="{ active: currentPeriod === tab.value }"
          @click="currentPeriod = tab.value"
        >
          {{ tab.label }}
        </view>
      </view>
      
      <view class="total-income">
        <text class="label">{{ getPeriodLabel() }}收入</text>
        <text class="amount">¥{{ incomeData.totalIncome }}</text>
      </view>
      
      <view class="income-stats">
        <view class="stat-item">
          <text class="value">{{ incomeData.orderCount }}</text>
          <text class="label">完成订单</text>
        </view>
        <view class="stat-item">
          <text class="value">{{ incomeData.totalDistance }}km</text>
          <text class="label">行驶里程</text>
        </view>
        <view class="stat-item">
          <text class="value">{{ incomeData.avgIncome }}</text>
          <text class="label">平均单价</text>
        </view>
      </view>
    </view>
    
    <!-- 收入明细 -->
    <view class="income-detail">
      <view class="section-header">
        <text class="title">收入明细</text>
      </view>
      
      <view v-if="incomeList.length === 0" class="empty">
        <text>暂无收入记录</text>
      </view>
      
      <view v-for="item in incomeList" :key="item.date" class="income-item">
        <view class="date-header">
          <text class="date">{{ item.date }}</text>
          <text class="day-total">¥{{ item.totalIncome }}</text>
        </view>
        
        <view v-for="order in item.orders" :key="order.id" class="order-item" @click="goDetail(order.id)">
          <view class="order-info">
            <text class="time">{{ order.time }}</text>
            <text class="route">{{ order.startAddress }} → {{ order.endAddress }}</text>
          </view>
          <text class="order-income">+¥{{ order.income }}</text>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, watch, computed } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { get } from '../../utils/request'

const periodTabs = [
  { label: '日结', value: 'day' },
  { label: '周结', value: 'week' },
  { label: '月结', value: 'month' }
]

const currentPeriod = ref('day')

const incomeData = ref({
  totalIncome: '0.00',
  orderCount: 0,
  totalDistance: 0,
  avgIncome: '0.00'
})

const incomeList = ref([])

const getPeriodLabel = () => {
  const map = { day: '今日', week: '本周', month: '本月' }
  return map[currentPeriod.value]
}

const loadIncomeData = async () => {
  try {
    const res = await get('/api/driver/income-stats', {
      period: currentPeriod.value
    })
    
    if (res.code === 200) {
      incomeData.value = {
        totalIncome: res.data.totalIncome?.toFixed(2) || '0.00',
        orderCount: res.data.orderCount || 0,
        totalDistance: res.data.totalDistance || 0,
        avgIncome: res.data.avgIncome?.toFixed(2) || '0.00'
      }
    }
  } catch (e) {
    console.error('加载收入统计失败', e)
  }
}

const loadIncomeList = async () => {
  try {
    const res = await get('/api/driver/income-list', {
      period: currentPeriod.value
    })
    
    if (res.code === 200) {
      incomeList.value = res.data || []
    }
  } catch (e) {
    console.error('加载收入明细失败', e)
  }
}

const goDetail = (id) => {
  uni.navigateTo({ url: `/pages/order-detail/order-detail?id=${id}` })
}

watch(currentPeriod, () => {
  loadIncomeData()
  loadIncomeList()
})

onShow(() => {
  loadIncomeData()
  loadIncomeList()
})
</script>

<style scoped>
.income-page {
  min-height: 100vh;
  background: #f1f5f9;
}

.income-header {
  background: linear-gradient(135deg, #6366f1 0%, #8b5cf6 100%);
  padding: 40rpx;
  color: #ffffff;
}

.period-tabs {
  display: flex;
  background: rgba(255, 255, 255, 0.2);
  border-radius: 12rpx;
  padding: 6rpx;
  margin-bottom: 40rpx;
}

.tab-item {
  flex: 1;
  text-align: center;
  padding: 16rpx 0;
  font-size: 28rpx;
  border-radius: 8rpx;
  transition: all 0.3s;
}

.tab-item.active {
  background: #ffffff;
  color: #6366f1;
  font-weight: 500;
}

.total-income {
  text-align: center;
  margin-bottom: 40rpx;
}

.total-income .label {
  display: block;
  font-size: 28rpx;
  opacity: 0.9;
  margin-bottom: 12rpx;
}

.total-income .amount {
  font-size: 72rpx;
  font-weight: 600;
}

.income-stats {
  display: flex;
  justify-content: space-around;
  background: rgba(255, 255, 255, 0.15);
  border-radius: 16rpx;
  padding: 28rpx;
}

.stat-item {
  text-align: center;
}

.stat-item .value {
  display: block;
  font-size: 36rpx;
  font-weight: 600;
  margin-bottom: 8rpx;
}

.stat-item .label {
  font-size: 24rpx;
  opacity: 0.9;
}

.income-detail {
  padding: 20rpx;
}

.section-header {
  padding: 20rpx 0;
}

.section-header .title {
  font-size: 32rpx;
  font-weight: 600;
  color: #1f2937;
}

.empty {
  text-align: center;
  padding: 80rpx;
  color: #9ca3af;
  font-size: 28rpx;
}

.income-item {
  background: #ffffff;
  border-radius: 16rpx;
  margin-bottom: 20rpx;
  overflow: hidden;
  box-shadow: 0 2rpx 12rpx rgba(0, 0, 0, 0.05);
}

.date-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 24rpx 28rpx;
  background: #f8fafc;
  border-bottom: 1rpx solid #f1f5f9;
}

.date {
  font-size: 28rpx;
  color: #374151;
  font-weight: 500;
}

.day-total {
  font-size: 32rpx;
  color: #6366f1;
  font-weight: 600;
}

.order-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 24rpx 28rpx;
  border-bottom: 1rpx solid #f3f4f6;
}

.order-item:last-child {
  border-bottom: none;
}

.order-info {
  flex: 1;
  overflow: hidden;
}

.time {
  display: block;
  font-size: 24rpx;
  color: #9ca3af;
  margin-bottom: 8rpx;
}

.route {
  font-size: 26rpx;
  color: #374151;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.order-income {
  font-size: 32rpx;
  color: #22c55e;
  font-weight: 500;
  margin-left: 20rpx;
}
</style>
