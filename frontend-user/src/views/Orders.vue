<template>
  <div class="page orders-page">
    <header class="page-header">
      <button class="back-btn" @click="router.back()">
        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5">
          <path d="M15 18l-6-6 6-6"/>
        </svg>
      </button>
      <h1>我的行程</h1>
      <div class="header-right"></div>
    </header>

    <div class="orders-list">
      <div 
        v-for="order in orders" 
        :key="order.id" 
        class="order-card"
        @click="goDetail(order.id)"
      >
        <div class="order-header">
          <span class="order-no">#{{ order.orderNo }}</span>
          <span class="order-status" :class="order.status.toLowerCase()">
            {{ getStatusText(order.status) }}
          </span>
        </div>

        <div class="route-info">
          <div class="route-point start">
            <div class="label">起点</div>
            <div class="address">{{ order.startAddress }}</div>
          </div>
          <div class="route-point end">
            <div class="label">终点</div>
            <div class="address">{{ order.endAddress }}</div>
          </div>
        </div>

        <div class="order-footer">
          <span class="order-time">{{ formatTime(order.orderTime) }}</span>
          <span class="order-fare">¥{{ order.actualFare || order.estimatedFare }}</span>
        </div>
      </div>

      <div v-if="orders.length === 0" class="empty-state">
        <svg viewBox="0 0 24 24" fill="currentColor">
          <path d="M18.92 6.01C18.72 5.42 18.16 5 17.5 5h-11c-.66 0-1.21.42-1.42 1.01L3 12v8c0 .55.45 1 1 1h1c.55 0 1-.45 1-1v-1h12v1c0 .55.45 1 1 1h1c.55 0 1-.45 1-1v-8l-2.08-5.99z"/>
        </svg>
        <p>暂无行程记录</p>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'

const router = useRouter()
const orders = ref([])

const getStatusText = (status) => {
  const map = {
    PENDING: '待接单',
    ACCEPTED: '已接单',
    ARRIVED: '已到达',
    IN_PROGRESS: '进行中',
    COMPLETED: '已完成',
    CANCELLED: '已取消'
  }
  return map[status] || status
}

const formatTime = (time) => {
  if (!time) return ''
  const date = new Date(time)
  return `${date.getMonth() + 1}月${date.getDate()}日 ${date.getHours()}:${String(date.getMinutes()).padStart(2, '0')}`
}

const goDetail = (id) => {
  router.push(`/order/${id}`)
}

const loadOrders = async () => {
  // 模拟数据
  orders.value = [
    {
      id: 1,
      orderNo: 'ORD20240131001',
      status: 'COMPLETED',
      startAddress: '海滨大道168号',
      endAddress: '湛江火车站',
      estimatedFare: 28.50,
      actualFare: 32.00,
      orderTime: '2024-01-31T09:30:00'
    },
    {
      id: 2,
      orderNo: 'ORD20240130002',
      status: 'COMPLETED',
      startAddress: '万达广场',
      endAddress: '金沙湾',
      estimatedFare: 18.00,
      actualFare: 19.50,
      orderTime: '2024-01-30T14:20:00'
    },
    {
      id: 3,
      orderNo: 'ORD20240129003',
      status: 'CANCELLED',
      startAddress: '湛江西站',
      endAddress: '吴川机场',
      estimatedFare: 72.50,
      actualFare: null,
      orderTime: '2024-01-29T08:00:00'
    }
  ]
}

onMounted(() => {
  loadOrders()
})
</script>

<style scoped>
.orders-page {
  padding-bottom: 80px; /* 为全局 tabbar 留空间 */
  min-height: 100vh;
  background: #f8fafc;
}

.page-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16px 20px;
  background: #fff;
  position: sticky;
  top: 0;
  z-index: 100;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.05);
}

.back-btn {
  width: 40px;
  height: 40px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f1f5f9;
  border: none;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.2s;
}

.back-btn svg {
  width: 22px;
  height: 22px;
  color: #475569;
}

.back-btn:active {
  transform: scale(0.95);
  background: #e2e8f0;
}

.page-header h1 {
  font-size: 18px;
  font-weight: 600;
  color: #1e293b;
  margin: 0;
}

.header-right {
  width: 40px;
}

.orders-list {
  padding: 16px;
}

.order-card {
  cursor: pointer;
  transition: transform 0.2s;
}

.order-card:active {
  transform: scale(0.98);
}

.order-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 12px;
  border-top: 1px solid #f1f5f9;
  margin-top: 12px;
}

.order-time {
  font-size: 13px;
  color: #94a3b8;
}

.order-fare {
  font-size: 18px;
  font-weight: 600;
  color: #ef4444;
}
</style>
