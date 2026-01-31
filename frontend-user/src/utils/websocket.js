/**
 * WebSocket 客户端管理
 * 用于乘客端与后端实时通信
 */

class WebSocketClient {
  constructor() {
    this.ws = null
    this.url = ''
    this.reconnectAttempts = 0
    this.maxReconnectAttempts = 5
    this.reconnectDelay = 3000
    this.listeners = new Map()
    this.isConnected = false
    this.userId = null
    this.pingTimer = null
  }

  /**
   * 连接WebSocket
   */
  connect(userId = 'passenger_' + Date.now()) {
    this.userId = userId
    
    // 获取WebSocket URL
    const protocol = window.location.protocol === 'https:' ? 'wss:' : 'ws:'
    const host = window.location.hostname
    const port = '8080' // 后端端口
    // 后端context-path是/api，所以WebSocket路径是/api/ws/order
    this.url = `${protocol}//${host}:${port}/api/ws/order`
    
    console.log('正在连接WebSocket:', this.url)
    
    try {
      this.ws = new WebSocket(this.url)
      this.setupEventHandlers()
    } catch (error) {
      console.error('WebSocket连接失败:', error)
      this.scheduleReconnect()
    }
  }

  /**
   * 设置事件处理器
   */
  setupEventHandlers() {
    this.ws.onopen = () => {
      console.log('WebSocket已连接')
      this.isConnected = true
      this.reconnectAttempts = 0
      
      // 注册为乘客
      this.send({
        type: 'register',
        role: 'passenger',
        userId: this.userId
      })
      
      // 启动心跳
      this.startPing()
      
      // 触发连接事件
      this.emit('connected')
    }

    this.ws.onmessage = (event) => {
      try {
        const data = JSON.parse(event.data)
        console.log('收到WebSocket消息:', data)
        
        // 触发对应类型的事件
        this.emit(data.type, data)
        
        // 触发通用消息事件
        this.emit('message', data)
      } catch (error) {
        console.error('解析WebSocket消息失败:', error)
      }
    }

    this.ws.onclose = (event) => {
      console.log('WebSocket连接关闭:', event.code, event.reason)
      this.isConnected = false
      this.stopPing()
      
      this.emit('disconnected')
      
      // 尝试重连
      if (event.code !== 1000) {
        this.scheduleReconnect()
      }
    }

    this.ws.onerror = (error) => {
      console.error('WebSocket错误:', error)
      this.emit('error', error)
    }
  }

  /**
   * 发送消息
   */
  send(data) {
    if (this.ws && this.ws.readyState === WebSocket.OPEN) {
      this.ws.send(JSON.stringify(data))
      return true
    } else {
      console.warn('WebSocket未连接，消息未发送:', data)
      return false
    }
  }

  /**
   * 创建订单
   */
  createOrder(orderData) {
    return this.send({
      type: 'create_order',
      ...orderData
    })
  }

  /**
   * 更新订单状态
   */
  updateStatus(orderId, status, extraData = {}) {
    return this.send({
      type: 'update_status',
      orderId,
      status,
      role: 'passenger',
      ...extraData
    })
  }

  /**
   * 取消订单
   */
  cancelOrder(orderId, reason = '') {
    return this.send({
      type: 'update_status',
      orderId,
      status: 'CANCELLED',
      role: 'passenger',
      reason
    })
  }

  /**
   * 添加事件监听器
   */
  on(event, callback) {
    if (!this.listeners.has(event)) {
      this.listeners.set(event, [])
    }
    this.listeners.get(event).push(callback)
  }

  /**
   * 移除事件监听器
   */
  off(event, callback) {
    if (this.listeners.has(event)) {
      const callbacks = this.listeners.get(event)
      const index = callbacks.indexOf(callback)
      if (index > -1) {
        callbacks.splice(index, 1)
      }
    }
  }

  /**
   * 触发事件
   */
  emit(event, data) {
    if (this.listeners.has(event)) {
      this.listeners.get(event).forEach(callback => {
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
  startPing() {
    this.stopPing()
    this.pingTimer = setInterval(() => {
      this.send({ type: 'ping' })
    }, 30000)
  }

  /**
   * 停止心跳
   */
  stopPing() {
    if (this.pingTimer) {
      clearInterval(this.pingTimer)
      this.pingTimer = null
    }
  }

  /**
   * 计划重连
   */
  scheduleReconnect() {
    if (this.reconnectAttempts < this.maxReconnectAttempts) {
      this.reconnectAttempts++
      console.log(`将在 ${this.reconnectDelay}ms 后尝试重连 (${this.reconnectAttempts}/${this.maxReconnectAttempts})`)
      
      setTimeout(() => {
        this.connect(this.userId)
      }, this.reconnectDelay)
    } else {
      console.error('WebSocket重连失败，已达最大尝试次数')
      this.emit('reconnect_failed')
    }
  }

  /**
   * 断开连接
   */
  disconnect() {
    this.stopPing()
    if (this.ws) {
      this.ws.close(1000, '用户主动断开')
      this.ws = null
    }
    this.isConnected = false
  }
}

// 导出单例
export const wsClient = new WebSocketClient()
export default wsClient
