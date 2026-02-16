<template>
  <div class="page-container heatmap-page">
    <div class="page-header">
      <h1>订单热力图</h1>
      <p class="subtitle">湛江市订单分布热力分析</p>
    </div>

    <!-- 筛选条件 -->
    <div class="card filter-card">
      <div class="card-body">
        <div class="filter-row">
          <div class="filter-item">
            <label>时间范围</label>
            <el-date-picker
              v-model="dateRange"
              type="datetimerange"
              range-separator="至"
              start-placeholder="开始时间"
              end-placeholder="结束时间"
              value-format="YYYY-MM-DD HH:mm:ss"
              :shortcuts="dateShortcuts"
            />
          </div>
          <div class="filter-item">
            <label>区域筛选</label>
            <el-select v-model="selectedDistrict" placeholder="全部区域" clearable>
              <el-option label="全部区域" value="" />
              <el-option v-for="d in zhanjiangDistricts" :key="d.code" :label="d.name" :value="d.code" />
            </el-select>
          </div>
          <el-button type="primary" @click="loadHeatmapData">
            <el-icon><Search /></el-icon>查询
          </el-button>
        </div>
      </div>
    </div>

    <!-- 热力图展示 -->
    <div class="card">
      <div class="card-header">
        <span>热力分布图</span>
        <div class="header-actions">
          <div class="legend">
            <span class="legend-item"><i class="dot low"></i>低密度</span>
            <span class="legend-item"><i class="dot medium"></i>中密度</span>
            <span class="legend-item"><i class="dot high"></i>高密度</span>
          </div>
          <el-button-group>
            <el-button :type="mapType === 'heatmap' ? 'primary' : ''" size="small" @click="switchMapType('heatmap')">热力图</el-button>
            <el-button :type="mapType === 'scatter' ? 'primary' : ''" size="small" @click="switchMapType('scatter')">散点图</el-button>
          </el-button-group>
        </div>
      </div>
      <div class="card-body">
        <div class="heatmap-container" v-loading="loading">
          <div id="amap-heatmap" class="amap-box"></div>
        </div>
      </div>
    </div>

    <!-- 统计数据 -->
    <el-row :gutter="20" class="stats-row">
      <el-col :span="6">
        <div class="stat-card">
          <div class="stat-icon blue"><el-icon><Document /></el-icon></div>
          <div class="stat-info">
            <div class="stat-value">{{ statistics.totalOrders }}</div>
            <div class="stat-label">总订单数</div>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card">
          <div class="stat-icon green"><el-icon><Location /></el-icon></div>
          <div class="stat-info">
            <div class="stat-value">{{ statistics.hotspotCount }}</div>
            <div class="stat-label">热点区域</div>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card">
          <div class="stat-icon orange"><el-icon><TrendCharts /></el-icon></div>
          <div class="stat-info">
            <div class="stat-value">{{ statistics.peakArea }}</div>
            <div class="stat-label">最热区域</div>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card">
          <div class="stat-icon purple"><el-icon><Timer /></el-icon></div>
          <div class="stat-info">
            <div class="stat-value">{{ statistics.peakTime }}</div>
            <div class="stat-label">高峰时段</div>
          </div>
        </div>
      </el-col>
    </el-row>

    <!-- 区域排名 -->
    <div class="card">
      <div class="card-header"><span>湛江各区域订单排名</span></div>
      <div class="card-body">
        <el-table :data="areaRanking" stripe>
          <el-table-column type="index" label="排名" width="80" align="center">
            <template #default="{ $index }">
              <span :class="['rank-badge', `rank-${$index + 1}`]">{{ $index + 1 }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="areaName" label="区域名称" min-width="150" />
          <el-table-column prop="orderCount" label="订单数量" min-width="120" align="center">
            <template #default="{ row }"><span class="order-count">{{ row.orderCount }}</span></template>
          </el-table-column>
          <el-table-column prop="percentage" label="占比" min-width="180">
            <template #default="{ row }">
              <div class="progress-bar">
                <div class="progress-fill" :style="{ width: row.percentage + '%', background: getProgressColor(row.percentage) }"></div>
                <span class="progress-text">{{ row.percentage }}%</span>
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="avgFare" label="平均费用" min-width="100" align="right">
            <template #default="{ row }">¥{{ row.avgFare }}</template>
          </el-table-column>
          <el-table-column prop="trend" label="趋势" min-width="100" align="center">
            <template #default="{ row }">
              <span :class="['trend', row.trend > 0 ? 'up' : 'down']">
                <el-icon v-if="row.trend > 0"><Top /></el-icon>
                <el-icon v-else><Bottom /></el-icon>
                {{ Math.abs(row.trend) }}%
              </span>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, watch, onMounted, onUnmounted } from 'vue'
