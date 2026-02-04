<template>
  <div class="page-container track-page">
    <div class="page-header">
      <h1>车辆轨迹</h1>
      <p class="subtitle">查看司机行驶轨迹与订单轨迹</p>
    </div>

    <el-row :gutter="20">
      <!-- 左侧筛选 -->
      <el-col :span="6">
        <div class="card filter-panel">
          <div class="panel-title">查询条件</div>
          
          <el-tabs v-model="queryType">
            <el-tab-pane label="按司机查询" name="driver">
              <div class="form-group">
                <label>选择司机</label>
                <el-select 
                  v-model="selectedDriverId" 
                  filterable 
                  placeholder="搜索司机姓名/手机号"
                  style="width: 100%"
                  @change="onDriverChange"
                >
                  <el-option
                    v-for="driver in driverList"
                    :key="driver.id"
                    :label="`${driver.name} (${driver.phone})`"
                    :value="driver.id"
                  >
                    <div class="driver-option">
                      <span class="name">{{ driver.name }}</span>
                      <span class="phone">{{ driver.phone }}</span>
                    </div>
                  </el-option>
                </el-select>
              </div>

              <div class="form-group">
                <label>时间范围</label>
                <el-date-picker
                  v-model="driverDateRange"
                  type="datetimerange"
                  range-separator="至"
                  start-placeholder="开始"
                  end-placeholder="结束"
                  value-format="YYYY-MM-DD HH:mm:ss"
                  :shortcuts="dateShortcuts"
                  style="width: 100%"
                />
              </div>

              <el-button type="primary" @click="loadDriverTrack" :loading="loading" style="width: 100%">
                查询轨迹
              </el-button>
            </el-tab-pane>

            <el-tab-pane label="按订单查询" name="order">
              <div class="form-group">
                <label>订单号</label>
                <el-input 
                  v-model="orderNo" 
                  placeholder="输入订单号"
                  clearable
                >
                  <template #prefix>
                    <el-icon><Document /></el-icon>
                  </template>
                </el-input>
              </div>

              <el-button type="primary" @click="loadOrderTrack" :loading="loading" style="width: 100%">
                查询轨迹
              </el-button>
            </el-tab-pane>
          </el-tabs>
        </div>

        <!-- 轨迹信息 -->
        <div class="card track-info" v-if="trackData.length">
          <div class="panel-title">轨迹信息</div>
          <div class="info-list">
            <div class="info-item">
              <span class="label">轨迹点数</span>
              <span class="value">{{ trackData.length }} 个</span>
            </div>
            <div class="info-item">
              <span class="label">总里程</span>
              <span class="value">{{ totalDistance }} km</span>
            </div>
            <div class="info-item">
              <span class="label">总时长</span>
              <span class="value">{{ totalDuration }}</span>
            </div>
            <div class="info-item">
              <span class="label">平均速度</span>
              <span class="value">{{ avgSpeed }} km/h</span>
            </div>
            <div class="info-item" v-if="trackData[0]">
              <span class="label">起始时间</span>
              <span class="value">{{ trackData[0].recordTime }}</span>
            </div>
            <div class="info-item" v-if="trackData[trackData.length - 1]">
              <span class="label">结束时间</span>
              <span class="value">{{ trackData[trackData.length - 1].recordTime }}</span>
            </div>
          </div>
        </div>
      </el-col>

      <!-- 右侧轨迹地图 -->
      <el-col :span="18">
        <div class="card">
          <div class="card-header">
            <span>轨迹地图</span>
            <div class="header-actions">
              <el-button size="small" @click="playTrack" :disabled="!trackData.length || isPlaying">
                <el-icon><VideoPlay /></el-icon>
                {{ isPlaying ? '播放中...' : '轨迹回放' }}
              </el-button>
              <el-button size="small" @click="stopPlay" :disabled="!isPlaying">
                <el-icon><VideoPause /></el-icon>
                停止
              </el-button>
              <el-button size="small" @click="clearTrack">
                <el-icon><Delete /></el-icon>
                清除
              </el-button>
            </div>
          </div>
          <div class="card-body">
            <div class="track-map-container" v-loading="loading">
              <!-- 高德地图 -->
              <div id="track-map" class="amap-box"></div>
              <!-- 加载提示 -->
              <div v-if="mapLoading" class="map-loading">
                <el-icon class="loading-icon"><Loading /></el-icon>
                <span>地图加载中...</span>
              </div>
              <!-- 空状态 -->
              <div v-if="!trackData.length && !loading && !mapLoading" class="empty-track">
                <el-icon><Location /></el-icon>
                <p>请选择司机或输入订单号查询轨迹</p>
              </div>
            </div>
          </div>
        </div>

        <!-- 轨迹点列表 -->
        <div class="card" v-if="trackData.length" style="margin-top: 20px;">
          <div class="card-header">
            <span>轨迹点详情</span>
            <span class="total-count">共 {{ trackData.length }} 个点</span>
          </div>
          <div class="card-body">
            <el-table :data="trackTableData" stripe max-height="300">
              <el-table-column type="index" label="#" width="60" align="center" />
              <el-table-column prop="recordTime" label="时间" min-width="160" />
              <el-table-column prop="lng" label="经度" min-width="120">
                <template #default="{ row }">{{ row.lng?.toFixed(6) }}</template>
              </el-table-column>
              <el-table-column prop="lat" label="纬度" min-width="120">
                <template #default="{ row }">{{ row.lat?.toFixed(6) }}</template>
              </el-table-column>
              <el-table-column prop="speed" label="速度(km/h)" min-width="100" align="center">
                <template #default="{ row }">
                  <el-tag :type="getSpeedType(row.speed)" size="small">{{ row.speed || 0 }}</el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="direction" label="方向" min-width="80" align="center">
                <template #default="{ row }">{{ getDirection(row.direction) }}</template>
              </el-table-column>
            </el-table>
          </div>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { mapApi, driverApi } from '@/api'
