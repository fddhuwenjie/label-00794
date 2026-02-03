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
            <!-- 高德地图容器 -->
            <div id="amap-monitor" ref="mapRef" style="height: 600px; width: 100%;"></div>
            
            <!-- 地图图例 -->
            <div class="map-legend">
              <div class="legend-item">
                <span class="legend-dot driver"></span>
                <span>在线司机 ({{ drivers.length }})</span>
              </div>
              <div class="legend-item">
                <span class="legend-dot passenger"></span>
                <span>待接乘客 ({{ pendingOrders.length }})</span>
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
import { ref, onMounted, onUnmounted, watch } from 'vue'
import { Refresh, FullScreen, Location, Van, Position, User } from '@element-plus/icons-vue'
import { api } from '@/api'
import { ElMessage } from 'element-plus'

const mapRef = ref(null)
const selectedDriver = ref(null)
const drivers = ref([])
const pendingOrders = ref([])

let map = null
let driverMarkers = []
let orderMarkers = []

const getStatusText = (status) => {
  const map = { OFFLINE: '离线', ONLINE: '空闲', BUSY: '营运中' }
  return map[status] || status
}

// 初始化高德地图
const initAMap = () => {
  if (typeof AMap === 'undefined') {
    console.error('高德地图SDK未加载')
    return
  }

  map = new AMap.Map('amap-monitor', {
    zoom: 12,
    center: [110.3600, 21.2000], // 湛江市中心
    mapStyle: 'amap://styles/light'
  })

  map.on('complete', () => {
    loadData()
  })
}

// 添加司机标记到地图
const addDriverMarkers = () => {
  if (!map) return

  // 清除旧标记
  driverMarkers.forEach(m => map.remove(m))
  driverMarkers = []

  drivers.value.forEach(driver => {
    const isActive = selectedDriver.value?.id === driver.id
    const isBusy = driver.workStatus === 'BUSY'
    
    const marker = new AMap.Marker({
      position: [driver.lng, driver.lat],
      content: `<div class="driver-map-marker ${isActive ? 'active' : ''} ${isBusy ? 'busy' : ''}">
        <span class="marker-icon">🚕</span>
        <span class="marker-label">${driver.plateNo}</span>
      </div>`,
      offset: new AMap.Pixel(-40, -40)
    })

    marker.on('click', () => selectDriver(driver))
    map.add(marker)
    driverMarkers.push(marker)
  })
}

// 添加订单标记到地图
const addOrderMarkers = () => {
  if (!map) return

  // 清除旧标记
  orderMarkers.forEach(m => map.remove(m))
  orderMarkers = []

  pendingOrders.value.forEach(order => {
    const marker = new AMap.Marker({
      position: [order.lng, order.lat],
      content: `<div class="order-map-marker">
        <span class="marker-icon">📍</span>
      </div>`,
      offset: new AMap.Pixel(-15, -30)
    })

    map.add(marker)
    orderMarkers.push(marker)
  })
}

// 监听司机选择变化，更新标记样式
watch(selectedDriver, () => {
  addDriverMarkers()
})

const loadData = async () => {
  // 模拟在线司机数据（带真实湛江坐标）
  drivers.value = [
    { id: 1, name: '张三', phone: '139****0001', plateNo: '粤G12345', workStatus: 'ONLINE', rating: 4.8, todayOrders: 12, lng: 110.3580, lat: 21.2800 },
    { id: 2, name: '李四', phone: '139****0002', plateNo: '粤G23456', workStatus: 'BUSY', rating: 4.6, todayOrders: 8, lng: 110.3916, lat: 21.1968 },
    { id: 3, name: '王五', phone: '139****0003', plateNo: '粤G34567', workStatus: 'ONLINE', rating: 4.9, todayOrders: 15, lng: 110.3600, lat: 21.2000 },
    { id: 4, name: '赵六', phone: '139****0004', plateNo: '粤G45678', workStatus: 'ONLINE', rating: 4.7, todayOrders: 10, lng: 110.3850, lat: 21.2100 },
    { id: 5, name: '钱七', phone: '139****0005', plateNo: '粤G56789', workStatus: 'BUSY', rating: 4.5, todayOrders: 6, lng: 110.3400, lat: 21.2600 },
  ]
  
  // 模拟待接订单（带真实湛江坐标）
  pendingOrders.value = [
    { id: 1, lng: 110.3589, lat: 21.1977, address: '赤坎区海滨大道' },
    { id: 2, lng: 110.3750, lat: 21.1850, address: '霞山区人民大道' },
    { id: 3, lng: 110.3700, lat: 21.1750, address: '湛江站' },
  ]

  // 添加标记
  addDriverMarkers()
  addOrderMarkers()
}

const selectDriver = (driver) => {
  selectedDriver.value = driver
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
  initAMap()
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

.area-label {
  position: absolute;
  font-size: 14px;
  font-weight: 600;
  color: rgba(37, 99, 235, 0.6);
  pointer-events: none;
}

.hotspot {
  position: absolute;
  width: 40px;
  height: 40px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
  cursor: pointer;
  z-index: 5;
  
  .hotspot-pulse {
    position: absolute;
    width: 60px;
    height: 60px;
    border-radius: 50%;
    background: rgba(239, 68, 68, 0.2);
    animation: pulse-ring 2s infinite;
  }
}

@keyframes pulse-ring {
  0% { transform: scale(0.5); opacity: 1; }
  100% { transform: scale(1.2); opacity: 0; }
}

.map-marker.active {
  transform: rotate(-45deg) translateX(-50%) scale(1.3);
  z-index: 10;
}

.map-legend {
  position: absolute;
  bottom: 16px;
  right: 16px;
  background: rgba(255, 255, 255, 0.95);
  padding: 12px 16px;
  border-radius: 8px;
  z-index: 100;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  
  .legend-item {
    display: flex;
    align-items: center;
    gap: 8px;
    font-size: 13px;
    color: var(--text-secondary);
    
    & + .legend-item {
      margin-top: 8px;
    }
  }

  .legend-dot {
    width: 12px;
    height: 12px;
    border-radius: 50%;
    
    &.driver {
      background: #22c55e;
    }
    
    &.passenger {
      background: #ef4444;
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
</style>

<style>
/* 高德地图标记样式（全局） */
.driver-map-marker {
  display: flex;
  align-items: center;
  background: #fff;
  padding: 6px 12px;
  border-radius: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.15);
  cursor: pointer;
  transition: all 0.2s;
  white-space: nowrap;
}

.driver-map-marker:hover,
.driver-map-marker.active {
  transform: scale(1.1);
  box-shadow: 0 4px 16px rgba(37, 99, 235, 0.3);
}

.driver-map-marker.busy {
  background: linear-gradient(135deg, #fef3c7, #fde68a);
}

.driver-map-marker .marker-icon {
  font-size: 20px;
  margin-right: 6px;
}

.driver-map-marker .marker-label {
  font-size: 12px;
  font-weight: 600;
  color: #1e293b;
}

.order-map-marker {
  cursor: pointer;
}

.order-map-marker .marker-icon {
  font-size: 28px;
  filter: drop-shadow(0 2px 4px rgba(0, 0, 0, 0.2));
}
</style>