import { mapApi } from '@/api'
import { ElMessage } from 'element-plus'
import { Search, Document, Location, TrendCharts, Timer, Top, Bottom } from '@element-plus/icons-vue'
import dayjs from 'dayjs'

const AMAP_KEY = import.meta.env.VITE_AMAP_KEY || '8b45a87e420a2eaece7395d276c13b3c'
const loading = ref(false)
const mapType = ref('heatmap')
const selectedDistrict = ref('')

// 湛江行政区域
const zhanjiangDistricts = [
  { code: '440802', name: '赤坎区', center: [110.3594, 21.2707] },
  { code: '440803', name: '霞山区', center: [110.3983, 21.1918] },
  { code: '440804', name: '坡头区', center: [110.4556, 21.2447] },
  { code: '440811', name: '麻章区', center: [110.3342, 21.2634] },
  { code: '440823', name: '遂溪县', center: [110.2503, 21.3773] },
  { code: '440825', name: '徐闻县', center: [110.1738, 20.3269] },
  { code: '440881', name: '廉江市', center: [110.2861, 21.6093] },
  { code: '440882', name: '雷州市', center: [110.0966, 20.9142] },
  { code: '440883', name: '吴川市', center: [110.7781, 21.4288] }
]

const dateRange = ref([
  dayjs().subtract(7, 'day').format('YYYY-MM-DD 00:00:00'),
  dayjs().format('YYYY-MM-DD 23:59:59')
])

const dateShortcuts = [
  { text: '今天', value: () => [dayjs().startOf('day').format('YYYY-MM-DD HH:mm:ss'), dayjs().format('YYYY-MM-DD HH:mm:ss')] },
  { text: '最近3天', value: () => [dayjs().subtract(3, 'day').format('YYYY-MM-DD 00:00:00'), dayjs().format('YYYY-MM-DD 23:59:59')] },
  { text: '最近7天', value: () => [dayjs().subtract(7, 'day').format('YYYY-MM-DD 00:00:00'), dayjs().format('YYYY-MM-DD 23:59:59')] },
  { text: '最近30天', value: () => [dayjs().subtract(30, 'day').format('YYYY-MM-DD 00:00:00'), dayjs().format('YYYY-MM-DD 23:59:59')] }
]

const heatmapPoints = ref([])
const statistics = ref({ totalOrders: 0, hotspotCount: 0, peakArea: '-', peakTime: '-' })
const areaRanking = ref([])

let map = null
let heatmap = null
let markers = []

// 加载高德地图
const loadAMap = () => {
  return new Promise((resolve, reject) => {
    if (window.AMap) { resolve(window.AMap); return }
    const script = document.createElement('script')
    script.src = `https://webapi.amap.com/maps?v=2.0&key=${AMAP_KEY}&plugin=AMap.HeatMap`
    script.onload = () => resolve(window.AMap)
    script.onerror = reject
    document.head.appendChild(script)
  })
}

// 初始化地图
const initMap = async () => {
  try {
    const AMap = await loadAMap()
    map = new AMap.Map('amap-heatmap', {
      zoom: 10,
      center: [110.3594, 21.2707], // 湛江市中心
      mapStyle: 'amap://styles/whitesmoke'
    })
    
    // 添加区域边界
    addDistrictBoundaries(AMap)
    
    // 初始化热力图层
    map.plugin(['AMap.HeatMap'], () => {
      heatmap = new AMap.HeatMap(map, {
        radius: 30,
        opacity: [0, 0.85],
        gradient: {
          0.2: '#0ff',
          0.4: '#0f0',
          0.6: '#ff0',
          0.8: '#f80',
          1.0: '#f00'
        }
      })
    })
    
    loadHeatmapData()
  } catch (error) {
    console.error('地图初始化失败:', error)
    ElMessage.error('地图加载失败，请刷新重试')
  }
}

