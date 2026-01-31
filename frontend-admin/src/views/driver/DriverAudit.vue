<template>
  <div class="page-container">
    <div class="page-header">
      <h1>资质审核</h1>
      <p class="subtitle">审核司机提交的资质材料</p>
    </div>

    <div class="card">
      <div class="card-body">
        <el-tabs v-model="activeTab">
          <el-tab-pane label="待审核" name="pending">
            <el-table :data="pendingList" style="width: 100%" stripe>
              <el-table-column prop="name" label="姓名" min-width="100" show-overflow-tooltip />
              <el-table-column prop="phone" label="电话" min-width="130" show-overflow-tooltip />
              <el-table-column prop="idCard" label="身份证号" min-width="180" show-overflow-tooltip />
              <el-table-column prop="licenseNo" label="驾驶证号" min-width="180" show-overflow-tooltip />
              <el-table-column prop="createTime" label="提交时间" min-width="160" show-overflow-tooltip />
              <el-table-column label="操作" fixed="right" width="200" align="center">
                <template #default="{ row }">
                  <el-button type="primary" size="small" @click="viewDetail(row)">查看</el-button>
                  <el-button type="success" size="small" @click="handleAudit(row, 'APPROVED')">通过</el-button>
                  <el-button type="danger" size="small" @click="handleAudit(row, 'REJECTED')">拒绝</el-button>
                </template>
              </el-table-column>
            </el-table>
          </el-tab-pane>
          
          <el-tab-pane label="已通过" name="approved">
            <el-table :data="approvedList" style="width: 100%" stripe>
              <el-table-column prop="name" label="姓名" min-width="100" show-overflow-tooltip />
              <el-table-column prop="phone" label="电话" min-width="130" show-overflow-tooltip />
              <el-table-column prop="licenseNo" label="驾驶证号" min-width="180" show-overflow-tooltip />
              <el-table-column prop="auditTime" label="审核时间" min-width="160" show-overflow-tooltip />
              <el-table-column label="状态" min-width="100" align="center">
                <template #default>
                  <span class="status-badge approved">已通过</span>
                </template>
              </el-table-column>
            </el-table>
          </el-tab-pane>
          
          <el-tab-pane label="已拒绝" name="rejected">
            <el-table :data="rejectedList" style="width: 100%" stripe>
              <el-table-column prop="name" label="姓名" min-width="100" show-overflow-tooltip />
              <el-table-column prop="phone" label="电话" min-width="130" show-overflow-tooltip />
              <el-table-column prop="rejectReason" label="拒绝原因" min-width="200" show-overflow-tooltip />
              <el-table-column prop="auditTime" label="审核时间" min-width="160" show-overflow-tooltip />
              <el-table-column label="状态" min-width="100" align="center">
                <template #default>
                  <span class="status-badge rejected">已拒绝</span>
                </template>
              </el-table-column>
            </el-table>
          </el-tab-pane>
        </el-tabs>
      </div>
    </div>

    <!-- 详情弹窗 -->
    <el-dialog v-model="detailVisible" title="司机资质详情" width="600px">
      <div class="audit-detail" v-if="currentDriver">
        <div class="detail-section">
          <h4>基本信息</h4>
          <el-row :gutter="20">
            <el-col :span="12">
              <div class="detail-item">
                <span class="label">姓名</span>
                <span class="value">{{ currentDriver.name }}</span>
              </div>
            </el-col>
            <el-col :span="12">
              <div class="detail-item">
                <span class="label">电话</span>
                <span class="value">{{ currentDriver.phone }}</span>
              </div>
            </el-col>
            <el-col :span="24">
              <div class="detail-item">
                <span class="label">身份证号</span>
                <span class="value">{{ currentDriver.idCard }}</span>
              </div>
            </el-col>
            <el-col :span="24">
              <div class="detail-item">
                <span class="label">驾驶证号</span>
                <span class="value">{{ currentDriver.licenseNo }}</span>
              </div>
            </el-col>
          </el-row>
        </div>
        
        <div class="detail-section">
          <h4>证件照片</h4>
          <div class="photo-grid">
            <div class="photo-item">
              <div class="photo-placeholder">身份证正面</div>
            </div>
            <div class="photo-item">
              <div class="photo-placeholder">身份证反面</div>
            </div>
            <div class="photo-item">
              <div class="photo-placeholder">驾驶证</div>
            </div>
          </div>
        </div>
      </div>
      <template #footer>
        <el-button @click="detailVisible = false">关闭</el-button>
        <el-button type="danger" @click="handleAudit(currentDriver, 'REJECTED')">拒绝</el-button>
        <el-button type="success" @click="handleAudit(currentDriver, 'APPROVED')">通过</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'

