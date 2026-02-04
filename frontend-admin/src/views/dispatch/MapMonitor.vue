<template>
  <div class="page-container">
    <div class="page-header">
      <h1>实时监控</h1>
      <p class="subtitle">监控在线车辆位置，实时调度管理</p>
    </div>

    <el-row :gutter="20">
      <el-col :xs="24" :lg="18">
        <div class="card">
          <div class="card-header">
            <h3><el-icon><Location /></el-icon> 湛江市车辆分布</h3>
            <div class="header-actions">
              <el-button type="primary" :icon="Refresh" @click="refreshData">刷新</el-button>
              <el-button :icon="FullScreen" @click="toggleFullscreen">全屏</el-button>
            </div>
          </div>
          <div class="card-body">
            <div class="map-wrapper" ref="mapRef">
              <!-- 高德地图 -->
              <div id="dispatch-map" class="amap-box"></div>
              <!-- 加载提示 -->
              <div v-if="mapLoading" class="map-loading">
                <el-icon class="loading-icon"><Loading /></el-icon>
                <span>地图加载中...</span>
              </div>
              <!-- 图例 -->
              <div class="map-legend">
                <div class="legend-item">
                  <span class="legend-icon driver">🚕</span>
                  <span>在线司机 ({{ drivers.length }})</span>
                </div>
                <div class="legend-item">
                  <span class="legend-icon passenger">📍</span>
                  <span>待接乘客 ({{ pendingOrders.length }})</span>
                </div>
              </div>
            </div>
          </div>
        </div>
      </el-col>
      
      <el-col :xs="24" :lg="6">
        <!-- 司机详情 -->
        <div class="card" v-if="selectedDriver">
          <div class="card-header">
            <h3>司机详情</h3>
            <el-button text @click="selectedDriver = null">✕</el-button>
          </div>
          <div class="card-body">
            <div class="driver-detail">
              <div class="avatar">{{ selectedDriver.name[0] }}</div>
              <div class="info">
                <div class="name">{{ selectedDriver.name }}</div>
                <div class="phone">{{ selectedDriver.phone }}</div>
              </div>
            </div>
            
            <div class="detail-items">
              <div class="detail-item">
                <span class="label">车牌号</span>
                <span class="value">{{ selectedDriver.plateNo }}</span>
              </div>
              <div class="detail-item">
                <span class="label">状态</span>
                <span class="status-badge" :class="selectedDriver.workStatus.toLowerCase()">
                  {{ getStatusText(selectedDriver.workStatus) }}
                </span>
              </div>
              <div class="detail-item">
                <span class="label">今日订单</span>
                <span class="value">{{ selectedDriver.todayOrders }}单</span>
              </div>
              <div class="detail-item">
                <span class="label">评分</span>
                <span class="value">⭐ {{ selectedDriver.rating }}</span>
              </div>
            </div>
            
            <div class="action-btns">
              <el-button type="primary" block @click="dispatchOrder(selectedDriver)">
                手动派单
              </el-button>
            </div>
          </div>
        </div>
        
        <!-- 在线司机列表 -->
        <div class="card">
          <div class="card-header">
            <h3>在线司机</h3>
            <el-tag type="success">{{ drivers.length }}人</el-tag>
          </div>
          <div class="card-body driver-list">
            <div 
              v-for="driver in drivers" 
              :key="driver.id"
              class="driver-item"
              :class="{ active: selectedDriver?.id === driver.id }"
              @click="selectDriver(driver)"
            >
              <div class="driver-avatar">{{ driver.name[0] }}</div>
              <div class="driver-info">
                <div class="driver-name">{{ driver.name }}</div>
                <div class="driver-plate">{{ driver.plateNo }}</div>
              </div>
              <span class="status-badge" :class="driver.workStatus.toLowerCase()">
                {{ getStatusText(driver.workStatus) }}
              </span>
            </div>
          </div>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { Refresh, FullScreen, Location, Loading } from '@element-plus/icons-vue'
import { api } from '@/api'
import { ElMessage } from 'element-plus'

const AMAP_KEY = import.meta.env.VITE_AMAP_KEY || '8b45a87e420a2eaece7395d276c13b3c'
const mapRef = ref(null)
const mapLoading = ref(true)
const selectedDriver = ref(null)
const drivers = ref([])
const pendingOrders = ref([])

