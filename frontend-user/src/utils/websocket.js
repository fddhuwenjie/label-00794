/**
 * WebSocket 客户端管理
 * 用于乘客端与后端实时通信
 */

class WebSocketClient {
  constructor() {
    this.ws = null
    this.url = ''
    this.reconnectAttempts = 0
    this.maxReconnectAttempts = 10
    this.reconnectDelay = 2000
    this.maxReconnectDelay = 30000
    this.listeners = new Map()
    this.isConnected = false
    this.userId = null
    this.pingTimer = null
    this.pongTimeout = null
    this.lastPongTime = 0
  }

  /**
   * 连接WebSocket
   */
  connect(userId = 'passenger_' + Date.now()) {
    this.userId = userId
    
    // 从环境变量获取 WebSocket URL，或自动生成
    const wsUrlFromEnv = import.meta.env.VITE_WS_URL
    
    if (wsUrlFromEnv) {
      this.url = wsUrlFromEnv
    } else {
      // 自动根据当前域名生成
      const protocol = window.location.protocol === 'https:' ? 'wss:' : 'ws:'
      const host = window.location.hostname
      const port = '8080' // 后端端口
      // 后端context-path是/api，所以WebSocket路径是/api/ws/order
      this.url = `${protocol}//${host}:${port}/api/ws/order`
    }
    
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
        
        // 处理pong响应
        if (data.type === 'pong') {
          this.handlePong()
          return
        }
        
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
   * 每15秒发送一次ping，如果5秒内没收到pong则认为连接断开
   */
  startPing() {
    this.stopPing()
    this.lastPongTime = Date.now()
    
    this.pingTimer = setInterval(() => {
      // 检查上次pong时间，超过45秒没收到pong则重连
      if (Date.now() - this.lastPongTime > 45000) {
        console.warn('WebSocket心跳超时，尝试重连')
        this.ws?.close()
        return
      }
      
      if (this.send({ type: 'ping' })) {
        // 设置pong超时检查
        this.pongTimeout = setTimeout(() => {
          console.warn('未收到pong响应')
        }, 5000)
      }
    }, 15000)
  }

  /**
   * 处理pong响应
   */
  handlePong() {
    this.lastPongTime = Date.now()
    if (this.pongTimeout) {
      clearTimeout(this.pongTimeout)
      this.pongTimeout = null
    }
  }

  /**
   * 停止心跳
   */
  stopPing() {
    if (this.pingTimer) {
      clearInterval(this.pingTimer)
      this.pingTimer = null
    }
    if (this.pongTimeout) {
      clearTimeout(this.pongTimeout)
      this.pongTimeout = null
    }
  }

  /**
   * 计划重连（指数退避）
   */
  scheduleReconnect() {
    if (this.reconnectAttempts < this.maxReconnectAttempts) {
      this.reconnectAttempts++
      // 指数退避：2s, 4s, 8s, 16s... 最大30s
      const delay = Math.min(
        this.reconnectDelay * Math.pow(2, this.reconnectAttempts - 1),
        this.maxReconnectDelay
      )
      console.log(`将在 ${delay}ms 后尝试重连 (${this.reconnectAttempts}/${this.maxReconnectAttempts})`)
      
      setTimeout(() => {
        if (!this.isConnected) {
          this.connect(this.userId)
        }
      }, delay)
    } else {
      console.error('WebSocket重连失败，已达最大尝试次数')
      this.emit('reconnect_failed')
      // 60秒后重置重连计数，允许再次尝试
      setTimeout(() => {
        this.reconnectAttempts = 0
        console.log('重连计数已重置，可再次尝试连接')
      }, 60000)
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
