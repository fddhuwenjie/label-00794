<template>
  <div class="page home-page">
    <!-- 高德地图区域 -->
    <div class="map-container">
      <div id="amap-container" class="amap-box"></div>
      <!-- 地图加载提示 -->
      <div v-if="mapLoading" class="map-loading">
        <div class="loading-spinner small"></div>
        <span>地图加载中...</span>
      </div>
    </div>

    <!-- 底部面板 -->
    <div class="bottom-panel">
      <div class="panel-handle"></div>
      
      <!-- 位置输入 -->
      <div class="location-inputs">
        <div class="location-item" @click="openLocationModal('start')">
          <div class="location-dot start"></div>
          <span class="location-text" :class="{ placeholder: !startAddress }">
            {{ startAddress || '您在哪儿上车？' }}
          </span>
          <span class="change-btn">更换</span>
        </div>
        <div class="location-item" @click="openLocationModal('end')">
          <div class="location-dot end"></div>
          <span class="location-text" :class="{ placeholder: !endAddress }">
            {{ endAddress || '您要去哪儿？' }}
          </span>
        </div>
      </div>

      <!-- 快捷地点 -->
      <div class="quick-places">
        <div class="quick-place" @click="selectQuickPlace('湛江火车站')">
          <svg viewBox="0 0 24 24" fill="currentColor">
            <path d="M12 2c-4 0-8 .5-8 4v9.5C4 17.43 5.57 19 7.5 19L6 20.5v.5h12v-.5L16.5 19c1.93 0 3.5-1.57 3.5-3.5V6c0-3.5-4-4-8-4z"/>
          </svg>
          火车站
        </div>
        <div class="quick-place" @click="selectQuickPlace('湛江西站')">
          <svg viewBox="0 0 24 24" fill="currentColor">
            <path d="M12 2c-4 0-8 .5-8 4v9.5C4 17.43 5.57 19 7.5 19L6 20.5v.5h12v-.5L16.5 19c1.93 0 3.5-1.57 3.5-3.5V6c0-3.5-4-4-8-4z"/>
          </svg>
          高铁西站
        </div>
        <div class="quick-place" @click="selectQuickPlace('吴川机场')">
          <svg viewBox="0 0 24 24" fill="currentColor">
            <path d="M21 16v-2l-8-5V3.5c0-.83-.67-1.5-1.5-1.5S10 2.67 10 3.5V9l-8 5v2l8-2.5V19l-2 1.5V22l3.5-1 3.5 1v-1.5L13 19v-5.5l8 2.5z"/>
          </svg>
          吴川机场
        </div>
        <div class="quick-place" @click="selectQuickPlace('金沙湾')">
          <svg viewBox="0 0 24 24" fill="currentColor">
            <path d="M14 6l-3.75 5 2.85 3.8-1.6 1.2C9.81 13.75 7 10 7 10l-6 8h22L14 6z"/>
          </svg>
          金沙湾
        </div>
      </div>

      <!-- 叫车按钮 -->
      <button 
        class="call-btn" 
        :disabled="!endAddress || loading"
        @click="callTaxi"
      >
        {{ loading ? '正在呼叫...' : (estimatedFare ? `立即叫车 · 预估 ¥${estimatedFare}` : '立即叫车') }}
      </button>
    </div>

    <!-- 位置选择弹窗 -->
    <div v-if="showLocationModal" class="modal-overlay" @click.self="showLocationModal = false">
      <div class="modal-content">
        <div class="modal-title">{{ selectingType === 'start' ? '选择上车地点' : '选择目的地' }}</div>
        
        <div class="search-bar">
          <svg viewBox="0 0 24 24" width="20" height="20" fill="#94a3b8">
            <path d="M15.5 14h-.79l-.28-.27C15.41 12.59 16 11.11 16 9.5 16 5.91 13.09 3 9.5 3S3 5.91 3 9.5 5.91 16 9.5 16c1.61 0 3.09-.59 4.23-1.57l.27.28v.79l5 4.99L20.49 19l-4.99-5zm-6 0C7.01 14 5 11.99 5 9.5S7.01 5 9.5 5 14 7.01 14 9.5 11.99 14 9.5 14z"/>
          </svg>
          <input v-model="searchKeyword" placeholder="搜索地点" />
        </div>

        <div class="place-list">
          <div 
            v-for="place in filteredPlaces" 
            :key="place.name"
            class="place-item"
            @click="selectPlace(place)"
          >
            <div class="place-icon">
              <svg viewBox="0 0 24 24" width="20" height="20" fill="currentColor">
                <path d="M12 2C8.13 2 5 5.13 5 9c0 5.25 7 13 7 13s7-7.75 7-13c0-3.87-3.13-7-7-7zm0 9.5c-1.38 0-2.5-1.12-2.5-2.5s1.12-2.5 2.5-2.5 2.5 1.12 2.5 2.5-1.12 2.5-2.5 2.5z"/>
              </svg>
            </div>
            <div class="place-info">
              <div class="place-name">{{ place.name }}</div>
              <div class="place-address">{{ place.address }}</div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 加载状态 -->
    <div v-if="loading" class="loading-overlay">
      <div class="loading-spinner"></div>
      <div class="loading-text">正在为您匹配司机...</div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import { showToast } from 'vant'
