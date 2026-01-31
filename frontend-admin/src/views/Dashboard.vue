<template>
  <div class="page-container dashboard">
    <div class="page-header">
      <h1>控制台</h1>
      <p class="subtitle">实时监控出租车运营数据</p>
    </div>

    <!-- Stats Grid -->
    <div class="stats-grid">
      <div class="stat-card">
        <div class="stat-icon primary">
          <el-icon><DataLine /></el-icon>
        </div>
        <div class="stat-content">
          <div class="stat-value">{{ dashboard.todayOrders || 156 }}</div>
          <div class="stat-label">今日订单</div>
        </div>
        <div class="stat-trend up">
          <span>+12%</span>
        </div>
      </div>
      
      <div class="stat-card">
        <div class="stat-icon success">
          <el-icon><Money /></el-icon>
        </div>
        <div class="stat-content">
          <div class="stat-value">¥{{ dashboard.todayRevenue || '4,892' }}</div>
          <div class="stat-label">今日收入</div>
        </div>
        <div class="stat-trend up">
          <span>+8%</span>
        </div>
      </div>
      
      <div class="stat-card">
        <div class="stat-icon info">
          <el-icon><Van /></el-icon>
        </div>
        <div class="stat-content">
          <div class="stat-value">{{ dashboard.onlineDrivers || 23 }}</div>
          <div class="stat-label">在线司机</div>
        </div>
        <div class="stat-badge">
          <span class="pulse"></span>
          实时
        </div>
      </div>
      
      <div class="stat-card">
        <div class="stat-icon warning">
          <el-icon><Clock /></el-icon>
        </div>
        <div class="stat-content">
          <div class="stat-value">{{ dashboard.pendingOrders || 8 }}</div>
          <div class="stat-label">待处理订单</div>
        </div>
        <div class="stat-badge warning">
          需处理
        </div>
      </div>
    </div>

    <!-- Charts Row -->
    <div class="charts-row">
      <div class="chart-container flex-2">
        <div class="chart-header">
          <h3>订单趋势</h3>
          <span class="chart-subtitle">近7天</span>
        </div>
        <div ref="trendChartRef" class="chart" style="height: 320px;"></div>
      </div>
      
      <div class="chart-container flex-1">
        <div class="chart-header">
          <h3>订单状态</h3>
          <span class="chart-subtitle">分布情况</span>
        </div>
        <div ref="statusChartRef" class="chart" style="height: 320px;"></div>
      </div>
    </div>

    <!-- Map & Orders Row -->
    <div class="bottom-row">
      <div class="card map-card">
        <div class="card-header">
          <h3><el-icon><Location /></el-icon> 实时监控</h3>
          <el-button type="primary" size="small" @click="refreshMap">刷新</el-button>
        </div>
        <div class="card-body">
          <div class="mock-map" style="height: 380px;">
            <div class="map-grid"></div>
            
            <div 
              v-for="(driver, index) in onlineDrivers" 
              :key="driver.id"
              class="map-marker driver"
              :style="{ 
                left: `${20 + (index * 18) % 60}%`, 
                top: `${15 + (index * 22) % 55}%` 
              }"
            >
              <el-icon><Van /></el-icon>
            </div>
            
            <div class="map-marker passenger" style="left: 45%; top: 38%;">
              <el-icon><User /></el-icon>
            </div>
            
            <div class="map-label">
              {{ onlineDrivers.length }} 辆车在线
            </div>
          </div>
        </div>
      </div>
      
      <div class="card orders-card">
        <div class="card-header">
          <h3><el-icon><List /></el-icon> 最近订单</h3>
          <el-button type="primary" text size="small" @click="$router.push('/order/list')">
            查看全部
          </el-button>
        </div>
        <div class="card-body orders-list">
          <div v-for="order in recentOrders" :key="order.id" class="order-item">
            <div class="order-info">
              <span class="order-no">#{{ order.orderNo }}</span>
              <span class="order-route">{{ order.startAddress }} → {{ order.endAddress }}</span>
            </div>
            <div class="order-meta">
              <el-tag :type="getStatusType(order.status)" size="small">
                {{ getStatusText(order.status) }}
              </el-tag>
              <span class="order-price">¥{{ order.actualFare || order.estimatedFare }}</span>
            </div>
          </div>
          
          <div v-if="recentOrders.length === 0" class="empty-state">
            暂无订单
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import * as echarts from 'echarts'
import { api } from '@/api'
import { DataLine, Money, Van, Clock, Location, User, List } from '@element-plus/icons-vue'

