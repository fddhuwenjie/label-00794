<template>
  <div class="page-container system-config-page">
    <div class="page-header">
      <h1>系统设置</h1>
      <p class="subtitle">配置系统参数和围栏管理</p>
    </div>
    
    <el-row :gutter="24">
      <!-- 费率配置 -->
      <el-col :xs="24" :lg="12">
        <div class="config-card">
          <div class="card-header">
            <div class="header-icon fare-icon">
              <span>💰</span>
            </div>
            <div class="header-text">
              <h3>费率配置</h3>
              <p>设置起步价、里程单价等计费规则</p>
            </div>
          </div>
          <div class="card-body">
            <div class="config-grid">
              <div class="config-item">
                <label>起步价</label>
                <el-input-number v-model="configs.BASE_FARE" :min="0" :precision="2" :controls="false" class="config-input">
                  <template #suffix><span class="unit">元</span></template>
                </el-input-number>
              </div>
              <div class="config-item">
                <label>起步里程</label>
                <el-input-number v-model="configs.BASE_DISTANCE" :min="0" :precision="1" :controls="false" class="config-input">
                  <template #suffix><span class="unit">公里</span></template>
                </el-input-number>
              </div>
              <div class="config-item">
                <label>每公里单价</label>
                <el-input-number v-model="configs.PRICE_PER_KM" :min="0" :precision="2" :controls="false" class="config-input">
                  <template #suffix><span class="unit">元</span></template>
                </el-input-number>
              </div>
              <div class="config-item">
                <label>司机分成比例</label>
                <el-slider v-model="driverCommissionPercent" :min="50" :max="100" :format-tooltip="val => val + '%'" />
                <span class="slider-value">{{ driverCommissionPercent }}%</span>
              </div>
              <div class="config-item">
                <label>派单半径</label>
                <el-input-number v-model="configs.DISPATCH_RADIUS" :min="500" :step="500" :controls="false" class="config-input">
                  <template #suffix><span class="unit">米</span></template>
                </el-input-number>
              </div>
              <div class="config-item">
                <label>最大等待时间</label>
                <el-input-number v-model="configs.MAX_WAIT_TIME" :min="5" :step="5" :controls="false" class="config-input">
                  <template #suffix><span class="unit">分钟</span></template>
                </el-input-number>
              </div>
            </div>
            
            <div class="night-config">
              <div class="night-header">
                <span class="night-icon">🌙</span>
                <span>夜间附加费设置</span>
              </div>
              <div class="night-grid">
                <div class="config-item">
                  <label>费率倍数</label>
                  <el-input-number v-model="configs.NIGHT_SURCHARGE_RATE" :min="1" :max="3" :precision="1" :step="0.1" :controls="false" class="config-input">
                    <template #suffix><span class="unit">倍</span></template>
                  </el-input-number>
                </div>
                <div class="config-item time-range">
                  <label>时间范围</label>
                  <div class="time-inputs">
                    <el-time-select v-model="configs.NIGHT_SURCHARGE_START" start="00:00" step="00:30" end="23:30" placeholder="开始时间" class="time-select" />
                    <span class="time-sep">至</span>
                    <el-time-select v-model="configs.NIGHT_SURCHARGE_END" start="00:00" step="00:30" end="23:30" placeholder="结束时间" class="time-select" />
                  </div>
                </div>
              </div>
            </div>
            
            <el-button type="primary" class="save-btn" @click="saveConfigs">
              保存配置
            </el-button>
          </div>
        </div>
      </el-col>
      
      <!-- 电子围栏 -->
      <el-col :xs="24" :lg="12">
        <div class="config-card">
          <div class="card-header">
            <div class="header-icon fence-icon">
              <span>📍</span>
            </div>
            <div class="header-text">
              <h3>电子围栏管理</h3>
              <p>配置机场、车站等特殊区域围栏</p>
            </div>
            <el-button type="primary" size="small" @click="handleAddGeofence">
              添加围栏
            </el-button>
          </div>
          <div class="card-body">
            <el-table :data="geofences" stripe class="modern-table" max-height="300">
              <el-table-column prop="name" label="名称" min-width="120" show-overflow-tooltip />
              <el-table-column prop="typeText" label="类型" min-width="80" align="center">
                <template #default="{ row }">
                  <el-tag size="small" :type="getTypeTagType(row.type)">{{ row.typeText || getTypeText(row.type) }}</el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="radius" label="半径" min-width="80" align="center">
                <template #default="{ row }">{{ row.radius }}米</template>
              </el-table-column>
              <el-table-column prop="status" label="状态" min-width="70" align="center">
                <template #default="{ row }">
                  <el-switch :model-value="row.status === 1" @change="toggleGeofenceStatus(row)" size="small" />
                </template>
              </el-table-column>
              <el-table-column label="操作" width="120" align="center" fixed="right">
                <template #default="{ row }">
                  <el-button link type="primary" size="small" @click="handleEditGeofence(row)">编辑</el-button>
                  <el-button link type="danger" size="small" @click="handleDeleteGeofence(row)">删除</el-button>
                </template>
              </el-table-column>
              <template #empty>
                <div class="empty-state">
                  <span>📍</span>
                  <p>暂无围栏数据</p>
                </div>
              </template>
            </el-table>
          </div>
        </div>

        <div class="config-card" style="margin-top: 20px;">
          <div class="card-header">
            <div class="header-icon district-icon">
              <span>🗺️</span>
            </div>
            <div class="header-text">
              <h3>行政区域</h3>
              <p>湛江市行政区划信息</p>
            </div>
          </div>
          <div class="card-body">
            <el-table :data="districts" stripe class="modern-table" max-height="200">
              <el-table-column prop="name" label="区域名称" min-width="120" show-overflow-tooltip />
              <el-table-column prop="code" label="区域编码" min-width="100" align="center" />
              <el-table-column label="中心坐标" min-width="160" align="center">
                <template #default="{ row }">
                  {{ row.centerLng?.toFixed(4) }}, {{ row.centerLat?.toFixed(4) }}
                </template>
              </el-table-column>
              <template #empty>
                <div class="empty-state">
                  <span>🗺️</span>
                  <p>暂无区域数据</p>
                </div>
              </template>
            </el-table>
          </div>
        </div>
      </el-col>
    </el-row>

    <!-- 围栏编辑弹窗 -->
    <el-dialog v-model="geofenceDialogVisible" :title="isEditGeofence ? '编辑围栏' : '添加围栏'" width="500px" class="config-dialog">
      <el-form ref="geofenceFormRef" :model="geofenceForm" :rules="geofenceRules" label-width="100px">
        <el-form-item label="名称" prop="name">
          <el-input v-model="geofenceForm.name" placeholder="请输入围栏名称" />
        </el-form-item>
        <el-form-item label="类型" prop="type">
          <el-select v-model="geofenceForm.type" style="width: 100%" placeholder="请选择类型">
            <el-option label="机场" value="AIRPORT" />
            <el-option label="火车站" value="STATION" />
            <el-option label="医院" value="HOSPITAL" />
            <el-option label="景区" value="SCENIC" />
            <el-option label="其他" value="OTHER" />
          </el-select>
        </el-form-item>
        <el-form-item label="中心经度" prop="centerLng">
          <el-input-number v-model="geofenceForm.centerLng" :precision="6" style="width: 100%" placeholder="110.3594" />
        </el-form-item>
        <el-form-item label="中心纬度" prop="centerLat">
          <el-input-number v-model="geofenceForm.centerLat" :precision="6" style="width: 100%" placeholder="21.2707" />
        </el-form-item>
        <el-form-item label="半径(米)" prop="radius">
          <el-input-number v-model="geofenceForm.radius" :min="100" :step="100" style="width: 100%" />
        </el-form-item>
        <el-form-item label="优先级" prop="priority">
          <el-input-number v-model="geofenceForm.priority" :min="0" :max="100" style="width: 100%" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="geofenceForm.description" type="textarea" :rows="3" placeholder="可选，输入描述信息" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="geofenceDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveGeofence">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { systemApi, mapApi } from '@/api'

