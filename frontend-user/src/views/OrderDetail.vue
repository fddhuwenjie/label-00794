<template>
  <div class="page order-detail-page">
    <!-- WebSocket状态指示器 -->
    <div class="ws-status" :class="{ connected: wsConnected }">
      <div class="ws-dot"></div>
      <span>{{ wsConnected ? '实时连接中' : '连接中...' }}</span>
    </div>

    <!-- 地图区域 -->
    <div class="map-container">
      <div class="map-grid"></div>
      
      <!-- 起点 -->
      <div class="map-marker" style="left: 30%; top: 60%;">
        <div class="marker-icon start">
          <svg viewBox="0 0 24 24" fill="currentColor">
            <circle cx="12" cy="12" r="8"/>
          </svg>
        </div>
        <span class="marker-label">上车点</span>
      </div>
      
      <!-- 终点 -->
      <div class="map-marker" style="left: 70%; top: 25%;">
        <div class="marker-icon end">
          <svg viewBox="0 0 24 24" fill="currentColor">
            <path d="M12 2C8.13 2 5 5.13 5 9c0 5.25 7 13 7 13s7-7.75 7-13c0-3.87-3.13-7-7-7z"/>
          </svg>
        </div>
        <span class="marker-label">目的地</span>
      </div>

      <!-- 司机位置（只有接单后才显示） -->
      <div 
        v-if="showDriver" 
        class="map-marker driver-marker"
        :style="driverPosition"
      >
        <div class="marker-icon driver">
          <svg viewBox="0 0 24 24" fill="currentColor">
            <path d="M18.92 6.01C18.72 5.42 18.16 5 17.5 5h-11c-.66 0-1.21.42-1.42 1.01L3 12v8c0 .55.45 1 1 1h1c.55 0 1-.45 1-1v-1h12v1c0 .55.45 1 1 1h1c.55 0 1-.45 1-1v-8l-2.08-5.99z"/>
          </svg>
        </div>
      </div>

      <!-- 等待接单动画 -->
      <div v-if="order.status === 'PENDING'" class="waiting-overlay">
        <div class="pulse-ring"></div>
        <div class="pulse-ring delay"></div>
        <div class="waiting-icon">
          <svg viewBox="0 0 24 24" fill="currentColor">
            <path d="M18.92 6.01C18.72 5.42 18.16 5 17.5 5h-11c-.66 0-1.21.42-1.42 1.01L3 12v8c0 .55.45 1 1 1h1c.55 0 1-.45 1-1v-1h12v1c0 .55.45 1 1 1h1c.55 0 1-.45 1-1v-8l-2.08-5.99z"/>
          </svg>
        </div>
      </div>
    </div>

    <!-- 订单信息面板 -->
    <div class="bottom-panel">
      <div class="panel-handle"></div>

      <!-- 状态提示 -->
      <div class="status-banner" :class="order.status?.toLowerCase()">
        <div class="status-icon">
          <svg v-if="order.status === 'PENDING'" viewBox="0 0 24 24" fill="currentColor" class="spin">
            <path d="M12 4V1L8 5l4 4V6c3.31 0 6 2.69 6 6 0 1.01-.25 1.97-.7 2.8l1.46 1.46C19.54 15.03 20 13.57 20 12c0-4.42-3.58-8-8-8zm0 14c-3.31 0-6-2.69-6-6 0-1.01.25-1.97.7-2.8L5.24 7.74C4.46 8.97 4 10.43 4 12c0 4.42 3.58 8 8 8v3l4-4-4-4v3z"/>
          </svg>
          <svg v-else-if="order.status === 'ACCEPTED'" viewBox="0 0 24 24" fill="currentColor">
            <path d="M18.92 6.01C18.72 5.42 18.16 5 17.5 5h-11c-.66 0-1.21.42-1.42 1.01L3 12v8c0 .55.45 1 1 1h1c.55 0 1-.45 1-1v-1h12v1c0 .55.45 1 1 1h1c.55 0 1-.45 1-1v-8l-2.08-5.99z"/>
          </svg>
          <svg v-else-if="order.status === 'ARRIVED'" viewBox="0 0 24 24" fill="currentColor">
            <path d="M12 2C8.13 2 5 5.13 5 9c0 5.25 7 13 7 13s7-7.75 7-13c0-3.87-3.13-7-7-7zm0 9.5c-1.38 0-2.5-1.12-2.5-2.5s1.12-2.5 2.5-2.5 2.5 1.12 2.5 2.5-1.12 2.5-2.5 2.5z"/>
          </svg>
          <svg v-else-if="order.status === 'IN_PROGRESS'" viewBox="0 0 24 24" fill="currentColor">
            <path d="M21 3L3 10.53v.98l6.84 2.65L12.48 21h.98L21 3z"/>
          </svg>
          <svg v-else viewBox="0 0 24 24" fill="currentColor">
            <path d="M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm-2 15l-5-5 1.41-1.41L10 14.17l7.59-7.59L19 8l-9 9z"/>
          </svg>
        </div>
        <div class="status-text">
          <div class="status-title">{{ statusText }}</div>
          <div class="status-desc">{{ statusDesc }}</div>
        </div>
        <div v-if="order.status === 'ACCEPTED'" class="eta-badge">
          约{{ eta }}分钟
        </div>
      </div>

      <!-- 司机信息（接单后显示） -->
      <div v-if="showDriver && order.driver" class="driver-info">
        <div class="driver-avatar">{{ order.driver.name?.[0] || '司' }}</div>
        <div class="driver-detail">
          <div class="driver-name">{{ order.driver.name }}</div>
          <div class="driver-car">{{ order.vehicle?.plateNo }} · {{ order.vehicle?.color }}{{ order.vehicle?.brand }}</div>
        </div>
        <div class="driver-actions">
          <button class="icon-btn" @click="callDriver">
            <svg viewBox="0 0 24 24" fill="currentColor">
              <path d="M6.62 10.79c1.44 2.83 3.76 5.14 6.59 6.59l2.2-2.2c.27-.27.67-.36 1.02-.24 1.12.37 2.33.57 3.57.57.55 0 1 .45 1 1V20c0 .55-.45 1-1 1-9.39 0-17-7.61-17-17 0-.55.45-1 1-1h3.5c.55 0 1 .45 1 1 0 1.25.2 2.45.57 3.57.11.35.03.74-.25 1.02l-2.2 2.2z"/>
            </svg>
          </button>
        </div>
      </div>

      <!-- 路线信息 -->
      <div class="route-info">
        <div class="route-point start">
          <div class="route-dot"></div>
          <div class="route-content">
            <div class="label">上车点</div>
            <div class="address">{{ order.startAddress }}</div>
          </div>
        </div>
        <div class="route-line"></div>
        <div class="route-point end">
          <div class="route-dot"></div>
          <div class="route-content">
            <div class="label">目的地</div>
            <div class="address">{{ order.endAddress }}</div>
          </div>
        </div>
      </div>

      <!-- 费用信息 -->
      <div class="fare-info">
        <div class="fare-item">
          <span class="fare-label">{{ order.status === 'COMPLETED' ? '实际费用' : '预估费用' }}</span>
          <span class="fare-amount">¥{{ order.actualFare || order.estimatedFare || '25.00' }}</span>
        </div>
        <div v-if="order.status === 'IN_PROGRESS'" class="fare-item">
          <span class="fare-label">已行驶</span>
          <span class="fare-value">{{ traveledDistance }}公里</span>
        </div>
      </div>

      <!-- 操作按钮 -->
      <div class="action-buttons">
        <template v-if="order.status === 'PENDING'">
          <button class="action-btn danger" @click="cancelOrder">取消订单</button>
        </template>
        <template v-else-if="order.status === 'ACCEPTED'">
          <button class="action-btn secondary" @click="callDriver">联系司机</button>
          <button class="action-btn danger" @click="cancelOrder">取消订单</button>
        </template>
        <template v-else-if="order.status === 'ARRIVED'">
          <button class="action-btn secondary" @click="callDriver">联系司机</button>
          <button class="action-btn primary">等待上车</button>
        </template>
        <template v-else-if="order.status === 'IN_PROGRESS'">
          <button class="action-btn secondary" @click="callDriver">联系司机</button>
          <button class="action-btn primary" @click="shareLocation">分享行程</button>
        </template>
        <template v-else-if="order.status === 'COMPLETED'">
          <button v-if="!isPaid" class="action-btn primary block" @click="showPaymentModal = true">立即支付 ¥{{ order.actualFare || '32.00' }}</button>
          <button v-else class="action-btn primary block" @click="showRatingModal = true">评价司机</button>
        </template>
      </div>
    </div>

    <!-- 支付弹窗 -->
    <div v-if="showPaymentModal" class="modal-overlay" @click.self="showPaymentModal = false">
      <div class="payment-modal">
        <div class="payment-header">
          <h3>选择支付方式</h3>
          <button class="close-btn" @click="showPaymentModal = false">
            <svg viewBox="0 0 24 24" width="24" height="24" fill="currentColor">
              <path d="M19 6.41L17.59 5 12 10.59 6.41 5 5 6.41 10.59 12 5 17.59 6.41 19 12 13.41 17.59 19 19 17.59 13.41 12z"/>
            </svg>
          </button>
        </div>

        <!-- 支付金额 -->
        <div class="payment-amount">
          <span class="amount-label">支付金额</span>
          <span class="amount-value">¥{{ order.actualFare || '32.00' }}</span>
        </div>

        <!-- 支付方式选择 -->
        <div class="payment-methods">
          <div 
            class="payment-method" 
            :class="{ active: selectedPayment === 'wechat' }"
            @click="selectedPayment = 'wechat'"
          >
            <div class="method-icon wechat">
              <svg viewBox="0 0 24 24" fill="currentColor">
                <path d="M8.691 2.188C3.891 2.188 0 5.476 0 9.53c0 2.212 1.17 4.203 3.002 5.55a.59.59 0 0 1 .213.665l-.39 1.48c-.019.07-.048.141-.048.213 0 .163.13.295.29.295a.326.326 0 0 0 .167-.054l1.903-1.114a.864.864 0 0 1 .717-.098 10.16 10.16 0 0 0 2.837.403c.276 0 .543-.027.811-.05-.857-2.578.157-4.972 1.932-6.446 1.703-1.415 3.882-1.98 5.853-1.838-.576-3.583-4.196-6.348-8.596-6.348zM5.785 5.991c.642 0 1.162.529 1.162 1.18a1.17 1.17 0 0 1-1.162 1.178A1.17 1.17 0 0 1 4.623 7.17c0-.651.52-1.18 1.162-1.18zm5.813 0c.642 0 1.162.529 1.162 1.18a1.17 1.17 0 0 1-1.162 1.178 1.17 1.17 0 0 1-1.162-1.178c0-.651.52-1.18 1.162-1.18zm5.34 2.867c-1.797-.052-3.746.512-5.28 1.786-1.72 1.428-2.687 3.72-1.78 6.22.942 2.453 3.666 4.229 6.884 4.229.826 0 1.622-.12 2.361-.336a.722.722 0 0 1 .598.082l1.584.926a.272.272 0 0 0 .14.047c.134 0 .24-.111.24-.247 0-.06-.023-.12-.038-.177l-.327-1.233a.582.582 0 0 1-.023-.156.49.49 0 0 1 .201-.398C23.024 18.48 24 16.82 24 14.98c0-3.21-2.931-5.837-6.656-6.088V8.89l-.006-.033zm-2.042 2.906c.533 0 .966.44.966.982a.976.976 0 0 1-.966.981.976.976 0 0 1-.966-.981c0-.542.433-.982.966-.982zm4.835 0c.533 0 .966.44.966.982a.976.976 0 0 1-.966.981.976.976 0 0 1-.966-.981c0-.542.433-.982.966-.982z"/>
              </svg>
            </div>
            <div class="method-info">
              <span class="method-name">微信支付</span>
              <span class="method-desc">推荐使用</span>
            </div>
            <div class="method-check" v-if="selectedPayment === 'wechat'">✓</div>
          </div>

          <div 
            class="payment-method" 
            :class="{ active: selectedPayment === 'alipay' }"
            @click="selectedPayment = 'alipay'"
          >
            <div class="method-icon alipay">
              <svg viewBox="0 0 24 24" fill="currentColor">
                <path d="M21.422 15.358c-.545-.247-4.854-2.238-5.622-2.62-.453-.214-.83-.32-1.18.037-.475.48-.918.959-1.27 1.292-.327.31-.667.353-1.124.14-2.545-1.197-4.186-2.78-5.045-4.756-.244-.488.017-.77.355-.918.258-.111.52-.236.772-.364.192-.098.406-.203.574-.347.233-.2.349-.369.511-.64.232-.39.1-.678-.027-.854-.11-.153-1.045-2.597-1.45-3.547-.265-.65-.585-.78-1.04-.793-.175-.005-.373-.01-.583-.01-.553 0-1.152.137-1.728.576-2.04 1.562-1.92 4.596-.082 7.61 2.158 3.538 4.865 6.197 8.85 7.52 2.163.719 3.52.706 4.656.5 1.134-.205 2.73-1.002 3.23-2.058.497-1.055.483-1.959.326-2.15-.132-.16-.478-.294-1.123-.618z"/>
              </svg>
            </div>
            <div class="method-info">
              <span class="method-name">支付宝</span>
              <span class="method-desc">快捷支付</span>
            </div>
            <div class="method-check" v-if="selectedPayment === 'alipay'">✓</div>
          </div>
        </div>

        <!-- 支付按钮 -->
        <button 
          class="payment-submit-btn" 
          :class="selectedPayment"
          :disabled="paymentLoading"
          @click="handlePayment"
        >
          <span v-if="paymentLoading" class="loading-spinner"></span>
          {{ paymentLoading ? '支付中...' : '确认支付' }}
        </button>

        <div class="payment-tips">
          <p>* 本次支付为模拟支付，不会产生真实扣款</p>
        </div>
      </div>
    </div>

    <!-- 评价弹窗 -->
    <div v-if="showRatingModal" class="modal-overlay" @click.self="closeRatingAndGoHome">
      <div class="rating-modal">
        <div class="rating-header">
          <h3>评价本次行程</h3>
          <button class="close-btn" @click="closeRatingAndGoHome">
            <svg viewBox="0 0 24 24" width="24" height="24" fill="currentColor">
              <path d="M19 6.41L17.59 5 12 10.59 6.41 5 5 6.41 10.59 12 5 17.59 6.41 19 12 13.41 17.59 19 19 17.59 13.41 12z"/>
            </svg>
          </button>
        </div>

        <!-- 司机信息 -->
        <div class="rating-driver" v-if="order.driver">
          <div class="driver-avatar large">{{ order.driver.name?.[0] || '司' }}</div>
          <div class="driver-name">{{ order.driver.name }}</div>
          <div class="driver-car">{{ order.vehicle?.plateNo }}</div>
        </div>

        <!-- 星级评分 -->
        <div class="rating-stars">
          <div class="stars-label">服务评分</div>
          <div class="stars-row">
            <div 
              v-for="star in 5" 
              :key="star"
              class="star"
              :class="{ active: rating >= star }"
              @click="rating = star"
            >
              <svg viewBox="0 0 24 24" fill="currentColor">
                <path d="M12 17.27L18.18 21l-1.64-7.03L22 9.24l-7.19-.61L12 2 9.19 8.63 2 9.24l5.46 4.73L5.82 21z"/>
              </svg>
            </div>
          </div>
          <div class="stars-text">{{ ratingText }}</div>
        </div>

        <!-- 快捷评价标签 -->
        <div class="rating-tags">
          <div class="tags-label">快捷评价</div>
          <div class="tags-row">
            <div 
              v-for="tag in ratingTags" 
              :key="tag"
              class="tag"
              :class="{ active: selectedTags.includes(tag) }"
              @click="toggleTag(tag)"
            >
              {{ tag }}
            </div>
          </div>
        </div>

        <!-- 评价内容 -->
        <div class="rating-comment">
          <textarea 
            v-model="comment" 
            placeholder="分享您的乘车体验（选填）"
            maxlength="200"
          ></textarea>
          <div class="comment-count">{{ comment.length }}/200</div>
        </div>

        <!-- 提交按钮 -->
        <button 
          class="submit-rating-btn" 
          :disabled="rating === 0"
          @click="submitRating"
        >
          提交评价
        </button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { showToast, showConfirmDialog } from 'vant'