const dashboard = ref({})
const onlineDrivers = ref([])
const recentOrders = ref([])
const trendChartRef = ref(null)
const statusChartRef = ref(null)

let trendChart = null
let statusChart = null

const getStatusText = (status) => {
  const map = {
    PENDING: '待接单',
    ACCEPTED: '已接单',
    ARRIVED: '已到达',
    IN_PROGRESS: '进行中',
    COMPLETED: '已完成',
    CANCELLED: '已取消'
  }
  return map[status] || status
}

const getStatusType = (status) => {
  const map = {
    PENDING: 'warning',
    ACCEPTED: 'primary',
    IN_PROGRESS: 'success',
    COMPLETED: 'info',
    CANCELLED: 'danger'
  }
  return map[status] || 'info'
}

const loadDashboard = async () => {
  try {
    const res = await api.getDashboard()
    dashboard.value = res.data || {}
  } catch (e) {
    dashboard.value = {
      todayOrders: 156,
      todayRevenue: '4,892',
      onlineDrivers: 23,
      pendingOrders: 8
    }
  }
}

const loadOnlineDrivers = async () => {
  try {
    const res = await api.getOnlineDrivers()
    onlineDrivers.value = res.data || []
  } catch (e) {
    onlineDrivers.value = [
      { id: 1, name: '司机1' },
      { id: 2, name: '司机2' },
      { id: 3, name: '司机3' },
      { id: 4, name: '司机4' }
    ]
  }
}

const loadRecentOrders = async () => {
  try {
    const res = await api.getOrderPage({ pageNum: 1, pageSize: 5 })
    recentOrders.value = res.data?.records || []
  } catch (e) {
    recentOrders.value = [
      { id: 1, orderNo: 'ORD001', status: 'IN_PROGRESS', startAddress: '市中心', endAddress: '机场', estimatedFare: 45.00 },
      { id: 2, orderNo: 'ORD002', status: 'PENDING', startAddress: '商场', endAddress: '火车站', estimatedFare: 28.50 },
      { id: 3, orderNo: 'ORD003', status: 'COMPLETED', startAddress: '酒店', endAddress: '海滩', actualFare: 32.00 }
    ]
  }
}

const initTrendChart = () => {
  if (!trendChartRef.value) return
  
  trendChart = echarts.init(trendChartRef.value)
  trendChart.setOption({
    tooltip: {
      trigger: 'axis',
      backgroundColor: 'rgba(255, 255, 255, 0.98)',
      borderColor: '#e2e8f0',
      borderWidth: 1,
      textStyle: { color: '#1e293b', fontSize: 13 },
      padding: [12, 16]
    },
    legend: {
      data: ['订单数', '收入'],
      bottom: 0,
      textStyle: { color: '#64748b' }
    },
    grid: { left: '3%', right: '4%', bottom: '12%', top: '10%', containLabel: true },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: ['周一', '周二', '周三', '周四', '周五', '周六', '周日'],
      axisLine: { lineStyle: { color: '#e2e8f0' } },
      axisLabel: { color: '#64748b', fontSize: 12 },
      axisTick: { show: false }
    },
    yAxis: {
      type: 'value',
      axisLine: { show: false },
      axisTick: { show: false },
      splitLine: { lineStyle: { color: '#f1f5f9', type: 'dashed' } },
      axisLabel: { color: '#64748b', fontSize: 12 }
    },
    series: [
      {
        name: '订单数',
        type: 'line',
        smooth: true,
        symbol: 'circle',
        symbolSize: 8,
        data: [120, 132, 101, 134, 90, 156, 168],
        lineStyle: { width: 3, color: '#6366f1' },
        itemStyle: { color: '#6366f1', borderWidth: 2, borderColor: '#fff' },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(99, 102, 241, 0.25)' },
            { offset: 1, color: 'rgba(99, 102, 241, 0.02)' }
          ])
        }
      },
      {
        name: '收入',
        type: 'line',
        smooth: true,
        symbol: 'circle',
        symbolSize: 8,
        data: [3800, 4200, 3500, 4500, 3200, 4800, 5200],
        lineStyle: { width: 3, color: '#10b981' },
        itemStyle: { color: '#10b981', borderWidth: 2, borderColor: '#fff' },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(16, 185, 129, 0.25)' },
            { offset: 1, color: 'rgba(16, 185, 129, 0.02)' }
          ])
        }
      }
    ]
  })
}

