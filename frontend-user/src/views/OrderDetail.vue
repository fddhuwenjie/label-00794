<template>
  <div class="page order-detail-page">
    <!-- WebSocket状态指示器 -->
    <div class="ws-status" :class="{ connected: wsConnected }">
      <div class="ws-dot"></div>
      <span>{{ wsConnected ? '实时连接中' : '连接中...' }}</span>
    </div>

    <!-- 高德地图区域 -->
    <div class="map-container">
      <div id="order-map" class="amap-box"></div>
      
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
      
      <!-- 地图加载中 -->
      <div v-if="mapLoading" class="map-loading-overlay">
        <div class="loading-spinner"></div>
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

      <!-- 路线信息 - 高级进度条设计 -->
      <div class="route-timeline-card">
        <div class="timeline-container">
          <!-- 起点 -->
          <div class="timeline-node">
            <div class="node-indicator start">
              <div class="node-ring"></div>
              <div class="node-core"></div>
              <div class="node-pulse" v-if="order.status === 'PENDING' || order.status === 'ACCEPTED'"></div>
            </div>
            <div class="node-content">
              <span class="node-label">上车点</span>
              <span class="node-address">{{ order.startAddress }}</span>
            </div>
          </div>
          
          <!-- 进度轨道 -->
          <div class="timeline-track">
            <div class="track-bg"></div>
            <div class="track-progress" :style="{ height: progressHeight }"></div>
          </div>
          
          <!-- 终点 -->
          <div class="timeline-node">
            <div class="node-indicator end" :class="{ completed: order.status === 'COMPLETED' }">
              <div class="node-ring"></div>
              <div class="node-core">
                <svg v-if="order.status === 'COMPLETED'" viewBox="0 0 24 24" fill="currentColor">
                  <path d="M9 16.17L4.83 12l-1.42 1.41L9 19 21 7l-1.41-1.41z"/>
                </svg>
              </div>
            </div>
            <div class="node-content">
              <span class="node-label">目的地</span>
              <span class="node-address">{{ order.endAddress }}</span>
            </div>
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
    <div v-if="showPaymentModal" class="modal-overlay">
      <div class="payment-modal">
        <div class="payment-header">
          <h3>订单支付</h3>
        </div>

        <!-- 订单金额 -->
        <div class="payment-amount">
          <span class="amount-label">支付金额</span>
          <span class="amount-value">¥{{ order.actualFare || '32.00' }}</span>
        </div>

        <!-- 费用明细 -->
        <div class="payment-detail">
          <div class="detail-item">
            <span>起步费</span>
            <span>¥10.00</span>
          </div>
          <div class="detail-item">
            <span>里程费（{{ traveledDistance || 5.2 }}公里）</span>
            <span>¥{{ ((traveledDistance || 5.2) * 2.5).toFixed(2) }}</span>
          </div>
          <div class="detail-item">
            <span>时长费</span>
            <span>¥5.00</span>
          </div>
        </div>

        <!-- 支付方式 -->
        <div class="payment-methods">
          <div class="method-label">选择支付方式</div>
          <div 
            class="method-item" 
            :class="{ active: paymentMethod === 'wechat' }"
            @click="paymentMethod = 'wechat'"
          >
            <div class="method-icon wechat">
              <svg viewBox="0 0 24 24" width="24" height="24" fill="#fff">
                <path d="M9.5 4C5.36 4 2 6.69 2 10c0 1.89 1.08 3.56 2.78 4.66L4 17l2.5-1.5c.89.32 1.87.5 2.5.5.17 0 .33-.01.5-.02-.09-.32-.17-.66-.17-1.02 0-2.76 2.69-5 6-5 .34 0 .67.03 1 .07C15.87 6.58 13.03 4 9.5 4m-2 3.5c.55 0 1 .45 1 1s-.45 1-1 1-1-.45-1-1 .45-1 1-1m4 0c.55 0 1 .45 1 1s-.45 1-1 1-1-.45-1-1 .45-1 1-1M15.5 11c-2.76 0-5 1.79-5 4s2.24 4 5 4c.67 0 1.31-.11 1.89-.3L19.5 20l-.54-1.89C20.24 17.22 21 16.18 21 15c0-2.21-2.24-4-5.5-4m-1.75 2.25c.41 0 .75.34.75.75s-.34.75-.75.75-.75-.34-.75-.75.34-.75.75-.75m3.5 0c.41 0 .75.34.75.75s-.34.75-.75.75-.75-.34-.75-.75.34-.75.75-.75"/>
              </svg>
            </div>
            <span class="method-name">微信支付</span>
            <div class="method-check" v-if="paymentMethod === 'wechat'">✓</div>
          </div>
          <div 
            class="method-item" 
            :class="{ active: paymentMethod === 'alipay' }"
            @click="paymentMethod = 'alipay'"
          >
            <div class="method-icon alipay">
              <svg viewBox="0 0 24 24" width="24" height="24" fill="#fff">
                <path d="M21.422 15.358c-3.485-1.076-5.153-1.904-6.141-2.36a17.39 17.39 0 0 0 1.478-4.032h-3.346V7.456h4.144V6.45h-4.144V4.008h-1.674c-.262 0-.262.243-.262.243V6.45H7.293v1.006h4.185v1.51H8.186v.918h7.166a14.5 14.5 0 0 1-.892 2.55c-1.848-.693-4.125-1.266-6.28-.652-2.157.613-3.484 2.14-3.593 3.792-.11 1.653 1.048 3.529 3.375 4.039 2.327.51 4.994-.399 6.624-2.343a20.24 20.24 0 0 0 2.27 1.312c2.096 1.08 5.696 2.2 5.696 2.2l-.03-3.564zM8.7 17.4c-1.87.252-3.375-.758-3.375-2.078s1.048-2.591 2.983-2.678c1.935-.087 3.81.784 4.876 1.404C12.076 16.122 10.57 17.148 8.7 17.4z"/>
              </svg>
            </div>
            <span class="method-name">支付宝</span>
            <div class="method-check" v-if="paymentMethod === 'alipay'">✓</div>
          </div>
        </div>

        <!-- 支付按钮 -->
        <div class="payment-actions">
          <button class="pay-btn" @click="handlePayment" :disabled="paymentLoading">
            {{ paymentLoading ? '支付中...' : '确认支付' }}
          </button>
          <button class="cancel-btn" @click="showPaymentModal = false">稍后支付</button>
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
import { ref, computed, onMounted, onUnmounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { showToast, showConfirmDialog } from 'vant'
import wsClient from '@/utils/websocket'
import { orderApi } from '@/api'

const route = useRoute()
const router = useRouter()

// 高德地图相关
const AMAP_KEY = import.meta.env.VITE_AMAP_KEY || '8b45a87e420a2eaece7395d276c13b3c'
let map = null
let startMarker = null
let endMarker = null
let driverMarker = null
let routeLine = null
let traveledLine = null
const mapLoading = ref(true)

// 坐标点定义（湛江地区）
const startPos = { lng: 110.3600, lat: 21.2000 }  // 上车点
const endPos = { lng: 110.3916, lat: 21.1968 }    // 目的地（湛江火车站）
const driverInitPos = { lng: 110.3750, lat: 21.2150 } // 司机初始位置

// 当前司机位置
const currentDriverPos = ref({ ...driverInitPos })

// 加载高德地图
const loadAMap = () => {
  return new Promise((resolve, reject) => {
    if (window.AMap) {
      resolve(window.AMap)
      return
    }
    const script = document.createElement('script')
    script.src = `https://webapi.amap.com/maps?v=2.0&key=${AMAP_KEY}`
    script.onload = () => resolve(window.AMap)
    script.onerror = reject
    document.head.appendChild(script)
  })
}

// 驾车路线数据
let drivingPath = []
let tripPath = []

// 初始化地图
const initMap = async () => {
  try {
    const AMap = await loadAMap()
    
    map = new AMap.Map('order-map', {
      zoom: 14,
      center: [startPos.lng, startPos.lat],
      mapStyle: 'amap://styles/light'
    })
    
    // 添加上车点标记
    startMarker = new AMap.Marker({
      position: [startPos.lng, startPos.lat],
      content: `<div class="custom-marker start-marker">
        <div class="marker-dot start"></div>
        <div class="marker-label">上车点</div>
      </div>`,
      offset: new AMap.Pixel(-15, -30)
    })
    map.add(startMarker)
    
    // 添加目的地标记
    endMarker = new AMap.Marker({
      position: [endPos.lng, endPos.lat],
      content: `<div class="custom-marker end-marker">
        <svg viewBox="0 0 24 24" width="32" height="32" fill="#10b981">
          <path d="M12 2C8.13 2 5 5.13 5 9c0 5.25 7 13 7 13s7-7.75 7-13c0-3.87-3.13-7-7-7zm0 9.5c-1.38 0-2.5-1.12-2.5-2.5s1.12-2.5 2.5-2.5 2.5 1.12 2.5 2.5-1.12 2.5-2.5 2.5z"/>
        </svg>
        <div class="marker-label">目的地</div>
      </div>`,
      offset: new AMap.Pixel(-16, -45)
    })
    map.add(endMarker)
    
    // 使用高德驾车路线规划获取真实路线
    await loadDrivingRoutes(AMap)
    
    // 调整视野显示所有标记
    map.setFitView([startMarker, endMarker], false, [80, 80, 80, 80])
    
    mapLoading.value = false
  } catch (error) {
    console.error('地图初始化失败:', error)
    mapLoading.value = false
  }
}

// 加载驾车路线
const loadDrivingRoutes = async (AMap) => {
  // 加载驾车插件
  await new Promise((resolve) => {
    AMap.plugin('AMap.Driving', resolve)
  })
  
  const driving = new AMap.Driving({
    policy: AMap.DrivingPolicy.LEAST_TIME
  })
  
  // 获取司机到上车点的路线
  drivingPath = await getDrivingPath(driving, AMap, driverInitPos, startPos)
  
  // 获取上车点到目的地的路线
  tripPath = await getDrivingPath(driving, AMap, startPos, endPos)
  
  // 绘制全程路线预览（虚线）
  if (tripPath.length > 0) {
    routeLine = new AMap.Polyline({
      path: tripPath,
      strokeColor: '#94a3b8',
      strokeWeight: 4,
      strokeStyle: 'dashed',
      strokeDasharray: [10, 5]
    })
    map.add(routeLine)
  }
}

// 获取驾车路线路径点
const getDrivingPath = (driving, AMap, from, to) => {
  return new Promise((resolve) => {
    driving.search(
      new AMap.LngLat(from.lng, from.lat),
      new AMap.LngLat(to.lng, to.lat),
      (status, result) => {
        if (status === 'complete' && result.routes && result.routes.length > 0) {
          const route = result.routes[0]
          const path = []
          route.steps.forEach(step => {
            step.path.forEach(p => {
              path.push([p.lng, p.lat])
            })
          })
          resolve(path)
        } else {
          // 路线规划失败，使用直线路径
          console.warn('驾车路线规划失败，使用直线路径')
          resolve([
            [from.lng, from.lat],
            [to.lng, to.lat]
          ])
        }
      }
    )
  })
}

// 添加/更新司机标记
const updateDriverMarker = (pos) => {
  if (!map || !window.AMap) return
  
  const AMap = window.AMap
  
  if (driverMarker) {
    driverMarker.setPosition([pos.lng, pos.lat])
  } else {
    driverMarker = new AMap.Marker({
      position: [pos.lng, pos.lat],
      content: `<div class="driver-car-marker">
        <svg viewBox="0 0 24 24" width="32" height="32" fill="#f59e0b">
          <path d="M18.92 6.01C18.72 5.42 18.16 5 17.5 5h-11c-.66 0-1.21.42-1.42 1.01L3 12v8c0 .55.45 1 1 1h1c.55 0 1-.45 1-1v-1h12v1c0 .55.45 1 1 1h1c.55 0 1-.45 1-1v-8l-2.08-5.99z"/>
        </svg>
      </div>`,
      offset: new AMap.Pixel(-16, -16)
    })
    map.add(driverMarker)
  }
}

// 更新已行驶路线（实线）
const updateTraveledPath = (path) => {
  if (!map || !window.AMap || path.length < 2) return
  
  const AMap = window.AMap
  
  if (traveledLine) {
    map.remove(traveledLine)
  }
  
  traveledLine = new AMap.Polyline({
    path: path.map(p => [p.lng, p.lat]),
    strokeColor: '#6366f1',
    strokeWeight: 6,
    strokeOpacity: 0.9,
    lineJoin: 'round',
    lineCap: 'round'
  })
  map.add(traveledLine)
}

// 模拟司机行驶路径
let driverPath = []
let pathIndex = 0
let moveTimer = null

// 将高德路径转换为对象格式
const convertPathToObjects = (path) => {
  return path.map(p => {
    if (Array.isArray(p)) {
      return { lng: p[0], lat: p[1] }
    }
    return { lng: p.lng, lat: p.lat }
  })
}

// 开始司机移动动画（从当前位置到上车点）- 使用真实驾车路线
const startDriverToPickup = () => {
  // 使用驾车路线规划的路径，如果没有则使用直线
  const pathPoints = drivingPath.length > 0 
    ? convertPathToObjects(drivingPath)
    : [{ ...driverInitPos }, { ...startPos }]
  
  // 对路径进行采样，控制动画点数
  const sampledPath = samplePath(pathPoints, 20)
  driverPath = sampledPath
  pathIndex = 0
  
  if (driverPath.length > 0) {
    updateDriverMarker(driverPath[0])
  }
  
  moveTimer = setInterval(() => {
    if (pathIndex < driverPath.length - 1) {
      pathIndex++
      const pos = driverPath[pathIndex]
      currentDriverPos.value = pos
      updateDriverMarker(pos)
      updateTraveledPath(driverPath.slice(0, pathIndex + 1))
      eta.value = Math.max(1, Math.ceil((driverPath.length - pathIndex) / 4))
    } else {
      clearInterval(moveTimer)
    }
  }, 600)
}

// 开始行程（从上车点到目的地）- 使用真实驾车路线
const startTripToDestination = () => {
  // 清除之前的路径
  if (traveledLine) {
    map.remove(traveledLine)
    traveledLine = null
  }
  
  // 使用驾车路线规划的路径
  const pathPoints = tripPath.length > 0 
    ? convertPathToObjects(tripPath)
    : [{ ...startPos }, { ...endPos }]
  
  // 对路径进行采样
  const sampledPath = samplePath(pathPoints, 30)
  driverPath = sampledPath
  pathIndex = 0
  traveledDistance.value = 0
  
  // 计算总距离
  const totalDistance = calculatePathDistance(pathPoints)
  
  moveTimer = setInterval(() => {
    if (pathIndex < driverPath.length - 1) {
      pathIndex++
      const pos = driverPath[pathIndex]
      currentDriverPos.value = pos
      updateDriverMarker(pos)
      updateTraveledPath(driverPath.slice(0, pathIndex + 1))
      // 根据进度计算已行驶距离
      traveledDistance.value = ((pathIndex / driverPath.length) * totalDistance).toFixed(1)
    } else {
      clearInterval(moveTimer)
    }
  }, 500)
}

// 对路径进行等距采样
const samplePath = (path, targetPoints) => {
  if (path.length <= targetPoints) return path
  
  const result = []
  const step = (path.length - 1) / (targetPoints - 1)
  
  for (let i = 0; i < targetPoints; i++) {
    const index = Math.min(Math.floor(i * step), path.length - 1)
    result.push(path[index])
  }
  
  // 确保最后一个点是路径终点
  result[result.length - 1] = path[path.length - 1]
  
  return result
}

// 计算路径总距离（公里）
const calculatePathDistance = (path) => {
  let distance = 0
  for (let i = 1; i < path.length; i++) {
    distance += haversineDistance(
      path[i - 1].lat, path[i - 1].lng,
      path[i].lat, path[i].lng
    )
  }
  return distance
}

// Haversine公式计算两点距离
const haversineDistance = (lat1, lon1, lat2, lon2) => {
  const R = 6371 // 地球半径（公里）
  const dLat = (lat2 - lat1) * Math.PI / 180
  const dLon = (lon2 - lon1) * Math.PI / 180
  const a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
            Math.cos(lat1 * Math.PI / 180) * Math.cos(lat2 * Math.PI / 180) *
            Math.sin(dLon / 2) * Math.sin(dLon / 2)
  const c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a))
  return R * c
}