import { orderApi } from '@/api'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()

const startAddress = ref('海滨大道168号')
const startLng = ref(110.3600)
const startLat = ref(21.2000)
const endAddress = ref('')
const endLng = ref(0)
const endLat = ref(0)
const loading = ref(false)
const showLocationModal = ref(false)
const selectingType = ref('end') // 'start' 或 'end'
const searchKeyword = ref('')
const estimatedFare = ref(0)
const nearbyDrivers = ref([])
const mapLoading = ref(true)

// 高德地图相关
let map = null
let startMarker = null
let endMarker = null
let driverMarkers = []
let polyline = null
const AMAP_KEY = import.meta.env.VITE_AMAP_KEY || '8b45a87e420a2eaece7395d276c13b3c'

// 加载高德地图
const loadAMap = () => {
  return new Promise((resolve, reject) => {
    if (window.AMap) {
      resolve(window.AMap)
      return
    }
    
    const script = document.createElement('script')
    script.src = `https://webapi.amap.com/maps?v=2.0&key=${AMAP_KEY}`
    script.onload = () => {
      resolve(window.AMap)
    }
    script.onerror = reject
    document.head.appendChild(script)
  })
}

// 初始化地图
const initMap = async () => {
  try {
    const AMap = await loadAMap()
    
    map = new AMap.Map('amap-container', {
      zoom: 14,
      center: [startLng.value, startLat.value],
      mapStyle: 'amap://styles/light'
    })
    
    // 添加起点标记
    startMarker = new AMap.Marker({
      position: [startLng.value, startLat.value],
      content: `<div class="custom-marker start-marker">
        <div class="marker-dot"></div>
        <div class="marker-label">上车点</div>
      </div>`,
      offset: new AMap.Pixel(-15, -15)
    })
    map.add(startMarker)
    
    // 添加模拟司机位置
    addDriverMarkers(AMap)
    
    mapLoading.value = false
  } catch (error) {
    console.error('地图加载失败:', error)
    mapLoading.value = false
  }
}

// 添加司机标记
const addDriverMarkers = (AMap) => {
  const drivers = [
    { lng: 110.365, lat: 21.205 },
    { lng: 110.355, lat: 21.195 },
    { lng: 110.370, lat: 21.210 }
  ]
  
  drivers.forEach((driver, index) => {
    const marker = new AMap.Marker({
      position: [driver.lng, driver.lat],
      content: `<div class="custom-marker driver-marker">
        <svg viewBox="0 0 24 24" width="24" height="24" fill="#10b981">
          <path d="M18.92 6.01C18.72 5.42 18.16 5 17.5 5h-11c-.66 0-1.21.42-1.42 1.01L3 12v8c0 .55.45 1 1 1h1c.55 0 1-.45 1-1v-1h12v1c0 .55.45 1 1 1h1c.55 0 1-.45 1-1v-8l-2.08-5.99z"/>
        </svg>
      </div>`,
      offset: new AMap.Pixel(-12, -12)
    })
    map.add(marker)
    driverMarkers.push(marker)
  })
}