import { ElMessage } from 'element-plus'
import { Loading } from '@element-plus/icons-vue'
import dayjs from 'dayjs'

const AMAP_KEY = import.meta.env.VITE_AMAP_KEY || '8b45a87e420a2eaece7395d276c13b3c'
const loading = ref(false)
const mapLoading = ref(true)
const queryType = ref('driver')

// 地图相关
let map = null
let trackPolyline = null
let startMarker = null
let endMarker = null
let carMarker = null

// 司机查询
const driverList = ref([])
const selectedDriverId = ref(null)
const driverDateRange = ref([
  dayjs().subtract(1, 'day').format('YYYY-MM-DD 00:00:00'),
  dayjs().format('YYYY-MM-DD 23:59:59')
])

// 订单查询
const orderNo = ref('')

// 轨迹数据
const trackData = ref([])
const isPlaying = ref(false)
const currentPlayIndex = ref(0)
let playTimer = null

const dateShortcuts = [
  { text: '今天', value: () => [dayjs().startOf('day').format('YYYY-MM-DD HH:mm:ss'), dayjs().format('YYYY-MM-DD HH:mm:ss')] },
  { text: '昨天', value: () => [dayjs().subtract(1, 'day').startOf('day').format('YYYY-MM-DD HH:mm:ss'), dayjs().subtract(1, 'day').endOf('day').format('YYYY-MM-DD HH:mm:ss')] },
  { text: '最近3天', value: () => [dayjs().subtract(3, 'day').format('YYYY-MM-DD 00:00:00'), dayjs().format('YYYY-MM-DD 23:59:59')] }
]

// 计算属性
const startPoint = computed(() => trackData.value[0] || null)
const endPoint = computed(() => trackData.value.length > 1 ? trackData.value[trackData.value.length - 1] : null)
const trackTableData = computed(() => trackData.value.slice(0, 100))

const totalDistance = computed(() => {
  if (trackData.value.length < 2) return '0.00'
  let total = 0
  for (let i = 1; i < trackData.value.length; i++) {
    total += calculateDistance(trackData.value[i - 1], trackData.value[i])
  }
  return total.toFixed(2)
})

const totalDuration = computed(() => {
  if (!startPoint.value || !endPoint.value) return '-'
  const start = dayjs(startPoint.value.recordTime)
  const end = dayjs(endPoint.value.recordTime)
  const minutes = end.diff(start, 'minute')
  if (minutes < 60) return `${minutes} 分钟`
  const hours = Math.floor(minutes / 60)
  const mins = minutes % 60
  return `${hours} 小时 ${mins} 分钟`
})

const avgSpeed = computed(() => {
  if (!trackData.value.length) return 0
  const speeds = trackData.value.filter(p => p.speed).map(p => p.speed)
  if (!speeds.length) return 0
  return Math.round(speeds.reduce((a, b) => a + b, 0) / speeds.length)
})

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
    
    map = new AMap.Map('track-map', {
      zoom: 13,
      center: [110.3594, 21.2707],
      mapStyle: 'amap://styles/light'
    })
    
    mapLoading.value = false
  } catch (error) {
    console.error('地图加载失败:', error)
    mapLoading.value = false
  }
}

