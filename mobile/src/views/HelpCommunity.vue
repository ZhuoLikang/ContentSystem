<template>
  <div class="help-community-page" v-loading="isLoading">
    <!-- 顶部导航 -->
    <header class="header">
      <div class="header-content">
        <h1 class="title">互助社区</h1>
      </div>
    </header>

    <!-- 主体内容 -->
    <main class="main-content">
      <!-- 需求列表 -->
      <div v-if="requirements.length > 0" class="request-list">
        <div class="items-box">
        <div
          v-for="request in requirements"
          :key="request.id"
          class="request-item"
        >
          <!-- <div class="request-header">
            <div class="request-title">{{ request.title }}</div>
            <el-tag size="small" :type="request.status === 'open' ? 'success' : 'info'">
              {{ request.status === 'open' ? '开放中' : '已解决' }}
            </el-tag>
          </div> -->
          
          <div class="request-content" :class="{ expanded: expandedRequests.includes(request.id) }">
            <div class="request-section">
              <div class="section-label">
                
                需求什么
              </div>
              <div class="section-content">{{ request.needContent }}</div>
            </div>
            
            <div class="request-section">
              <div class="section-label">
                
                回报什么
              </div>
              <div class="section-content">{{ request.rewardContent }}</div>
            </div>
            
            <div class="request-section" v-if="request.contact">
              <div class="section-label">
                <el-icon><Phone /></el-icon>
                联系方式
              </div>
              <div class="section-content">{{ request.contactInfo }}</div>
            </div>
          </div>
          
          <div v-if="isContentLong(request)" class="expand-btn" @click="toggleExpand(request.id)">
            {{ expandedRequests.includes(request.id) ? '折叠' : '展开' }}
          </div>
          
          <!-- <div class="request-footer">
            <span class="meta-item">
              <el-icon><User /></el-icon>
              {{ request.author }}
            </span>
            <span class="meta-item">
              <el-icon><Timer /></el-icon>
              {{ formatTime(request.createTime) }}
            </span>
          </div> -->
        </div>
        </div>
        <div v-if="requirements.length>0" class="pagination">
           <el-pagination
             v-model:current-page="currentRequirementsPage"
             v-model:page-size="pageSize"            
             :total="requirementsTotal"
             layout="total, prev, pager, next, jumper"             
             @current-change="handleRequirementsCurrentChange"
           />
         </div>         
      </div>

      <!-- 空状态 -->
      <div v-else class="empty-state">
        <el-icon><UserFilled /></el-icon>
        <p>暂无需求列表</p>
      </div>
    </main>

    <!-- 底部标签栏 -->
    <nav class="tab-bar">
      <div class="tab-item" @click="$router.push('/')">
        <el-icon><Folder /></el-icon>
        <span>浏览</span>
      </div>
      <div class="tab-item" @click="$router.push('/search')">
        <el-icon><Search /></el-icon>
        <span>搜索</span>
      </div>
      <div class="tab-item" @click="$router.push('/topic')">
        <el-icon><Promotion /></el-icon>
        <span>话题</span>
      </div>
      <div class="tab-item active">
        <el-icon><UserFilled /></el-icon>
        <span>互助社区</span>
      </div>
      <div class="tab-item" @click="$router.push('/story')">
        <el-icon><Reading /></el-icon>
        <span>全部</span>
      </div>
    </nav>
  </div>
</template>

<script setup>
import { debounce } from 'lodash-es'
import { requirementNetworkApi } from '@/api/requirement'
import { ref, onMounted } from 'vue'

const isLoading = ref(false)
const expandedRequests = ref([])

// 需求列表数据
const requests = ref([])