let map = null
let driverMarkers = []
let orderMarkers = []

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

// 初始化地图
const initMap = async () => {
  try {
    const AMap = await loadAMap()
    
    map = new AMap.Map('dispatch-map', {
      zoom: 12,
      center: [110.3594, 21.2707],
      mapStyle: 'amap://styles/light'
    })
    
    mapLoading.value = false
    loadData()
  } catch (error) {
    console.error('地图加载失败:', error)
    mapLoading.value = false
  }
}

// 更新地图标记
const updateMapMarkers = () => {
  if (!map || !window.AMap) return
  
  const AMap = window.AMap
  
  // 清除旧标记
  driverMarkers.forEach(m => map.remove(m))
  orderMarkers.forEach(m => map.remove(m))
  driverMarkers = []
  orderMarkers = []
  
  // 添加司机标记
  drivers.value.forEach(driver => {
    const isBusy = driver.workStatus === 'BUSY'
    const marker = new AMap.Marker({
      position: [driver.lng, driver.lat],
      content: `
        <div class="dispatch-driver-marker ${isBusy ? 'busy' : 'online'}">
          <span class="marker-emoji">🚕</span>
          <span class="marker-plate">${driver.plateNo}</span>
        </div>
      `,
      offset: new AMap.Pixel(-25, -50)
    })
    
    marker.on('click', () => selectDriver(driver))
    map.add(marker)
    driverMarkers.push(marker)
  })
  
  // 添加待接订单标记
  pendingOrders.value.forEach(order => {
    const marker = new AMap.Marker({
      position: [order.lng, order.lat],
      content: `
        <div class="dispatch-order-marker">
          <span class="marker-emoji">📍</span>
          <span class="marker-label">${order.address}</span>
        </div>
      `,
      offset: new AMap.Pixel(-15, -40)
    })
    
    map.add(marker)
    orderMarkers.push(marker)
  })
  
  // 调整视野
  if (driverMarkers.length > 0 || orderMarkers.length > 0) {
    map.setFitView([...driverMarkers, ...orderMarkers], false, [100, 100, 100, 100])
  }
}

const getStatusText = (status) => {
  const map = { OFFLINE: '离线', ONLINE: '空闲', BUSY: '营运中' }
  return map[status] || status
}

const loadData = async () => {
  // 模拟在线司机数据（带真实经纬度）
  drivers.value = [
    { id: 1, name: '张三', phone: '139****0001', plateNo: '粤G12345', workStatus: 'ONLINE', rating: 4.8, todayOrders: 12, lng: 110.3594, lat: 21.2707 },
    { id: 2, name: '李四', phone: '139****0002', plateNo: '粤G23456', workStatus: 'BUSY', rating: 4.6, todayOrders: 8, lng: 110.3800, lat: 21.2500 },
    { id: 3, name: '王五', phone: '139****0003', plateNo: '粤G34567', workStatus: 'ONLINE', rating: 4.9, todayOrders: 15, lng: 110.3400, lat: 21.2900 },
    { id: 4, name: '赵六', phone: '139****0004', plateNo: '粤G45678', workStatus: 'ONLINE', rating: 4.7, todayOrders: 10, lng: 110.3916, lat: 21.1968 },
    { id: 5, name: '钱七', phone: '139****0005', plateNo: '粤G56789', workStatus: 'BUSY', rating: 4.5, todayOrders: 6, lng: 110.3300, lat: 21.2600 },
  ]
  
  // 模拟待接订单（带真实经纬度）
  pendingOrders.value = [
    { id: 1, lng: 110.3580, lat: 21.2800, address: '金沙湾' },
    { id: 2, lng: 110.3916, lat: 21.1968, address: '湛江火车站' },
    { id: 3, lng: 110.2756, lat: 21.3067, address: '湛江西站' },
  ]
  
  updateMapMarkers()
}

const selectDriver = (driver) => {
  selectedDriver.value = driver
  
  // 地图定位到该司机
  if (map && driver.lng && driver.lat) {
    map.setCenter([driver.lng, driver.lat])
    map.setZoom(15)
  }
}

const refreshData = () => {
  loadData()
  ElMessage.success('数据已刷新')
}

const toggleFullscreen = () => {
  if (mapRef.value) {
    if (document.fullscreenElement) {
      document.exitFullscreen()
    } else {
      mapRef.value.requestFullscreen()
    }
  }
}

