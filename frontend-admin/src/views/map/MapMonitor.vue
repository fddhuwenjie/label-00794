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
            <!-- 模拟地图展示 -->
            <div class="mock-map">
              <div class="map-header">
                <h3>湛江市出租车实时监控</h3>
                <p>中心坐标: 110.3594, 21.2707</p>
              </div>
              <div class="driver-markers">
                <div 
                  v-for="driver in onlineDrivers" 
                  :key="driver.driverId"
                  class="driver-marker"
                  :class="{ busy: driver.workStatus === 'BUSY' }"
                  :style="getMarkerStyle(driver)"
                  @click="selectDriver(driver)"
                >
                  <el-icon><Van /></el-icon>
                  <span class="plate">{{ driver.plateNo || '未绑定' }}</span>
                </div>
              </div>
              <div class="map-legend">
                <div class="legend-item">
                  <span class="dot online"></span> 空闲司机
                </div>
                <div class="legend-item">
                  <span class="dot busy"></span> 营运中
                </div>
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

const onlineDrivers = ref([])
const selectedDriver = ref(null)
let refreshTimer = null

onMounted(() => {
  loadOnlineDrivers()
  refreshTimer = setInterval(loadOnlineDrivers, 30000) // 30秒刷新一次
})

onUnmounted(() => {
  if (refreshTimer) {
    clearInterval(refreshTimer)
  }
})

async function loadOnlineDrivers() {
  try {
    const res = await mapApi.getOnlineDrivers()
    onlineDrivers.value = res.data || []
  } catch (error) {
    console.error('加载在线司机失败:', error)
  }
}

function refreshDrivers() {
  loadOnlineDrivers()
}

function selectDriver(driver) {
  selectedDriver.value = driver
}

function getMarkerStyle(driver) {
  // 基于经纬度计算在模拟地图上的位置
  // 湛江市范围大约: 经度 110.0-110.8, 纬度 20.3-21.6
  const minLng = 110.0, maxLng = 110.8
  const minLat = 21.0, maxLat = 21.5
  
  const lng = driver.lng || 110.36
  const lat = driver.lat || 21.27
  
  const left = ((lng - minLng) / (maxLng - minLng)) * 100
  const top = ((maxLat - lat) / (maxLat - minLat)) * 100
  
  return {
    left: `${Math.min(Math.max(left, 5), 90)}%`,
    top: `${Math.min(Math.max(top, 5), 90)}%`
  }
}
</script>

<style scoped lang="scss">
.map-container {
  height: 500px;
}

.mock-map {
  width: 100%;
  height: 100%;
  background: linear-gradient(135deg, #e8f4f8 0%, #d4e5f7 100%);
  border-radius: 8px;
  position: relative;
  overflow: hidden;
  
  .map-header {
    position: absolute;
    top: 10px;
    left: 10px;
    background: rgba(255, 255, 255, 0.9);
    padding: 10px 15px;
    border-radius: 5px;
    
    h3 { margin: 0 0 5px; font-size: 14px; }
    p { margin: 0; font-size: 12px; color: #666; }
  }
  
  .driver-markers {
    position: absolute;
    top: 0;
    left: 0;
    right: 0;
    bottom: 0;
  }
  
  .driver-marker {
    position: absolute;
    display: flex;
    flex-direction: column;
    align-items: center;
    cursor: pointer;
    transition: transform 0.2s;
    
    &:hover {
      transform: scale(1.2);
    }
    
    .el-icon {
      font-size: 24px;
      color: #67c23a;
    }
    
    &.busy .el-icon {
      color: #409eff;
    }
    
    .plate {
      font-size: 10px;
      background: #fff;
      padding: 2px 5px;
      border-radius: 3px;
      margin-top: 2px;
      white-space: nowrap;
    }
  }
  
  .map-legend {
    position: absolute;
    bottom: 10px;
    right: 10px;
    background: rgba(255, 255, 255, 0.9);
    padding: 10px;
    border-radius: 5px;
    
    .legend-item {
      display: flex;
      align-items: center;
      font-size: 12px;
      margin-bottom: 5px;
      
      &:last-child { margin-bottom: 0; }
      
      .dot {
        width: 10px;
        height: 10px;
        border-radius: 50%;
        margin-right: 5px;
        
        &.online { background: #67c23a; }
        &.busy { background: #409eff; }
      }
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
    padding: 10px;
    border-bottom: 1px solid #eee;
    cursor: pointer;
    transition: background 0.2s;
    
    &:hover, &.active {
      background: #f5f7fa;
    }
    
    .driver-info {
      .name { font-weight: bold; }
      .phone { font-size: 12px; color: #666; }
    }
  }
}
</style>