// 清除所有路线
const clearRoute = () => {
  if (polyline && map) {
    map.remove(polyline)
    polyline = null
  }
}

// 更新终点标记和路线（使用驾车路线规划）
const updateEndMarker = async () => {
  if (!map || !window.AMap) return
  if (!startLng.value || !startLat.value || !endLng.value || !endLat.value) return
  
  const AMap = window.AMap
  
  // 移除旧的终点标记和路线
  if (endMarker) {
    map.remove(endMarker)
    endMarker = null
  }
  clearRoute()
  
  // 添加终点标记
  endMarker = new AMap.Marker({
    position: [endLng.value, endLat.value],
    content: `<div class="custom-marker end-marker">
      <svg viewBox="0 0 24 24" width="28" height="28" fill="#ef4444">
        <path d="M12 2C8.13 2 5 5.13 5 9c0 5.25 7 13 7 13s7-7.75 7-13c0-3.87-3.13-7-7-7zm0 9.5c-1.38 0-2.5-1.12-2.5-2.5s1.12-2.5 2.5-2.5 2.5 1.12 2.5 2.5-1.12 2.5-2.5 2.5z"/>
      </svg>
    </div>`,
    offset: new AMap.Pixel(-14, -28)
  })
  map.add(endMarker)
  
  // 保存当前的起终点坐标，防止异步回调时坐标已变化
  const currentStartLng = startLng.value
  const currentStartLat = startLat.value
  const currentEndLng = endLng.value
  const currentEndLat = endLat.value
  
  // 绘制路线的函数
  const drawRoute = (path) => {
    // 检查 map 是否存在
    if (!map || !window.AMap) return
    
    // 检查坐标是否已变化
    if (startLng.value !== currentStartLng || startLat.value !== currentStartLat ||
        endLng.value !== currentEndLng || endLat.value !== currentEndLat) {
      return // 坐标已变化，不绘制
    }
    
    clearRoute()
    polyline = new AMap.Polyline({
      path: path,
      strokeColor: '#6366f1',
      strokeWeight: 6,
      strokeOpacity: 0.9,
      strokeStyle: 'solid',
      lineJoin: 'round',
      lineCap: 'round'
    })
    map.add(polyline)
    
    // 调整视野
    if (startMarker && endMarker) {
      map.setFitView([startMarker, endMarker], false, [80, 80, 200, 80])
    }
  }
  
  // 使用驾车路线规划获取真实路线
  try {
    await new Promise((resolve) => {
      AMap.plugin('AMap.Driving', resolve)
    })
    
    const driving = new AMap.Driving({
      policy: AMap.DrivingPolicy.LEAST_TIME
    })
    
    driving.search(
      new AMap.LngLat(currentStartLng, currentStartLat),
      new AMap.LngLat(currentEndLng, currentEndLat),
      (status, result) => {
        let path = []
        
        if (status === 'complete' && result.routes && result.routes.length > 0) {
          // 获取驾车路线的所有路径点
          const route = result.routes[0]
          route.steps.forEach(step => {
            step.path.forEach(p => {
              path.push([p.lng, p.lat])
            })
          })
          console.log('驾车路线规划成功，路径点数:', path.length)
        } else {
          // 路线规划失败，使用直线
          console.warn('驾车路线规划失败:', status, result)
          path = [
            [currentStartLng, currentStartLat],
            [currentEndLng, currentEndLat]
          ]
        }
        
        drawRoute(path)
      }
    )
  } catch (error) {
    console.error('路线规划插件加载失败:', error)
    // 失败时使用直线
    drawRoute([
      [currentStartLng, currentStartLat],
      [currentEndLng, currentEndLat]
    ])
  }
}

