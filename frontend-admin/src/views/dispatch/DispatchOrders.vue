<template>
  <div class="page-container dispatch-page">
    <div class="page-header">
      <h1>调度中心</h1>
      <p class="subtitle">实时订单管理，手动派单调度</p>
      <div class="header-status">
        <div class="ws-indicator" :class="{ connected: wsConnected }">
          <span class="ws-dot"></span>
          <span>{{ wsConnected ? '实时连接中' : '连接中...' }}</span>
        </div>
      </div>
    </div>

    <el-row :gutter="20">
      <!-- 待派单列表 -->
      <el-col :xs="24" :lg="14">
        <div class="card">
          <div class="card-header">
            <h3>
              <el-icon><List /></el-icon> 
              待派订单
              <el-badge :value="pendingOrders.length" type="danger" v-if="pendingOrders.length > 0" />
            </h3>
            <el-button type="primary" size="small" @click="loadPendingOrders" :loading="loading">
              <el-icon><Refresh /></el-icon>
              刷新
            </el-button>
          </div>
          <div class="card-body">
            <div v-if="loading" class="loading-state">
              <el-icon class="is-loading" :size="32"><Loading /></el-icon>
              <p>加载中...</p>
            </div>
            
            <div v-else-if="pendingOrders.length === 0" class="empty-state">
              <el-icon class="empty-icon" :size="48"><CircleCheck /></el-icon>
              <p>暂无待派订单</p>
              <span class="empty-hint">新订单将实时推送到这里</span>
            </div>
            
            <div v-else class="orders-list">
              <div 
                v-for="order in pendingOrders" 
                :key="order.id" 
                class="order-card"
                :class="{ selected: selectedOrder?.id === order.id, new: order.isNew }"
                @click="selectOrder(order)"
              >
                <div class="order-header">
                  <span class="order-no">#{{ order.orderNo }}</span>
                  <span class="order-time">{{ formatTime(order.orderTime) }}</span>
                </div>
                
                <div class="route-info">
                  <div class="route-point start">
                    <span class="dot"></span>
                    <span class="address">{{ order.startAddress }}</span>
                  </div>
                  <div class="route-point end">
                    <span class="dot"></span>
                    <span class="address">{{ order.endAddress }}</span>
                  </div>
                </div>
                
                <div class="order-meta">
                  <span class="passenger">
                    <el-icon><User /></el-icon>
                    {{ order.passengerName || '乘客' }} · {{ order.passengerPhone || '未知' }}
                  </span>
                </div>
                
                <div class="order-footer">
                  <span class="distance">
                    <el-icon><Location /></el-icon>
                    {{ order.estimatedDistance || '0' }}公里
                  </span>
                  <span class="price">¥{{ order.estimatedFare || '0' }}</span>
                </div>
                
                <div class="order-actions">
                  <el-button type="primary" size="small" @click.stop="openDispatchDialog(order)">
                    <el-icon><Promotion /></el-icon>
                    派单
                  </el-button>
                  <el-button size="small" type="danger" @click.stop="cancelOrder(order)">
                    取消
                  </el-button>
                </div>
              </div>
            </div>
          </div>
        </div>
      </el-col>
      
      <!-- 可派司机 -->
      <el-col :xs="24" :lg="10">
        <div class="card">
          <div class="card-header">
            <h3>
              <el-icon><Van /></el-icon> 
              在线司机
              <el-badge :value="availableDrivers.length" type="success" v-if="availableDrivers.length > 0" />
            </h3>
            <el-input 
              v-model="driverSearch" 
              placeholder="搜索司机/车牌" 
              style="width: 160px;"
              size="small"
              clearable
            >
              <template #prefix>
                <el-icon><Search /></el-icon>
              </template>
            </el-input>
          </div>
          <div class="card-body driver-list">
            <div v-if="loadingDrivers" class="loading-state small">
              <el-icon class="is-loading"><Loading /></el-icon>
              <span>加载中...</span>
            </div>
            
            <div v-else-if="filteredDrivers.length === 0" class="empty-state small">
              <p>暂无在线司机</p>
            </div>
            
            <div 
              v-for="driver in filteredDrivers" 
              :key="driver.id"
              class="driver-card"
              :class="{ selected: selectedDriver?.id === driver.id }"
            >
              <div class="driver-main">
                <div class="driver-avatar">{{ driver.name?.[0] || '司' }}</div>
                <div class="driver-info">
                  <div class="driver-name">
                    {{ driver.name }}
                    <el-tag type="success" size="small">在线</el-tag>
                  </div>
                  <div class="driver-meta">
                    {{ driver.vehicle?.plateNo || '未绑定车辆' }} · 
                    <el-icon><Star /></el-icon>{{ driver.rating || '5.0' }}
                  </div>
                </div>
              </div>
              <el-button 
                type="primary" 
                size="small"
                :disabled="!selectedOrder"
                @click="dispatchToDriver(driver)"
              >
                派单
              </el-button>
            </div>
          </div>
        </div>
        
        <!-- 派单提示 -->
        <div class="card tips-card" style="margin-top: 20px;">
          <div class="card-header">
            <h3><el-icon><InfoFilled /></el-icon> 操作提示</h3>
          </div>
          <div class="card-body">
            <div class="tip-item">
              <span class="tip-num">1</span>
              <span>点击左侧订单卡片选中订单</span>
            </div>
            <div class="tip-item">
              <span class="tip-num">2</span>
              <span>点击右侧司机的"派单"按钮</span>
            </div>
            <div class="tip-item">
              <span class="tip-num">3</span>
              <span>确认派单信息后提交</span>
            </div>
            <div class="tip-note">
              💡 新订单会实时推送，自动高亮显示
            </div>
          </div>
        </div>
      </el-col>
    </el-row>

    <!-- 派单确认弹窗 -->
    <el-dialog v-model="dispatchDialogVisible" title="确认派单" width="450px" :close-on-click-modal="false">
      <div class="dispatch-confirm">
        <div class="confirm-section">
          <div class="section-title">订单信息</div>
          <div class="confirm-item">
            <span class="label">订单号</span>
            <span class="value">#{{ selectedOrder?.orderNo }}</span>
          </div>
          <div class="confirm-item">
            <span class="label">乘客</span>
            <span class="value">{{ selectedOrder?.passengerName }} · {{ selectedOrder?.passengerPhone }}</span>
          </div>
          <div class="confirm-item">
            <span class="label">起点</span>
            <span class="value">{{ selectedOrder?.startAddress }}</span>
          </div>
          <div class="confirm-item">
            <span class="label">终点</span>
            <span class="value">{{ selectedOrder?.endAddress }}</span>
          </div>
          <div class="confirm-item">
            <span class="label">预估费用</span>
            <span class="value price">¥{{ selectedOrder?.estimatedFare }}</span>
          </div>
        </div>
        
        <div class="confirm-section">
          <div class="section-title">派单司机</div>
          <div class="selected-driver" v-if="selectedDriver">
            <div class="driver-avatar">{{ selectedDriver.name?.[0] }}</div>
            <div class="driver-info">
              <div class="driver-name">{{ selectedDriver.name }}</div>
              <div class="driver-meta">{{ selectedDriver.vehicle?.plateNo || '未绑定车辆' }} · <el-icon><Star /></el-icon>{{ selectedDriver.rating }}</div>
            </div>
          </div>
        </div>
      </div>
      <template #footer>
        <el-button @click="dispatchDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmDispatch" :loading="dispatching">
          确认派单
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { List, CircleCheck, Van, Setting, User, Location, Star, Search, Refresh, Loading, Promotion, InfoFilled } from '@element-plus/icons-vue'
import { orderApi } from '@/api'