const initStatusChart = () => {
  if (!statusChartRef.value) return
  
  statusChart = echarts.init(statusChartRef.value)
  statusChart.setOption({
    tooltip: {
      trigger: 'item',
      backgroundColor: 'rgba(255, 255, 255, 0.98)',
      borderColor: '#e2e8f0',
      textStyle: { color: '#1e293b' }
    },
    legend: {
      orient: 'vertical',
      right: '5%',
      top: 'center',
      textStyle: { color: '#64748b', fontSize: 12 },
      itemGap: 16
    },
    series: [
      {
        name: '订单状态',
        type: 'pie',
        radius: ['50%', '75%'],
        center: ['35%', '50%'],
        avoidLabelOverlap: false,
        itemStyle: { borderRadius: 6, borderColor: '#fff', borderWidth: 3 },
        label: { show: false },
        emphasis: { label: { show: true, fontWeight: 'bold' } },
        data: [
          { value: 156, name: '已完成', itemStyle: { color: '#94a3b8' } },
          { value: 23, name: '进行中', itemStyle: { color: '#6366f1' } },
          { value: 8, name: '待处理', itemStyle: { color: '#f59e0b' } },
          { value: 5, name: '已取消', itemStyle: { color: '#ef4444' } }
        ]
      }
    ]
  })
}

const refreshMap = () => {
  loadOnlineDrivers()
}

const handleResize = () => {
  trendChart?.resize()
  statusChart?.resize()
}

onMounted(() => {
  loadDashboard()
  loadOnlineDrivers()
  loadRecentOrders()
  
  setTimeout(() => {
    initTrendChart()
    initStatusChart()
  }, 100)
  
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  trendChart?.dispose()
  statusChart?.dispose()
})
</script>

<style lang="scss" scoped>
.dashboard {
  max-width: 1600px;
  margin: 0 auto;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
  margin-bottom: 24px;
  
  @media (max-width: 1200px) {
    grid-template-columns: repeat(2, 1fr);
  }
  
  @media (max-width: 600px) {
    grid-template-columns: 1fr;
  }
}

.stat-card {
  display: flex;
  align-items: flex-start;
  gap: 16px;
  position: relative;
  
  .stat-content {
    flex: 1;
  }
  
  .stat-trend {
    position: absolute;
    top: 24px;
    right: 24px;
    font-size: 13px;
    font-weight: 600;
    padding: 4px 10px;
    border-radius: 20px;
    
    &.up {
      background: rgba(16, 185, 129, 0.1);
      color: #10b981;
    }
    
    &.down {
      background: rgba(239, 68, 68, 0.1);
      color: #ef4444;
    }
  }
  
  .stat-badge {
    position: absolute;
    top: 24px;
    right: 24px;
    font-size: 12px;
    font-weight: 500;
    padding: 4px 10px;
    border-radius: 20px;
    background: rgba(16, 185, 129, 0.1);
    color: #10b981;
    display: flex;
    align-items: center;
    gap: 6px;
    
    .pulse {
      width: 6px;
      height: 6px;
      background: #10b981;
      border-radius: 50%;
      animation: pulse 2s infinite;
    }
    
    &.warning {
      background: rgba(245, 158, 11, 0.1);
      color: #d97706;
    }
  }
}

@keyframes pulse {
  0%, 100% { opacity: 1; transform: scale(1); }
  50% { opacity: 0.5; transform: scale(0.8); }
}

.charts-row {
  display: flex;
  gap: 20px;
  margin-bottom: 24px;
  
  .flex-2 { flex: 2; }
  .flex-1 { flex: 1; }
  
  @media (max-width: 1000px) {
    flex-direction: column;
  }
}

.chart-header {
  display: flex;
  align-items: baseline;
  gap: 12px;
  margin-bottom: 20px;
  
  h3 {
    font-size: 16px;
    font-weight: 600;
    color: var(--gray-800);
  }
  
  .chart-subtitle {
    font-size: 13px;
    color: var(--gray-400);
  }
}

.bottom-row {
  display: grid;
  grid-template-columns: 1.5fr 1fr;
  gap: 20px;
  
  @media (max-width: 1000px) {
    grid-template-columns: 1fr;
  }
}

.orders-list {
  max-height: 380px;
  overflow-y: auto;
}

.order-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 0;
  border-bottom: 1px solid var(--gray-100);
  
  &:last-child {
    border-bottom: none;
  }
  
  .order-info {
    display: flex;
    flex-direction: column;
    gap: 4px;
    
    .order-no {
      font-size: 12px;
      color: var(--gray-400);
      font-family: monospace;
    }
    
    .order-route {
      font-size: 14px;
      color: var(--gray-700);
    }
  }
  
  .order-meta {
    display: flex;
    align-items: center;
    gap: 12px;
    
    .order-price {
      font-weight: 600;
      color: var(--gray-800);
    }
  }
}
</style>