// 模拟数据
const mockRequests = [
  {
    id: 'request-1',
    title: '请教我使用AI工具',
    need: '我希望能有人教我如何使用ChatGPT、Midjourney等AI工具。我是新手，对AI工具不太了解，想学习如何利用这些工具提高工作和学习效率。希望教学方式通俗易懂，最好能通过实际案例来演示。',
    reward: '我可以教你摄影技巧，或者帮你处理数据分析工作。我在摄影方面有5年经验，擅长人像和风景摄影。数据分析方面，我精通Python和R语言，可以帮助处理各种数据问题。',
    contact: '微信: example_user1',
    author: '小明',
    status: 'open',
    createTime: '2026-05-14 09:30:00'
  },
  {
    id: 'request-2',
    title: '寻找编程学习伙伴',
    need: '我正在学习Python编程，希望找一个学习伙伴一起进步。可以互相监督、讨论问题、分享学习资源。最好是有一定基础的学习者，这样我们可以一起做项目。',
    reward: '我可以帮助你学习英语，或者分享我的编程学习笔记和资源。我在英语学习方面有独特的方法，可以帮助你快速提高听说读写能力。',
    contact: 'QQ: 123456789',
    author: '小红',
    status: 'open',
    createTime: '2026-05-13 14:20:00'
  },
  {
    id: 'request-3',
    title: '需要设计师帮忙做logo',
    need: '我正在创业，需要一个简洁大气的logo设计。我的公司主要做环保产品，希望logo能体现环保、可持续发展的理念。颜色偏好绿色和蓝色。',
    reward: '我可以帮你做市场调研和竞品分析。我在市场研究公司有3年工作经验，可以提供专业的市场分析报告。',
    contact: '邮箱: example@email.com',
    author: '小李',
    status: 'open',
    createTime: '2026-05-12 11:45:00'
  },
  {
    id: 'request-4',
    title: '求推荐好的健身计划',
    need: '我最近开始健身，但不知道如何制定科学的健身计划。希望有经验的人能给我一些建议，包括训练频率、动作选择、饮食搭配等。我是健身新手，希望得到针对新手的指导。',
    reward: '我可以教你弹吉他，或者分享我的健身餐食谱。我弹吉他已经8年了，可以教你基础和进阶技巧。健身餐方面，我有丰富的营养搭配经验。',
    contact: '微信: fitness_lover',
    author: '小张',
    status: 'open',
    createTime: '2026-05-11 16:30:00'
  },
  {
    id: 'request-5',
    title: '寻找语伴练习口语',
    need: '我想提高英语口语水平，希望找一个母语为英语的语伴进行语言交换。我可以帮助你学习中文，互相提高语言能力。最好能定期视频通话练习。',
    reward: '我可以教你中文，包括普通话和标准发音。我在语言教学方面有经验，可以帮助你快速提高中文水平。',
    contact: 'Skype: language_exchange',
    author: 'David',
    status: 'solved',
    createTime: '2026-05-10 10:15:00'
  }
]

onMounted(() => {
  // 模拟加载数据
  setTimeout(() => {
    requests.value = mockRequests
  }, 300)
})

function toggleExpand(id) {
  const index = expandedRequests.value.indexOf(id)
  if (index > -1) {
    expandedRequests.value.splice(index, 1)
  } else {
    expandedRequests.value.push(id)
  }
}

function isContentLong(request) {
  const totalLength = (request.need?.length || 0) + (request.reward?.length || 0) + (request.contact?.length || 0)
  return totalLength > 150
}

// function formatTime(time) {
//   if (!time) return ''
//   const date = new Date(time)
//   const now = new Date()
//   const diff = now - date
  
//   if (diff < 60000) return '刚刚'
//   if (diff < 3600000) return Math.floor(diff / 60000) + '分钟前'
//   if (diff < 86400000) return Math.floor(diff / 3600000) + '小时前'
  
//   return time.split(' ')[0]
// }




















const tabs = [
  { key: 'browse', label: '浏览需求' },
  { key: 'publish', label: '发布需求' },
  { key: 'myrequirements', label: '我的需求' }
]

const activeTab = ref('browse')
const requirements = ref([])

const expandedReqs = ref(new Set())
const currentRequirementsPage = ref(1)
const currentMyRequirementsPage = ref(1)
const pageSize = ref(10)
const requirementsTotal = ref(0)
const myRequirementsTotal = ref(0)


const hasNextRequirements = ref(false)




const handleTabClick = async(tab)=>{
  activeTab.value = tab.key
  if(tab.key=='browse'){
    loadRequirements()
  }
  if(tab.key=='publish'){
    
  }

}



// 加载所有需求
const _loadRequirements = async () => {
  // const response = await axios.get('/api/requirements/list')
  // requirements.value = response.data.data || []
  currentRequirementsPage.value = 1
  try{
    const response = await requirementNetworkApi.loadRequirements(1)
    requirements.value = response.data.records
    requirementsTotal.value = response.data.total
  }catch{

  }finally{
    isLoading.value = false
  }
}
const loadRequirements = debounce(_loadRequirements, 300)