const loading = ref(false)
const loadingDrivers = ref(false)
const dispatching = ref(false)
const wsConnected = ref(false)

const pendingOrders = ref([])
const availableDrivers = ref([])
const selectedOrder = ref(null)
const selectedDriver = ref(null)
const driverSearch = ref('')
const dispatchDialogVisible = ref(false)

let ws = null
let refreshTimer = null

const filteredDrivers = computed(() => {
  if (!driverSearch.value) return availableDrivers.value
  const search = driverSearch.value.toLowerCase()
  return availableDrivers.value.filter(d => 
    d.name?.toLowerCase().includes(search) || 
    d.plateNo?.toLowerCase().includes(search)
  )
})

// 加载待派单订单
const loadPendingOrders = async () => {
  loading.value = true
  try {
    const res = await orderApi.getPendingAll()
    if (res.code === 200) {
      pendingOrders.value = res.data || []
    }
  } catch (error) {
    console.error('加载订单失败:', error)
  } finally {
    loading.value = false
  }
}

// 加载可用司机
const loadAvailableDrivers = async () => {
  loadingDrivers.value = true
  try {
    const res = await orderApi.getAvailableDrivers()
    if (res.code === 200) {
      availableDrivers.value = res.data || []
    }
  } catch (error) {
    console.error('加载司机失败:', error)
  } finally {
    loadingDrivers.value = false
  }
}

