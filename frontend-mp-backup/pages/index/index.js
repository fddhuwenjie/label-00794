const app = getApp()
const wsClient = require('../../utils/websocket')

Page({
  data: {
    isOnline: false,
    autoAccept: false, // 自动抢单模式
    wsConnected: false,
    todayStats: {
      orders: 0,
      income: '0.00',
      hours: '0.0'
    },
    pendingOrders: [],
    currentOrder: null,
    driverId: null,
    driverName: '',
    plateNo: '',
    // 自定义弹窗相关
    showOrderModal: false,
    modalOrder: null,
    // 地图相关
    mapCenter: { lat: 21.2000, lng: 110.3600 },
    mapScale: 14,
    mapMarkers: [],
    mapPolyline: [],
    driverLocation: { lat: 21.2100, lng: 110.3700 }
  },

  // 地图控制器
  mapCtx: null,
  locationTimer: null,

  onLoad() {
    // 清理可能存在的英文旧数据
    this.cleanOldData()
    this.checkLogin()
  },

  // 清理英文旧数据
  cleanOldData() {
    const savedOrder = wx.getStorageSync('current_order')
    if (savedOrder && savedOrder.passengerName) {
      // 检查是否包含英文（旧数据）
      if (/Passenger|Driver|[A-Z][a-z]+\s[A-Z]/.test(savedOrder.passengerName)) {
        console.log('清除旧的英文缓存数据:', savedOrder.passengerName)
        wx.removeStorageSync('current_order')
      }
    }
  },

  onShow() {
    if (app.globalData.token) {
      this.loadDriverInfo()
      this.loadTodayStats()
      this.loadCurrentOrder()
      
      // 如果已上线，检查WebSocket状态
      if (this.data.isOnline) {
        this.setData({ wsConnected: wsClient.getConnected() })
      }
    }
  },

  onHide() {
    // 页面隐藏时不断开WebSocket，保持后台连接
  },

  onUnload() {
    // 页面卸载时断开WebSocket
    wsClient.disconnect()
  },

  onPullDownRefresh() {
    this.loadTodayStats()
    wx.stopPullDownRefresh()
  },

  checkLogin() {
    if (!app.globalData.token) {
      wx.redirectTo({ url: '/pages/login/login' })
      return
    }
    this.setData({
      driverId: app.globalData.driverId || 1
    })
    this.loadDriverInfo()
  },

  loadDriverInfo() {
    // 获取司机信息
    app.request({
      url: `/driver/${this.data.driverId}`,
      method: 'GET'
    }).then(res => {
      if (res.code === 200 && res.data) {
        this.setData({
          driverName: res.data.name || '司机',
          plateNo: res.data.vehicle?.plateNo || ''
        })
      }
    }).catch(() => {
      // 使用模拟数据
      this.setData({ 
        driverName: '张师傅',
        plateNo: '粤G-A12345'
      })
    })
  },

  loadTodayStats() {
    // 模拟今日统计
    this.setData({
      todayStats: {
        orders: 8,
        income: '256.50',
        hours: '6.5'
      }
    })
  },

  loadCurrentOrder() {
    // 检查本地是否有进行中的订单
    const savedOrder = wx.getStorageSync('current_order')
    if (savedOrder) {
      this.setData({ currentOrder: savedOrder })
      // 初始化地图并更新显示
      setTimeout(() => {
        this.initMap()
        this.updateMapDisplay()
        this.simulateDriverMovement()
      }, 500)
    }
  },

  // 设置WebSocket事件监听
  setupWebSocket() {
    const self = this

    // 连接成功
    wsClient.on('connected', () => {
      console.log('WebSocket已连接')
      self.setData({ wsConnected: true })
      wx.showToast({ title: '已连接服务器', icon: 'success' })
    })

    // 断开连接
    wsClient.on('disconnected', () => {
      console.log('WebSocket已断开')
      self.setData({ wsConnected: false })
    })

    // 收到新订单
    wsClient.on('new_order', (data) => {
      console.log('收到新订单:', data)
      
      // 播放提示音
      wx.vibrateShort({ type: 'medium' })
      
      // 添加到待接订单列表
      const newOrder = {
        id: data.orderId,
        orderNo: data.orderNo || ('ORD' + data.orderId),
        passengerName: data.passengerName || '乘客',
        passengerPhone: data.passengerPhone || '未知',
        startAddress: data.startAddress,
        endAddress: data.endAddress,
        estimatedFare: data.estimatedFare,
        distance: data.distance || data.estimatedDistance || '1.0',
        startLat: data.startLat || 21.2000,
        startLng: data.startLng || 110.3600,
        endLat: data.endLat || 21.1968,
        endLng: data.endLng || 110.3916
      }
      
      // 检查是否开启自动抢单
      if (self.data.autoAccept && !self.data.currentOrder) {
        // 自动接单
        self.doAcceptOrder(newOrder)
      } else {
        // 添加到待接列表
        const pendingOrders = [newOrder, ...self.data.pendingOrders]
        self.setData({ 
          pendingOrders,
          // 显示自定义弹窗
          showOrderModal: true,
          modalOrder: newOrder
        })
      }
    })

    // 订单被其他司机接走
    wsClient.on('order_taken', (data) => {
      console.log('订单被接走:', data)
      // 从待接列表移除
      const pendingOrders = self.data.pendingOrders.filter(o => o.id !== data.orderId)
      self.setData({ pendingOrders })
    })

    // 收到管理员派单
    wsClient.on('order_dispatched', (data) => {
      console.log('收到管理员派单:', data)
      
      // 震动提示
      wx.vibrateShort({ type: 'heavy' })
      
      // 构建订单数据
      const dispatchedOrder = {
        id: data.orderId,
        orderNo: data.orderNo || ('ORD' + data.orderId),
        passengerName: data.passengerName || '乘客',
        passengerPhone: data.passengerPhone || '未知',
        startAddress: data.startAddress,
        endAddress: data.endAddress,
        estimatedFare: data.estimatedFare,
        estimatedDistance: data.estimatedDistance || '1.0',
        status: 'ACCEPTED'
      }
      
      // 直接设置为当前订单（管理员派单无需确认）
      wx.setStorageSync('current_order', dispatchedOrder)
      
      // 从待接列表移除（如果存在）
      const pendingOrders = self.data.pendingOrders.filter(o => o.id !== data.orderId)
      
      self.setData({
        currentOrder: dispatchedOrder,
        pendingOrders: pendingOrders,
        // 关闭弹窗（如果有）
        showOrderModal: false,
        modalOrder: null
      })
      
      // 显示接单成功提示
      wx.showToast({ 
        title: '已接到派单', 
        icon: 'success',
        duration: 2000
      })
    })

    // 状态更新
    wsClient.on('status_update', (data) => {
      console.log('状态更新:', data)
      if (self.data.currentOrder && self.data.currentOrder.id === data.orderId) {
        // 如果乘客取消了订单
        if (data.status === 'CANCELLED') {
          wx.showModal({
            title: '订单已取消',
            content: '乘客取消了该订单',
            showCancel: false
          })
          wx.removeStorageSync('current_order')
          self.setData({ currentOrder: null })
        }
      }
    })

    // 连接WebSocket
    wsClient.connect('driver_' + this.data.driverId)
  },

  // 切换上线状态
  toggleStatus(e) {
    const isOnline = e.detail.value
    
    if (isOnline) {
      // 上线 - 连接WebSocket
      this.setData({ isOnline: true })
      this.setupWebSocket()
      wx.showToast({ title: '已开始接单', icon: 'success' })
    } else {
      // 下线 - 断开WebSocket
      wsClient.disconnect()
      this.setData({ 
        isOnline: false, 
        wsConnected: false,
        pendingOrders: [],
        autoAccept: false
      })
      wx.showToast({ title: '已停止接单', icon: 'success' })
    }
  },

  // 切换自动抢单
  toggleAutoAccept(e) {
    const autoAccept = e.detail.value
    this.setData({ autoAccept })
    wx.showToast({ 
      title: autoAccept ? '已开启自动抢单' : '已关闭自动抢单', 
      icon: 'success' 
    })
  },

  refreshOrders() {
    wx.showLoading({ title: '刷新中...' })
    setTimeout(() => {
      wx.hideLoading()
      wx.showToast({ title: '已刷新', icon: 'success' })
    }, 500)
  },

  // 接单按钮点击（列表中的接单）
  acceptOrder(e) {
    const orderId = e.currentTarget.dataset.id
    const order = this.data.pendingOrders.find(o => o.id === orderId)
    
    if (!order) return
    
    // 直接接单，不再弹确认框
    this.doAcceptOrder(order)
  },

  // 关闭自定义弹窗
  closeOrderModal() {
    this.setData({
      showOrderModal: false
    })
  },

  // 弹窗中点击接单
  acceptModalOrder() {
    const order = this.data.modalOrder
    if (order) {
      this.doAcceptOrder(order)
      // 关闭弹窗
      this.setData({
        showOrderModal: false,
        modalOrder: null
      })
    }
  },

  // 执行接单
  doAcceptOrder(order) {
    const self = this
    
    // 先调用后端API接单
    app.request({
      url: `/order/${order.id}/accept`,
      method: 'POST',
      data: {
        driverId: self.data.driverId
      }
    }).then(res => {
      if (res.code === 200) {
        // 通过WebSocket通知乘客
        wsClient.acceptOrder(order.id, {
          name: self.data.driverName,
          plateNo: self.data.plateNo
        })

        const currentOrder = {
          ...order,
          status: 'ACCEPTED'
        }
        
        // 保存当前订单
        wx.setStorageSync('current_order', currentOrder)
        
        // 从待接列表移除
        const pendingOrders = self.data.pendingOrders.filter(o => o.id !== order.id)
        
        self.setData({
          currentOrder: currentOrder,
          pendingOrders: pendingOrders,
          showOrderModal: false,
          modalOrder: null
        })
        
        // 初始化地图显示
        setTimeout(() => {
          self.initMap()
          self.updateMapDisplay()
          self.simulateDriverMovement()
        }, 300)
        
        wx.showToast({ title: '接单成功', icon: 'success' })
      } else {
        wx.showToast({ title: res.message || '接单失败', icon: 'none' })
      }
    }).catch(err => {
      console.error('接单失败:', err)
      // 即使API失败，也通过WebSocket通知
      wsClient.acceptOrder(order.id, {
        name: self.data.driverName,
        plateNo: self.data.plateNo
      })

      const currentOrder = {
        ...order,
        status: 'ACCEPTED'
      }
      
      wx.setStorageSync('current_order', currentOrder)
      const pendingOrders = self.data.pendingOrders.filter(o => o.id !== order.id)
      
      self.setData({
        currentOrder: currentOrder,
        pendingOrders: pendingOrders,
        showOrderModal: false,
        modalOrder: null
      })
      
      // 初始化地图显示
      setTimeout(() => {
        self.initMap()
        self.updateMapDisplay()
        self.simulateDriverMovement()
      }, 300)
      
      wx.showToast({ title: '接单成功', icon: 'success' })
    })
  },

  callPassenger() {
    const phone = this.data.currentOrder?.passengerPhone
    if (phone) {
      wx.makePhoneCall({
        phoneNumber: phone.replace(/\*/g, '0'), // 替换掩码
        fail: () => {
          wx.showToast({ title: '拨号失败', icon: 'none' })
        }
      })
    }
  },

  navigateToPickup() {
    const order = this.data.currentOrder
    if (order) {
      wx.openLocation({
        latitude: order.startLat || 21.2000,
        longitude: order.startLng || 110.3600,
        name: order.startAddress,
        address: order.startAddress,
        scale: 15
      })
    }
  },

  navigateToDestination() {
    const order = this.data.currentOrder
    if (order) {
      wx.openLocation({
        latitude: order.endLat || 21.1968,
        longitude: order.endLng || 110.3916,
        name: order.endAddress,
        address: order.endAddress,
        scale: 15
      })
    }
  },

  // 到达上车点
  arrivePickup() {
    const self = this
    wx.showModal({
      title: '确认到达',
      content: '确认已到达上车点吗？',
      success: (res) => {
        if (res.confirm) {
          // 通过WebSocket通知乘客
          wsClient.updateStatus(self.data.currentOrder.id, 'ARRIVED')

          const currentOrder = {
            ...self.data.currentOrder,
            status: 'ARRIVED'
          }
          
          // 将司机位置设置到上车点
          const startPos = {
            lat: currentOrder.startLat || 21.2000,
            lng: currentOrder.startLng || 110.3600
          }
          
          wx.setStorageSync('current_order', currentOrder)
          self.setData({ 
            currentOrder,
            driverLocation: startPos
          })
          
          // 停止之前的移动模拟
          if (self.movementTimer) {
            clearInterval(self.movementTimer)
            self.movementTimer = null
          }
          
          // 更新地图显示
          self.updateMapDisplay()
          
          wx.showToast({ title: '已通知乘客', icon: 'success' })
        }
      }
    })
  },

  // 开始行程
  startTrip() {
    const self = this
    wx.showModal({
      title: '开始行程',
      content: '乘客已上车，确认开始行程吗？',
      success: (res) => {
        if (res.confirm) {
          // 通过WebSocket通知乘客
          wsClient.updateStatus(self.data.currentOrder.id, 'IN_PROGRESS')

          const currentOrder = {
            ...self.data.currentOrder,
            status: 'IN_PROGRESS'
          }
          
          wx.setStorageSync('current_order', currentOrder)
          self.setData({ currentOrder })
          
          // 更新地图显示
          self.updateMapDisplay()
          
          // 开始模拟向目的地移动
          self.simulateDriverMovement()
          
          wx.showToast({ title: '行程开始', icon: 'success' })
          
          // 开始位置上报
          self.startLocationReport()
        }
      }
    })
  },

  // 完成行程
  completeTrip() {
    wx.showModal({
      title: '完成行程',
      content: '确定已完成本次行程吗？',
      success: (res) => {
        if (res.confirm) {
          // 通过WebSocket通知乘客
          wsClient.updateStatus(this.data.currentOrder.id, 'COMPLETED')

          const order = this.data.currentOrder
          
          // 停止位置上报
          this.stopLocationReport()
          
          // 清除当前订单
          wx.removeStorageSync('current_order')
          
          this.setData({
            currentOrder: null,
            'todayStats.orders': this.data.todayStats.orders + 1,
            'todayStats.income': (parseFloat(this.data.todayStats.income) + parseFloat(order.estimatedFare)).toFixed(2)
          })
          
          wx.showToast({ title: '行程已完成', icon: 'success' })
        }
      }
    })
  },

  // 开始位置上报
  startLocationReport() {
    this.locationTimer = setInterval(() => {
      wx.getLocation({
        type: 'gcj02',
        success: (res) => {
          if (this.data.currentOrder) {
            wsClient.updateLocation(
              this.data.currentOrder.id,
              res.latitude,
              res.longitude
            )
          }
        }
      })
    }, 5000) // 每5秒上报一次
  },

  // 停止位置上报
  stopLocationReport() {
    if (this.locationTimer) {
      clearInterval(this.locationTimer)
      this.locationTimer = null
    }
  },

  getStatusText(status) {
    const map = {
      'ACCEPTED': '前往接乘客',
      'ARRIVED': '等待乘客上车',
      'IN_PROGRESS': '行程中'
    }
    return map[status] || status
  },

  // ==================== 地图相关方法 ====================
  
  // 初始化地图
  initMap() {
    this.mapCtx = wx.createMapContext('orderMap')
  },

  // 更新地图标记和路线
  updateMapDisplay() {
    const order = this.data.currentOrder
    if (!order) return

    const startPos = { lat: order.startLat || 21.2000, lng: order.startLng || 110.3600 }
    const endPos = { lat: order.endLat || 21.1968, lng: order.endLng || 110.3916 }
    const driverPos = this.data.driverLocation
    const isInProgress = order.status === 'IN_PROGRESS'

    // 构建标记点 - 清晰的圆形标记
    const markers = [
      // 司机位置 - 大的黄色出租车标记
      {
        id: 1,
        latitude: driverPos.lat,
        longitude: driverPos.lng,
        width: 50,
        height: 50,
        anchor: { x: 0.5, y: 0.5 },
        callout: {
          content: '司机位置',
          color: '#1f2937',
          fontSize: 12,
          fontWeight: 'bold',
          borderRadius: 8,
          padding: 6,
          bgColor: '#fef3c7',
          borderColor: '#f59e0b',
          borderWidth: 1,
          display: 'ALWAYS',
          textAlign: 'center',
          anchorY: -5
        },
        label: {
          content: '🚕',
          fontSize: 28,
          anchorX: 0,
          anchorY: -14,
          textAlign: 'center'
        }
      },
      // 目的地 - 橙色标记
      {
        id: 3,
        latitude: endPos.lat,
        longitude: endPos.lng,
        width: 40,
        height: 40,
        anchor: { x: 0.5, y: 0.5 },
        callout: {
          content: '目的地',
          color: '#9a3412',
          fontSize: 12,
          fontWeight: 'bold',
          borderRadius: 8,
          padding: 6,
          bgColor: '#fed7aa',
          borderColor: '#f59e0b',
          borderWidth: 1,
          display: 'ALWAYS',
          textAlign: 'center',
          anchorY: -5
        },
        label: {
          content: '🏁',
          fontSize: 24,
          anchorX: 0,
          anchorY: -12,
          textAlign: 'center'
        }
      }
    ]

    // 行程未开始时显示上车点标记
    if (!isInProgress) {
      markers.push({
        id: 2,
        latitude: startPos.lat,
        longitude: startPos.lng,
        width: 40,
        height: 40,
        anchor: { x: 0.5, y: 0.5 },
        callout: {
          content: '乘客上车点',
          color: '#166534',
          fontSize: 12,
          fontWeight: 'bold',
          borderRadius: 8,
          padding: 6,
          bgColor: '#dcfce7',
          borderColor: '#22c55e',
          borderWidth: 1,
          display: 'ALWAYS',
          textAlign: 'center',
          anchorY: -5
        },
        label: {
          content: '📍',
          fontSize: 24,
          anchorX: 0,
          anchorY: -12,
          textAlign: 'center'
        }
      })
    }

    // 构建路线
    let polyline = []
    
    if (order.status === 'ACCEPTED') {
      // 司机前往上车点
      const pathPoints = this.generatePathPoints(driverPos, startPos, 10)
      polyline = [
        {
          points: pathPoints,
          color: '#6366f1',
          width: 8,
          dottedLine: false,
          arrowLine: true,
          borderColor: '#4338ca',
          borderWidth: 1
        }
      ]
    } else if (order.status === 'IN_PROGRESS') {
      // 行驶中，从司机当前位置到目的地
      const pathPoints = this.generatePathPoints(driverPos, endPos, 15)
      polyline = [
        {
          points: pathPoints,
          color: '#22c55e',
          width: 8,
          dottedLine: false,
          arrowLine: true,
          borderColor: '#16a34a',
          borderWidth: 1
        }
      ]
    } else if (order.status === 'ARRIVED') {
      // 司机已到达上车点，显示到目的地的预计路线
      const pathPoints = this.generatePathPoints(startPos, endPos, 15)
      polyline = [{
        points: pathPoints,
        color: '#f59e0b',
        width: 6,
        dottedLine: true,
        arrowLine: false
      }]
    }

    // 计算地图中心点和缩放级别以显示所有标记
    // 行程中只显示司机和目的地
    const pointsToInclude = isInProgress 
      ? [driverPos, endPos]
      : [driverPos, startPos, endPos]
    
    const allLats = pointsToInclude.map(p => p.lat)
    const allLngs = pointsToInclude.map(p => p.lng)
    const centerLat = (Math.min(...allLats) + Math.max(...allLats)) / 2
    const centerLng = (Math.min(...allLngs) + Math.max(...allLngs)) / 2

    this.setData({
      mapMarkers: markers,
      mapPolyline: polyline,
      mapCenter: { lat: centerLat, lng: centerLng },
      mapScale: 14
    })

    // 让地图自适应显示所有标记点
    if (this.mapCtx) {
      this.mapCtx.includePoints({
        points: pointsToInclude.map(p => ({ latitude: p.lat, longitude: p.lng })),
        padding: [60, 60, 60, 60]
      })
    }
  },

  // 生成路径点（模拟道路走向）
  generatePathPoints(start, end, numPoints) {
    const points = []
    for (let i = 0; i <= numPoints; i++) {
      const t = i / numPoints
      // 添加一些随机偏移模拟道路弯曲
      const noise = (i > 0 && i < numPoints) ? (Math.random() - 0.5) * 0.002 : 0
      points.push({
        latitude: start.lat + (end.lat - start.lat) * t + noise,
        longitude: start.lng + (end.lng - start.lng) * t + noise
      })
    }
    return points
  },

  // 模拟司机位置更新
  simulateDriverMovement() {
    const order = this.data.currentOrder
    if (!order) return

    const self = this
    const startPos = { lat: order.startLat || 21.2000, lng: order.startLng || 110.3600 }
    const endPos = { lat: order.endLat || 21.1968, lng: order.endLng || 110.3916 }
    
    // 根据状态确定目标位置
    let targetPos = startPos
    if (order.status === 'IN_PROGRESS') {
      targetPos = endPos
    }

    // 清除之前的定时器
    if (this.movementTimer) {
      clearInterval(this.movementTimer)
    }

    // 模拟移动
    this.movementTimer = setInterval(() => {
      const current = self.data.driverLocation
      const dx = (targetPos.lng - current.lng) * 0.1
      const dy = (targetPos.lat - current.lat) * 0.1

      // 判断是否到达
      const distance = Math.sqrt(dx * dx + dy * dy)
      if (distance < 0.0005) {
        clearInterval(self.movementTimer)
        return
      }

      // 更新位置
      self.setData({
        driverLocation: {
          lat: current.lat + dy,
          lng: current.lng + dx
        }
      })

      // 更新地图显示
      self.updateMapDisplay()
    }, 1000)
  },

  // 定位到司机位置
  locateDriver() {
    if (this.mapCtx) {
      this.mapCtx.moveToLocation({
        latitude: this.data.driverLocation.lat,
        longitude: this.data.driverLocation.lng
      })
    }
  },

  // 放大地图
  zoomIn() {
    const scale = Math.min(this.data.mapScale + 1, 20)
    this.setData({ mapScale: scale })
  },

  // 缩小地图
  zoomOut() {
    const scale = Math.max(this.data.mapScale - 1, 5)
    this.setData({ mapScale: scale })
  }
})
