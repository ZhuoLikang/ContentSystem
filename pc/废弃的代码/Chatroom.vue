<template>
     <div  class="chatroom-container">
      <div class="side-bar">
        <div class="sidebar-header">
          <h2>聊天</h2>
        </div>
        
        <div class="list-container">
          <div 
            v-for="item in sortedAndFilteredItems" 
            :key="item.id"
            :class="['list-item', { 'active': activeRoomId === item.id }]"
            @click="selectItem(item.id)"
          >
            <div class="item-left">
              <div class="item-avatar" :style="{ backgroundColor: getColorByIndex(item.id) }">
                <span class="avatar-text">{{ getInitials(item.title) }}</span>
              </div>
            </div>
            
            <div class="item-content">
              <div class="item-header">
                <h3 class="item-title">{{ item.title }}</h3>
                <span v-if="item.unread" class="unread-badge">{{ item.unread }}</span>
              </div>              
              <div class="item-footer">
                <span class="item-time">{{ formatRelativeTime(item.time) }}</span>
              </div>
            </div>
          </div>
          
          <div v-if="sortedAndFilteredItems.length === 0" class="empty-state">
            <div class="empty-icon">📁</div>
            <p class="empty-text">没有找到相关项目</p>
          </div>
        </div>
        
      </div>
      <div class="chatroom">
        <!-- 消息列表 -->
        <div class="messages-container">
          <div 
            v-for="message in messages" 
            :key="message.id"
            class="message-row"
            :class="{ 'my-message': message.isMe }"
          >
            <!-- 对方消息布局 -->
            <div v-if="!message.isMe" class="other-message">
              <!-- 头像 -->
              <div>
                <div 
                  class="avatar" 
                  :style="{ backgroundColor: message.avatarColor }"
                  :title="message.username"
                >
                  {{ message.username.charAt(0) }}
                </div>
                <div class="username">{{ message.username }}</div>
              </div>
              
              <!-- 消息内容 -->
              <div class="message-content">
                <div class="bubble other-bubble">
                  {{ message.text }}
                </div>
                <div class="timestamp">{{ formatTime(message.timestamp) }}</div>
              </div>
            </div>
            
            <!-- 我的消息布局 -->
            <div v-else class="my-message-container">
              <!-- 消息内容 -->
              <div class="message-content my-content">
                <div class="bubble my-bubble">
                  {{ message.text }}
                </div>
                <div class="timestamp my-timestamp">{{ formatTime(message.timestamp) }}</div>
              </div>
              
              <!-- 头像 -->
              <div 
                class="avatar my-avatar" 
                :style="{ backgroundColor: message.avatarColor }"
                title="我"
              >
                我
              </div>
            </div>
          </div>
        </div>
        
        <!-- 消息输入区域（可选） -->
        <div class="input-area">
          <input 
            v-model="newMessage"
            @keyup.enter="sendMessage"
            placeholder="输入消息..."
            class="message-input"
          />
          <button @click="sendMessage" class="send-button">发送</button>
        </div>
      </div>
    </div>  
 
</template>

<script setup>
import webSocketManager from '@/utils/websocket'
import { ref, computed, onMounted,onUnmounted } from 'vue'  
import 'element-plus/dist/index.css'
import {useChatStore} from '../store/chat'
import { useAuthStore } from '@/store/auth'
import { ElMessage } from 'element-plus'

const userStore = useAuthStore()
const activeRoomId = computed(()=>chatStore.activeRoomId)
const chatStore = useChatStore()

const chatrooms = computed(()=>chatStore.chatrooms)

// 模拟消息数据


// 选择项目
const selectItem = (id) => {
  chatStore.setActiveRoomId(id)
  // 可以在这里添加其他逻辑，比如获取项目详情等
  chatStore.loadMessages(activeRoomId.value)

}


const messages = computed(()=>chatStore.messages)

const newMessage = ref('')

// 格式化时间显示
const formatTime = (date) => {
  return date.toLocaleTimeString('zh-CN', { 
    hour: '2-digit', 
    minute: '2-digit' 
  })
}