// 连接WebSocket
const connectWebSocket = () => {
  const protocol = window.location.protocol === 'https:' ? 'wss:' : 'ws:'
  const host = window.location.hostname
  const wsUrl = `${protocol}//${host}:8080/api/ws/order`
  
  try {
    ws = new WebSocket(wsUrl)
    
    ws.onopen = () => {
      wsConnected.value = true
      // 注册为管理员
      ws.send(JSON.stringify({
        type: 'register',
        role: 'admin',
        userId: 'admin'
      }))
    }
    
    ws.onmessage = (event) => {
      try {
        const data = JSON.parse(event.data)
        handleWebSocketMessage(data)
      } catch (e) {
        console.error('解析消息失败:', e)
      }
    }
    
    ws.onclose = () => {
      wsConnected.value = false
      // 重连
      setTimeout(connectWebSocket, 3000)
    }
    
    ws.onerror = () => {
      wsConnected.value = false
    }
  } catch (error) {
    console.error('WebSocket连接失败:', error)
  }
}

// 处理WebSocket消息
const handleWebSocketMessage = (data) => {
  if (data.type === 'new_order') {
    // 收到新订单
    ElMessage({
      message: `新订单: ${data.startAddress} → ${data.endAddress}`,
      type: 'warning',
      duration: 5000
    })
    
    // 添加到列表并标记为新订单
    const newOrder = {
      id: data.orderId,
      orderNo: 'ORD' + data.orderId,
      startAddress: data.startAddress,
      endAddress: data.endAddress,
      estimatedFare: data.estimatedFare,
      passengerName: data.passengerName,
      estimatedDistance: data.distance,
      orderTime: new Date().toISOString(),
      isNew: true
    }
    pendingOrders.value.unshift(newOrder)
    
    // 3秒后取消高亮
    setTimeout(() => {
      const order = pendingOrders.value.find(o => o.id === data.orderId)
      if (order) order.isNew = false
    }, 3000)
  } else if (data.type === 'order_taken' || data.type === 'status_update') {
    // 订单被接走或状态变化
    if (data.status !== 'PENDING') {
      pendingOrders.value = pendingOrders.value.filter(o => o.id !== data.orderId)
    }
  }
}

const selectOrder = (order) => {
  selectedOrder.value = order
}

const openDispatchDialog = (order) => {
  selectedOrder.value = order
  if (availableDrivers.value.length > 0) {
    selectedDriver.value = availableDrivers.value[0]
    dispatchDialogVisible.value = true
  } else {
    ElMessage.warning('暂无在线司机，请稍后重试')
  }
}

const dispatchToDriver = (driver) => {
  if (!selectedOrder.value) {
    ElMessage.warning('请先选择要派送的订单')
    return
  }
  selectedDriver.value = driver
  dispatchDialogVisible.value = true
}