// 判断内容是否过长
// const isContentLong = (req) => {
//   const content = `${req.needContent}${req.rewardContent}${req.contactInfo}`
//   return content.length > 150
// }

// 切换展开/收起
const toggleReqExpand = (id) => {
  if (expandedReqs.value.has(id)) {
    expandedReqs.value.delete(id)
  } else {
    expandedReqs.value.add(id)
  }
}

// 获取状态文本
const getStatusText = (status) => {
  const statusMap = { 1: '进行中', 2: '已完成', 3: '已关闭' }
  return statusMap[status] || '未知'
}





const _handleRequirementsCurrentChange =async (val) => {
  console.log(`当前页: ${val}`)
  isLoading.value = true
  currentMyRequirementsPage.value = val
  try{
    const response = await requirementNetworkApi.loadRequirements(val)
    requirements.value = response.data.records
    requirementsTotal.value = response.data.total
  }catch{

  }finally{
    isLoading.value = false
  }
}
const handleRequirementsCurrentChange = debounce(_handleRequirementsCurrentChange, 300)





onMounted(() => {
  loadRequirements()
  
})
</script>

<style scoped>
.help-community-page {
  display: flex;
  flex-direction: column;
  height: 100%;
  background: var(--bg-color);
}

.header {
  background: #fff;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
  position: relative;
  z-index: 10;
}

.header-content {
  padding: 16px 16px 12px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.title {
  font-size: 20px;
  font-weight: 600;
  color: var(--text-primary);
  margin: 0;
}

.main-content {
  flex: 1;
  overflow-y: auto;
  padding-bottom: 70px;
  -webkit-overflow-scrolling: touch;
}

.request-list {
  padding: 12px 12px;
}

.request-item {
  background: #fff;
  border-radius: 12px;
  padding: 16px;
  margin-bottom: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.request-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 12px;
}

.request-title {
  font-size: 16px;
  font-weight: 600;
  color: var(--text-primary);
  flex: 1;
  margin-right: 8px;
}

.request-content {
  max-height: 120px;
  overflow: hidden;
  transition: max-height 0.3s ease;
}

.request-content.expanded {
  max-height: 800px;
  overflow-y: auto;
}

.request-section {
  margin-bottom: 12px;
}

.request-section:last-child {
  margin-bottom: 0;
}

.section-label {
  font-size: 13px;
  font-weight: 600;
  color: var(--text-secondary);
  margin-bottom: 6px;
  display: flex;
  align-items: center;
  gap: 4px;
}

.section-content {
  font-size: 14px;
  color: var(--text-regular);
  line-height: 1.6;
  padding-left: 20px;
}

.expand-btn {
  font-size: 12px;
  color: var(--primary-color);
  margin-top: 8px;
  cursor: pointer;
  text-align: center;
}

.request-footer {
  display: flex;
  gap: 16px;
  margin-top: 12px;
  padding-top: 12px;
  border-top: 1px solid #f0f0f0;
}

.meta-item {
  font-size: 12px;
  color: var(--text-secondary);
  display: flex;
  align-items: center;
  gap: 4px;
}

.empty-state {
  padding: 60px 20px;
  text-align: center;
  color: var(--text-secondary);
}

.empty-state .el-icon {
  font-size: 64px;
  color: #dcdfe6;
  margin-bottom: 16px;
}

.empty-state p {
  font-size: 14px;
  margin: 0;
}

.tab-bar {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  background: #fff;
  display: flex;
  box-shadow: 0 -2px 10px rgba(0, 0, 0, 0.06);
  padding-bottom: env(safe-area-inset-bottom);
}

.tab-item {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 8px 0;
  color: var(--text-secondary);
  font-size: 12px;
  gap: 4px;
  cursor: pointer;
}

.tab-item .el-icon {
  font-size: 22px;
}

.tab-item.active {
  color: var(--primary-color);
}

.items-box{
    height: 80vh;
    overflow: auto;
}
.pagination{
    display: flex;
    justify-content: center;
    margin: 0 auto;
}
</style>
