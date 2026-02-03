<template>
  <div class="page home-page">
    <!-- 高德地图区域 -->
    <div class="map-container">
      <div id="amap-container" class="amap"></div>
      
      <!-- 地图加载中 -->
      <div v-if="mapLoading" class="map-loading">
        <div class="loading-spinner"></div>
        <span>地图加载中...</span>
      </div>
      
      <!-- 定位按钮 -->
      <div class="map-controls">
        <button class="control-btn" @click="locateUser">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <circle cx="12" cy="12" r="3"/>
            <path d="M12 2v4M12 18v4M2 12h4M18 12h4"/>
          </svg>
        </button>
      </div>
    </div>

    <!-- 底部面板 -->
    <div class="bottom-panel">
      <div class="panel-handle"></div>
      
      <!-- 位置输入 -->
      <div class="location-inputs" @click="showLocationModal = true">
        <div class="location-item">
          <div class="location-dot start"></div>
          <span class="location-text" :class="{ placeholder: !startAddress }">
            {{ startAddress || '您在哪儿上车？' }}
          </span>
        </div>
        <div class="location-item">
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
        <div class="modal-title">选择地点</div>
        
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
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { showToast } from 'vant'
import { orderApi } from '@/api'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()

// 地图相关
const mapLoading = ref(true)
let map = null
let startMarker = null
let endMarker = null
let driverMarkers = []

const startAddress = ref('海滨大道168号')
const startLng = ref(110.3600)
const startLat = ref(21.2000)
const endAddress = ref('')
const endLng = ref(0)
const endLat = ref(0)
const loading = ref(false)
const showLocationModal = ref(false)
const searchKeyword = ref('')
const estimatedFare = ref(0)
const nearbyDrivers = ref([])

// 初始化高德地图
const initAMap = () => {
  if (typeof AMap === 'undefined') {
    console.error('高德地图SDK未加载')
    mapLoading.value = false
    return
  }

  map = new AMap.Map('amap-container', {
    zoom: 14,
    center: [startLng.value, startLat.value],
    mapStyle: 'amap://styles/light'
  })

  map.on('complete', () => {
    mapLoading.value = false
    addStartMarker()
    loadNearbyDrivers()
  })
}

// 添加起点标记
const addStartMarker = () => {
  if (!map) return
  
  if (startMarker) {
    map.remove(startMarker)
  }

  startMarker = new AMap.Marker({
    position: [startLng.value, startLat.value],
    content: `<div class="custom-marker start-marker">
      <div class="marker-dot"></div>
      <div class="marker-pulse"></div>
    </div>`,
    offset: new AMap.Pixel(-15, -15)
  })

  map.add(startMarker)
}

// 添加终点标记
const addEndMarker = () => {
  if (!map || !endLng.value) return
  
  if (endMarker) {
    map.remove(endMarker)
  }

  endMarker = new AMap.Marker({
    position: [endLng.value, endLat.value],
    content: `<div class="custom-marker end-marker">
      <svg viewBox="0 0 24 24" fill="#ef4444" width="32" height="32">
        <path d="M12 2C8.13 2 5 5.13 5 9c0 5.25 7 13 7 13s7-7.75 7-13c0-3.87-3.13-7-7-7z"/>
      </svg>
    </div>`,
    offset: new AMap.Pixel(-16, -32)
  })

  map.add(endMarker)
  
  // 调整视野包含起终点
  map.setFitView([startMarker, endMarker], false, [50, 50, 50, 50])
}

// 添加司机标记
const addDriverMarkers = () => {
  if (!map) return
  
  // 清除旧标记
  driverMarkers.forEach(m => map.remove(m))
  driverMarkers = []

  nearbyDrivers.value.forEach(driver => {
    const marker = new AMap.Marker({
      position: [driver.lng, driver.lat],
      content: `<div class="driver-marker-icon">🚕</div>`,
      offset: new AMap.Pixel(-15, -15)
    })
    map.add(marker)
    driverMarkers.push(marker)
  })
}

// 定位用户
const locateUser = () => {
  if (!map) return
  
  showToast('正在定位...')
  
  // 使用高德定位
  AMap.plugin('AMap.Geolocation', () => {
    const geolocation = new AMap.Geolocation({
      enableHighAccuracy: true,
      timeout: 10000
    })
    
    geolocation.getCurrentPosition((status, result) => {
      if (status === 'complete') {
        startLng.value = result.position.lng
        startLat.value = result.position.lat
        startAddress.value = result.formattedAddress || '当前位置'
        map.setCenter([startLng.value, startLat.value])
        addStartMarker()
        showToast('定位成功')
      } else {
        showToast('定位失败，请检查位置权限')
      }
    })
  })
}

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
    addEndMarker()
  }
}

const selectPlace = (place) => {
  endAddress.value = place.name
  endLng.value = place.lng
  endLat.value = place.lat
  showLocationModal.value = false
  searchKeyword.value = ''
  calculateFare()
  addEndMarker()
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
  // 模拟附近司机（带坐标）
  nearbyDrivers.value = [
    { id: 1, name: '张师傅', lng: 110.355, lat: 21.205 },
    { id: 2, name: '李师傅', lng: 110.365, lat: 21.195 },
    { id: 3, name: '王师傅', lng: 110.370, lat: 21.208 }
  ]
  addDriverMarkers()
}

onMounted(() => {
  initAMap()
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
  padding-bottom: 60px;
}

.bottom-panel {
  padding-bottom: calc(60px + env(safe-area-inset-bottom));
}

/* 高德地图容器 */
.amap {
  width: 100%;
  height: 100%;
}

/* 地图加载 */
.map-loading {
  position: absolute;
  inset: 0;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  background: #f8fafc;
  gap: 12px;
  z-index: 10;
}

.map-loading .loading-spinner {
  width: 32px;
  height: 32px;
  border: 3px solid #e2e8f0;
  border-top-color: #6366f1;
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.map-loading span {
  font-size: 14px;
  color: #64748b;
}

/* 地图控件 */
.map-controls {
  position: absolute;
  right: 16px;
  bottom: 200px;
  z-index: 100;
}

.control-btn {
  width: 44px;
  height: 44px;
  background: #fff;
  border: none;
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
}

.control-btn svg {
  width: 22px;
  height: 22px;
  color: #6366f1;
}
</style>

<style>
/* 自定义地图标记（全局样式） */
.custom-marker {
  position: relative;
}

.start-marker .marker-dot {
  width: 16px;
  height: 16px;
  background: #6366f1;
  border-radius: 50%;
  border: 3px solid #fff;
  box-shadow: 0 2px 8px rgba(99, 102, 241, 0.4);
}

.start-marker .marker-pulse {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  width: 40px;
  height: 40px;
  background: rgba(99, 102, 241, 0.2);
  border-radius: 50%;
  animation: pulse 2s ease-out infinite;
}

@keyframes pulse {
  0% { transform: translate(-50%, -50%) scale(0.5); opacity: 1; }
  100% { transform: translate(-50%, -50%) scale(2); opacity: 0; }
}

.end-marker {
  filter: drop-shadow(0 2px 4px rgba(0, 0, 0, 0.2));
}

.driver-marker-icon {
  font-size: 28px;
  filter: drop-shadow(0 2px 4px rgba(0, 0, 0, 0.2));
}
</style>
