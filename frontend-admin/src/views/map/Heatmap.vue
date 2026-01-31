<template>
  <div class="page-container heatmap-page">
    <div class="page-header">
      <h1>订单热力图</h1>
      <p class="subtitle">湛江市订单分布热力分析</p>
    </div>

    <!-- 热力图展示 -->
    <div class="card">
      <div class="card-header">
        <span>热力分布图</span>
        <div class="legend">
          <span class="legend-item"><i class="dot low"></i>低密度</span>
          <span class="legend-item"><i class="dot medium"></i>中密度</span>
          <span class="legend-item"><i class="dot high"></i>高密度</span>
        </div>
      </div>
      <div class="card-body">
        <div class="heatmap-container" v-loading="loading">
          <!-- 模拟地图背景 -->
          <div class="map-background">
            <div class="map-title">湛江市订单热力分布</div>
            <div class="map-center">中心: 110.3594°E, 21.2707°N</div>
            
            <!-- 热力点 -->
            <div 
              v-for="(point, index) in heatmapPoints" 
              :key="index"
              class="heat-point"
              :class="getHeatLevel(point.count)"
              :style="getPointStyle(point)"
              @click="showPointDetail(point)"
            >
              <div class="heat-bubble">
                <span class="count">{{ point.count }}</span>
              </div>
              <div class="heat-tooltip">
                <div class="tooltip-title">{{ point.areaName || '区域' }}</div>
                <div class="tooltip-info">订单数: {{ point.count }}</div>
                <div class="tooltip-coord">{{ point.lng.toFixed(4) }}, {{ point.lat.toFixed(4) }}</div>
              </div>
            </div>

            <!-- 区域标注 -->
            <div class="district-labels">
              <div class="district-label" style="left: 35%; top: 30%;">赤坎区</div>
              <div class="district-label" style="left: 55%; top: 45%;">霞山区</div>
              <div class="district-label" style="left: 25%; top: 60%;">麻章区</div>
              <div class="district-label" style="left: 70%; top: 25%;">坡头区</div>
              <div class="district-label" style="left: 15%; top: 40%;">遂溪县</div>
              <div class="district-label" style="left: 80%; top: 55%;">吴川市</div>
            </div>

            <!-- 重点区域标记 -->
            <div class="poi-markers">
              <div class="poi-marker station" style="left: 40%; top: 35%;" title="湛江站">
                <el-icon><Place /></el-icon>
                <span>湛江站</span>
              </div>
              <div class="poi-marker airport" style="left: 30%; top: 55%;" title="湛江机场">
                <el-icon><Place /></el-icon>
                <span>机场</span>
              </div>
              <div class="poi-marker port" style="left: 60%; top: 50%;" title="湛江港">
                <el-icon><Place /></el-icon>
                <span>湛江港</span>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 统计数据 -->
    <el-row :gutter="20" class="stats-row">
      <el-col :span="6">
        <div class="stat-card">
          <div class="stat-icon blue">
            <el-icon><Document /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ statistics.totalOrders }}</div>
            <div class="stat-label">总订单数</div>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card">
          <div class="stat-icon green">
            <el-icon><Location /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ statistics.hotspotCount }}</div>
            <div class="stat-label">热点区域</div>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card">
          <div class="stat-icon orange">
            <el-icon><TrendCharts /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ statistics.peakArea }}</div>
            <div class="stat-label">最热区域</div>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card">
          <div class="stat-icon purple">
            <el-icon><Timer /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ statistics.peakTime }}</div>
            <div class="stat-label">高峰时段</div>
          </div>
        </div>
      </el-col>
    </el-row>

    <!-- 区域排名 -->
    <div class="card">
      <div class="card-header">
        <span>区域订单排名</span>
      </div>
      <div class="card-body">
        <el-table :data="areaRanking" stripe>
          <el-table-column type="index" label="排名" width="80" align="center">
            <template #default="{ $index }">
              <span :class="['rank-badge', `rank-${$index + 1}`]">{{ $index + 1 }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="areaName" label="区域名称" min-width="150" />
          <el-table-column prop="orderCount" label="订单数量" min-width="120" align="center">
            <template #default="{ row }">
              <span class="order-count">{{ row.orderCount }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="percentage" label="占比" min-width="150">
            <template #default="{ row }">
              <div class="progress-bar">
                <div class="progress-fill" :style="{ width: row.percentage + '%' }"></div>
                <span class="progress-text">{{ row.percentage }}%</span>
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="trend" label="趋势" min-width="100" align="center">
            <template #default="{ row }">
              <span :class="['trend', row.trend > 0 ? 'up' : 'down']">
                {{ row.trend > 0 ? '↑' : '↓' }} {{ Math.abs(row.trend) }}%
              </span>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { mapApi } from '@/api'
import { ElMessage } from 'element-plus'
import dayjs from 'dayjs'

const loading = ref(false)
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
const statistics = ref({
  totalOrders: 0,
  hotspotCount: 0,
  peakArea: '-',
  peakTime: '-'
})
const areaRanking = ref([])

onMounted(() => {
  loadHeatmapData()
})

async function loadHeatmapData() {
  loading.value = true
  try {
    const [startTime, endTime] = dateRange.value
    const res = await mapApi.getHeatmap(startTime, endTime)
    
    if (res.code === 200 && res.data) {
      heatmapPoints.value = res.data
      calculateStatistics(res.data)
    } else {
      // 使用模拟数据
      generateMockData()
    }
  } catch (error) {
    console.error('加载热力图失败:', error)
    generateMockData()
  } finally {
    loading.value = false
  }
}

function generateMockData() {
  // 模拟湛江各区域热力数据
  const mockPoints = [
    { lng: 110.3594, lat: 21.2707, count: 156, areaName: '赤坎区中心' },
    { lng: 110.3916, lat: 21.1968, count: 203, areaName: '霞山区商业街' },
    { lng: 110.3340, lat: 21.2630, count: 89, areaName: '湛江站' },
    { lng: 110.3100, lat: 21.1500, count: 67, areaName: '湛江机场' },
    { lng: 110.4200, lat: 21.2100, count: 124, areaName: '湛江港' },
    { lng: 110.3800, lat: 21.2900, count: 78, areaName: '坡头区' },
    { lng: 110.2800, lat: 21.2400, count: 45, areaName: '遂溪县城' },
    { lng: 110.4500, lat: 21.1800, count: 92, areaName: '吴川市区' },
    { lng: 110.3650, lat: 21.2500, count: 112, areaName: '万达广场' },
    { lng: 110.3450, lat: 21.2200, count: 98, areaName: '海滨公园' }
  ]
  
  heatmapPoints.value = mockPoints
  calculateStatistics(mockPoints)
}

function calculateStatistics(points) {
  const total = points.reduce((sum, p) => sum + p.count, 0)
  const sorted = [...points].sort((a, b) => b.count - a.count)
  
  statistics.value = {
    totalOrders: total,
    hotspotCount: points.filter(p => p.count > 50).length,
    peakArea: sorted[0]?.areaName || '-',
    peakTime: '17:00-19:00'
  }
  
  // 计算区域排名
  areaRanking.value = sorted.slice(0, 8).map((p, index) => ({
    areaName: p.areaName,
    orderCount: p.count,
    percentage: Math.round((p.count / total) * 100),
    trend: Math.round((Math.random() - 0.3) * 20)
  }))
}

function getHeatLevel(count) {
  if (count >= 150) return 'high'
  if (count >= 80) return 'medium'
  return 'low'
}

function getPointStyle(point) {
  // 将经纬度转换为相对位置
  const lngRange = [110.25, 110.50]
  const latRange = [21.10, 21.35]
  
  const left = ((point.lng - lngRange[0]) / (lngRange[1] - lngRange[0])) * 100
  const top = ((latRange[1] - point.lat) / (latRange[1] - latRange[0])) * 100
  
  return {
    left: `${Math.min(90, Math.max(10, left))}%`,
    top: `${Math.min(85, Math.max(15, top))}%`
  }
}

function showPointDetail(point) {
  ElMessage.info(`${point.areaName}: ${point.count} 单`)
}
</script>

<style scoped>
.heatmap-page {
  padding-bottom: 40px;
}

.filter-card {
  margin-bottom: 20px;
}

.filter-row {
  display: flex;
  align-items: flex-end;
  gap: 20px;
}

.filter-item {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.filter-item label {
  font-size: 14px;
  color: #606266;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 20px;
  border-bottom: 1px solid #ebeef5;
  font-weight: 600;
}

.card-body {
  padding: 20px;
}

.legend {
  display: flex;
  gap: 20px;
}

.legend-item {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
  color: #666;
}

.legend-item .dot {
  width: 12px;
  height: 12px;
  border-radius: 50%;
}

.dot.low { background: #67c23a; }
.dot.medium { background: #e6a23c; }
.dot.high { background: #f56c6c; }

.heatmap-container {
  height: 500px;
  background: #f5f7fa;
  border-radius: 12px;
  overflow: hidden;
}

.map-background {
  position: relative;
  width: 100%;
  height: 100%;
  background: linear-gradient(135deg, #e8f4f8 0%, #d4e8ed 100%);
}

.map-title {
  position: absolute;
  top: 20px;
  left: 20px;
  font-size: 18px;
  font-weight: 600;
  color: #303133;
}

.map-center {
  position: absolute;
  top: 45px;
  left: 20px;
  font-size: 12px;
  color: #909399;
}

.heat-point {
  position: absolute;
  cursor: pointer;
  transform: translate(-50%, -50%);
  z-index: 10;
}

.heat-bubble {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
  font-weight: 600;
  color: #fff;
  transition: transform 0.2s;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.heat-point:hover .heat-bubble {
  transform: scale(1.2);
}

.heat-point.low .heat-bubble {
  background: radial-gradient(circle, #67c23a 0%, #85ce61 100%);
}

.heat-point.medium .heat-bubble {
  background: radial-gradient(circle, #e6a23c 0%, #f5c942 100%);
  width: 50px;
  height: 50px;
}

.heat-point.high .heat-bubble {
  background: radial-gradient(circle, #f56c6c 0%, #ff8585 100%);
  width: 60px;
  height: 60px;
  animation: pulse 2s infinite;
}

@keyframes pulse {
  0% { box-shadow: 0 0 0 0 rgba(245, 108, 108, 0.4); }
  70% { box-shadow: 0 0 0 15px rgba(245, 108, 108, 0); }
  100% { box-shadow: 0 0 0 0 rgba(245, 108, 108, 0); }
}

.heat-tooltip {
  position: absolute;
  bottom: 100%;
  left: 50%;
  transform: translateX(-50%);
  background: rgba(0, 0, 0, 0.8);
  color: #fff;
  padding: 10px 14px;
  border-radius: 8px;
  font-size: 12px;
  white-space: nowrap;
  opacity: 0;
  visibility: hidden;
  transition: all 0.2s;
  margin-bottom: 8px;
}

.heat-point:hover .heat-tooltip {
  opacity: 1;
  visibility: visible;
}

.tooltip-title {
  font-weight: 600;
  margin-bottom: 4px;
}

.tooltip-info {
  color: #67c23a;
}

.tooltip-coord {
  color: #909399;
  font-size: 11px;
  margin-top: 4px;
}

.district-labels {
  position: absolute;
  inset: 0;
  pointer-events: none;
}

.district-label {
  position: absolute;
  font-size: 14px;
  color: #606266;
  font-weight: 500;
  opacity: 0.6;
}

.poi-markers .poi-marker {
  position: absolute;
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  color: #409eff;
  background: rgba(255, 255, 255, 0.9);
  padding: 4px 8px;
  border-radius: 4px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.poi-marker.station { color: #e6a23c; }
.poi-marker.airport { color: #409eff; }
.poi-marker.port { color: #67c23a; }

.stats-row {
  margin: 20px 0;
}

.stat-card {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 20px;
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
}

.stat-icon {
  width: 50px;
  height: 50px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  color: #fff;
}

.stat-icon.blue { background: linear-gradient(135deg, #409eff, #66b1ff); }
.stat-icon.green { background: linear-gradient(135deg, #67c23a, #85ce61); }
.stat-icon.orange { background: linear-gradient(135deg, #e6a23c, #f5c942); }
.stat-icon.purple { background: linear-gradient(135deg, #9c27b0, #ba68c8); }

.stat-value {
  font-size: 24px;
  font-weight: 700;
  color: #303133;
}

.stat-label {
  font-size: 13px;
  color: #909399;
}

.rank-badge {
  display: inline-block;
  width: 24px;
  height: 24px;
  line-height: 24px;
  text-align: center;
  border-radius: 6px;
  font-size: 12px;
  font-weight: 600;
}

.rank-1 { background: linear-gradient(135deg, #ffd700, #ffec8b); color: #8b6914; }
.rank-2 { background: linear-gradient(135deg, #c0c0c0, #e8e8e8); color: #666; }
.rank-3 { background: linear-gradient(135deg, #cd7f32, #daa06d); color: #fff; }

.order-count {
  font-weight: 600;
  color: #409eff;
}

.progress-bar {
  position: relative;
  height: 20px;
  background: #f0f2f5;
  border-radius: 10px;
  overflow: hidden;
}

.progress-fill {
  height: 100%;
  background: linear-gradient(90deg, #409eff, #66b1ff);
  border-radius: 10px;
  transition: width 0.3s;
}

.progress-text {
  position: absolute;
  right: 10px;
  top: 50%;
  transform: translateY(-50%);
  font-size: 12px;
  font-weight: 500;
  color: #606266;
}

.trend {
  font-weight: 600;
}

.trend.up { color: #67c23a; }
.trend.down { color: #f56c6c; }
</style>