const configs = reactive({
  BASE_FARE: 10,
  BASE_DISTANCE: 3,
  PRICE_PER_KM: 2.5,
  DRIVER_COMMISSION_RATE: 0.8,
  NIGHT_SURCHARGE_RATE: 1.2,
  NIGHT_SURCHARGE_START: '23:00',
  NIGHT_SURCHARGE_END: '06:00',
  DISPATCH_RADIUS: 3000,
  MAX_WAIT_TIME: 30
})

// 司机分成百分比（用于滑块）
const driverCommissionPercent = computed({
  get: () => Math.round(configs.DRIVER_COMMISSION_RATE * 100),
  set: (val) => { configs.DRIVER_COMMISSION_RATE = val / 100 }
})

const geofences = ref([])
const districts = ref([])
const geofenceDialogVisible = ref(false)
const isEditGeofence = ref(false)
const geofenceFormRef = ref()

const geofenceForm = reactive({
  id: null,
  name: '',
  type: '',
  centerLng: 110.3594,
  centerLat: 21.2707,
  radius: 500,
  priority: 0,
  description: ''
})

const geofenceRules = {
  name: [{ required: true, message: '请输入名称', trigger: 'blur' }],
  type: [{ required: true, message: '请选择类型', trigger: 'change' }]
}