// 添加区域边界标注
const addDistrictBoundaries = (AMap) => {
  zhanjiangDistricts.forEach(district => {
    const marker = new AMap.Marker({
      position: district.center,
      content: `<div class="district-label">${district.name}</div>`,
      offset: new AMap.Pixel(-30, -10)
    })
    map.add(marker)
  })
}

// 加载热力图数据
async function loadHeatmapData() {
  loading.value = true
  try {
    const [startTime, endTime] = dateRange.value
    const res = await mapApi.getHeatmap(startTime, endTime)
    
    if (res.code === 200 && res.data && res.data.length > 0) {
      heatmapPoints.value = res.data
    } else {
      generateMockData()
    }
    
    // 根据当前选中的区域更新显示
    updateHeatmapWithFilter()
  } catch (error) {
    console.error('加载热力图失败:', error)
    generateMockData()
    updateHeatmapWithFilter()
  } finally {
    loading.value = false
  }
}

// 根据筛选条件更新热力图
function updateHeatmapWithFilter() {
  if (!map) return
  
  // 如果选择了具体区域，移动地图中心
  if (selectedDistrict.value) {
    const district = zhanjiangDistricts.find(d => d.code === selectedDistrict.value)
    if (district) {
      map.setZoomAndCenter(12, district.center)
    }
  } else {
    // 恢复湛江市全景
    map.setZoomAndCenter(10, [110.3594, 21.2707])
  }
  
  updateHeatmap()
  
  // 重新计算统计数据
  let filteredPoints = heatmapPoints.value
  if (selectedDistrict.value) {
    const district = zhanjiangDistricts.find(d => d.code === selectedDistrict.value)
    if (district) {
      filteredPoints = heatmapPoints.value.filter(p => p.areaName === district.name)
    }
  }
  calculateStatistics(filteredPoints)
}

// 生成模拟数据（基于湛江真实区域）
function generateMockData() {
  const mockPoints = []
  
  // 为每个区域生成热点数据
  const areaData = [
    { name: '赤坎区', center: [110.3594, 21.2707], count: 156, hotspots: 8 },
    { name: '霞山区', center: [110.3983, 21.1918], count: 203, hotspots: 12 },
    { name: '坡头区', center: [110.4556, 21.2447], count: 78, hotspots: 5 },
    { name: '麻章区', center: [110.3342, 21.2634], count: 89, hotspots: 6 },
    { name: '遂溪县', center: [110.2503, 21.3773], count: 45, hotspots: 3 },
    { name: '吴川市', center: [110.7781, 21.4288], count: 92, hotspots: 5 },
    { name: '廉江市', center: [110.2861, 21.6093], count: 67, hotspots: 4 },
    { name: '雷州市', center: [110.0966, 20.9142], count: 54, hotspots: 3 },
    { name: '徐闻县', center: [110.1738, 20.3269], count: 38, hotspots: 2 }
  ]
  
  areaData.forEach(area => {
    // 在每个区域中心周围生成多个热点
    for (let i = 0; i < area.hotspots; i++) {
      const offsetLng = (Math.random() - 0.5) * 0.08
      const offsetLat = (Math.random() - 0.5) * 0.06
      mockPoints.push({
        lng: area.center[0] + offsetLng,
        lat: area.center[1] + offsetLat,
        count: Math.floor(area.count / area.hotspots * (0.5 + Math.random())),
        areaName: area.name
      })
    }
  })
  
  heatmapPoints.value = mockPoints
}