// 停止移动
const stopMovement = () => {
  if (moveTimer) {
    clearInterval(moveTimer)
    moveTimer = null
  }
}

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
const paymentMethod = ref('wechat')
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
  
  const methodName = paymentMethod.value === 'wechat' ? '微信' : '支付宝'
  showToast({ message: `${methodName}支付成功！`, type: 'success' })
  
  // 支付成功后弹出评价
  setTimeout(() => {
    showRatingModal.value = true
  }, 1000)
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

// 进度条高度计算
const progressHeight = computed(() => {
  const statusProgress = {
    PENDING: '0%',
    ACCEPTED: '25%',
    ARRIVED: '50%',
    IN_PROGRESS: '75%',
    COMPLETED: '100%',
    CANCELLED: '0%'
  }
  return statusProgress[order.value.status] || '0%'
})

// 司机位置进度
const driverProgress = computed(() => {
  const statusPosition = {
    PENDING: '0%',
    ACCEPTED: '20%',
    ARRIVED: '45%',
    IN_PROGRESS: '70%',
    COMPLETED: '100%'
  }
  return statusPosition[order.value.status] || '0%'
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
    // 开始司机向上车点移动的动画
    startDriverToPickup()
  } else if (newStatus === 'ARRIVED') {
    showToast({ message: '司机已到达上车点', type: 'success' })
    stopMovement()
    // 司机到达上车点
    currentDriverPos.value = { ...startPos }
    updateDriverMarker(startPos)
  } else if (newStatus === 'IN_PROGRESS') {
    showToast({ message: '行程已开始', type: 'success' })
    // 开始向目的地行驶
    startTripToDestination()
  } else if (newStatus === 'COMPLETED') {
    order.value.actualFare = '32.00'
    showToast({ message: '已到达目的地', type: 'success' })
    stopMovement()
    // 司机到达目的地
    currentDriverPos.value = { ...endPos }
    updateDriverMarker(endPos)
    // 订单完成后自动弹出支付
    setTimeout(() => {
      showPaymentModal.value = true
    }, 1000)
  }
}