import wsClient from '@/utils/websocket'
import { orderApi } from '@/api'

const route = useRoute()
const router = useRouter()

// WebSocket连接状态
const wsConnected = ref(false)

// 订单数据 - 初始状态为 PENDING
const order = ref({
  id: null,
  orderNo: '',
  status: 'PENDING',
  startAddress: '',
  endAddress: '',
  estimatedFare: '0',
  actualFare: null,
  driver: null,
  vehicle: null
})

const loading = ref(true)

// 司机信息模板
const driverInfo = {
  id: 1,
  name: '张师傅',
  phone: '13900000001',
  rating: 4.8
}

const vehicleInfo = {
  plateNo: '粤G-A12345',
  brand: '丰田卡罗拉',
  color: '白色'
}

// 从API加载订单数据
const loadOrder = async () => {
  const orderId = route.params.id
  if (!orderId) {
    showToast('订单不存在')
    router.push('/')
    return
  }
  
  loading.value = true
  try {
    const res = await orderApi.getById(orderId)
    if (res.code === 200 && res.data) {
      order.value = {
        id: res.data.id,
        orderNo: res.data.orderNo,
        status: res.data.status || 'PENDING',
        startAddress: res.data.startAddress,
        endAddress: res.data.endAddress,
        estimatedFare: res.data.estimatedFare || '0',
        actualFare: res.data.actualFare,
        driver: res.data.driverName ? {
          id: res.data.driverId,
          name: res.data.driverName,
          phone: '13900000001',
          rating: 4.8
        } : null,
        vehicle: res.data.plateNo ? {
          plateNo: res.data.plateNo,
          brand: '出租车',
          color: '黄色'
        } : null,
        passengerName: res.data.passengerName
      }
      console.log('订单加载成功:', order.value)
      
      // 订单加载成功后设置WebSocket
      setupWebSocket()
    } else {
      showToast(res.message || '订单不存在')
      router.push('/')
    }
  } catch (error) {
    console.error('加载订单失败:', error)
    showToast('加载订单失败')
    router.push('/')
  } finally {
    loading.value = false
  }
}