// 绘制轨迹
const drawTrack = () => {
  if (!map || !window.AMap || !trackData.value.length) return
  
  const AMap = window.AMap
  
  // 清除旧轨迹
  clearMapElements()
  
  // 轨迹点坐标
  const path = trackData.value.map(p => [p.lng, p.lat])
  
  // 绘制轨迹线
  trackPolyline = new AMap.Polyline({
    path: path,
    strokeColor: '#6366f1',
    strokeWeight: 6,
    strokeOpacity: 0.9,
    lineJoin: 'round',
    lineCap: 'round',
    showDir: true
  })
  map.add(trackPolyline)
  
  // 起点标记
  startMarker = new AMap.Marker({
    position: path[0],
    content: `
      <div class="track-marker-icon start">
        <span>起</span>
      </div>
    `,
    offset: new AMap.Pixel(-16, -32)
  })
  map.add(startMarker)
  
  // 终点标记
  if (path.length > 1) {
    endMarker = new AMap.Marker({
      position: path[path.length - 1],
      content: `
        <div class="track-marker-icon end">
          <span>终</span>
        </div>
      `,
      offset: new AMap.Pixel(-16, -32)
    })
    map.add(endMarker)
  }
  
  // 调整视野
  map.setFitView([trackPolyline], false, [100, 100, 100, 100])
}

// 清除地图元素
const clearMapElements = () => {
  if (trackPolyline) {
    map.remove(trackPolyline)
    trackPolyline = null
  }
  if (startMarker) {
    map.remove(startMarker)
    startMarker = null
  }
  if (endMarker) {
    map.remove(endMarker)
    endMarker = null
  }
  if (carMarker) {
    map.remove(carMarker)
    carMarker = null
  }
}

onMounted(() => {
  initMap()
  loadDriverList()
})

onUnmounted(() => {
  stopPlay()
  if (map) {
    map.destroy()
    map = null
  }
})

async function loadDriverList() {
  try {
    const res = await driverApi.page({ pageNum: 1, pageSize: 100 })
    if (res.code === 200) {
      driverList.value = res.data.records || []
    }
  } catch (error) {
    driverList.value = [
      { id: 1, name: '张师傅', phone: '138****0001' },
      { id: 2, name: '李师傅', phone: '139****0002' },
      { id: 3, name: '王师傅', phone: '137****0003' }
    ]
  }
}

function onDriverChange() {
  trackData.value = []
  clearMapElements()
}

async function loadDriverTrack() {
  if (!selectedDriverId.value) {
    ElMessage.warning('请选择司机')
    return
  }
  if (!driverDateRange.value?.length) {
    ElMessage.warning('请选择时间范围')
    return
  }

  loading.value = true
  try {
    const [startTime, endTime] = driverDateRange.value
    const res = await mapApi.getDriverTrack(selectedDriverId.value, startTime, endTime)
    
    if (res.code === 200 && res.data?.length) {
      trackData.value = res.data
      ElMessage.success(`加载 ${res.data.length} 个轨迹点`)
    } else {
      generateMockTrack()
    }
  } catch (error) {
    console.error('加载轨迹失败:', error)
    generateMockTrack()
  } finally {
    loading.value = false
    drawTrack()
  }
}

async function loadOrderTrack() {
  if (!orderNo.value) {
    ElMessage.warning('请输入订单号')
    return
  }

  loading.value = true
  try {
    const orderId = orderNo.value.replace(/\D/g, '').slice(-10) || '1'
    const res = await mapApi.getOrderTrack(orderId)
    
    if (res.code === 200 && res.data?.length) {
      trackData.value = res.data
      ElMessage.success(`加载 ${res.data.length} 个轨迹点`)
    } else {
      generateMockTrack()
    }
  } catch (error) {
    console.error('加载轨迹失败:', error)
    generateMockTrack()
  } finally {
    loading.value = false
    drawTrack()
  }
}

function generateMockTrack() {
  const baseTime = dayjs().subtract(2, 'hour')
  const mockTrack = []
  
  let lng = 110.3340
  let lat = 21.2630
  
  for (let i = 0; i < 30; i++) {
    mockTrack.push({
      lng: lng + (Math.random() - 0.3) * 0.01,
      lat: lat + (Math.random() - 0.3) * 0.008,
      speed: Math.round(20 + Math.random() * 40),
      direction: Math.round(Math.random() * 360),
      recordTime: baseTime.add(i * 2, 'minute').format('YYYY-MM-DD HH:mm:ss')
    })
    lng += 0.002
    lat -= 0.001
  }
  
  trackData.value = mockTrack
  ElMessage.success(`加载 ${mockTrack.length} 个模拟轨迹点`)
}

