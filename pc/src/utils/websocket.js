class WebSocketClient {
  constructor(url, options = {}) {
    this.url = url
    this.options = options
    this.socket = null
    this.reconnectAttempts = 0
    this.maxReconnectAttempts = 10
    this.reconnectInterval = 3000
    this.listeners = new Map()
    this.isConnected = false
  }

  connect() {
    try {
      this.socket = new WebSocket(this.url)
      
      this.socket.onopen = () => {
        console.log('WebSocket连接成功')
        this.isConnected = true
        this.reconnectAttempts = 0
        this.emit('connect')
      }
      
      this.socket.onmessage = (event) => {
        try {
          const data = JSON.parse(event.data)
          this.emit('message', data)
          this.emit(data.type, data) // 按类型分发
        } catch (error) {
          console.error('消息解析失败:', error)
        }
      }
      
      this.socket.onclose = () => {
        console.log('WebSocket连接关闭')
        this.isConnected = false
        this.emit('disconnect')
        this.attemptReconnect()
      }
      
      this.socket.onerror = (error) => {
        console.error('WebSocket错误:', error)
        this.emit('error', error)
      }
      
    } catch (error) {
      console.error('WebSocket连接失败:', error)
      this.attemptReconnect()
    }
  }

  send(type, data) {
    if (this.socket && this.isConnected) {
      const message = {
        type,
        ...data,
        timestamp: Date.now()
      }
      this.socket.send(JSON.stringify(message))
      return true
    }
    console.warn('WebSocket未连接，消息发送失败')
    return false
  }

  sendMessage(roomId, content) {
    return this.send('MESSAGE', {
      roomId,
      content
    })
  }

  joinRoom(roomId) {
    return this.send('JOIN', {
      roomId,
      action: 'join'
    })
  }

  leaveRoom(roomId) {
    return this.send('LEAVE', {
      roomId,
      action: 'leave'
    })
  }

  close() {
    if (this.socket) {
      this.socket.close()
    }
    this.socket = null
    this.isConnected = false
  }

  attemptReconnect() {
    if (this.reconnectAttempts < this.maxReconnectAttempts) {
      this.reconnectAttempts++
      console.log(`尝试重新连接 (${this.reconnectAttempts}/${this.maxReconnectAttempts})`)
      
      setTimeout(() => {
        this.connect()
      }, this.reconnectInterval)
    } else {
      console.error('达到最大重连次数，停止重连')
    }
  }

  on(event, callback) {
    if (!this.listeners.has(event)) {
      this.listeners.set(event, [])
    }
    this.listeners.get(event).push(callback)
  }

  off(event, callback) {
    if (this.listeners.has(event)) {
      const callbacks = this.listeners.get(event)
      const index = callbacks.indexOf(callback)
      if (index > -1) {
        callbacks.splice(index, 1)
      }
    }
  }

  emit(event, data) {
    if (this.listeners.has(event)) {
      this.listeners.get(event).forEach(callback => {
        callback(data)
      })
    }
  }
}

// 创建WebSocket实例
export function createWebSocket(token, roomId) {
  const wsUrl = `ws://localhost:8080/ws/chat/${token}/${roomId}`
  return new WebSocketClient(wsUrl)
}

// 全局WebSocket管理器
export class WebSocketManager {
  constructor() {
    this.clients = new Map()
  }

  connectToRoom(token, roomId) {
    const client = createWebSocket(token, roomId)
    this.clients.set(roomId, client)
    client.connect()
    return client
  }

  disconnectFromRoom(roomId) {
    const client = this.clients.get(roomId)
    if (client) {
      client.close()
      this.clients.delete(roomId)
    }
  }

  getClient(roomId) {
    return this.clients.get(roomId)
  }

  sendMessage(roomId, content) {
    const client = this.getClient(roomId)
    if (client) {
      return client.sendMessage(roomId, content)
    }
    return false
  }

  disconnectAll() {
    this.clients.forEach(client => client.close())
    this.clients.clear()
  }
}

export default new WebSocketManager()