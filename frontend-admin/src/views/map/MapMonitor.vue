<template>
  <div class="page-container">
    <el-row :gutter="20">
      <el-col :span="18">
        <el-card>
          <template #header>
            <div style="display: flex; justify-content: space-between; align-items: center;">
              <span>地图监控</span>
              <el-button type="primary" size="small" @click="refreshDrivers">刷新位置</el-button>
            </div>
          </template>
          <div class="map-container">
            <!-- 高德地图 -->
            <div id="admin-map" class="amap-box"></div>
            <!-- 加载提示 -->
            <div v-if="mapLoading" class="map-loading">
              <el-icon class="loading-icon"><Loading /></el-icon>
              <span>地图加载中...</span>
            </div>
            <!-- 图例 -->
            <div class="map-legend">
              <div class="legend-item">
                <span class="dot online"></span> 空闲司机
              </div>
              <div class="legend-item">
                <span class="dot busy"></span> 营运中
              </div>
            </div>
          </div>
        </el-card>
      </el-col>
      
      <el-col :span="6">
        <el-card>
          <template #header>
            <span>在线司机 ({{ onlineDrivers.length }})</span>
          </template>
          <div class="driver-list">
            <div 
              v-for="driver in onlineDrivers" 
              :key="driver.driverId" 
              class="driver-item"
              :class="{ active: selectedDriver?.driverId === driver.driverId }"
              @click="selectDriver(driver)"
            >
              <div class="driver-info">
                <div class="name">{{ driver.driverName }}</div>
                <div class="phone">{{ driver.driverPhone }}</div>
              </div>
              <div class="driver-status">
                <el-tag :type="driver.workStatus === 'ONLINE' ? 'success' : 'primary'" size="small">
                  {{ driver.workStatus === 'ONLINE' ? '空闲' : '营运中' }}
                </el-tag>
              </div>
            </div>
            <el-empty v-if="onlineDrivers.length === 0" description="暂无在线司机" />
          </div>
        </el-card>

        <el-card v-if="selectedDriver" style="margin-top: 20px;">
          <template #header>
            <span>司机详情</span>
          </template>
          <el-descriptions :column="1" size="small">
            <el-descriptions-item label="姓名">{{ selectedDriver.driverName }}</el-descriptions-item>
            <el-descriptions-item label="电话">{{ selectedDriver.driverPhone }}</el-descriptions-item>
            <el-descriptions-item label="车牌">{{ selectedDriver.plateNo || '未绑定' }}</el-descriptions-item>
            <el-descriptions-item label="状态">
              <el-tag :type="selectedDriver.workStatus === 'ONLINE' ? 'success' : 'primary'" size="small">
                {{ selectedDriver.workStatus === 'ONLINE' ? '空闲' : '营运中' }}
              </el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="位置">
              {{ selectedDriver.lng?.toFixed(4) }}, {{ selectedDriver.lat?.toFixed(4) }}
            </el-descriptions-item>
            <el-descriptions-item label="速度">{{ selectedDriver.speed || 0 }} km/h</el-descriptions-item>
            <el-descriptions-item label="更新时间">{{ selectedDriver.updateTime }}</el-descriptions-item>
          </el-descriptions>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { mapApi } from '@/api'
import { Loading } from '@element-plus/icons-vue'

const AMAP_KEY = import.meta.env.VITE_AMAP_KEY || '8b45a87e420a2eaece7395d276c13b3c'
const onlineDrivers = ref([])
const selectedDriver = ref(null)
const mapLoading = ref(true)
let refreshTimer = null
let map = null
let driverMarkers = []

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
    
    map = new AMap.Map('admin-map', {
      zoom: 12,
      center: [110.3594, 21.2707], // 湛江市中心
      mapStyle: 'amap://styles/light'
    })
    
    mapLoading.value = false
    
    // 加载司机数据
    loadOnlineDrivers()
  } catch (error) {
    console.error('地图加载失败:', error)
    mapLoading.value = false
  }
}

