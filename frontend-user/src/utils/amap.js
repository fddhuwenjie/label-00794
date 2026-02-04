/**
 * 高德地图工具类
 * Key 从环境变量读取
 */

const AMAP_KEY = import.meta.env.VITE_AMAP_KEY || '8b45a87e420a2eaece7395d276c13b3c'
const AMAP_VERSION = '2.0'

// 加载高德地图 JS API
export function loadAMapScript() {
  return new Promise((resolve, reject) => {
    // 如果已加载，直接返回
    if (window.AMap) {
      resolve(window.AMap)
      return
    }

    // 检查是否正在加载
    if (window._AMapLoading) {
      window._AMapCallbacks = window._AMapCallbacks || []
      window._AMapCallbacks.push(resolve)
      return
    }

    window._AMapLoading = true
    window._AMapCallbacks = [resolve]

    // 创建 script 标签
    const script = document.createElement('script')
    script.type = 'text/javascript'
    script.src = `https://webapi.amap.com/maps?v=${AMAP_VERSION}&key=${AMAP_KEY}&callback=_initAMap`
    script.onerror = reject

    // 回调函数
    window._initAMap = function() {
      window._AMapLoading = false
      const callbacks = window._AMapCallbacks || []
      callbacks.forEach(cb => cb(window.AMap))
      window._AMapCallbacks = []
    }

    document.head.appendChild(script)
  })
}

// 创建地图实例
export async function createMap(container, options = {}) {
  const AMap = await loadAMapScript()
  
  const defaultOptions = {
    zoom: 14,
    center: [110.3594, 21.2707], // 湛江市中心
    mapStyle: 'amap://styles/light',
    ...options
  }

  return new AMap.Map(container, defaultOptions)
}

// 获取当前位置
export async function getCurrentPosition() {
  const AMap = await loadAMapScript()
  
  return new Promise((resolve, reject) => {
    AMap.plugin('AMap.Geolocation', function() {
      const geolocation = new AMap.Geolocation({
        enableHighAccuracy: true,
        timeout: 10000,
        buttonOffset: new AMap.Pixel(10, 20),
        zoomToAccuracy: true,
        buttonPosition: 'RB'
      })

      geolocation.getCurrentPosition(function(status, result) {
        if (status === 'complete') {
          resolve({
            lng: result.position.lng,
            lat: result.position.lat,
            address: result.formattedAddress
          })
        } else {
          // 定位失败，返回湛江默认位置
          resolve({
            lng: 110.3594,
            lat: 21.2707,
            address: '广东省湛江市'
          })
        }
      })
    })
  })
}

// 地理编码（地址 -> 坐标）
export async function geocode(address) {
  const AMap = await loadAMapScript()
  
  return new Promise((resolve, reject) => {
    AMap.plugin('AMap.Geocoder', function() {
      const geocoder = new AMap.Geocoder({
        city: '湛江'
      })

      geocoder.getLocation(address, function(status, result) {
        if (status === 'complete' && result.geocodes.length > 0) {
          const location = result.geocodes[0].location
          resolve({
            lng: location.lng,
            lat: location.lat,
            address: result.geocodes[0].formattedAddress
          })
        } else {
          reject(new Error('地址解析失败'))
        }
      })
    })
  })
}

// 逆地理编码（坐标 -> 地址）
export async function reverseGeocode(lng, lat) {
  const AMap = await loadAMapScript()
  
  return new Promise((resolve, reject) => {
    AMap.plugin('AMap.Geocoder', function() {
      const geocoder = new AMap.Geocoder({
        city: '湛江'
      })

      geocoder.getAddress([lng, lat], function(status, result) {
        if (status === 'complete' && result.regeocode) {
          resolve({
            address: result.regeocode.formattedAddress,
            district: result.regeocode.addressComponent.district
          })
        } else {
          reject(new Error('逆地理编码失败'))
        }
      })
    })
  })
}

// 路线规划
export async function drivingRoute(start, end) {
  const AMap = await loadAMapScript()
  
  return new Promise((resolve, reject) => {
    AMap.plugin('AMap.Driving', function() {
      const driving = new AMap.Driving({
        policy: AMap.DrivingPolicy.LEAST_TIME
      })

      driving.search(
        new AMap.LngLat(start.lng, start.lat),
        new AMap.LngLat(end.lng, end.lat),
        function(status, result) {
          if (status === 'complete') {
            const route = result.routes[0]
            resolve({
              distance: route.distance, // 米
              duration: route.time, // 秒
              steps: route.steps,
              path: route.steps.flatMap(s => s.path)
            })
          } else {
            // 失败时返回模拟数据
            resolve({
              distance: 5200,
              duration: 900,
              steps: [],
              path: []
            })
          }
        }
      )
    })
  })
}

// 计算预估费用
export function calculateFare(distance) {
  // distance 单位：米
  const km = distance / 1000
  const baseFare = 10 // 起步价
  const baseKm = 3 // 起步里程
  const pricePerKm = 2.5 // 每公里单价

  if (km <= baseKm) {
    return baseFare
  }
  return baseFare + (km - baseKm) * pricePerKm
}

export default {
  loadAMapScript,
  createMap,
  getCurrentPosition,
  geocode,
  reverseGeocode,
  drivingRoute,
  calculateFare
}