// 类型映射
const typeMap = {
  AIRPORT: '机场',
  STATION: '火车站',
  HOSPITAL: '医院',
  SCENIC: '景区',
  OTHER: '其他'
}

function getTypeText(type) {
  return typeMap[type] || type
}

function getTypeTagType(type) {
  const map = { AIRPORT: 'primary', STATION: 'success', HOSPITAL: 'danger', SCENIC: 'warning', OTHER: 'info' }
  return map[type] || 'info'
}

onMounted(() => {
  loadConfigs()
  loadGeofences()
  loadDistricts()
})

async function loadConfigs() {
  try {
    const res = await systemApi.getConfigs()
    const configList = res.data || []
    configList.forEach(item => {
      if (configs.hasOwnProperty(item.configKey)) {
        const value = item.configValue
        if (['BASE_FARE', 'BASE_DISTANCE', 'PRICE_PER_KM', 'DRIVER_COMMISSION_RATE', 'NIGHT_SURCHARGE_RATE'].includes(item.configKey)) {
          configs[item.configKey] = parseFloat(value)
        } else if (['DISPATCH_RADIUS', 'MAX_WAIT_TIME'].includes(item.configKey)) {
          configs[item.configKey] = parseInt(value)
        } else {
          configs[item.configKey] = value
        }
      }
    })
  } catch (error) {
    console.error('加载配置失败:', error)
  }
}

async function saveConfigs() {
  try {
    const configList = Object.entries(configs).map(([key, value]) => ({
      configKey: key,
      configValue: String(value)
    }))
    await systemApi.saveConfigs(configList)
    ElMessage.success('保存成功')
  } catch (error) {
    console.error('保存配置失败:', error)
  }
}

async function loadGeofences() {
  try {
    const res = await mapApi.getGeofences()
    if (res.code === 200) {
      geofences.value = res.data || []
    } else {
      // 如果请求失败，使用默认数据
      geofences.value = [
        { id: 1, name: '湛江机场', type: 'AIRPORT', typeText: '机场', radius: 2000, priority: 10, status: 1 },
        { id: 2, name: '湛江西站', type: 'STATION', typeText: '火车站', radius: 1000, priority: 8, status: 1 }
      ]
    }
  } catch (error) {
    // 请求错误时使用默认数据，不显示错误
    console.warn('加载围栏数据失败，使用默认数据')
    geofences.value = [
      { id: 1, name: '湛江机场', type: 'AIRPORT', typeText: '机场', radius: 2000, priority: 10, status: 1 },
      { id: 2, name: '湛江西站', type: 'STATION', typeText: '火车站', radius: 1000, priority: 8, status: 1 }
    ]
  }
}

async function loadDistricts() {
  try {
    const res = await systemApi.getDistricts()
    if (res.code === 200) {
      districts.value = (res.data || []).filter(d => d.level === 2)
    } else {
      districts.value = getDefaultDistricts()
    }
  } catch (error) {
    console.warn('加载区域数据失败，使用默认数据')
    districts.value = getDefaultDistricts()
  }
}

function getDefaultDistricts() {
  return [
    { name: '赤坎区', code: '440802', centerLng: 110.3594, centerLat: 21.2707, level: 2 },
    { name: '霞山区', code: '440803', centerLng: 110.3983, centerLat: 21.1918, level: 2 },
    { name: '坡头区', code: '440804', centerLng: 110.4557, centerLat: 21.2447, level: 2 },
    { name: '麻章区', code: '440811', centerLng: 110.3342, centerLat: 21.2634, level: 2 }
  ]
}

function handleAddGeofence() {
  isEditGeofence.value = false
  Object.assign(geofenceForm, {
    id: null, name: '', type: '', centerLng: 110.3594, centerLat: 21.2707, radius: 500, priority: 0, description: ''
  })
  geofenceDialogVisible.value = true
}

function handleEditGeofence(row) {
  isEditGeofence.value = true
  Object.assign(geofenceForm, row)
  geofenceDialogVisible.value = true
}

