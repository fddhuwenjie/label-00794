/**
 * 微信小程序 WebSocket 客户端
 * 用于司机端与后端实时通信
 */

let socketTask = null
let isConnected = false
let reconnectAttempts = 0
const maxReconnectAttempts = 5
const reconnectDelay = 3000
const listeners = {}
let userId = null
let pingTimer = null

/**
 * 连接WebSocket
 */
function connect(uid) {
  userId = uid || 'driver_' + Date.now()
  
  // 获取后端WebSocket地址
  const app = getApp()
  let baseUrl = app.globalData.baseUrl || 'http://localhost:8080'
  
  // 将http替换为ws
  let wsUrl = baseUrl.replace('http://', 'ws://').replace('https://', 'wss://')
  // 路径是 /api/ws/order
  wsUrl = wsUrl.replace('/api', '') + '/api/ws/order'
  
  console.log('正在连接WebSocket:', wsUrl)
  
  // 关闭之前的连接
  if (socketTask) {
    try {
      socketTask.close()
    } catch (e) {
      console.log('关闭旧连接失败', e)
    }
  }
  
  socketTask = wx.connectSocket({
    url: wsUrl,
    header: {
      'content-type': 'application/json'
    },
    success: () => {
      console.log('WebSocket连接请求已发送')
    },
    fail: (err) => {
      console.error('WebSocket连接请求失败:', err)
      scheduleReconnect()
    }
  })
  
  // 连接成功
  socketTask.onOpen(() => {
    console.log('WebSocket已连接')
    isConnected = true
    reconnectAttempts = 0
    
    // 注册为司机
    send({
      type: 'register',
      role: 'driver',
      userId: userId
    })
    
    // 启动心跳
    startPing()
    
    // 触发连接事件
    emit('connected')
  })

  // 收到消息
  socketTask.onMessage((res) => {
    try {
      const data = JSON.parse(res.data)
      console.log('收到WebSocket消息:', data)
      
      // 触发对应类型的事件
      emit(data.type, data)
      
      // 触发通用消息事件
      emit('message', data)
    } catch (error) {
      console.error('解析WebSocket消息失败:', error)
    }
  })

  // 连接关闭
  socketTask.onClose((res) => {
    console.log('WebSocket连接关闭:', res)
    isConnected = false
    socketTask = null
    stopPing()
    
    emit('disconnected')
    
    // 尝试重连
    if (res.code !== 1000) {
      scheduleReconnect()
    }
  })

  // 连接错误
  socketTask.onError((error) => {
    console.error('WebSocket错误:', error)
    emit('error', error)
  })
}

/**
 * 发送消息
 */
function send(data) {
  if (isConnected && socketTask) {
    socketTask.send({
      data: JSON.stringify(data),
      success: () => {
        console.log('消息发送成功:', data.type)
      },
      fail: (err) => {
        console.error('消息发送失败:', err)
      }
    })
    return true
  } else {
    console.warn('WebSocket未连接，消息未发送:', data)
    return false
  }
}

/**
 * 接受订单
 */
function acceptOrder(orderId, driverInfo) {
  return send({
    type: 'accept_order',
    orderId,
    driverName: driverInfo.name || '司机',
    plateNo: driverInfo.plateNo || ''
  })
}

/**
 * 更新订单状态
 */
function updateStatus(orderId, status, extraData = {}) {
  return send({
    type: 'update_status',
    orderId,
    status,
    role: 'driver',
    ...extraData
  })
}

/**
 * 更新位置
 */
function updateLocation(orderId, latitude, longitude) {
  return send({
    type: 'location_update',
    orderId,
    latitude,
    longitude
  })
}

/**
 * 添加事件监听器
 */
function on(event, callback) {
  if (!listeners[event]) {
    listeners[event] = []
  }
  listeners[event].push(callback)
}

/**
 * 移除事件监听器
 */
function off(event, callback) {
  if (listeners[event]) {
    const index = listeners[event].indexOf(callback)
    if (index > -1) {
      listeners[event].splice(index, 1)
    }
  }
}

/**
 * 触发事件
 */
function emit(event, data) {
  if (listeners[event]) {
    listeners[event].forEach(callback => {
      try {
        callback(data)
      } catch (error) {
        console.error('事件处理器错误:', error)
      }
    })
  }
}

/**
 * 启动心跳
 */
function startPing() {
  stopPing()
  pingTimer = setInterval(() => {
    send({ type: 'ping' })
  }, 30000)
}

/**
 * 停止心跳
 */
function stopPing() {
  if (pingTimer) {
    clearInterval(pingTimer)
    pingTimer = null
  }
}

/**
 * 计划重连
 */
function scheduleReconnect() {
  if (reconnectAttempts < maxReconnectAttempts) {
    reconnectAttempts++
    console.log(`将在 ${reconnectDelay}ms 后尝试重连 (${reconnectAttempts}/${maxReconnectAttempts})`)
    
    setTimeout(() => {
      connect(userId)
    }, reconnectDelay)
  } else {
    console.error('WebSocket重连失败，已达最大尝试次数')
    emit('reconnect_failed')
  }
}

/**
 * 断开连接
 */
function disconnect() {
  stopPing()
  if (socketTask) {
    socketTask.close({
      code: 1000,
      reason: '用户主动断开'
    })
    socketTask = null
  }
  isConnected = false
}

/**
 * 获取连接状态
 */
function getConnected() {
  return isConnected
}

module.exports = {
  connect,
  disconnect,
  send,
  acceptOrder,
  updateStatus,
  updateLocation,
  on,
  off,
  getConnected
}
