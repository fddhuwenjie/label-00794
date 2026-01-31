<template>
  <div class="page-container driver-list-page">
    <div class="page-header">
      <h1>司机管理</h1>
      <p class="subtitle">管理平台所有注册司机</p>
    </div>
    
    <div class="filter-bar">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="姓名">
          <el-input v-model="searchForm.name" placeholder="请输入姓名" clearable style="width: 160px" />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="searchForm.phone" placeholder="请输入手机号" clearable style="width: 160px" />
        </el-form-item>
        <el-form-item label="审核状态">
          <el-select v-model="searchForm.auditStatus" placeholder="全部状态" clearable style="width: 140px">
            <el-option label="待审核" value="PENDING" />
            <el-option label="已通过" value="APPROVED" />
            <el-option label="已拒绝" value="REJECTED" />
          </el-select>
        </el-form-item>
        <el-form-item label="工作状态">
          <el-select v-model="searchForm.workStatus" placeholder="全部状态" clearable style="width: 140px">
            <el-option label="离线" value="OFFLINE" />
            <el-option label="在线" value="ONLINE" />
            <el-option label="营运中" value="BUSY" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <div class="card table-card">
      <el-table :data="tableData" v-loading="loading" stripe style="width: 100%">
        <el-table-column prop="id" label="ID" width="70" align="center" />
        <el-table-column prop="name" label="姓名" min-width="100" show-overflow-tooltip />
        <el-table-column prop="phone" label="手机号" min-width="130" show-overflow-tooltip />
        <el-table-column prop="licenseNo" label="驾驶证号" min-width="180" show-overflow-tooltip />
        <el-table-column prop="auditStatus" label="审核状态" min-width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="getAuditStatusType(row.auditStatus)" size="small">
              {{ getAuditStatusText(row.auditStatus) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="workStatus" label="工作状态" min-width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="getWorkStatusType(row.workStatus)" size="small">
              {{ getWorkStatusText(row.workStatus) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="rating" label="评分" min-width="80" align="center">
          <template #default="{ row }">
            <span class="rating-text">{{ row.rating || '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="totalOrders" label="总订单" min-width="80" align="center" />
        <el-table-column prop="vehicle.plateNo" label="绑定车辆" min-width="110" show-overflow-tooltip>
          <template #default="{ row }">{{ row.vehicle?.plateNo || '-' }}</template>
        </el-table-column>
        <el-table-column prop="createTime" label="注册时间" min-width="160" show-overflow-tooltip />
        <el-table-column label="操作" fixed="right" width="180" align="center">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="handleView(row)">查看</el-button>
            <el-button link type="success" size="small" v-if="row.auditStatus === 'PENDING'" @click="handleAudit(row, 'APPROVED')">通过</el-button>
            <el-button link type="danger" size="small" v-if="row.auditStatus === 'PENDING'" @click="handleAudit(row, 'REJECTED')">拒绝</el-button>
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
    <el-dialog v-model="detailVisible" title="司机详情" width="600px">
      <el-descriptions :column="2" border v-if="currentDriver">
        <el-descriptions-item label="姓名">{{ currentDriver.name }}</el-descriptions-item>
        <el-descriptions-item label="手机号">{{ currentDriver.phone }}</el-descriptions-item>
        <el-descriptions-item label="身份证号">{{ currentDriver.idCard }}</el-descriptions-item>
        <el-descriptions-item label="驾驶证号">{{ currentDriver.licenseNo }}</el-descriptions-item>
        <el-descriptions-item label="审核状态">
          <el-tag :type="getAuditStatusType(currentDriver.auditStatus)">
            {{ getAuditStatusText(currentDriver.auditStatus) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="工作状态">
          <el-tag :type="getWorkStatusType(currentDriver.workStatus)">
            {{ getWorkStatusText(currentDriver.workStatus) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="评分">{{ currentDriver.rating }}</el-descriptions-item>
        <el-descriptions-item label="总订单">{{ currentDriver.totalOrders }}</el-descriptions-item>
        <el-descriptions-item label="绑定车辆">{{ currentDriver.vehicle?.plateNo || '未绑定' }}</el-descriptions-item>
        <el-descriptions-item label="注册时间">{{ currentDriver.createTime }}</el-descriptions-item>
        <el-descriptions-item label="审核备注" :span="2">{{ currentDriver.auditRemark || '-' }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { driverApi } from '@/api'

const loading = ref(false)
const tableData = ref([])
const detailVisible = ref(false)
const currentDriver = ref(null)

const searchForm = reactive({
  name: '',
  phone: '',
  auditStatus: '',
  workStatus: ''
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
    const res = await driverApi.page({
      ...searchForm,
      pageNum: pagination.pageNum,
      pageSize: pagination.pageSize
    })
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
  Object.assign(searchForm, { name: '', phone: '', auditStatus: '', workStatus: '' })
  handleSearch()
}

function handleView(row) {
  currentDriver.value = row
  detailVisible.value = true
}

async function handleAudit(row, status) {
  const action = status === 'APPROVED' ? '通过' : '拒绝'
  try {
    await ElMessageBox.confirm(`确定${action}该司机的审核申请吗？`, '提示', {
      type: 'warning'
    })
    
    let auditRemark = ''
    if (status === 'REJECTED') {
      const { value } = await ElMessageBox.prompt('请输入拒绝原因', '拒绝原因', {
        inputPlaceholder: '请输入拒绝原因'
      })
      auditRemark = value
    }
    
    await driverApi.audit({
      driverId: row.id,
      auditStatus: status,
      auditRemark
    })
    
    ElMessage.success('操作成功')
    loadData()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('审核失败:', error)
    }
  }
}

function getAuditStatusType(status) {
  const map = { PENDING: 'warning', APPROVED: 'success', REJECTED: 'danger' }
  return map[status] || 'info'
}

function getAuditStatusText(status) {
  const map = { PENDING: '待审核', APPROVED: '已通过', REJECTED: '已拒绝' }
  return map[status] || status
}

function getWorkStatusType(status) {
  const map = { OFFLINE: 'info', ONLINE: 'success', BUSY: 'primary' }
  return map[status] || 'info'
}

function getWorkStatusText(status) {
  const map = { OFFLINE: '离线', ONLINE: '在线', BUSY: '营运中' }
  return map[status] || status
}
</script>

<style scoped>
.driver-list-page {
  min-height: calc(100vh - 120px);
}

.table-card {
  padding: 0;
}

.rating-text {
  font-weight: 600;
  color: #f59e0b;
}

.pagination-container {
  padding: 20px;
  display: flex;
  justify-content: flex-end;
  background: #f9fafb;
  border-top: 1px solid #e5e7eb;
}
</style>
