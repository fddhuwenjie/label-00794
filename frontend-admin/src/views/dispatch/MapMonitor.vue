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
            <div class="mock-map" ref="mapRef" style="height: 600px;">
              <div class="map-grid"></div>
              
              <!-- 区域标签 -->
              <div class="area-label" style="left: 30%; top: 25%;">赤坎区</div>
              <div class="area-label" style="left: 55%; top: 45%;">霞山区</div>
              <div class="area-label" style="left: 70%; top: 30%;">坡头区</div>
              <div class="area-label" style="left: 25%; top: 55%;">麻章区</div>
              
              <!-- 热点区域 -->
              <div class="hotspot" style="left: 40%; top: 60%;" title="湛江站">
                <el-icon><Van /></el-icon>
                <div class="hotspot-pulse"></div>
              </div>
              <div class="hotspot" style="left: 75%; top: 50%;" title="湛江吴川机场">
                <el-icon><Position /></el-icon>
                <div class="hotspot-pulse"></div>
              </div>
              
              <!-- 司机位置 -->
              <div 
                v-for="(driver, index) in drivers" 
                :key="driver.id"
                class="map-marker driver"
                :class="{ active: selectedDriver?.id === driver.id }"
                :style="{ 
                  left: `${driver.posX}%`, 
                  top: `${driver.posY}%` 
                }"
                @click="selectDriver(driver)"
              >
                <el-icon><Van /></el-icon>
              </div>
              
              <!-- 待接订单位置 -->
              <div 
                v-for="order in pendingOrders" 
                :key="order.id"
                class="map-marker passenger"
                :style="{ 
                  left: `${order.posX}%`, 
                  top: `${order.posY}%` 
                }"
              >
                <el-icon><User /></el-icon>
              </div>
              
              <div class="map-legend">
                <div class="legend-item">
                  <el-icon class="legend-icon driver"><Van /></el-icon>
                  <span>在线司机 ({{ drivers.length }})</span>
                </div>
                <div class="legend-item">
                  <el-icon class="legend-icon passenger"><User /></el-icon>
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
import { ref, onMounted } from 'vue'
import { Refresh, FullScreen, Location, Van, Position, User } from '@element-plus/icons-vue'
import { api } from '@/api'
import { ElMessage } from 'element-plus'

const mapRef = ref(null)
const selectedDriver = ref(null)
const drivers = ref([])
const pendingOrders = ref([])

const getStatusText = (status) => {
  const map = { OFFLINE: '离线', ONLINE: '空闲', BUSY: '营运中' }
  return map[status] || status
}

const loadData = async () => {
  // 模拟在线司机数据
  drivers.value = [
    { id: 1, name: '张三', phone: '139****0001', plateNo: '粤G12345', workStatus: 'ONLINE', rating: 4.8, todayOrders: 12, posX: 35, posY: 30 },
    { id: 2, name: '李四', phone: '139****0002', plateNo: '粤G23456', workStatus: 'BUSY', rating: 4.6, todayOrders: 8, posX: 55, posY: 40 },
    { id: 3, name: '王五', phone: '139****0003', plateNo: '粤G34567', workStatus: 'ONLINE', rating: 4.9, todayOrders: 15, posX: 45, posY: 55 },
    { id: 4, name: '赵六', phone: '139****0004', plateNo: '粤G45678', workStatus: 'ONLINE', rating: 4.7, todayOrders: 10, posX: 65, posY: 35 },
    { id: 5, name: '钱七', phone: '139****0005', plateNo: '粤G56789', workStatus: 'BUSY', rating: 4.5, todayOrders: 6, posX: 30, posY: 50 },
  ]
  
  // 模拟待接订单
  pendingOrders.value = [
    { id: 1, posX: 38, posY: 35, address: '赤坎区海滨大道' },
    { id: 2, posX: 60, posY: 55, address: '霞山区人民大道' },
    { id: 3, posX: 42, posY: 62, address: '湛江站' },
  ]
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
  loadData()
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