// 发送新消息
const sendMessage = () => {
  if (!newMessage.value.trim()) return

  if(webSocketManager.clients.has(activeRoomId.value)){
    const websocketClient = webSocketManager.clients.get(activeItemId.value)
    // 监听消息
    websocketClient.value.on('connect', () => {
      console.log('WebSocket连接成功')
      wsClient.value.joinRoom(activeRoomId.value)
    })
    websocketClient.value.on('MESSAGE', (data) => {
      chatStore.sendMessage({
        ...data,
        roomId: activeRoomId.value,
        senderName: data.senderName || '未知用户',
        avatarColor: data.avatarColor || avatarColors[Math.floor(Math.random() * avatarColors.length)]
      })

      // 滚动到底部
      nextTick(() => {
        scrollToBottom()
      })
    })

    websocketClient.value.on('NOTICE', (data) => {
      ElMessage.info(data.content)
    })

    websocketClient.value.on('error', (error) => {
      console.error('WebSocket错误:', error)
    })

    websocketClient.value.on('disconnect', () => {
      console.log('WebSocket断开连接')
    })

    websocketClient.sendMessage(newMessage.value)
    chatStore.saveMessages(newMessage.value)
  }else{
    const websocketClient = webSocketManager.connectToRoom(userStore.token,activeRoomId.value)
    websocketClient.sendMessage(newMessage.value)
    chatStore.saveMessages(newMessage.value)
  }  

  chatStore.messages.value.push({
    id: messages.value.length + 1,
    username: '我',
    avatarColor: '#2196F3',
    text: newMessage.value,
    timestamp: new Date(),
    isMe: true
  })
  
  newMessage.value = ''

}

// 初始化时滚动到底部
onMounted(() => {
  // setTimeout(() => {
  //   const container = document.querySelector('.messages-container')
  //   if (container) {
  //     container.scrollTop = container.scrollHeight
  //   }
  // }, 100)

  



})

onUnmounted(()=>{
  webSocketManager.disconnectAll()
})

const scrollToBottom = () => {
  nextTick(() => {
    if (messagesContainer.value) {
      messagesContainer.value.scrollTop = messagesContainer.value.scrollHeight
    }
  })
}

// 模拟数据
const generateItems = () => {
  const titles = [
    '用户管理系统', '数据分析平台', '电商后台管理', 
    '在线教育系统', '医疗健康应用', '智能家居控制',
    '社交媒体平台', '财务管理工具', '项目协作软件',
    '客户关系管理', '库存管理系统', '智能客服系统'
  ]
  
  const descriptions = [
    '基于Vue3的现代化管理界面，提供完整的用户权限管理功能',
    '可视化数据报表，支持多种图表类型和数据导出',
    '完整的电商后台解决方案，包含订单、商品、支付管理',
    '在线课程管理和学习进度跟踪系统',
    '医疗数据管理和患者信息追踪应用',
    '智能设备控制和家庭环境监测平台',
    '用户社交互动和内容分享社区',
    '个人和企业的财务记账与分析工具',
    '团队项目协作与任务分配管理系统',
    '客户信息管理和销售跟踪系统',
    '商品库存管理和出入库记录系统',
    '智能客服机器人和工单处理系统'
  ]
  
  const tags = [
    { text: '进行中', type: 'tag-processing' },
    { text: '已完成', type: 'tag-completed' },
    { text: '待审核', type: 'tag-pending' },
    { text: '重要', type: 'tag-important' },
    null
  ]
  
  const items = []
  
  for (let i = 1; i <= 12; i++) {
    const hoursAgo = Math.floor(Math.random() * 168) // 一周内
    const date = new Date(Date.now() - hoursAgo * 60 * 60 * 1000)
    
    items.push({
      id: i,
      title: titles[(i - 1) % titles.length],
      description: descriptions[(i - 1) % descriptions.length],
      time: date,
      unread: Math.random() > 0.7 ? Math.floor(Math.random() * 5) + 1 : 0,
      tag: tags[Math.floor(Math.random() * tags.length)],
      priority: Math.floor(Math.random() * 3) + 1 // 1-3优先级
    })
  }
  
  return items
}

const items = ref(generateItems())

const sortBy = ref('date')
const searchQuery = ref('')

// 颜色数组用于头像背景
const avatarColors = [
  '#4a9eff', '#7b68ee', '#32cd32', '#ff7f50',
  '#ff69b4', '#ffd700', '#20b2aa', '#9370db',
  '#ff6347', '#98fb98', '#ffb6c1', '#e6e6fa'
]

// 计算属性：过滤和排序
const sortedAndFilteredItems = computed(() => {
  let result = [...items.value]
  
  // 搜索过滤
  if (searchQuery.value) {
    const query = searchQuery.value.toLowerCase()
    result = result.filter(item => 
      item.title.toLowerCase().includes(query) || 
      item.description.toLowerCase().includes(query)
    )
  }
  
  // 排序
  if (sortBy.value === 'date') {
    result.sort((a, b) => b.time - a.time) // 最新在前
  } else if (sortBy.value === 'name') {
    result.sort((a, b) => a.title.localeCompare(b.title))
  }
  
  return result
})