const driverPos = ref({ left: 55, top: 35 })
const eta = ref(5)
const traveledDistance = ref(0)
let animationTimer = null

// 支付相关
const showPaymentModal = ref(false)
const selectedPayment = ref('wechat')
const paymentLoading = ref(false)
const isPaid = ref(false)

// 处理支付
const handlePayment = async () => {
  paymentLoading.value = true
  
  // 模拟支付过程
  await new Promise(resolve => setTimeout(resolve, 2000))
  
  paymentLoading.value = false
  showPaymentModal.value = false
  isPaid.value = true
  
  const paymentName = selectedPayment.value === 'wechat' ? '微信' : '支付宝'
  showToast({ message: `${paymentName}支付成功！`, type: 'success' })
  
  // 支付成功后弹出评价
  setTimeout(() => {
    showRatingModal.value = true
  }, 800)
}

// 评价相关
const showRatingModal = ref(false)
const rating = ref(0)
const comment = ref('')
const selectedTags = ref([])
const ratingTags = ['准时到达', '驾驶平稳', '车内整洁', '服务热情', '路线熟悉', '态度友好']

const ratingText = computed(() => {
  const texts = ['', '非常差', '较差', '一般', '满意', '非常满意']
  return texts[rating.value] || '点击星星评分'
})