// 更新司机标记
const updateDriverMarkers = () => {
  if (!map || !window.AMap) return
  
  const AMap = window.AMap
  
  // 清除旧标记
  driverMarkers.forEach(m => map.remove(m))
  driverMarkers = []
  
  // 添加新标记
  onlineDrivers.value.forEach(driver => {
    if (!driver.lng || !driver.lat) return
    
    const isBusy = driver.workStatus === 'BUSY'
    const marker = new AMap.Marker({
      position: [driver.lng, driver.lat],
      content: `
        <div class="driver-marker-content ${isBusy ? 'busy' : 'online'}">
          <div class="marker-icon">🚕</div>
          <div class="marker-plate">${driver.plateNo || '未绑定'}</div>
        </div>
      `,
      offset: new AMap.Pixel(-20, -40)
    })
    
    marker.on('click', () => selectDriver(driver))
    map.add(marker)
    driverMarkers.push(marker)
  })
  
  // 如果有司机，调整视野
  if (driverMarkers.length > 0) {
    map.setFitView(driverMarkers, false, [100, 100, 100, 100])
  }
}

onMounted(() => {
  initMap()
  refreshTimer = setInterval(loadOnlineDrivers, 30000) // 30秒刷新一次
})

onUnmounted(() => {
  if (refreshTimer) {
    clearInterval(refreshTimer)
  }
  if (map) {
    map.destroy()
    map = null
  }
})

async function loadOnlineDrivers() {
  try {
    const res = await mapApi.getOnlineDrivers()
    onlineDrivers.value = res.data || []
  } catch (error) {
    console.error('加载在线司机失败:', error)
    // 使用模拟数据
    onlineDrivers.value = [
      { driverId: 1, driverName: '张师傅', driverPhone: '138****0001', plateNo: '粤G-A12345', lng: 110.3594, lat: 21.2707, workStatus: 'ONLINE', speed: 0, updateTime: new Date().toLocaleString() },
      { driverId: 2, driverName: '李师傅', driverPhone: '139****0002', plateNo: '粤G-B23456', lng: 110.3800, lat: 21.2500, workStatus: 'BUSY', speed: 35, updateTime: new Date().toLocaleString() },
      { driverId: 3, driverName: '王师傅', driverPhone: '137****0003', plateNo: '粤G-C34567', lng: 110.3300, lat: 21.2900, workStatus: 'ONLINE', speed: 0, updateTime: new Date().toLocaleString() }
    ]
  }
  updateDriverMarkers()
}

function refreshDrivers() {
  loadOnlineDrivers()
}

function selectDriver(driver) {
  selectedDriver.value = driver
  
  // 地图定位到该司机
  if (map && driver.lng && driver.lat) {
    map.setCenter([driver.lng, driver.lat])
    map.setZoom(15)
  }
}
</script>

<style scoped lang="scss">
.map-container {
  height: 500px;
  position: relative;
}

.amap-box {
  width: 100%;
  height: 100%;
  border-radius: 8px;
  overflow: hidden;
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
    font-size: 13px;
    margin-bottom: 6px;
    
    &:last-child { margin-bottom: 0; }
    
    .dot {
      width: 12px;
      height: 12px;
      border-radius: 50%;
      margin-right: 8px;
      
      &.online { background: #67c23a; }
      &.busy { background: #409eff; }
    }
  }
}

.driver-list {
  max-height: 400px;
  overflow-y: auto;
  
  .driver-item {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 12px;
    border-bottom: 1px solid #eee;
    cursor: pointer;
    transition: background 0.2s;
    
    &:hover, &.active {
      background: #f5f7fa;
    }
    
    .driver-info {
      .name { font-weight: bold; }
      .phone { font-size: 12px; color: #666; margin-top: 4px; }
    }
  }
}

/* 全局样式：司机标记 */
:global(.driver-marker-content) {
  display: flex;
  flex-direction: column;
  align-items: center;
  
  .marker-icon {
    font-size: 28px;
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

:global(.driver-marker-content.busy .marker-icon) {
  filter: hue-rotate(200deg) drop-shadow(0 2px 4px rgba(0,0,0,0.2));
}
</style>