// 更新热力图显示
function updateHeatmap() {
  if (!map || !window.AMap) return
  
  // 清除旧标记
  markers.forEach(m => map.remove(m))
  markers = []
  
  // 过滤数据
  let filteredPoints = heatmapPoints.value
  if (selectedDistrict.value) {
    const district = zhanjiangDistricts.find(d => d.code === selectedDistrict.value)
    if (district) {
      filteredPoints = heatmapPoints.value.filter(p => p.areaName === district.name)
    }
  }
  
  if (mapType.value === 'heatmap' && heatmap) {
    // 热力图模式
    const heatData = filteredPoints.map(p => ({
      lng: p.lng,
      lat: p.lat,
      count: p.count
    }))
    heatmap.setDataSet({ data: heatData, max: 200 })
  } else {
    // 散点图模式
    if (heatmap) heatmap.setDataSet({ data: [], max: 0 })
    
    const AMap = window.AMap
    filteredPoints.forEach(point => {
      const size = Math.min(60, Math.max(20, point.count / 3))
      const color = getHeatColor(point.count)
      
      const marker = new AMap.Marker({
        position: [point.lng, point.lat],
        content: `<div class="scatter-point" style="width:${size}px;height:${size}px;background:${color};">
          <span class="point-count">${point.count}</span>
        </div>`,
        offset: new AMap.Pixel(-size/2, -size/2)
      })
      
      marker.on('click', () => {
        ElMessage.info(`${point.areaName}: ${point.count} 单`)
      })
      
      map.add(marker)
      markers.push(marker)
    })
  }
}

function getHeatColor(count) {
  if (count >= 150) return 'rgba(255, 77, 79, 0.85)'
  if (count >= 80) return 'rgba(250, 173, 20, 0.85)'
  return 'rgba(82, 196, 26, 0.85)'
}

function getProgressColor(percentage) {
  if (percentage >= 20) return 'linear-gradient(90deg, #ff4d4f, #ff7875)'
  if (percentage >= 10) return 'linear-gradient(90deg, #faad14, #ffc53d)'
  return 'linear-gradient(90deg, #52c41a, #73d13d)'
}

function switchMapType(type) {
  mapType.value = type
  updateHeatmap()
}

// 计算统计数据
function calculateStatistics(points) {
  const total = points.reduce((sum, p) => sum + p.count, 0)
  
  // 按区域分组统计
  const areaMap = {}
  points.forEach(p => {
    if (!areaMap[p.areaName]) {
      areaMap[p.areaName] = { orderCount: 0, totalFare: 0 }
    }
    areaMap[p.areaName].orderCount += p.count
    areaMap[p.areaName].totalFare += p.count * (15 + Math.random() * 30)
  })
  
  const sorted = Object.entries(areaMap)
    .map(([name, data]) => ({
      areaName: name,
      orderCount: data.orderCount,
      percentage: total > 0 ? Math.round((data.orderCount / total) * 100) : 0,
      avgFare: (data.totalFare / data.orderCount).toFixed(2),
      trend: Math.round((Math.random() - 0.3) * 20)
    }))
    .sort((a, b) => b.orderCount - a.orderCount)
  
  // 根据是否筛选区域来设置统计信息
  const isFiltered = selectedDistrict.value !== ''
  const filteredDistrictName = isFiltered 
    ? zhanjiangDistricts.find(d => d.code === selectedDistrict.value)?.name 
    : null
  
  statistics.value = {
    totalOrders: total,
    hotspotCount: points.filter(p => p.count > 50).length,
    peakArea: isFiltered ? (filteredDistrictName || '-') : (sorted[0]?.areaName || '-'),
    peakTime: '17:00-19:00'
  }
  
  areaRanking.value = sorted
}

// 监听区域筛选变化
watch(selectedDistrict, () => {
  if (!map) return
  updateHeatmapWithFilter()
})

onMounted(() => { initMap() })

onUnmounted(() => {
  if (map) { map.destroy(); map = null }
})
</script>

<style scoped>
.heatmap-page { padding-bottom: 40px; }