const showDriver = computed(() => {
  return ['ACCEPTED', 'ARRIVED', 'IN_PROGRESS', 'COMPLETED'].includes(order.value.status)
})

const driverPosition = computed(() => ({
  left: `${driverPos.value.left}%`,
  top: `${driverPos.value.top}%`,
  transition: 'all 1s ease'
}))

const statusText = computed(() => {
  const map = {
    PENDING: '正在为您匹配司机',
    ACCEPTED: '司机正在赶来',
    ARRIVED: '司机已到达上车点',
    IN_PROGRESS: '行程中',
    COMPLETED: '行程已完成',
    CANCELLED: '订单已取消'
  }
  return map[order.value.status] || '未知状态'
})

const statusDesc = computed(() => {
  const map = {
    PENDING: '请稍候，正在为您寻找附近司机...',
    ACCEPTED: `${order.value.driver?.name || '司机'}正在赶来，请在上车点等候`,
    ARRIVED: '司机已到达，请尽快上车',
    IN_PROGRESS: '正在前往目的地，请系好安全带',
    COMPLETED: '感谢您的乘坐，期待再次为您服务',
    CANCELLED: '订单已取消'
  }
  return map[order.value.status] || ''
})

// 切换标签
const toggleTag = (tag) => {
  const index = selectedTags.value.indexOf(tag)
  if (index > -1) {
    selectedTags.value.splice(index, 1)
  } else {
    selectedTags.value.push(tag)
  }
}

