<template>
  <div class="page-container stats-page">
    <div class="page-header">
      <h1>数据统计</h1>
      <p class="subtitle">查看订单、营收等数据报表</p>
    </div>
    
    <div class="card">
      <div class="card-body">
        <el-tabs v-model="activeTab">
        <el-tab-pane label="日统计" name="daily">
          <div class="filter-bar">
            <el-date-picker
              v-model="dailyRange"
              type="daterange"
              range-separator="至"
              start-placeholder="开始日期"
              end-placeholder="结束日期"
              value-format="YYYY-MM-DD"
              @change="loadDailyData"
            />
          </div>
          <div ref="dailyChartRef" class="chart-container"></div>
        </el-tab-pane>
        
        <el-tab-pane label="月统计" name="monthly">
          <div class="filter-bar">
            <el-date-picker
              v-model="selectedYear"
              type="year"
              placeholder="选择年份"
              value-format="YYYY"
              @change="loadMonthlyData"
            />
          </div>
          <div ref="monthlyChartRef" class="chart-container"></div>
        </el-tab-pane>
        
        <el-tab-pane label="区域统计" name="district">
          <div class="filter-bar">
            <el-date-picker
              v-model="districtRange"
              type="daterange"
              range-separator="至"
              start-placeholder="开始日期"
              end-placeholder="结束日期"
              value-format="YYYY-MM-DD"
              @change="loadDistrictData"
            />
          </div>
          <el-row :gutter="20">
            <el-col :span="12">
              <div ref="districtChartRef" class="chart-container"></div>
            </el-col>
            <el-col :span="12">
              <el-table :data="districtData" stripe max-height="350" style="width: 100%">
                <el-table-column prop="districtName" label="区域" min-width="100" show-overflow-tooltip />
                <el-table-column prop="orderCount" label="订单数" min-width="90" align="center" />
                <el-table-column prop="totalFare" label="总营收" min-width="100" align="right">
                  <template #default="{ row }">¥{{ row.totalFare }}</template>
                </el-table-column>
                <el-table-column prop="avgFare" label="平均费用" min-width="100" align="right">
                  <template #default="{ row }">¥{{ row.avgFare }}</template>
                </el-table-column>
              </el-table>
            </el-col>
          </el-row>
        </el-tab-pane>
      </el-tabs>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, watch, nextTick } from 'vue'
import * as echarts from 'echarts'
import dayjs from 'dayjs'
import { statisticsApi } from '@/api'

const activeTab = ref('daily')
const dailyRange = ref([dayjs().subtract(6, 'day').format('YYYY-MM-DD'), dayjs().format('YYYY-MM-DD')])
const selectedYear = ref(dayjs().format('YYYY'))
const districtRange = ref([dayjs().subtract(29, 'day').format('YYYY-MM-DD'), dayjs().format('YYYY-MM-DD')])
const districtData = ref([])

const dailyChartRef = ref()
const monthlyChartRef = ref()
const districtChartRef = ref()

let dailyChart, monthlyChart, districtChart

onMounted(() => {
  loadDailyData()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  dailyChart?.dispose()
  monthlyChart?.dispose()
  districtChart?.dispose()
})

watch(activeTab, async (val) => {
  await nextTick()
  if (val === 'daily') loadDailyData()
  else if (val === 'monthly') loadMonthlyData()
  else if (val === 'district') loadDistrictData()
})

async function loadDailyData() {
  if (!dailyRange.value || dailyRange.value.length !== 2) return
  
  try {
    const res = await statisticsApi.getDaily(dailyRange.value[0], dailyRange.value[1])
    const data = res.data || []
    
    await nextTick()
    if (!dailyChart) {
      dailyChart = echarts.init(dailyChartRef.value)
    }
    
    dailyChart.setOption({
      tooltip: { trigger: 'axis' },
      legend: { data: ['订单量', '完成订单', '营收'] },
      xAxis: { type: 'category', data: data.map(d => d.date) },
      yAxis: [
        { type: 'value', name: '订单量' },
        { type: 'value', name: '营收(元)' }
      ],
      series: [
        { name: '订单量', type: 'bar', data: data.map(d => d.orderCount), itemStyle: { color: '#409EFF' } },
        { name: '完成订单', type: 'bar', data: data.map(d => d.completedCount), itemStyle: { color: '#67C23A' } },
        { name: '营收', type: 'line', yAxisIndex: 1, data: data.map(d => d.revenue), itemStyle: { color: '#E6A23C' } }
      ]
    })
  } catch (error) {
    console.error('加载日统计失败:', error)
  }
}

async function loadMonthlyData() {
  if (!selectedYear.value) return
  
  try {
    const res = await statisticsApi.getMonthly(parseInt(selectedYear.value))
    const data = res.data || []
    
    await nextTick()
    if (!monthlyChart) {
      monthlyChart = echarts.init(monthlyChartRef.value)
    }
    
    monthlyChart.setOption({
      tooltip: { trigger: 'axis' },
      legend: { data: ['订单量', '完成订单', '营收'] },
      xAxis: { type: 'category', data: data.map(d => d.month) },
      yAxis: [
        { type: 'value', name: '订单量' },
        { type: 'value', name: '营收(元)' }
      ],
      series: [
        { name: '订单量', type: 'bar', data: data.map(d => d.orderCount), itemStyle: { color: '#409EFF' } },
        { name: '完成订单', type: 'bar', data: data.map(d => d.completedCount), itemStyle: { color: '#67C23A' } },
        { name: '营收', type: 'line', yAxisIndex: 1, data: data.map(d => d.revenue), itemStyle: { color: '#E6A23C' } }
      ]
    })
  } catch (error) {
    console.error('加载月统计失败:', error)
  }
}

async function loadDistrictData() {
  if (!districtRange.value || districtRange.value.length !== 2) return
  
  try {
    const res = await statisticsApi.getDistrict(districtRange.value[0], districtRange.value[1])
    districtData.value = res.data || []
    
    await nextTick()
    if (!districtChart) {
      districtChart = echarts.init(districtChartRef.value)
    }
    
    districtChart.setOption({
      tooltip: { trigger: 'item' },
      series: [{
        type: 'pie',
        radius: ['30%', '70%'],
        data: districtData.value.map(d => ({
          name: d.districtName || '未知',
          value: d.orderCount
        })),
        label: { formatter: '{b}: {c}单' }
      }]
    })
  } catch (error) {
    console.error('加载区域统计失败:', error)
  }
}

function handleResize() {
  dailyChart?.resize()
  monthlyChart?.resize()
  districtChart?.resize()
}
</script>

<style scoped lang="scss">
.filter-bar {
  margin-bottom: 20px;
}

.chart-container {
  height: 350px;
}
</style>
