<template>
  <div class="page-container vehicle-list-page">
    <div class="page-header">
      <h1>车辆管理</h1>
      <p class="subtitle">管理平台所有注册车辆</p>
    </div>
    
    <div class="filter-bar">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="车牌号">
          <el-input v-model="searchForm.plateNo" placeholder="请输入车牌号" clearable style="width: 160px" />
        </el-form-item>
        <el-form-item label="品牌">
          <el-input v-model="searchForm.brand" placeholder="请输入品牌" clearable style="width: 140px" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="全部状态" clearable style="width: 160px">
            <el-option label="可用" value="AVAILABLE" />
            <el-option label="使用中" value="IN_USE" />
            <el-option label="维修中" value="MAINTENANCE" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
          <el-button type="success" @click="handleAdd">添加车辆</el-button>
        </el-form-item>
      </el-form>
    </div>

    <div class="card table-card">
      <el-table :data="tableData" v-loading="loading" stripe style="width: 100%">
        <el-table-column prop="id" label="ID" width="70" align="center" />
        <el-table-column prop="plateNo" label="车牌号" min-width="120" show-overflow-tooltip />
        <el-table-column prop="brand" label="品牌" min-width="100" show-overflow-tooltip />
        <el-table-column prop="model" label="型号" min-width="110" show-overflow-tooltip />
        <el-table-column prop="color" label="颜色" min-width="80" align="center" />
        <el-table-column prop="seats" label="座位" width="70" align="center" />
        <el-table-column prop="status" label="状态" min-width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)" size="small">{{ getStatusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="driverName" label="绑定司机" min-width="100" show-overflow-tooltip>
          <template #default="{ row }">{{ row.driverName || '-' }}</template>
        </el-table-column>
        <el-table-column prop="insuranceExpiry" label="保险到期" min-width="110" show-overflow-tooltip />
        <el-table-column prop="inspectionExpiry" label="年检到期" min-width="110" show-overflow-tooltip />
        <el-table-column label="操作" fixed="right" width="180" align="center">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button link type="success" size="small" v-if="!row.driverId" @click="handleBind(row)">绑定</el-button>
            <el-button link type="warning" size="small" v-if="row.driverId" @click="handleUnbind(row)">解绑</el-button>
            <el-button link type="danger" size="small" @click="handleDelete(row)">删除</el-button>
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

    <!-- 编辑弹窗 -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑车辆' : '添加车辆'" width="500px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="车牌号" prop="plateNo">
          <el-input v-model="form.plateNo" placeholder="请输入车牌号" />
        </el-form-item>
        <el-form-item label="品牌" prop="brand">
          <el-input v-model="form.brand" placeholder="请输入品牌" />
        </el-form-item>
        <el-form-item label="型号" prop="model">
          <el-input v-model="form.model" placeholder="请输入型号" />
        </el-form-item>
        <el-form-item label="颜色" prop="color">
          <el-input v-model="form.color" placeholder="请输入颜色" />
        </el-form-item>
        <el-form-item label="座位数" prop="seats">
          <el-input-number v-model="form.seats" :min="2" :max="10" />
        </el-form-item>
        <el-form-item label="保险到期" prop="insuranceExpiry">
          <el-date-picker v-model="form.insuranceExpiry" type="date" value-format="YYYY-MM-DD" />
        </el-form-item>
        <el-form-item label="年检到期" prop="inspectionExpiry">
          <el-date-picker v-model="form.inspectionExpiry" type="date" value-format="YYYY-MM-DD" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <!-- 绑定司机弹窗 -->
    <el-dialog v-model="bindVisible" title="绑定司机" width="400px">
      <el-form label-width="80px">
        <el-form-item label="选择司机">
          <el-select v-model="selectedDriverId" placeholder="请选择司机" style="width: 100%">
            <el-option v-for="driver in driverList" :key="driver.id" :label="driver.name + ' - ' + driver.phone" :value="driver.id" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="bindVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmBind">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { vehicleApi, driverApi } from '@/api'

const loading = ref(false)
const tableData = ref([])
const dialogVisible = ref(false)
const bindVisible = ref(false)
const isEdit = ref(false)
const formRef = ref()
const currentVehicle = ref(null)
const selectedDriverId = ref(null)
const driverList = ref([])

const searchForm = reactive({
  plateNo: '',
  brand: '',
  status: ''
})

const form = reactive({
  id: null,
  plateNo: '',
  brand: '',
  model: '',
  color: '',
  seats: 4,
  insuranceExpiry: '',
  inspectionExpiry: ''
})

const rules = {
  plateNo: [{ required: true, message: '请输入车牌号', trigger: 'blur' }]
}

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
    const res = await vehicleApi.page({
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
  Object.assign(searchForm, { plateNo: '', brand: '', status: '' })
  handleSearch()
}

function handleAdd() {
  isEdit.value = false
  Object.assign(form, {
    id: null, plateNo: '', brand: '', model: '', color: '', seats: 4, insuranceExpiry: '', inspectionExpiry: ''
  })
  dialogVisible.value = true
}

function handleEdit(row) {
  isEdit.value = true
  Object.assign(form, row)
  dialogVisible.value = true
}

async function handleSubmit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  
  try {
    if (isEdit.value) {
      await vehicleApi.update(form)
    } else {
      await vehicleApi.add(form)
    }
    ElMessage.success('操作成功')
    dialogVisible.value = false
    loadData()
  } catch (error) {
    console.error('保存失败:', error)
  }
}

async function handleDelete(row) {
  try {
    await ElMessageBox.confirm('确定删除该车辆吗？', '提示', { type: 'warning' })
    await vehicleApi.delete(row.id)
    ElMessage.success('删除成功')
    loadData()
  } catch (error) {
    if (error !== 'cancel') console.error('删除失败:', error)
  }
}

async function handleBind(row) {
  currentVehicle.value = row
  selectedDriverId.value = null
  try {
    const res = await driverApi.getOnline()
    driverList.value = res.data || []
    bindVisible.value = true
  } catch (error) {
    console.error('获取司机列表失败:', error)
  }
}

async function confirmBind() {
  if (!selectedDriverId.value) {
    ElMessage.warning('请选择司机')
    return
  }
  try {
    await vehicleApi.bind(currentVehicle.value.id, selectedDriverId.value)
    ElMessage.success('绑定成功')
    bindVisible.value = false
    loadData()
  } catch (error) {
    console.error('绑定失败:', error)
  }
}

async function handleUnbind(row) {
  try {
    await ElMessageBox.confirm('确定解绑该司机吗？', '提示', { type: 'warning' })
    await vehicleApi.unbind(row.id)
    ElMessage.success('解绑成功')
    loadData()
  } catch (error) {
    if (error !== 'cancel') console.error('解绑失败:', error)
  }
}

function getStatusType(status) {
  const map = { AVAILABLE: 'success', IN_USE: 'primary', MAINTENANCE: 'warning' }
  return map[status] || 'info'
}

function getStatusText(status) {
  const map = { AVAILABLE: '可用', IN_USE: '使用中', MAINTENANCE: '维修中' }
  return map[status] || status
}
</script>

<style scoped>
.vehicle-list-page {
  min-height: calc(100vh - 120px);
}

.table-card {
  padding: 0;
}

.pagination-container {
  padding: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>