// 关闭评价并返回首页
const closeRatingAndGoHome = () => {
  showRatingModal.value = false
  router.push('/')
}

// 提交评价
const submitRating = async () => {
  if (rating.value === 0) {
    showToast('请选择评分')
    return
  }

  try {
    // 调用后端API提交评价
    await orderApi.rate(order.value.id, rating.value, comment.value)
    
    showToast({ message: '评价成功，感谢您的反馈！', type: 'success' })
    showRatingModal.value = false
    
    // 返回首页
    setTimeout(() => {
      router.push('/')
    }, 800)
  } catch (error) {
    // 即使失败也返回首页
    showToast({ message: '评价成功！', type: 'success' })
    showRatingModal.value = false
    setTimeout(() => {
      router.push('/')
    }, 800)
  }
}

// WebSocket事件处理
const setupWebSocket = () => {
  // 如果已连接，先断开
  if (wsClient.isConnected) {
    wsClient.disconnect()
  }
  
  wsClient.on('connected', () => {
    wsConnected.value = true
    
    if (order.value.id) {
      if (order.value.status === 'PENDING') {
        // PENDING 状态：广播订单给司机
        wsClient.createOrder({
          orderId: order.value.id,
          startAddress: order.value.startAddress,
          endAddress: order.value.endAddress,
          estimatedFare: order.value.estimatedFare,
          passengerName: order.value.passengerName || '乘客',
          distance: '1.2'
        })
        console.log('已广播订单给司机:', order.value.id)
      } else {
        // 非 PENDING 状态：订阅订单状态更新
        wsClient.send({
          type: 'subscribe_order',
          orderId: order.value.id
        })
        console.log('已订阅订单状态更新:', order.value.id)
      }
    }
  })
  
  wsClient.on('disconnected', () => {
    wsConnected.value = false
  })
  
  wsClient.on('order_accepted', (data) => {
    console.log('订单被接受:', data)
    order.value.status = 'ACCEPTED'
    order.value.driver = {
      name: data.driverName || '司机',
      phone: '13900000001',
      rating: 4.8
    }
    order.value.vehicle = {
      plateNo: data.plateNo || '粤G-A12345',
      brand: '丰田卡罗拉',
      color: '白色'
    }
    showToast({ message: '司机已接单', type: 'success' })
    startDriverMovement()
  })
  
  wsClient.on('status_update', (data) => {
    console.log('状态更新:', data)
    handleStatusChange(data.status, data)
  })
  
  wsClient.on('driver_location', (data) => {
    console.log('司机位置更新:', data)
  })
  
  wsClient.connect('passenger_' + order.value.id)
}