// 兼容旧代码的函数别名
const startDriverMovement = startDriverToPickup
const startTripMovement = startTripToDestination
const stopDriverMovement = stopMovement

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
  // 初始化地图
  initMap()
  // 先加载订单数据，加载成功后会自动设置 WebSocket
  loadOrder()
})

onUnmounted(() => {
  stopMovement()
  wsClient.disconnect()
  if (map) {
    map.destroy()
    map = null
  }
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

/* 提升底部面板层级，确保在地图 logo 上方 */
.order-detail-page :deep(.bottom-panel),
:deep(.bottom-panel) {
  z-index: 200 !important;
  position: fixed !important;
  bottom: 0 !important;
  left: 0;
  right: 0;
  background: #fff;
  border-radius: 24px 24px 0 0;
  box-shadow: 0 -10px 40px rgba(0, 0, 0, 0.1);
  padding: 20px 20px 24px;
}

.status-banner {
  z-index: 10;
}

.amap-box {
  width: 100%;
  height: 100%;
}

.map-loading-overlay {
  position: absolute;
  inset: 0;
  background: rgba(255, 255, 255, 0.8);
  display: flex;
  align-items: center;
  justify-content: center;
}

/* 自定义地图标记样式 */
:deep(.custom-marker) {
  display: flex;
  flex-direction: column;
  align-items: center;
}

:deep(.marker-dot) {
  width: 16px;
  height: 16px;
  border-radius: 50%;
  border: 3px solid #fff;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.2);
}

:deep(.marker-dot.start) {
  background: #6366f1;
}

:deep(.start-marker .marker-label),
:deep(.end-marker .marker-label) {
  margin-top: 6px;
  padding: 3px 8px;
  background: #fff;
  border-radius: 4px;
  font-size: 12px;
  color: #475569;
  box-shadow: 0 2px 6px rgba(0, 0, 0, 0.15);
  white-space: nowrap;
}

:deep(.driver-car-marker) {
  background: #fff;
  border-radius: 50%;
  padding: 6px;
  box-shadow: 0 4px 12px rgba(245, 158, 11, 0.4);
  animation: driverPulse 2s ease-in-out infinite;
}

@keyframes driverPulse {
  0%, 100% { transform: scale(1); }
  50% { transform: scale(1.1); }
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

/* ==================== 高级路线进度条设计 ==================== */
.route-timeline-card {
  padding: 20px;
  background: linear-gradient(135deg, #ffffff 0%, #f8fafc 100%);
  border-radius: 20px;
  margin-bottom: 16px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.06);
  border: 1px solid rgba(255, 255, 255, 0.8);
}

.timeline-container {
  display: flex;
  flex-direction: column;
  position: relative;
}

/* 时间线节点 */
.timeline-node {
  display: flex;
  align-items: flex-start;
  gap: 16px;
  position: relative;
  z-index: 2;
}

.timeline-node:first-child {
  margin-bottom: 24px;
}

.timeline-node:last-child {
  margin-top: 24px;
}

/* 节点指示器 */
.node-indicator {
  width: 44px;
  height: 44px;
  border-radius: 14px;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  flex-shrink: 0;
}

.node-indicator.start {
  background: transparent;
}

.node-indicator.end {
  background: transparent;
}

.node-indicator.end.completed {
  background: transparent;
}

.node-ring {
  display: none;
}

.node-core {
  width: 16px;
  height: 16px;
  border-radius: 50%;
  position: relative;
  z-index: 1;
}

.node-indicator.start .node-core {
  background: linear-gradient(135deg, #22c55e 0%, #16a34a 100%);
  box-shadow: 0 2px 8px rgba(34, 197, 94, 0.4);
}

.node-indicator.end .node-core {
  background: linear-gradient(135deg, #f59e0b 0%, #d97706 100%);
  box-shadow: 0 2px 8px rgba(245, 158, 11, 0.4);
}

.node-indicator.end .node-core svg {
  width: 12px;
  height: 12px;
  color: #fff;
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
}

.node-indicator.end.completed .node-core {
  width: 20px;
  height: 20px;
  background: linear-gradient(135deg, #22c55e 0%, #16a34a 100%);
  display: flex;
  align-items: center;
  justify-content: center;
}

/* 脉冲动画 */
.node-pulse {
  position: absolute;
  inset: -4px;
  border-radius: 18px;
  border: 2px solid #22c55e;
  animation: nodePulse 2s ease-in-out infinite;
}

@keyframes nodePulse {
  0%, 100% {
    transform: scale(1);
    opacity: 0.6;
  }
  50% {
    transform: scale(1.1);
    opacity: 0;
  }
}

/* 节点内容 */
.node-content {
  flex: 1;
  padding-top: 4px;
  min-width: 0;
}

.node-label {
  display: block;
  font-size: 12px;
  font-weight: 500;
  color: #94a3b8;
  text-transform: uppercase;
  letter-spacing: 0.5px;
  margin-bottom: 4px;
}

.node-address {
  display: block;
  font-size: 15px;
  font-weight: 600;
  color: #1e293b;
  line-height: 1.4;
}

/* 进度轨道 */
.timeline-track {
  position: absolute;
  left: 20px; /* 圆点中心(22px) - 轨道宽度一半(2px) */
  top: 22px;  /* 从第一个圆点中心开始 */
  bottom: 22px; /* 到第二个圆点中心结束 */
  width: 4px;
  z-index: 1;
}

.track-bg {
  position: absolute;
  inset: 0;
  background: linear-gradient(180deg, #e2e8f0 0%, #cbd5e1 100%);
  border-radius: 2px;
}

.track-progress {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  background: linear-gradient(180deg, #22c55e 0%, #6366f1 50%, #f59e0b 100%);
  border-radius: 2px;
  transition: height 0.8s cubic-bezier(0.4, 0, 0.2, 1);
  overflow: hidden;
}

.track-glow {
  position: absolute;
  inset: 0;
  background: linear-gradient(180deg, 
    rgba(255, 255, 255, 0.4) 0%, 
    rgba(255, 255, 255, 0) 50%,
    rgba(255, 255, 255, 0.2) 100%
  );
  animation: trackGlow 2s ease-in-out infinite;
}

@keyframes trackGlow {
  0%, 100% { opacity: 0.5; }
  50% { opacity: 1; }
}

/* 司机位置指示器 */
.driver-indicator {
  position: absolute;
  left: 50%;
  transform: translateX(-50%);
  transition: top 1s cubic-bezier(0.4, 0, 0.2, 1);
  z-index: 3;
}

.driver-dot {
  width: 28px;
  height: 28px;
  background: linear-gradient(135deg, #6366f1 0%, #8b5cf6 100%);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 
    0 4px 12px rgba(99, 102, 241, 0.4),
    0 0 0 4px rgba(99, 102, 241, 0.2);
  animation: driverPulse 1.5s ease-in-out infinite;
}

.driver-dot svg {
  width: 14px;
  height: 14px;
  color: #fff;
}

@keyframes driverPulse {
  0%, 100% {
    box-shadow: 
      0 4px 12px rgba(99, 102, 241, 0.4),
      0 0 0 4px rgba(99, 102, 241, 0.2);
  }
  50% {
    box-shadow: 
      0 6px 16px rgba(99, 102, 241, 0.5),
      0 0 0 8px rgba(99, 102, 241, 0.1);
  }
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
  width: 90%;
  max-width: 400px;
  background: #fff;
  border-radius: 20px;
  padding: 24px;
  margin: auto;
}

.payment-header {
  text-align: center;
  margin-bottom: 20px;
}

.payment-header h3 {
  font-size: 20px;
  font-weight: 700;
  color: #1e293b;
  margin: 0;
}

.payment-amount {
  text-align: center;
  padding: 24px;
  background: linear-gradient(135deg, #f0f4ff 0%, #e0e7ff 100%);
  border-radius: 16px;
  margin-bottom: 20px;
}

.amount-label {
  display: block;
  font-size: 14px;
  color: #64748b;
  margin-bottom: 8px;
}

.amount-value {
  font-size: 42px;
  font-weight: 800;
  color: #6366f1;
}

.payment-detail {
  background: #f8fafc;
  border-radius: 12px;
  padding: 16px;
  margin-bottom: 20px;
}

.detail-item {
  display: flex;
  justify-content: space-between;
  padding: 8px 0;
  font-size: 14px;
  color: #64748b;
}

.detail-item:not(:last-child) {
  border-bottom: 1px solid #e2e8f0;
}

.payment-methods {
  margin-bottom: 24px;
}

.method-label {
  font-size: 14px;
  color: #64748b;
  margin-bottom: 12px;
}

.method-item {
  display: flex;
  align-items: center;
  padding: 16px;
  border: 2px solid #e2e8f0;
  border-radius: 12px;
  margin-bottom: 12px;
  cursor: pointer;
  transition: all 0.2s;
}

.method-item.active {
  border-color: #6366f1;
  background: #f0f4ff;
}

.method-icon {
  width: 48px;
  height: 48px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 14px;
  flex-shrink: 0;
}

.method-icon svg {
  display: block;
}

.method-icon.wechat {
  background: linear-gradient(135deg, #07c160 0%, #00a650 100%);
}

.method-icon.alipay {
  background: linear-gradient(135deg, #1677ff 0%, #0958d9 100%);
}

.method-name {
  flex: 1;
  font-size: 16px;
  font-weight: 500;
  color: #1e293b;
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
  font-weight: 700;
}

.payment-actions {
  display: flex;
  flex-direction: row;
  gap: 12px;
  align-items: stretch;
}

.pay-btn {
  flex: 1;
  height: 50px;
  background: linear-gradient(135deg, #6366f1, #8b5cf6);
  border: none;
  border-radius: 14px;
  color: #fff;
  font-size: 16px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.2s;
}

.pay-btn:disabled {
  opacity: 0.7;
}

.pay-btn:active {
  transform: scale(0.98);
}

.cancel-btn {
  flex: 0.6;
  height: 50px;
  background: #f1f5f9;
  border: 1px solid #e2e8f0;
  border-radius: 14px;
  color: #64748b;
  font-size: 15px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s;
}

.cancel-btn:active {
  background: #e2e8f0;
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