const activeTab = ref('pending')
const pendingList = ref([])
const approvedList = ref([])
const rejectedList = ref([])
const detailVisible = ref(false)
const currentDriver = ref(null)

const loadData = () => {
  pendingList.value = [
    { id: 3, name: '陈八', phone: '136****8001', idCard: '440800199003030001', licenseNo: 'D440800199003030001', createTime: '2024-01-30 14:30' },
    { id: 4, name: '周九', phone: '135****9001', idCard: '440800199004040001', licenseNo: 'D440800199004040001', createTime: '2024-01-31 09:15' }
  ]
  
  approvedList.value = [
    { id: 1, name: '张三', phone: '139****0001', licenseNo: 'D440800199001011234', auditTime: '2024-01-15 10:00' },
    { id: 2, name: '李四', phone: '139****0002', licenseNo: 'D440800199002022345', auditTime: '2024-01-20 15:30' }
  ]
  
  rejectedList.value = [
    { id: 5, name: '吴十', phone: '134****1001', rejectReason: '驾驶证照片不清晰', auditTime: '2024-01-28 11:00' }
  ]
}

const viewDetail = (row) => {
  currentDriver.value = row
  detailVisible.value = true
}

const handleAudit = (driver, status) => {
  if (status === 'REJECTED') {
    ElMessageBox.prompt('请输入拒绝原因', '拒绝审核', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      inputPattern: /.+/,
      inputErrorMessage: '请输入拒绝原因'
    }).then(({ value }) => {
      doAudit(driver, status, value)
    })
  } else {
    ElMessageBox.confirm('确定通过该司机的资质审核？', '确认').then(() => {
      doAudit(driver, status)
    })
  }
}

const doAudit = (driver, status, reason = '') => {
  pendingList.value = pendingList.value.filter(d => d.id !== driver.id)
  if (status === 'APPROVED') {
    approvedList.value.unshift({ ...driver, auditTime: new Date().toLocaleString() })
    ElMessage.success('审核通过')
  } else {
    rejectedList.value.unshift({ ...driver, rejectReason: reason, auditTime: new Date().toLocaleString() })
    ElMessage.info('已拒绝')
  }
  detailVisible.value = false
}

onMounted(() => {
  loadData()
})
</script>

<style lang="scss" scoped>
.detail-section {
  margin-bottom: 24px;
  
  h4 {
    font-size: 14px;
    font-weight: 600;
    color: var(--text-secondary);
    margin-bottom: 16px;
    padding-bottom: 8px;
    border-bottom: 1px solid var(--border-color);
  }
}

.detail-item {
  margin-bottom: 12px;
  
  .label {
    display: block;
    font-size: 12px;
    color: var(--text-muted);
    margin-bottom: 4px;
  }
  
  .value {
    font-size: 14px;
    font-weight: 500;
  }
}

.photo-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 12px;
}

.photo-item {
  aspect-ratio: 4/3;
  
  .photo-placeholder {
    width: 100%;
    height: 100%;
    background: var(--bg-tertiary);
    border-radius: 8px;
    display: flex;
    align-items: center;
    justify-content: center;
    color: var(--text-muted);
    font-size: 12px;
  }
}
</style>