const confirmDispatch = async () => {
  if (!selectedOrder.value || !selectedDriver.value) {
    ElMessage.warning('请选择订单和司机')
    return
  }
  
  dispatching.value = true
  try {
    const res = await orderApi.dispatch(selectedOrder.value.id, selectedDriver.value.id)
    if (res.code === 200) {
      ElMessage.success(`已成功派单给司机 ${selectedDriver.value.name}`)
      
      // 从列表移除
      pendingOrders.value = pendingOrders.value.filter(o => o.id !== selectedOrder.value.id)
      
      // 通过WebSocket通知司机
      if (ws && ws.readyState === WebSocket.OPEN) {
        ws.send(JSON.stringify({
          type: 'dispatch_order',
          orderId: selectedOrder.value.id,
          driverId: selectedDriver.value.id,
          driverName: selectedDriver.value.name
        }))
      }
      
      dispatchDialogVisible.value = false
      selectedOrder.value = null
      selectedDriver.value = null
      
      // 刷新司机列表
      loadAvailableDrivers()
    } else {
      ElMessage.error(res.message || '派单失败')
    }
  } catch (error) {
    ElMessage.error('派单失败，请重试')
  } finally {
    dispatching.value = false
  }
}

const cancelOrder = (order) => {
  ElMessageBox.prompt('请输入取消原因', '取消订单', {
    inputPlaceholder: '请输入取消原因（选填）',
    type: 'warning'
  }).then(async ({ value }) => {
    try {
      const res = await orderApi.cancel(order.id, value || '管理员取消')
      if (res.code === 200) {
        pendingOrders.value = pendingOrders.value.filter(o => o.id !== order.id)
        ElMessage.success('订单已取消')
      }
    } catch (error) {
      ElMessage.error('取消失败')
    }
  }).catch(() => {})
}

const formatTime = (time) => {
  if (!time) return ''
  const date = new Date(time)
  return `${date.getHours().toString().padStart(2, '0')}:${date.getMinutes().toString().padStart(2, '0')}`
}

onMounted(() => {
  loadPendingOrders()
  loadAvailableDrivers()
  connectWebSocket()
  
  // 定时刷新
  refreshTimer = setInterval(() => {
    loadPendingOrders()
    loadAvailableDrivers()
  }, 30000)
})

onUnmounted(() => {
  if (ws) {
    ws.close()
  }
  if (refreshTimer) {
    clearInterval(refreshTimer)
  }
})
</script>

<style lang="scss" scoped>
.dispatch-page {
  .page-header {
    position: relative;
    
    .header-status {
      position: absolute;
      right: 0;
      top: 50%;
      transform: translateY(-50%);
    }
  }
  
  .ws-indicator {
    display: flex;
    align-items: center;
    gap: 8px;
    padding: 8px 16px;
    background: #f1f5f9;
    border-radius: 20px;
    font-size: 13px;
    color: #64748b;
    
    .ws-dot {
      width: 8px;
      height: 8px;
      border-radius: 50%;
      background: #ef4444;
      animation: blink 1s infinite;
    }
    
    &.connected {
      background: #f0fdf4;
      color: #16a34a;
      
      .ws-dot {
        background: #22c55e;
        animation: none;
      }
    }
  }
}

@keyframes blink {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.3; }
}

.loading-state {
  text-align: center;
  padding: 60px 0;
  color: var(--text-muted);
  
  &.small {
    padding: 30px 0;
    display: flex;
    align-items: center;
    justify-content: center;
    gap: 8px;
  }
}

.empty-state {
  text-align: center;
  padding: 60px 0;
  color: var(--text-muted);
  
  .empty-icon {
    font-size: 48px;
    margin-bottom: 16px;
    color: #10b981;
  }
  
  .empty-hint {
    font-size: 13px;
    margin-top: 8px;
    display: block;
  }
  
  &.small {
    padding: 30px 0;
  }
}

.orders-list {
  max-height: 600px;
  overflow-y: auto;
}

.order-card {
  background: #f8fafc;
  border: 2px solid #e2e8f0;
  border-radius: 12px;
  padding: 16px;
  margin-bottom: 16px;
  cursor: pointer;
  transition: all 0.2s;
  
  &:hover {
    border-color: #cbd5e1;
  }
  
  &.selected {
    border-color: var(--primary-color);
    background: rgba(37, 99, 235, 0.05);
  }
  
  &.new {
    border-color: #f59e0b;
    background: #fffbeb;
    animation: pulse-border 2s infinite;
  }
}