// 监听终点变化（仅用于快捷选择等场景）
watch([endLng, endLat], () => {
  if (endLng.value && endLat.value && startLng.value && startLat.value) {
    // 只有当已经有起点时才自动更新路线
    // selectPlace 中已手动调用，这里用于快捷地点等场景
    updateEndMarker()
  }
}, { flush: 'post' })

const places = [
  { name: '湛江火车站', address: '霞山区解放西路', lng: 110.3916, lat: 21.1968 },
  { name: '湛江西站', address: '麻章区湖秀路', lng: 110.2756, lat: 21.3067 },
  { name: '吴川机场', address: '吴川市塘缀镇', lng: 110.5833, lat: 21.2167 },
  { name: '金沙湾', address: '赤坎区金沙湾观海长廊', lng: 110.3580, lat: 21.2800 },
  { name: '湛江中心医院', address: '赤坎区源珠路', lng: 110.3589, lat: 21.1977 },
  { name: '万达广场', address: '开发区乐山路', lng: 110.3850, lat: 21.2100 },
  { name: '海滨公园', address: '霞山区海滨大道南', lng: 110.3600, lat: 21.2000 },
  { name: '湛江师范学院', address: '赤坎区寸金路', lng: 110.3400, lat: 21.2600 }
]

const filteredPlaces = computed(() => {
  if (!searchKeyword.value) return places
  return places.filter(p => 
    p.name.includes(searchKeyword.value) || 
    p.address.includes(searchKeyword.value)
  )
})

const selectQuickPlace = (name) => {
  const place = places.find(p => p.name === name)
  if (place) {
    endAddress.value = place.name
    endLng.value = place.lng
    endLat.value = place.lat
    calculateFare()
  }
}

// 打开位置选择弹窗
const openLocationModal = (type) => {
  selectingType.value = type
  showLocationModal.value = true
}

// 选择地点
const selectPlace = (place) => {
  if (selectingType.value === 'start') {
    startAddress.value = place.name
    startLng.value = place.lng
    startLat.value = place.lat
    // 更新起点标记
    updateStartMarker()
    // 如果已有终点，重新计算路线
    if (endAddress.value && endLng.value && endLat.value) {
      calculateFare()
      updateEndMarker()
    }
  } else {
    endAddress.value = place.name
    endLng.value = place.lng
    endLat.value = place.lat
    // 计算费用，路线更新由 watch 触发
    calculateFare()
  }
  showLocationModal.value = false
  searchKeyword.value = ''
}

// 更新起点标记
const updateStartMarker = () => {
  if (!map || !window.AMap) return
  
  const AMap = window.AMap
  
  // 更新起点标记位置
  if (startMarker) {
    startMarker.setPosition([startLng.value, startLat.value])
  } else {
    // 如果起点标记不存在，创建一个
    startMarker = new AMap.Marker({
      position: [startLng.value, startLat.value],
      content: `<div class="custom-marker start-marker">
        <div class="marker-dot"></div>
        <div class="marker-label">上车点</div>
      </div>`,
      offset: new AMap.Pixel(-15, -15)
    })
    map.add(startMarker)
  }
}

const calculateFare = () => {
  // 根据距离计算费用
  const base = 10
  const distance = calculateDistance(startLng.value, startLat.value, endLng.value, endLat.value)
  estimatedFare.value = (base + distance * 2.5).toFixed(0)
}

// 计算两点间距离（简化版）
const calculateDistance = (lng1, lat1, lng2, lat2) => {
  const R = 6371 // 地球半径 km
  const dLat = (lat2 - lat1) * Math.PI / 180
  const dLng = (lng2 - lng1) * Math.PI / 180
  const a = Math.sin(dLat/2) * Math.sin(dLat/2) +
            Math.cos(lat1 * Math.PI / 180) * Math.cos(lat2 * Math.PI / 180) *
            Math.sin(dLng/2) * Math.sin(dLng/2)
  const c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1-a))
  return R * c
}