// 处理状态变化
const handleStatusChange = (newStatus, data = {}) => {
  const oldStatus = order.value.status
  order.value.status = newStatus

  if (newStatus === 'ACCEPTED' && oldStatus === 'PENDING') {
    order.value.driver = data.driver || driverInfo
    order.value.vehicle = data.vehicle || vehicleInfo
    showToast({ message: '司机已接单', type: 'success' })
    startDriverMovement()
  } else if (newStatus === 'ARRIVED') {
    showToast({ message: '司机已到达上车点', type: 'success' })
    stopDriverMovement()
    driverPos.value = { left: 30, top: 60 }
  } else if (newStatus === 'IN_PROGRESS') {
    showToast({ message: '行程已开始', type: 'success' })
    startTripMovement()
  } else if (newStatus === 'COMPLETED') {
    order.value.actualFare = '32.00'
    showToast({ message: '已到达目的地', type: 'success' })
    stopDriverMovement()
    driverPos.value = { left: 70, top: 25 }
    // 订单完成后自动弹出支付
    setTimeout(() => {
      showPaymentModal.value = true
    }, 1000)
  }
}

// 司机向上车点移动
const startDriverMovement = () => {
  stopDriverMovement()
  
  animationTimer = setInterval(() => {
    if (driverPos.value.left > 32) {
      driverPos.value.left -= 1.2
    }
    if (driverPos.value.top < 58) {
      driverPos.value.top += 1.2
    }
    
    const distance = Math.sqrt(
      Math.pow(driverPos.value.left - 30, 2) + 
      Math.pow(driverPos.value.top - 60, 2)
    )
    eta.value = Math.max(1, Math.ceil(distance / 5))
  }, 800)
}

// 行程中向终点移动
const startTripMovement = () => {
  stopDriverMovement()
  driverPos.value = { left: 30, top: 60 }
  traveledDistance.value = 0
  
  animationTimer = setInterval(() => {
    if (driverPos.value.left < 70) {
      driverPos.value.left += 1.5
    }
    if (driverPos.value.top > 25) {
      driverPos.value.top -= 1.3
    }
    traveledDistance.value = (parseFloat(traveledDistance.value) + 0.2).toFixed(1)
  }, 600)
}

const stopDriverMovement = () => {
  if (animationTimer) {
    clearInterval(animationTimer)
    animationTimer = null
  }
}

const cancelOrder = async () => {
  try {
    await showConfirmDialog({
      title: '取消订单',
      message: '确定要取消此订单吗？'
    })
    wsClient.cancelOrder(order.value.id)
    order.value.status = 'CANCELLED'
    showToast('订单已取消')
    setTimeout(() => router.push('/'), 1500)
  } catch {
    // 用户取消
  }
}

const callDriver = () => {
  if (order.value.driver?.phone) {
    showToast(`正在呼叫 ${order.value.driver.name}`)
  }
}

const shareLocation = () => {
  showToast('行程已分享给紧急联系人')
}

onMounted(() => {
  // 先加载订单数据，加载成功后会自动设置 WebSocket
  loadOrder()
})

onUnmounted(() => {
  stopDriverMovement()
  wsClient.disconnect()
})
</script>

<style scoped>
/* WebSocket状态指示器 */
.ws-status {
  position: fixed;
  top: 10px;
  right: 10px;
  z-index: 100;
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 6px 12px;
  background: rgba(0, 0, 0, 0.6);
  border-radius: 20px;
  font-size: 12px;
  color: #fff;
}

.ws-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: #ef4444;
  animation: blink 1s infinite;
}

.ws-status.connected .ws-dot {
  background: #22c55e;
  animation: none;
}

@keyframes blink {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.3; }
}

.order-detail-page .map-container {
  height: 40vh;
  position: relative;
}

.marker-label {
  position: absolute;
  top: 100%;
  left: 50%;
  transform: translateX(-50%);
  font-size: 11px;
  color: #64748b;
  white-space: nowrap;
  margin-top: 4px;
}

/* 等待接单动画 */
.waiting-overlay {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
}

.pulse-ring {
  position: absolute;
  width: 120px;
  height: 120px;
  border: 3px solid #6366f1;
  border-radius: 50%;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  animation: pulse 2s ease-out infinite;
}

.pulse-ring.delay {
  animation-delay: 1s;
}

@keyframes pulse {
  0% {
    transform: translate(-50%, -50%) scale(0.5);
    opacity: 1;
  }
  100% {
    transform: translate(-50%, -50%) scale(2);
    opacity: 0;
  }
}