@keyframes pulse-border {
  0%, 100% { box-shadow: 0 0 0 0 rgba(245, 158, 11, 0.4); }
  50% { box-shadow: 0 0 0 8px rgba(245, 158, 11, 0); }
}

.order-header {
  display: flex;
  justify-content: space-between;
  margin-bottom: 12px;
  
  .order-no {
    font-weight: 600;
    color: #1e293b;
  }
  
  .order-time {
    font-size: 13px;
    color: #64748b;
  }
}

.route-info {
  margin-bottom: 12px;
  
  .route-point {
    display: flex;
    align-items: center;
    gap: 10px;
    padding: 6px 0;
    
    .dot {
      width: 10px;
      height: 10px;
      border-radius: 50%;
    }
    
    &.start .dot {
      background: #22c55e;
    }
    
    &.end .dot {
      background: #ef4444;
    }
    
    .address {
      font-size: 14px;
      color: #334155;
    }
  }
}

.order-meta {
  font-size: 13px;
  color: #64748b;
  margin-bottom: 12px;
  
  .el-icon {
    margin-right: 4px;
  }
}

.order-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 12px;
  border-top: 1px solid #e2e8f0;
  
  .distance {
    font-size: 13px;
    color: #64748b;
    display: flex;
    align-items: center;
    gap: 4px;
  }
  
  .price {
    font-size: 20px;
    font-weight: 700;
    color: #f59e0b;
  }
}

.order-actions {
  display: flex;
  gap: 8px;
  margin-top: 12px;
}

.driver-list {
  max-height: 400px;
  overflow-y: auto;
}

.driver-card {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 14px;
  border: 2px solid #e2e8f0;
  border-radius: 10px;
  margin-bottom: 10px;
  transition: all 0.2s;
  
  &:hover {
    border-color: #cbd5e1;
  }
  
  &.selected {
    border-color: var(--primary-color);
    background: rgba(37, 99, 235, 0.05);
  }
}

.driver-main {
  display: flex;
  align-items: center;
  gap: 12px;
}

.driver-avatar {
  width: 42px;
  height: 42px;
  border-radius: 50%;
  background: linear-gradient(135deg, #6366f1 0%, #8b5cf6 100%);
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 600;
  font-size: 16px;
}

.driver-name {
  font-weight: 500;
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 4px;
}

.driver-meta {
  font-size: 13px;
  color: #64748b;
  display: flex;
  align-items: center;
  gap: 4px;
}

.tips-card {
  .tip-item {
    display: flex;
    align-items: center;
    gap: 12px;
    padding: 10px 0;
    
    .tip-num {
      width: 24px;
      height: 24px;
      background: var(--primary-color);
      color: #fff;
      border-radius: 50%;
      display: flex;
      align-items: center;
      justify-content: center;
      font-size: 13px;
      font-weight: 600;
    }
  }
  
  .tip-note {
    margin-top: 16px;
    padding: 12px;
    background: #fef3c7;
    border-radius: 8px;
    font-size: 13px;
    color: #92400e;
  }
}

.dispatch-confirm {
  .confirm-section {
    margin-bottom: 20px;
    
    .section-title {
      font-weight: 600;
      color: #1e293b;
      margin-bottom: 12px;
      padding-bottom: 8px;
      border-bottom: 2px solid #e2e8f0;
    }
  }
  
  .confirm-item {
    display: flex;
    justify-content: space-between;
    padding: 10px 0;
    border-bottom: 1px solid #f1f5f9;
    
    .label {
      color: #64748b;
    }
    
    .value {
      font-weight: 500;
      color: #1e293b;
      text-align: right;
      max-width: 60%;
      
      &.price {
        color: #f59e0b;
        font-size: 18px;
        font-weight: 700;
      }
    }
  }
  
  .selected-driver {
    display: flex;
    align-items: center;
    gap: 12px;
    padding: 16px;
    background: #f8fafc;
    border-radius: 10px;
  }
}
</style>