// 计算未读总数
const unreadCount = computed(() => {
  return items.value.reduce((sum, item) => sum + item.unread, 0)
})


// 添加新项目
const addNewItem = () => {
  const newId = items.value.length + 1
  const newItem = {
    id: newId,
    title: `新项目 ${newId}`,
    description: '这是一个新创建的项目，请编辑描述内容',
    time: new Date(),
    unread: 1,
    tag: { text: '新项目', type: 'tag-new' },
    priority: 2
  }
  
  items.value.unshift(newItem)
  activeItemId.value = newId
}

// 获取首字母用于头像
const getInitials = (title) => {
  return title.substring(0, 2).toUpperCase()
}

// 根据ID获取颜色
const getColorByIndex = (id) => {
  return avatarColors[(id - 1) % avatarColors.length]
}

// 截断文本
const truncateText = (text, maxLength) => {
  if (text.length <= maxLength) return text
  return text.substring(0, maxLength) + '...'
}

// 格式化相对时间
const formatRelativeTime = (date) => {
  const now = new Date()
  const diffMs = now - date
  const diffMins = Math.floor(diffMs / 60000)
  const diffHours = Math.floor(diffMs / 3600000)
  const diffDays = Math.floor(diffMs / 86400000)
  
  if (diffMins < 1) return '刚刚'
  if (diffMins < 60) return `${diffMins}分钟前`
  if (diffHours < 24) return `${diffHours}小时前`
  if (diffDays < 7) return `${diffDays}天前`
  
  return date.toLocaleDateString('zh-CN', { 
    month: 'short', 
    day: 'numeric' 
  })
}
</script>

<style scoped>
.chatroom-container {
  /* margin-left: 70%; */
  width: 70%;
  /* margin: 0 auto; */
  margin: auto;
  margin-top: 5vh;
  /* height: 90vh; */
  display: flex;
  justify-content: center;
  align-items: center;
  /* background-color: #f0f2f5; */
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, Helvetica, Arial, sans-serif;
  user-select: none;
}

.chatroom {
  width: 70%;
  height: 80vh;
  background-color: white;
  border-radius: 12px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

/* 消息容器 */
.messages-container {
  flex: 1;
  overflow-y: auto;
  padding: 20px;
  display: flex;
  flex-direction: column;
  gap: 16px;
}

/* 每条消息的行 */
.message-row {
  display: flex;
  flex-direction: column;
}

/* 对方消息样式 */
.other-message {
  display: flex;
  align-items: flex-start;
  max-width: 80%;
}

/* 我的消息容器 */
.my-message-container {
  display: flex;
  justify-content: flex-end;
  align-items: flex-start;
  max-width: 100%;
}

/* 头像样式 */
.avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-weight: bold;
  font-size: 16px;
  flex-shrink: 0;
  margin-right: 12px;
}

.my-avatar {
  margin-right: 0;
  margin-left: 12px;
  order: 2; /* 我的头像在右边 */
}

/* 消息内容区域 */
.message-content {
  display: flex;
  flex-direction: column;
  max-width: calc(100% - 52px); /* 减去头像宽度和间距 */
}

.my-content {
  align-items: flex-end;
}

/* 用户名 */
.username {
  font-size: 13px;
  color: #666;
  margin-bottom: 4px;
  margin-left: 8px;
}

/* 消息气泡 */
.bubble {
  padding: 12px 16px;
  border-radius: 18px;
  max-width: 100%;
  word-wrap: break-word;
  line-height: 1.4;
  box-shadow: 0 1px 2px rgba(0, 0, 0, 0.1);
}

.other-bubble {
  background-color: #f1f0f0;
  color: #333;
  border-top-left-radius: 4px;
}

.my-bubble {
  background-color: #0084ff;
  color: white;
  border-top-right-radius: 4px;
}

/* 时间戳 */
.timestamp {
  font-size: 11px;
  color: #999;
  margin-top: 4px;
  margin-left: 8px;
}

.my-timestamp {
  text-align: right;
  margin-right: 8px;
}

/* 输入区域 */
.input-area {
  padding: 16px 20px;
  border-top: 1px solid #e9ecef;
  display: flex;
  gap: 12px;
  background-color: #f8f9fa;
}

.message-input {
  flex: 1;
  padding: 12px 16px;
  border: 1px solid #ddd;
  border-radius: 24px;
  font-size: 16px;
  outline: none;
  transition: border-color 0.2s;
}

.message-input:focus {
  border-color: #0084ff;
}

.send-button {
  padding: 12px 24px;
  background-color: #0084ff;
  color: white;
  border: none;
  border-radius: 24px;
  font-size: 16px;
  font-weight: 500;
  cursor: pointer;
  transition: background-color 0.2s;
}