const dispatchOrder = (driver) => {
  ElMessage.success(`已向司机 ${driver.name} 派单`)
}

onMounted(() => {
  initMap()
})

onUnmounted(() => {
  if (map) {
    map.destroy()
    map = null
  }
})
</script>

<style lang="scss" scoped>
.header-actions {
  display: flex;
  gap: 8px;
}

.map-wrapper {
  height: 600px;
  position: relative;
  border-radius: 8px;
  overflow: hidden;
}

.amap-box {
  width: 100%;
  height: 100%;
}

.map-loading {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 10px;
  color: #64748b;
  font-size: 14px;
  z-index: 10;
  
  .loading-icon {
    font-size: 32px;
    animation: spin 1s linear infinite;
  }
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.map-legend {
  position: absolute;
  bottom: 20px;
  right: 20px;
  background: rgba(255, 255, 255, 0.95);
  padding: 12px 16px;
  border-radius: 8px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
  z-index: 10;
  
  .legend-item {
    display: flex;
    align-items: center;
    gap: 8px;
    font-size: 13px;
    color: var(--text-secondary);
    
    & + .legend-item {
      margin-top: 8px;
    }
    
    .legend-icon {
      font-size: 18px;
    }
  }
}

.driver-detail {
  display: flex;
  align-items: center;
  gap: 12px;
  padding-bottom: 16px;
  border-bottom: 1px solid var(--border-color);
  margin-bottom: 16px;
  
  .avatar {
    width: 48px;
    height: 48px;
    border-radius: 50%;
    background: linear-gradient(135deg, #2563eb 0%, #3b82f6 100%);
    color: #fff;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 18px;
    font-weight: 600;
  }
  
  .name {
    font-size: 16px;
    font-weight: 600;
  }
  
  .phone {
    font-size: 13px;
    color: var(--text-muted);
  }
}

.detail-items {
  .detail-item {
    display: flex;
    justify-content: space-between;
    padding: 10px 0;
    border-bottom: 1px solid var(--border-color);
    
    .label {
      color: var(--text-secondary);
      font-size: 14px;
    }
    
    .value {
      font-weight: 500;
    }
  }
}

.action-btns {
  margin-top: 20px;
}

.driver-list {
  max-height: 400px;
  overflow-y: auto;
}

.driver-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px;
  border-radius: 8px;
  cursor: pointer;
  transition: background 0.2s;
  
  &:hover, &.active {
    background: var(--bg-tertiary);
  }
  
  .driver-avatar {
    width: 36px;
    height: 36px;
    border-radius: 50%;
    background: linear-gradient(135deg, #2563eb 0%, #3b82f6 100%);
    color: #fff;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 14px;
    font-weight: 600;
  }
  
  .driver-info {
    flex: 1;
    
    .driver-name {
      font-size: 14px;
      font-weight: 500;
    }
    
    .driver-plate {
      font-size: 12px;
      color: var(--text-muted);
    }
  }
}

/* 全局样式：地图标记 */
:global(.dispatch-driver-marker) {
  display: flex;
  flex-direction: column;
  align-items: center;
  
  .marker-emoji {
    font-size: 32px;
    filter: drop-shadow(0 2px 4px rgba(0,0,0,0.2));
  }
  
  .marker-plate {
    font-size: 11px;
    background: #fff;
    padding: 2px 6px;
    border-radius: 4px;
    margin-top: 2px;
    white-space: nowrap;
    box-shadow: 0 1px 4px rgba(0,0,0,0.1);
  }
}

:global(.dispatch-driver-marker.busy .marker-emoji) {
  filter: hue-rotate(200deg) drop-shadow(0 2px 4px rgba(0,0,0,0.2));
}

:global(.dispatch-order-marker) {
  display: flex;
  flex-direction: column;
  align-items: center;
  
  .marker-emoji {
    font-size: 28px;
    filter: drop-shadow(0 2px 4px rgba(0,0,0,0.2));
  }
  
  .marker-label {
    font-size: 10px;
    background: #ef4444;
    color: #fff;
    padding: 2px 6px;
    border-radius: 4px;
    margin-top: 2px;
    white-space: nowrap;
    box-shadow: 0 1px 4px rgba(0,0,0,0.1);
  }
}
</style>
