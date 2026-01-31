<template>
  <div class="page-container order-list-page">
    <div class="page-header">
      <h1>订单管理</h1>
      <p class="subtitle">查询和管理所有订单</p>
    </div>
    
    <div class="filter-bar">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="订单号">
          <el-input v-model="searchForm.orderNo" placeholder="请输入订单号" clearable style="width: 200px" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="全部状态" clearable style="width: 150px">
            <el-option label="待接单" value="PENDING" />
            <el-option label="已接单" value="ACCEPTED" />
            <el-option label="已到达" value="ARRIVED" />
            <el-option label="行程中" value="IN_PROGRESS" />
            <el-option label="已完成" value="COMPLETED" />
            <el-option label="已取消" value="CANCELLED" />
          </el-select>
        </el-form-item>
        <el-form-item label="下单时间">
          <el-date-picker
            v-model="dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            value-format="YYYY-MM-DD HH:mm:ss"
            style="width: 280px"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <div class="card table-card">
      <el-table :data="tableData" v-loading="loading" stripe style="width: 100%">
        <el-table-column prop="orderNo" label="订单号" min-width="160" />
        <el-table-column prop="passengerName" label="乘客" min-width="100" />
        <el-table-column prop="passengerPhone" label="乘客电话" min-width="130" />
        <el-table-column prop="driverName" label="司机" min-width="100">
          <template #default="{ row }">{{ row.driverName || '-' }}</template>
        </el-table-column>
        <el-table-column prop="plateNo" label="车牌号" min-width="100">
          <template #default="{ row }">{{ row.plateNo || '-' }}</template>
        </el-table-column>
        <el-table-column prop="startAddress" label="起点" min-width="180" show-overflow-tooltip />
        <el-table-column prop="endAddress" label="终点" min-width="180" show-overflow-tooltip />
        <el-table-column prop="status" label="状态" min-width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)" size="small">{{ getStatusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="actualFare" label="费用" min-width="90" align="right">
          <template #default="{ row }">
            <span class="fare-text">¥{{ row.actualFare || row.estimatedFare || 0 }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="orderTime" label="下单时间" min-width="160" />
        <el-table-column label="操作" fixed="right" width="140">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleView(row)">查看</el-button>
            <el-button link type="danger" v-if="canCancel(row)" @click="handleCancel(row)">取消</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-container">
        <el-pagination
          v-model:current-page="pagination.pageNum"
          v-model:page-size="pagination.pageSize"
          :total="pagination.total"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="loadData"
          @current-change="loadData"
        />
      </div>
    </div>

    <!-- 详情弹窗 -->
    <el-dialog v-model="detailVisible" title="订单详情" width="700px">
      <el-descriptions :column="2" border v-if="currentOrder">
        <el-descriptions-item label="订单号">{{ currentOrder.orderNo }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getStatusType(currentOrder.status)">{{ getStatusText(currentOrder.status) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="乘客">{{ currentOrder.passengerName }}</el-descriptions-item>
        <el-descriptions-item label="乘客电话">{{ currentOrder.passengerPhone }}</el-descriptions-item>
        <el-descriptions-item label="司机">{{ currentOrder.driverName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="车牌号">{{ currentOrder.plateNo || '-' }}</el-descriptions-item>
        <el-descriptions-item label="起点" :span="2">{{ currentOrder.startAddress }}</el-descriptions-item>
        <el-descriptions-item label="终点" :span="2">{{ currentOrder.endAddress }}</el-descriptions-item>
        <el-descriptions-item label="区域">{{ currentOrder.districtName }}</el-descriptions-item>
        <el-descriptions-item label="距离">{{ currentOrder.actualDistance || currentOrder.estimatedDistance }}公里</el-descriptions-item>
        <el-descriptions-item label="预估费用">¥{{ currentOrder.estimatedFare }}</el-descriptions-item>
        <el-descriptions-item label="实际费用">¥{{ currentOrder.actualFare || '-' }}</el-descriptions-item>
        <el-descriptions-item label="下单时间">{{ currentOrder.orderTime }}</el-descriptions-item>
        <el-descriptions-item label="接单时间">{{ currentOrder.acceptTime || '-' }}</el-descriptions-item>
        <el-descriptions-item label="开始时间">{{ currentOrder.startTime || '-' }}</el-descriptions-item>
        <el-descriptions-item label="完成时间">{{ currentOrder.completeTime || '-' }}</el-descriptions-item>
        <el-descriptions-item label="评分" v-if="currentOrder.passengerRating">{{ currentOrder.passengerRating }}分</el-descriptions-item>
        <el-descriptions-item label="评价" v-if="currentOrder.passengerComment">{{ currentOrder.passengerComment }}</el-descriptions-item>
        <el-descriptions-item label="取消原因" v-if="currentOrder.cancelReason" :span="2">{{ currentOrder.cancelReason }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { orderApi } from '@/api'

const loading = ref(false)
const tableData = ref([])
const detailVisible = ref(false)
const currentOrder = ref(null)
const dateRange = ref([])

const searchForm = reactive({
  orderNo: '',
  status: ''
})

const pagination = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0
})

onMounted(() => {
  loadData()
})

async function loadData() {
  loading.value = true
  try {
    const params = {
      ...searchForm,
      pageNum: pagination.pageNum,
      pageSize: pagination.pageSize
    }
    if (dateRange.value && dateRange.value.length === 2) {
      params.startTime = dateRange.value[0]
      params.endTime = dateRange.value[1]
    }
    const res = await orderApi.page(params)
    tableData.value = res.data.records || []
    pagination.total = res.data.total || 0
  } catch (error) {
    console.error('加载数据失败:', error)
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  pagination.pageNum = 1
  loadData()
}

function handleReset() {
  Object.assign(searchForm, { orderNo: '', status: '' })
  dateRange.value = []
  handleSearch()
}

function handleView(row) {
  currentOrder.value = row
  detailVisible.value = true
}

function canCancel(row) {
  return ['PENDING', 'ACCEPTED', 'ARRIVED'].includes(row.status)
}

async function handleCancel(row) {
  try {
    const { value } = await ElMessageBox.prompt('请输入取消原因', '取消订单', {
      inputPlaceholder: '请输入取消原因'
    })
    await orderApi.cancel(row.id, value)
    ElMessage.success('取消成功')
    loadData()
  } catch (error) {
    if (error !== 'cancel') console.error('取消失败:', error)
  }
}

function getStatusType(status) {
  const map = {
    PENDING: 'warning',
    ACCEPTED: 'primary',
    ARRIVED: 'primary',
    IN_PROGRESS: 'success',
    COMPLETED: 'info',
    CANCELLED: 'danger'
  }
  return map[status] || 'info'
}

function getStatusText(status) {
  const map = {
    PENDING: '待接单',
    ACCEPTED: '已接单',
    ARRIVED: '已到达',
    IN_PROGRESS: '行程中',
    COMPLETED: '已完成',
    CANCELLED: '已取消'
  }
  return map[status] || status
}
</script>

<style scoped>
.order-list-page {
  min-height: calc(100vh - 120px);
}

.table-card {
  padding: 0;
  
  :deep(.el-table) {
    border-radius: 0;
  }
}

.fare-text {
  font-weight: 600;
  color: #ef4444;
}

.pagination-container {
  padding: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>