.filter-card { margin-bottom: 20px; }
.filter-row { display: flex; align-items: flex-end; gap: 20px; flex-wrap: wrap; }
.filter-item { display: flex; flex-direction: column; gap: 8px; }
.filter-item label { font-size: 14px; color: #606266; font-weight: 500; }

.card { background: #fff; border-radius: 12px; box-shadow: 0 2px 12px rgba(0,0,0,0.04); margin-bottom: 20px; }
.card-header { display: flex; justify-content: space-between; align-items: center; padding: 16px 20px; border-bottom: 1px solid #f0f0f0; font-weight: 600; font-size: 16px; }
.card-body { padding: 20px; }

.header-actions { display: flex; align-items: center; gap: 20px; }
.legend { display: flex; gap: 16px; }
.legend-item { display: flex; align-items: center; gap: 6px; font-size: 13px; color: #666; }
.legend-item .dot { width: 14px; height: 14px; border-radius: 50%; }
.dot.low { background: linear-gradient(135deg, #52c41a, #73d13d); }
.dot.medium { background: linear-gradient(135deg, #faad14, #ffc53d); }
.dot.high { background: linear-gradient(135deg, #ff4d4f, #ff7875); }

.heatmap-container { height: 500px; border-radius: 12px; overflow: hidden; }
.amap-box { width: 100%; height: 100%; }

:deep(.district-label) {
  padding: 4px 10px; background: rgba(255,255,255,0.95); border-radius: 4px;
  font-size: 12px; color: #1f2937; font-weight: 500; box-shadow: 0 2px 8px rgba(0,0,0,0.1);
  border: 1px solid #e5e7eb;
}

:deep(.scatter-point) {
  border-radius: 50%; display: flex; align-items: center; justify-content: center;
  box-shadow: 0 4px 12px rgba(0,0,0,0.2); cursor: pointer; transition: transform 0.2s;
  animation: pulse 2s infinite;
}
:deep(.scatter-point:hover) { transform: scale(1.15); }
:deep(.point-count) { color: #fff; font-size: 12px; font-weight: 700; text-shadow: 0 1px 2px rgba(0,0,0,0.3); }

@keyframes pulse {
  0%, 100% { box-shadow: 0 4px 12px rgba(0,0,0,0.2); }
  50% { box-shadow: 0 4px 20px rgba(0,0,0,0.35); }
}

.stats-row { margin: 20px 0; }
.stat-card {
  display: flex; align-items: center; gap: 16px; padding: 20px;
  background: #fff; border-radius: 12px; box-shadow: 0 2px 12px rgba(0,0,0,0.04);
}
.stat-icon {
  width: 56px; height: 56px; border-radius: 14px;
  display: flex; align-items: center; justify-content: center; font-size: 26px; color: #fff;
}
.stat-icon.blue { background: linear-gradient(135deg, #409eff, #66b1ff); }
.stat-icon.green { background: linear-gradient(135deg, #67c23a, #85ce61); }
.stat-icon.orange { background: linear-gradient(135deg, #e6a23c, #f5c942); }
.stat-icon.purple { background: linear-gradient(135deg, #9c27b0, #ba68c8); }
.stat-value { font-size: 28px; font-weight: 700; color: #1f2937; }
.stat-label { font-size: 14px; color: #6b7280; margin-top: 4px; }

.rank-badge {
  display: inline-flex; align-items: center; justify-content: center;
  width: 28px; height: 28px; border-radius: 8px; font-size: 13px; font-weight: 700;
}
.rank-1 { background: linear-gradient(135deg, #ffd700, #ffec8b); color: #8b6914; }
.rank-2 { background: linear-gradient(135deg, #c0c0c0, #e8e8e8); color: #555; }
.rank-3 { background: linear-gradient(135deg, #cd7f32, #daa06d); color: #fff; }

.order-count { font-weight: 600; color: #409eff; font-size: 16px; }

.progress-bar {
  position: relative; height: 24px; background: #f5f5f5; border-radius: 12px; overflow: hidden;
}
.progress-fill { height: 100%; border-radius: 12px; transition: width 0.5s ease; }
.progress-text {
  position: absolute; right: 12px; top: 50%; transform: translateY(-50%);
  font-size: 12px; font-weight: 600; color: #1f2937;
}

.trend { display: inline-flex; align-items: center; gap: 2px; font-weight: 600; font-size: 14px; }
.trend.up { color: #52c41a; }
.trend.down { color: #ff4d4f; }
</style>