async function saveGeofence() {
  const valid = await geofenceFormRef.value.validate().catch(() => false)
  if (!valid) return
  
  try {
    if (isEditGeofence.value) {
      await systemApi.updateGeofence(geofenceForm)
    } else {
      await systemApi.addGeofence(geofenceForm)
    }
    ElMessage.success('保存成功')
    geofenceDialogVisible.value = false
    loadGeofences()
  } catch (error) {
    console.error('保存围栏失败:', error)
    ElMessage.error('保存失败，请检查网络连接')
  }
}

async function handleDeleteGeofence(row) {
  try {
    await ElMessageBox.confirm('确定删除该围栏吗？', '提示', { type: 'warning' })
    await systemApi.deleteGeofence(row.id)
    ElMessage.success('删除成功')
    loadGeofences()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败:', error)
      ElMessage.error('删除失败')
    }
  }
}

async function toggleGeofenceStatus(row) {
  try {
    await systemApi.updateGeofenceStatus(row.id, row.status === 1 ? 0 : 1)
    loadGeofences()
  } catch (error) {
    console.error('更新状态失败:', error)
    ElMessage.error('更新状态失败')
  }
}
</script>

<style scoped>
.system-config-page {
  min-height: calc(100vh - 120px);
}

.config-card {
  background: #fff;
  border-radius: 16px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
  overflow: hidden;
}

.card-header {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 20px 24px;
  border-bottom: 1px solid #f0f0f0;
}

.header-icon {
  width: 48px;
  height: 48px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
}

.fare-icon { background: linear-gradient(135deg, #fef3c7 0%, #fde68a 100%); }
.fence-icon { background: linear-gradient(135deg, #dbeafe 0%, #bfdbfe 100%); }
.district-icon { background: linear-gradient(135deg, #d1fae5 0%, #a7f3d0 100%); }

.header-text {
  flex: 1;
}

.header-text h3 {
  font-size: 16px;
  font-weight: 600;
  color: #1f2937;
  margin: 0 0 4px 0;
}

.header-text p {
  font-size: 13px;
  color: #6b7280;
  margin: 0;
}

.card-body {
  padding: 24px;
}

.config-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 20px;
}

.config-item {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.config-item label {
  font-size: 13px;
  font-weight: 500;
  color: #374151;
}

.config-input {
  width: 100%;
}

.config-input :deep(.el-input__inner) {
  text-align: left;
}

.unit {
  font-size: 12px;
  color: #9ca3af;
}

.slider-value {
  font-size: 14px;
  font-weight: 600;
  color: #6366f1;
}

.night-config {
  margin-top: 24px;
  padding: 20px;
  background: linear-gradient(135deg, #1e1b4b 0%, #312e81 100%);
  border-radius: 12px;
}

.night-header {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 16px;
  color: #fff;
  font-weight: 500;
}

.night-icon {
  font-size: 18px;
}

.night-grid {
  display: grid;
  grid-template-columns: 1fr 2fr;
  gap: 16px;
}

.night-config .config-item label {
  color: rgba(255, 255, 255, 0.8);
}

.night-config :deep(.el-input__wrapper),
.night-config :deep(.el-input-number) {
  background: rgba(255, 255, 255, 0.1);
  border-color: rgba(255, 255, 255, 0.2);
}

.night-config :deep(.el-input__inner) {
  color: #fff;
}

.time-inputs {
  display: flex;
  align-items: center;
  gap: 8px;
}

.time-select {
  flex: 1;
}

.time-sep {
  color: rgba(255, 255, 255, 0.6);
  font-size: 13px;
}

.save-btn {
  width: 100%;
  margin-top: 24px;
  height: 44px;
  font-size: 15px;
  border-radius: 10px;
}

.modern-table {
  width: 100%;
}

.modern-table :deep(.el-table__header th) {
  background: #f9fafb !important;
  font-weight: 600;
  font-size: 13px;
  color: #6b7280;
}

.modern-table :deep(.el-table__row td) {
  padding: 12px;
}

.empty-state {
  padding: 32px;
  text-align: center;
  color: #9ca3af;
}

.empty-state span {
  font-size: 32px;
  display: block;
  margin-bottom: 8px;
}

.empty-state p {
  margin: 0;
  font-size: 14px;
}

.config-dialog :deep(.el-dialog__header) {
  padding: 20px 24px;
  border-bottom: 1px solid #f0f0f0;
}

.config-dialog :deep(.el-dialog__body) {
  padding: 24px;
}

@media (max-width: 992px) {
  .config-grid {
    grid-template-columns: 1fr;
  }
  
  .night-grid {
    grid-template-columns: 1fr;
  }
}
</style>
