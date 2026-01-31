<template>
  <div class="order-history-page">
    <van-nav-bar title="行程记录" left-arrow @click-left="router.back()" />

    <van-pull-refresh v-model="refreshing" @refresh="onRefresh">
      <van-list v-model:loading="loading" :finished="finished" finished-text="没有更多了" @load="loadMore">
        <div v-for="order in orders" :key="order.id" class="order-item" @click="router.push(`/order/${order.id}`)">
          <div class="order-header">
            <span class="order-no">{{ order.orderNo }}</span>
            <van-tag :type="getStatusType(order.status)">{{ order.statusText }}</van-tag>
          </div>
          <div class="order-route">
            <div class="route-item">
              <van-icon name="aim" color="#1989fa" />
              <span>{{ order.startAddress }}</span>
            </div>
            <div class="route-item">
              <van-icon name="location-o" color="#07c160" />
              <span>{{ order.endAddress }}</span>
            </div>
          </div>
          <div class="order-footer">
            <span class="time">{{ order.orderTime }}</span>
            <span class="fare">¥{{ order.actualFare || order.estimatedFare || 0 }}</span>
          </div>
        </div>
      </van-list>
    </van-pull-refresh>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { orderApi } from '@/api'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()

const orders = ref([])
const loading = ref(false)
const finished = ref(false)
const refreshing = ref(false)
const pageNum = ref(1)

onMounted(() => {
  loadMore()
})

async function loadMore() {
  try {
    const res = await orderApi.page({
      passengerId: userStore.userInfo?.userId,
      pageNum: pageNum.value,
      pageSize: 10
    })
    const records = res.data.records || []
    if (pageNum.value === 1) {
      orders.value = records
    } else {
      orders.value.push(...records)
    }
    if (records.length < 10) {
      finished.value = true
    } else {
      pageNum.value++
    }
  } catch (error) {
    console.error('加载失败:', error)
    finished.value = true
  } finally {
    loading.value = false
    refreshing.value = false
  }
}

function onRefresh() {
  pageNum.value = 1
  finished.value = false
  loadMore()
}

function getStatusType(status) {
  const map = {
    PENDING: 'warning',
    ACCEPTED: 'primary',
    IN_PROGRESS: 'success',
    COMPLETED: 'default',
    CANCELLED: 'danger'
  }
  return map[status] || 'default'
}
</script>

<style scoped>
.order-history-page {
  min-height: 100vh;
  background: #f7f8fa;
}

.order-item {
  background: #fff;
  margin: 12px;
  border-radius: 8px;
  padding: 16px;
}

.order-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.order-no {
  font-size: 12px;
  color: #999;
}

.order-route {
  border-left: 2px solid #eee;
  padding-left: 12px;
  margin-left: 4px;
}

.route-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 0;
  font-size: 14px;
}

.order-footer {
  display: flex;
  justify-content: space-between;
  margin-top: 12px;
  padding-top: 12px;
  border-top: 1px solid #f5f5f5;
}

.time {
  font-size: 12px;
  color: #999;
}

.fare {
  font-size: 16px;
  font-weight: bold;
  color: #ee0a24;
}
</style>