const callTaxi = async () => {
  if (!endAddress.value) {
    showToast('请选择目的地')
    return
  }

  // 检查登录状态
  if (!userStore.isLoggedIn) {
    showToast('请先登录')
    router.push('/login')
    return
  }

  loading.value = true
  
  try {
    // 调用 API 创建订单
    const orderData = {
      passengerName: userStore.userInfo?.realName || '乘客',
      passengerPhone: userStore.userInfo?.phone || '13800000000',
      startAddress: startAddress.value,
      startLng: startLng.value,
      startLat: startLat.value,
      endAddress: endAddress.value,
      endLng: endLng.value,
      endLat: endLat.value
    }
    
    console.log('创建订单:', orderData)
    const res = await orderApi.create(orderData)
    
    if (res.code === 200 && res.data) {
      showToast({ message: '叫车成功，正在为您派单', type: 'success' })
      // 跳转到订单详情，传递真实的订单ID
      router.push(`/order/${res.data.id}`)
    } else {
      showToast(res.message || '叫车失败，请重试')
    }
  } catch (error) {
    console.error('创建订单失败:', error)
    showToast('叫车失败，请重试')
  } finally {
    loading.value = false
  }
}

const loadNearbyDrivers = () => {
  // 模拟附近司机
  nearbyDrivers.value = [
    { id: 1, name: '张师傅' },
    { id: 2, name: '李师傅' },
    { id: 3, name: '王师傅' }
  ]
}

onMounted(() => {
  initMap()
  loadNearbyDrivers()
})

onUnmounted(() => {
  if (map) {
    map.destroy()
    map = null
  }
})
</script>

<style scoped>
.home-page {
  height: 100vh;
  overflow: hidden;
}

.map-container {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 280px; /* 为底部面板留空间 */
  z-index: 1;
}

.amap-box {
  width: 100%;
  height: 100%;
}

.map-loading {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 10px;
  color: #64748b;
  font-size: 14px;
}

.loading-spinner.small {
  width: 24px;
  height: 24px;
  border: 3px solid #e2e8f0;
  border-top-color: #6366f1;
  border-radius: 50%;
  animation: spin 1s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.bottom-panel {
  position: fixed;
  bottom: 65px; /* tabbar 高度 */
  left: 0;
  right: 0;
  background: #fff;
  border-radius: 24px 24px 0 0;
  box-shadow: 0 -10px 40px rgba(0, 0, 0, 0.1);
  padding: 20px 20px 24px;
  z-index: 100;
}

.location-item {
  cursor: pointer;
  display: flex;
  align-items: center;
}

.change-btn {
  margin-left: auto;
  font-size: 12px;
  color: #6366f1;
  padding: 4px 8px;
  background: rgba(99, 102, 241, 0.1);
  border-radius: 4px;
}

/* 自定义地图标记样式 */
:deep(.custom-marker) {
  display: flex;
  align-items: center;
  justify-content: center;
}

:deep(.start-marker) {
  position: relative;
}

:deep(.start-marker .marker-dot) {
  width: 16px;
  height: 16px;
  background: #6366f1;
  border-radius: 50%;
  border: 3px solid #fff;
  box-shadow: 0 2px 8px rgba(99, 102, 241, 0.5);
}

:deep(.start-marker .marker-label) {
  position: absolute;
  top: 22px;
  left: 50%;
  transform: translateX(-50%);
  background: #6366f1;
  color: #fff;
  padding: 2px 8px;
  border-radius: 4px;
  font-size: 12px;
  white-space: nowrap;
}

:deep(.end-marker) {
  filter: drop-shadow(0 2px 4px rgba(239, 68, 68, 0.4));
}

:deep(.driver-marker) {
  background: #fff;
  border-radius: 50%;
  padding: 4px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.15);
}
</style>