function calculateDistance(p1, p2) {
  const R = 6371
  const dLat = (p2.lat - p1.lat) * Math.PI / 180
  const dLng = (p2.lng - p1.lng) * Math.PI / 180
  const a = Math.sin(dLat/2) * Math.sin(dLat/2) +
            Math.cos(p1.lat * Math.PI / 180) * Math.cos(p2.lat * Math.PI / 180) *
            Math.sin(dLng/2) * Math.sin(dLng/2)
  const c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1-a))
  return R * c
}

function playTrack() {
  if (!trackData.value.length || !map || !window.AMap) return
  
  const AMap = window.AMap
  
  isPlaying.value = true
  currentPlayIndex.value = 0
  
  // 创建车辆标记
  carMarker = new AMap.Marker({
    position: [trackData.value[0].lng, trackData.value[0].lat],
    content: `
      <div class="car-marker-icon">🚕</div>
    `,
    offset: new AMap.Pixel(-18, -18)
  })
  map.add(carMarker)
  
  playTimer = setInterval(() => {
    if (currentPlayIndex.value >= trackData.value.length) {
      stopPlay()
      return
    }
    
    const point = trackData.value[currentPlayIndex.value]
    carMarker.setPosition([point.lng, point.lat])
    map.setCenter([point.lng, point.lat])
    
    currentPlayIndex.value++
  }, 200)
}

function stopPlay() {
  isPlaying.value = false
  if (playTimer) {
    clearInterval(playTimer)
    playTimer = null
  }
  if (carMarker && map) {
    map.remove(carMarker)
    carMarker = null
  }
}

function clearTrack() {
  stopPlay()
  trackData.value = []
  clearMapElements()
}

function getSpeedType(speed) {
  if (!speed || speed < 20) return 'info'
  if (speed < 40) return 'success'
  if (speed < 60) return 'warning'
  return 'danger'
}

function getDirection(deg) {
  if (!deg) return '-'
  const dirs = ['北', '东北', '东', '东南', '南', '西南', '西', '西北']
  return dirs[Math.round(deg / 45) % 8]
}
</script>

<style scoped>
.track-page {
  padding-bottom: 40px;
}

.filter-panel {
  padding: 20px;
}

.panel-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 20px;
  padding-bottom: 12px;
  border-bottom: 1px solid #ebeef5;
}

.form-group {
  margin-bottom: 20px;
}

.form-group label {
  display: block;
  font-size: 14px;
  color: #606266;
  margin-bottom: 8px;
}

.driver-option {
  display: flex;
  justify-content: space-between;
  width: 100%;
}

.driver-option .name {
  font-weight: 500;
}

.driver-option .phone {
  color: #909399;
  font-size: 12px;
}

.track-info {
  padding: 20px;
  margin-top: 20px;
}

.info-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.info-item {
  display: flex;
  justify-content: space-between;
  font-size: 14px;
}

.info-item .label {
  color: #909399;
}

.info-item .value {
  color: #303133;
  font-weight: 500;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 20px;
  border-bottom: 1px solid #ebeef5;
  font-weight: 600;
}

.header-actions {
  display: flex;
  gap: 10px;
}

.card-body {
  padding: 20px;
}

.total-count {
  font-size: 13px;
  font-weight: normal;
  color: #909399;
}

.track-map-container {
  height: 450px;
  background: #f5f7fa;
  border-radius: 12px;
  overflow: hidden;
  position: relative;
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
}

.map-loading .loading-icon {
  font-size: 32px;
  animation: spin 1s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.empty-track {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  text-align: center;
  color: #909399;
  z-index: 10;
}

.empty-track .el-icon {
  font-size: 48px;
  margin-bottom: 16px;
}

.empty-track p {
  font-size: 14px;
}

/* 全局样式：轨迹标记 */
:global(.track-marker-icon) {
  width: 32px;
  height: 32px;
  border-radius: 50% 50% 50% 0;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 14px;
  font-weight: 600;
  transform: rotate(-45deg);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.2);
}

:global(.track-marker-icon span) {
  transform: rotate(45deg);
}

:global(.track-marker-icon.start) {
  background: linear-gradient(135deg, #67c23a, #85ce61);
}

:global(.track-marker-icon.end) {
  background: linear-gradient(135deg, #f56c6c, #ff8585);
}

:global(.car-marker-icon) {
  font-size: 36px;
  filter: drop-shadow(0 4px 8px rgba(0,0,0,0.3));
  animation: carPulse 1s infinite;
}

@keyframes carPulse {
  0% { transform: scale(1); }
  50% { transform: scale(1.1); }
  100% { transform: scale(1); }
}
</style>