.send-button:hover {
  background-color: #0073e6;
}

.send-button:active {
  background-color: #0062cc;
}

/* 滚动条样式 */
.messages-container::-webkit-scrollbar {
  width: 6px;
}

.messages-container::-webkit-scrollbar-track {
  background: #f1f1f1;
  border-radius: 3px;
}

.messages-container::-webkit-scrollbar-thumb {
  background: #c1c1c1;
  border-radius: 3px;
}

.messages-container::-webkit-scrollbar-thumb:hover {
  background: #a8a8a8;
}

/* 响应式设计 */
/* @media (max-width: 768px) {
  .chatroom {
    height: 100vh;
    border-radius: 0;
  }
  
  .other-message, .my-message-container {
    max-width: 90%;
  }
  
  .messages-container {
    padding: 16px 12px;
  }
  
  .input-area {
    padding: 12px 16px;
  }
} */


 
.side-bar {
  width: 30%;
  height: 80vh;
  background: linear-gradient(180deg, #2c3e50 0%, #34495e 100%);
  color: white;
  display: flex;
  flex-direction: column;
  box-shadow: 4px 0 15px rgba(0, 0, 0, 0.1);
  font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
}

.sidebar-header {
  display: flex;
  justify-content: center;
  padding: 24px 20px 16px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
}

.sidebar-header h2 {
  margin: 0 0 16px 0;
  font-size: 20px;
  font-weight: 600;
  color: #ecf0f1;
}

.list-container {
  flex: 1;
  overflow-y: auto;
  padding: 8px 4px;
}

.list-container .list-item {
  display: flex;
  align-items: flex-start;
  padding: 16px 20px;
  margin: 0 8px 4px;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.2s;
  position: relative;
}

.list-container .list-item:hover {
  background: rgba(255, 255, 255, 0.05);
}

.list-container .list-item.active {
  background: rgba(74, 158, 255, 0.15);
  
}


.list-container .item-left {
  margin-right: 14px;
  flex-shrink: 0;
}

.list-container .item-avatar {
  width: 44px;
  height: 44px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 600;
  font-size: 16px;
  color: white;
  box-shadow: 0 2px 6px rgba(0, 0, 0, 0.2);
}

.list-container .avatar-text {
  text-shadow: 0 1px 2px rgba(0, 0, 0, 0.3);
}

.list-container .item-content {
  flex: 1;
  min-width: 0;
}

.list-container .item-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 6px;
}

.list-container .item-title {
  margin: 0;
  font-size: 15px;
  font-weight: 600;
  color: #eae7e1;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.unread-badge {
  background: #e74c3c;
  color: white;
  font-size: 11px;
  font-weight: 600;
  min-width: 18px;
  height: 18px;
  border-radius: 9px;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 0 5px;
  flex-shrink: 0;
}

.item-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.item-time {
  font-size: 12px;
  color: rgba(255, 255, 255, 0.5);
}

.tag-processing {
  background: rgba(52, 152, 219, 0.2);
  color: #3498db;
}

.tag-completed {
  background: rgba(46, 204, 113, 0.2);
  color: #2ecc71;
}

.tag-pending {
  background: rgba(241, 196, 15, 0.2);
  color: #f1c40f;
}

.tag-important {
  background: rgba(231, 76, 60, 0.2);
  color: #e74c3c;
}

.tag-new {
  background: rgba(155, 89, 182, 0.2);
  color: #9b59b6;
}

.empty-state {
  text-align: center;
  padding: 60px 20px;
}

.empty-icon {
  font-size: 48px;
  margin-bottom: 16px;
  opacity: 0.5;
}

.empty-text {
  color: rgba(255, 255, 255, 0.5);
  font-size: 14px;
  margin: 0;
}

/* 滚动条样式 */
.list-container::-webkit-scrollbar {
  width: 6px;
}

.list-container::-webkit-scrollbar-track {
  background: rgba(255, 255, 255, 0.05);
  border-radius: 3px;
}

.list-container::-webkit-scrollbar-thumb {
  background: rgba(255, 255, 255, 0.2);
  border-radius: 3px;
}

.list-container::-webkit-scrollbar-thumb:hover {
  background: rgba(255, 255, 255, 0.3);
}

/* 响应式调整
@media (max-width: 768px) {
  .side-bar {
    width: 280px;
  }
  
  .sidebar-header,
  .search-box,
  .list-item,
  .sidebar-footer {
    padding-left: 16px;
    padding-right: 16px;
  }
  
  .list-item {
    margin: 0 4px 4px;
  }
} */
</style>