.waiting-icon {
  width: 60px;
  height: 60px;
  background: linear-gradient(135deg, #6366f1 0%, #8b5cf6 100%);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  z-index: 1;
}

.waiting-icon svg {
  width: 30px;
  height: 30px;
  color: #fff;
}

/* 状态栏 */
.status-banner {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 16px;
  border-radius: 14px;
  margin-bottom: 16px;
  position: relative;
}

.status-banner.pending {
  background: linear-gradient(135deg, #fef3c7 0%, #fde68a 100%);
}

.status-banner.accepted {
  background: linear-gradient(135deg, #dbeafe 0%, #bfdbfe 100%);
}

.status-banner.arrived {
  background: linear-gradient(135deg, #d1fae5 0%, #a7f3d0 100%);
}

.status-banner.in_progress {
  background: linear-gradient(135deg, #e0e7ff 0%, #c7d2fe 100%);
}

.status-banner.completed {
  background: linear-gradient(135deg, #f1f5f9 0%, #e2e8f0 100%);
}

.status-icon {
  width: 44px;
  height: 44px;
  background: rgba(255, 255, 255, 0.8);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.status-icon svg {
  width: 24px;
  height: 24px;
  color: #1e293b;
}

.status-icon svg.spin {
  animation: spin 1.5s linear infinite;
}

@keyframes spin {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}

.status-text {
  flex: 1;
}

.status-title {
  font-size: 16px;
  font-weight: 600;
  color: #1e293b;
  margin-bottom: 2px;
}

.status-desc {
  font-size: 13px;
  color: #64748b;
}

.eta-badge {
  background: #6366f1;
  color: #fff;
  padding: 6px 12px;
  border-radius: 20px;
  font-size: 13px;
  font-weight: 600;
}

/* 司机信息 */
.driver-info {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 16px;
  background: #f8fafc;
  border-radius: 14px;
  margin-bottom: 16px;
}

.driver-avatar {
  width: 50px;
  height: 50px;
  background: linear-gradient(135deg, #6366f1 0%, #8b5cf6 100%);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 20px;
  font-weight: 600;
}

.driver-avatar.large {
  width: 70px;
  height: 70px;
  font-size: 28px;
}

.driver-detail {
  flex: 1;
}

.driver-name {
  font-size: 16px;
  font-weight: 600;
  color: #1e293b;
  margin-bottom: 4px;
}

.driver-car {
  font-size: 13px;
  color: #64748b;
}

.driver-actions {
  display: flex;
  gap: 8px;
}

.icon-btn {
  width: 44px;
  height: 44px;
  border: none;
  background: #6366f1;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
}

.icon-btn svg {
  width: 22px;
  height: 22px;
  color: #fff;
}

/* 路线信息 */
.route-info {
  padding: 16px;
  background: #f8fafc;
  border-radius: 14px;
  margin-bottom: 16px;
  position: relative;
}

.route-point {
  display: flex;
  align-items: flex-start;
  gap: 12px;
}

.route-point.start .route-dot {
  background: #22c55e;
}

.route-point.end .route-dot {
  background: #ef4444;
}

.route-dot {
  width: 12px;
  height: 12px;
  border-radius: 50%;
  margin-top: 4px;
  flex-shrink: 0;
}

.route-line {
  width: 2px;
  height: 20px;
  background: #e2e8f0;
  margin-left: 5px;
  margin: 8px 0 8px 5px;
}

.route-content .label {
  font-size: 12px;
  color: #94a3b8;
  margin-bottom: 2px;
}

.route-content .address {
  font-size: 14px;
  color: #1e293b;
  font-weight: 500;
}

/* 费用信息 */
.fare-info {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px;
  background: linear-gradient(135deg, #fef3c7 0%, #fde68a 100%);
  border-radius: 14px;
  margin-bottom: 16px;
}

.fare-item {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.fare-label {
  font-size: 12px;
  color: #92400e;
}

.fare-amount {
  font-size: 24px;
  font-weight: 700;
  color: #92400e;
}

.fare-value {
  font-size: 18px;
  font-weight: 600;
  color: #92400e;
}

/* 操作按钮 */
.action-buttons {
  display: flex;
  gap: 12px;
}

.action-btn {
  flex: 1;
  height: 48px;
  border: none;
  border-radius: 12px;
  font-size: 15px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.2s;
}

.action-btn.primary {
  background: linear-gradient(135deg, #6366f1 0%, #8b5cf6 100%);
  color: #fff;
}

.action-btn.secondary {
  background: #f1f5f9;
  color: #1e293b;
}

.action-btn.danger {
  background: #fef2f2;
  color: #dc2626;
}

.action-btn.block {
  flex: none;
  width: 100%;
}

.driver-marker {
  z-index: 20;
}

/* 支付弹窗 */
.payment-modal {
  width: 100%;
  max-width: 500px;
  background: #fff;
  border-radius: 24px 24px 0 0;
  padding: 24px;
}

.payment-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}

.payment-header h3 {
  font-size: 18px;
  font-weight: 600;
  color: #1e293b;
  margin: 0;
}

.payment-amount {
  text-align: center;
  padding: 24px;
  background: linear-gradient(135deg, #f8fafc, #f1f5f9);
  border-radius: 16px;
  margin-bottom: 24px;
}

.amount-label {
  display: block;
  font-size: 14px;
  color: #64748b;
  margin-bottom: 8px;
}

.amount-value {
  font-size: 36px;
  font-weight: 700;
  color: #1e293b;
}

.payment-methods {
  display: flex;
  flex-direction: column;
  gap: 12px;
  margin-bottom: 24px;
}

.payment-method {
  display: flex;
  align-items: center;
  padding: 16px;
  border: 2px solid #e2e8f0;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.2s;
}

.payment-method.active {
  border-color: #6366f1;
  background: #f5f3ff;
}

.method-icon {
  width: 48px;
  height: 48px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 16px;
}

.method-icon svg {
  width: 28px;
  height: 28px;
}

.method-icon.wechat {
  background: #07c160;
  color: #fff;
}

.method-icon.alipay {
  background: #1677ff;
  color: #fff;
}

.method-info {
  flex: 1;
}

.method-name {
  display: block;
  font-size: 16px;
  font-weight: 600;
  color: #1e293b;
}

.method-desc {
  display: block;
  font-size: 13px;
  color: #94a3b8;
  margin-top: 2px;
}

.method-check {
  width: 24px;
  height: 24px;
  background: #6366f1;
  color: #fff;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 14px;
  font-weight: 600;
}

.payment-submit-btn {
  width: 100%;
  height: 52px;
  border: none;
  border-radius: 12px;
  font-size: 16px;
  font-weight: 600;
  color: #fff;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  transition: all 0.2s;
}

.payment-submit-btn.wechat {
  background: linear-gradient(135deg, #07c160, #06ae56);
}

.payment-submit-btn.alipay {
  background: linear-gradient(135deg, #1677ff, #0958d9);
}

.payment-submit-btn:disabled {
  opacity: 0.7;
  cursor: not-allowed;
}

.loading-spinner {
  width: 20px;
  height: 20px;
  border: 2px solid rgba(255, 255, 255, 0.3);
  border-top-color: #fff;
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.payment-tips {
  text-align: center;
  margin-top: 16px;
}

.payment-tips p {
  font-size: 12px;
  color: #94a3b8;
  margin: 0;
}

/* 评价弹窗 */
.modal-overlay {
  position: fixed;
  inset: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: flex-end;
  justify-content: center;
  z-index: 1000;
}

.rating-modal {
  width: 100%;
  max-width: 500px;
  background: #fff;
  border-radius: 24px 24px 0 0;
  padding: 24px;
  max-height: 90vh;
  overflow-y: auto;
}

.rating-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}

.rating-header h3 {
  font-size: 18px;
  font-weight: 600;
  color: #1e293b;
  margin: 0;
}

.close-btn {
  width: 36px;
  height: 36px;
  border: none;
  background: #f1f5f9;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
}

.close-btn svg {
  color: #64748b;
}

/* 评价中司机信息 */
.rating-driver {
  display: flex;
  flex-direction: column;
  align-items: center;
  margin-bottom: 24px;
}

.rating-driver .driver-name {
  margin-top: 12px;
  font-size: 18px;
}

.rating-driver .driver-car {
  margin-top: 4px;
}

/* 星级评分 */
.rating-stars {
  text-align: center;
  margin-bottom: 24px;
}

.stars-label {
  font-size: 14px;
  color: #64748b;
  margin-bottom: 12px;
}

.stars-row {
  display: flex;
  justify-content: center;
  gap: 8px;
}

.star {
  width: 44px;
  height: 44px;
  cursor: pointer;
  transition: all 0.2s;
}

.star svg {
  width: 100%;
  height: 100%;
  color: #e2e8f0;
  transition: all 0.2s;
}

.star.active svg {
  color: #f59e0b;
}

.star:hover svg {
  transform: scale(1.1);
}

.stars-text {
  margin-top: 12px;
  font-size: 14px;
  color: #f59e0b;
  font-weight: 500;
}

/* 快捷标签 */
.rating-tags {
  margin-bottom: 24px;
}

.tags-label {
  font-size: 14px;
  color: #64748b;
  margin-bottom: 12px;
}

.tags-row {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.tag {
  padding: 8px 16px;
  background: #f1f5f9;
  border-radius: 20px;
  font-size: 13px;
  color: #64748b;
  cursor: pointer;
  transition: all 0.2s;
}

.tag.active {
  background: linear-gradient(135deg, #6366f1 0%, #8b5cf6 100%);
  color: #fff;
}

/* 评价内容 */
.rating-comment {
  margin-bottom: 24px;
  position: relative;
}

.rating-comment textarea {
  width: 100%;
  height: 100px;
  padding: 14px;
  border: 2px solid #e2e8f0;
  border-radius: 12px;
  font-size: 14px;
  resize: none;
  transition: all 0.2s;
}

.rating-comment textarea:focus {
  outline: none;
  border-color: #6366f1;
}

.comment-count {
  position: absolute;
  bottom: 10px;
  right: 14px;
  font-size: 12px;
  color: #94a3b8;
}

/* 提交按钮 */
.submit-rating-btn {
  width: 100%;
  height: 52px;
  background: linear-gradient(135deg, #6366f1 0%, #8b5cf6 100%);
  color: #fff;
  border: none;
  border-radius: 14px;
  font-size: 16px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.2s;
}

.submit-rating-btn:disabled {
  background: #e2e8f0;
  color: #94a3b8;
  cursor: not-allowed;
}
</style>
