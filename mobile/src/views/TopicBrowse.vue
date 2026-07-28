<template>
  <div class="topic-browse-page" v-loading="isLoading">
    <!-- 顶部导航 -->
    <header class="header">
      <div class="header-content">
        <el-button text class="back-btn" @click="$router.push('/topic')">
          <el-icon><ArrowLeft /></el-icon>
        </el-button>
        <h1 class="title">浏览话题</h1>
      </div>
    </header>

    <!-- 主体内容 -->
    <main class="main-content">
      <!-- 话题列表 -->
      <div v-if="subTopics.length > 0" class="topic-list">
        <div class="items-box">
          <div
            v-for="topic in subTopics"
            :key="topic.id"
            class="topic-item"
            @click="goToTopicDetail(topic.id)"
          >
            <div class="topic-content">
              <div class="topic-desc" :class="{ expanded: expandedTopics.includes(topic.id) }">
                {{ topic.content }}
              </div>
              <div v-if="topic.content && topic.content.length > 80" 
                   class="expand-btn" 
                   @click.stop="toggleExpand(topic.id)">
                {{ expandedTopics.includes(topic.id) ? '收起' : '展开' }}
              </div>
              <!-- <div class="topic-meta">
                <span class="meta-item">
                  <el-icon><ChatDotRound /></el-icon>
                  {{ topic.viewCount }} 看法
                </span>
                <span class="meta-item">
                  <el-icon><Connection /></el-icon>
                  {{ topic.subtopicCount }} 子话题
                </span>
                <span class="meta-item">
                  <el-icon><Timer /></el-icon>
                  {{ formatTime(topic.createTime) }}
                </span>
              </div> -->
            </div>
          </div>
          
        </div>
          <div v-if="subTopics.length>0" class="pagination">
             <el-pagination
               v-model:current-page="currentSubTopicsPage"
               v-model:page-size="pageSize"                      
               :total="subTopicsTotal"
               layout="total,  prev, pager, next, jumper"                      
               @current-change="handleCurrentSubTopicsChange"
             />
           </div>         
      </div>

      <!-- 空状态 -->
      <div v-else class="empty-state">
        <el-icon><ChatDotRound /></el-icon>
        <p>暂无话题</p>
      </div>
    </main>
  </div>
</template>

<script setup>
import { debounce } from 'lodash-es'
import { topicNetworkApi } from '@/api/topic'
import { viewNetworkApi } from '@/api/view'
import { ElMessage } from 'element-plus'
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'

const isLoading = ref(false)
const router = useRouter()
const expandedTopics = ref([])



// 模拟数据
const mockTopics = [
  {
    id: 'topic-1',
    title: '人工智能对教育的影响',
    description: '探讨人工智能技术如何改变传统教育模式，包括个性化学习、智能辅导系统、自动评估等方面的应用。',
    viewCount: 128,
    subtopicCount: 5,
    createTime: '2026-05-10 14:30:00'
  },
  {
    id: 'topic-2',
    title: '如何有效学习编程',
    description: '分享编程学习的经验和方法，包括如何选择编程语言、学习资源推荐、项目实践等。',
    viewCount: 256,
    subtopicCount: 8,
    createTime: '2026-05-09 10:20:00'
  },
  {
    id: 'topic-3',
    title: '远程工作的利弊',
    description: '讨论远程工作模式的优缺点，包括工作效率、生活质量、职业发展等方面的考量。',
    viewCount: 89,
    subtopicCount: 3,
    createTime: '2026-05-08 16:45:00'
  },
  {
    id: 'topic-4',
    title: '健康生活方式分享',
    description: '分享健康生活的小技巧，包括饮食、运动、睡眠等方面的建议和经验。',
    viewCount: 312,
    subtopicCount: 12,
    createTime: '2026-05-07 09:15:00'
  },
  {
    id: 'topic-5',
    title: '读书笔记交流',
    description: '分享读书心得和笔记方法，推荐好书，交流阅读体验。',
    viewCount: 167,
    subtopicCount: 6,
    createTime: '2026-05-06 11:30:00'
  },
  {
    id: 'topic-6',
    title: '摄影技巧讨论',
    description: '讨论摄影技巧，包括构图、用光、后期处理等方面的经验和技巧分享。',
    viewCount: 203,
    subtopicCount: 9,
    createTime: '2026-05-05 08:20:00'
  },
  {
    id: 'topic-7',
    title: '投资理财入门',
    description: '分享投资理财的基础知识，包括股票、基金、债券等投资方式的风险和收益分析。',
    viewCount: 445,
    subtopicCount: 15,
    createTime: '2026-05-04 13:10:00'
  }
]

onMounted(() => {
  loadTopics()
})

// function toggleExpand(id) {
//   const index = expandedTopics.value.indexOf(id)
//   if (index > -1) {
//     expandedTopics.value.splice(index, 1)
//   } else {
//     expandedTopics.value.push(id)
//   }
// }

function goToTopicDetail(topicId) {
  router.push(`/topic/detail/${topicId}`)
}

function formatTime(time) {
  if (!time) return ''
  const date = new Date(time)
  const now = new Date()
  const diff = now - date
  
  if (diff < 60000) return '刚刚'
  if (diff < 3600000) return Math.floor(diff / 60000) + '分钟前'
  if (diff < 86400000) return Math.floor(diff / 3600000) + '小时前'
  
  return time.split(' ')[0]
}




const _loadTopics = async()=>{
  isLoading.value = true
  try{
    let params = {
      topicId: currentParentId.value,
      page: 0
    }
    console.log(currentParentId.value)
    const response = await topicNetworkApi.loadTopicChildrenTopics(params)
    subTopics.value = response.data.records
    console.log(response)
  }catch{

  }finally{
    isLoading.value = false
  }
}
const loadTopics = debounce(_loadTopics, 300)

















const tabs = [
  { key: 'search', label: '搜索' },
  { key: 'browse', label: '浏览' }
]
const childrenTabs = [
  { key: 'topics', label: '看法' },
  { key: 'views', label: '子话题' }
]
const childrenTabsForSearch = [
  { key: 'topics', label: '看法' },
  { key: 'views', label: '子话题' }
]
const activeChildrenTabForSearch = ref('')
const currentParentId = ref(0)
const activeTab = ref('browse')
const showCreateForm = ref(false)
const searchKeyword = ref('')
const searchType = ref('话题')
let currentSearchResultPage = 0
const showTopbarForSearch = ref(false)
const searching = ref(false)
const searchPerformed = ref(false)
const searchResults = ref([])
const expandedItems = ref(new Set())
const currentParentIdForSearch = ref(null)
const currentTopicId = ref(null)
const currentTopicIdForSearch = ref(null)
const currentTopic = ref(null)
const currentTopicPath = ref([])
const subTopics = ref([])
const views = ref([])
const currentTopicForSearch = ref('')
const subTopicsForSearch = ref([])
const viewsForSearch = ref([])
const searchViewResults = ref([])
const searchTopicResults = ref([])


const currentSearchTopicResultsPage = ref(1)
const currentSearchViewResultsPage = ref(1)
const currentSubTopicsForSearchPage = ref(1)
const currentViewsForSearchPage = ref(1)
const currentSubTopicsPage = ref(1)
const currentViewsPage = ref(1)

const pageSize = ref(12)

const searchTopicResultsTotal = ref(0)
const searchViewResultsTotal = ref(0)
const subTopicsForSearchTotal  = ref(0)
const viewsForSearchTotal = ref(0)
const subTopicsTotal = ref(0)
const viewsTotal = ref(0)



const newTopic = ref({
  content: '',
  parentTopicId: null,
  creatorId: 1
})

// 模拟数据
// const mockTopics = {
//   root: [
//     { id: 1, title: '技术交流', content: '欢迎来到技术交流板块，在这里可以讨论各种技术问题', replyCount: 128, viewCount: 1024, parentTopicId: null },
//     { id: 2, title: '生活分享', content: '分享生活中的点点滴滴，记录美好时光', replyCount: 256, viewCount: 2048, parentTopicId: null },
//     { id: 3, title: '学习心得', content: '分享学习方法和经验，共同进步', replyCount: 64, viewCount: 512, parentTopicId: null }
//   ],
//   children: {
//     1: [
//       { id: 11, title: '前端开发', content: '讨论前端相关技术，包括Vue、React等框架', replyCount: 256, viewCount: 2048, parentTopicId: 1 },
//       { id: 12, title: '后端开发', content: 'Java、Python、Go等后端技术讨论', replyCount: 128, viewCount: 1024, parentTopicId: 1 },
//       { id: 13, title: '数据库', content: 'MySQL、MongoDB、Redis等数据库技术', replyCount: 96, viewCount: 768, parentTopicId: 1 }
//     ],
//     2: [
//       { id: 21, title: '美食分享', content: '分享各地的美食和烹饪技巧', replyCount: 64, viewCount: 512, parentTopicId: 2 },
//       { id: 22, title: '旅行见闻', content: '记录旅行中的所见所闻', replyCount: 48, viewCount: 384, parentTopicId: 2 }
//     ],
//     3: [
//       { id: 31, title: '编程学习', content: '编程学习的方法和经验分享', replyCount: 32, viewCount: 256, parentTopicId: 3 },
//       { id: 32, title: '英语学习', content: '英语学习技巧和资源分享', replyCount: 24, viewCount: 192, parentTopicId: 3 }
//     ],
//     11: [
//       { id: 111, title: 'Vue3实战', content: 'Vue3开发实战经验分享', replyCount: 32, viewCount: 256, parentTopicId: 11 },
//       { id: 112, title: 'React高级用法', content: 'React高级特性和最佳实践', replyCount: 24, viewCount: 192, parentTopicId: 11 }
//     ]
//   },
//   views: {
//     1: [
//       { id: 101, attitude: 'Vue3比Vue2好在哪里？', reason: 'Vue3在性能、类型支持、组合式API等方面都有很大提升，特别是composition API让代码组织更加灵活。', likeCount: 45, commentCount: 12, topicId: 1 },
//       { id: 102, attitude: 'Java还是Go？', reason: '对于企业级应用，Java生态更完善；对于云原生和并发场景，Go更有优势。选择取决于具体需求。', likeCount: 38, commentCount: 8, topicId: 1 }
//     ],
//     2: [
//       { id: 201, attitude: '分享一个提高生活幸福感的小技巧', reason: '每天花10分钟整理房间，保持环境整洁，心情也会变好。同时建议养成阅读习惯，充实精神世界。', likeCount: 67, commentCount: 23, topicId: 2 },
//       { id: 202, attitude: '周末放松的好去处', reason: '推荐去公园散步或者博物馆参观，既能放松身心又能增长见识。', likeCount: 42, commentCount: 15, topicId: 2 }
//     ],
//     3: [
//       { id: 301, attitude: '高效学习法-番茄工作法', reason: '25分钟专注学习，5分钟休息，能有效提高学习效率。配合任务清单使用效果更佳。', likeCount: 89, commentCount: 34, topicId: 3 },
//       { id: 302, attitude: '费曼学习法的实践', reason: '通过教别人来学习，把复杂的概念用简单的话解释清楚，能加深理解和记忆。', likeCount: 56, commentCount: 19, topicId: 3 }
//     ],
//     11: [
//       { id: 1101, attitude: 'Vue3组合式API的优势', reason: '组合式API让逻辑复用更加方便，代码组织更加清晰，特别适合大型项目的开发。', likeCount: 34, commentCount: 8, topicId: 11 },
//       { id: 1102, attitude: 'Pinia比Vuex更好用', reason: 'Pinia的API更简洁，TypeScript支持更好，是Vue3官方推荐的状态管理方案。', likeCount: 28, commentCount: 6, topicId: 11 }
//     ]
//   }
// }

// 模拟搜索数据
const mockSearchResults = {
  topic: {
    'vue': [
      { id: 11, title: '前端开发', content: '讨论前端相关技术，包括Vue、React等框架，Vue3是目前最热门的前端框架之一。' },
      { id: 111, title: 'Vue3实战', content: 'Vue3开发实战经验分享，包括组合式API、响应式原理、组件通信等核心内容。这是一段很长的内容用来测试展开功能，Vue3提供了更好的性能和开发体验，推荐大家学习使用。' }
    ],
    'java': [
      { id: 12, title: '后端开发', content: 'Java、Python、Go等后端技术讨论，Java在企业级开发中应用广泛，Spring Boot框架大大简化了开发流程。' }
    ],
    'default': []
  },
  view: {
    'vue': [
      { id: 101, attitude: 'Vue3比Vue2好在哪里？', reason: 'Vue3在性能、类型支持、组合式API等方面都有很大提升，特别是composition API让代码组织更加灵活。Vue3使用了Proxy代替Object.defineProperty，性能更好，支持更多数据类型。' },
      { id: 1101, attitude: 'Vue3组合式API的优势', reason: '组合式API让逻辑复用更加方便，代码组织更加清晰，特别适合大型项目的开发。可以把相关逻辑放在一起，提高代码可维护性。' }
    ],
    '学习': [
      { id: 301, attitude: '高效学习法-番茄工作法', reason: '25分钟专注学习，5分钟休息，能有效提高学习效率。配合任务清单使用效果更佳，这是经过实践验证的有效方法。' }
    ],
    'default': []
  }
}

const showChildrenItemsForSearch = async(tab)=>{
  activeChildrenTabForSearch.value=tab.key
  console.log(activeChildrenTabForSearch.value)
  if(tab.key=='topics'){
    let params = {
      topicId: currentTopicIdForSearch.value,
      page: 0
    }
    console.log(currentTopicIdForSearch.value)
    const response = await topicNetworkApi.loadTopicChildrenTopics(params)
    subTopicsForSearch.value = response.data.records
    console.log(response)
  }else{
    let params = {
      topicId: currentTopicIdForSearch.value,
      page: 0
    }
    console.log(currentTopicIdForSearch.value)
    const response = await topicNetworkApi.loadTopicChildrenViews(params)
    viewsForSearch.value = response.data.records
    console.log(response)    
  }  
}
const activeChildrenTab = ref('')

const showChildrenItems = async (tab)=>{
  activeChildrenTab.value=tab.key
  console.log(activeChildrenTab.value)
  if(tab.key=='topics'){
    let params = {
      topicId: currentParentId.value,
      page: 0
    }
    console.log(currentParentId.value)
    const response = await topicNetworkApi.loadTopicChildrenTopics(params)
    subTopics.value = response.data.records
    console.log(response)
  }else{
    let params = {
      topicId: currentParentId.value,
      page: 0
    }
    console.log(currentParentId.value)
    const response = await topicNetworkApi.loadTopicChildrenViews(params)
    subTopics.value = response.data.records
    console.log(response)    
  }
}



// 搜索处理
const _handleSearch = async () => {
  if (!searchKeyword.value.trim()) {
    ElMessage.warning('请输入搜索关键词')
    return
  }

  searching.value = true
  searchPerformed.value = true
  try{
    if(searchType.value=='话题'){
      let data = {
        keyword: searchKeyword.value,
        page: 0
      }      
      const response = await topicNetworkApi.searchTopic(data)
      console.log(response)
      searchTopicResults.value = response.data.records
      console.log('searchTopicResults.value = response.data.records')
      console.log(searchTopicResults.value)
      
    }else{
      let data = {
        keyword: searchKeyword.value,
        page: 0
      }       
      const response = await viewNetworkApi.searchViews(data)
      console.log(response)
      searchViewResults.value = response.data.records
      
    }
  }catch{
    console.log('======================')
    searching.value = false
    
  }finally{
    searching.value = false
  }
}
const handleSearch = debounce(_handleSearch, 300)

// 展开/收起
const toggleExpand = (id) => {
  if (expandedItems.value.has(id)) {
    expandedItems.value.delete(id)
  } else {
    expandedItems.value.add(id)
  }
}

// 返回根话题
// const goToRoot = () => {
//   currentTopicId.value = null
//   currentTopic.value = null
//   currentTopicPath.value = []
//   subTopics.value = mockTopics.root
//   views.value = []
// }

// 选择话题路径中的话题
// const goToTopic = (index) => {
//   const targetTopic = currentTopicPath.value[index]
//   if (targetTopic) {
//     currentTopicPath.value = currentTopicPath.value.slice(0, index + 1)
//     currentTopicId.value = targetTopic.id
//     loadTopicDetail(targetTopic.id)
//   }
// }

// 选择话题
// const selectTopic = (topic) => {
//   currentTopicId.value = topic.id
//   currentTopicPath.value.push(topic)
//   loadTopicDetail(topic.id)
//   currentTopic.value = topic.content
// }
const selectTopicForSearch = (topic) => {
  showTopbarForSearch.value = true
  currentTopicIdForSearch.value = topic.id
  currentTopicPathForSearch.value.push(topic)
  subTopicsForSearch.value = []
  viewsForSearch.value = []
  // loadTopicDetail(topic.id)
  currentTopicForSearch.value = topic.content
}
// 加载话题详情
// const loadTopicDetail = (topicId) => {
//   // 查找当前话题详情
//   let foundTopic = null
  
//   // 先检查根话题
//   foundTopic = mockTopics.root.find(t => t.id === topicId)
//   if (!foundTopic) {
//     // 检查子话题
//     for (const key in mockTopics.children) {
//       const found = mockTopics.children[key].find(t => t.id === topicId)
//       if (found) {
//         foundTopic = found
//         break
//       }
//     }
//   }
  
//   currentTopic.value = foundTopic
  
//   // 加载子话题
//   subTopics.value = mockTopics.children[topicId] || []
  
//   // 加载看法
//   views.value = mockTopics.views[topicId] || []
// }





// 跳转到看法详情
const goToViewDetail = (viewId) => {
  ElMessage.info(`跳转到看法详情页面，ID: ${viewId}（演示模式）`)
}

// 初始化加载根话题
const _initBrowse = async() => {
  isLoading.value = true
  try{
    const response = await topicNetworkApi.loadRootTopics(1)
    subTopics.value = response.data
  }catch{
    console.log('loading root topics failed')
  }finally{
    isLoading.value = false
  }
}
const initBrowse = debounce(_initBrowse, 300)
// initBrowse()

const currentTab = ref('view')
const showChildrenViews = ()=>{
    currentTab.value = 'view'
}
const showChildrenTopics = ()=>{
    currentTab.value = 'topic'
}
// 返回上级
const goBack = () => {
  // if (currentParentId.value === null) return
  // // 找到当前父级的父级
  // const currentParent = systemItems.value.find(item => item.id === currentParentId.value)
  // if (currentParent) {
  //   currentParentId.value = currentParent.parentId
  // } else {
  //   currentParentId.value = null
  // }
  if (currentParentId.value === null) return
  currentTopicPath.value.pop()
  currentParentId.value = currentTopicPath.value[currentTopicPath.value.length-1]
  views.value = []
  subTopics.value = []
}
const currentTopicPathForSearch = ref([])
const goBackForSearch = () => {
  if (currentParentIdForSearch.value === null) {
    showTopbarForSearch.value = false
    return 
  }
  currentTopicPathForSearch.value.pop()
  currentParentIdForSearch.value = currentTopicPathForSearch.value[currentTopicPathForSearch.value.length-1]
  subTopicsForSearch.value = []
  viewsForSearch.value = []
}





const handleSizeChange = (val) => {
  console.log(`每页 ${val} 条`)
  // 重新请求数据
}

const handleCurrentChange = (val) => {
  console.log(`当前页: ${val}`)
  // 请求第 val 页的数据
}


const handleCurrentSearchTopicResultsChange = async(val) =>{
  currentSearchTopicResultsPage.value = val
  try{
    let data = {
      keyword: searchKeyword.value,
      page: val
    }
    const response = await topicNetworkApi.searchTopic(data)
    searchTopicResults.value = response.data.records
    searchTopicResultsTotal.value = response.data.total
  }catch{

  }
}
const handleCurrentSearchViewResultsChange = async(val) =>{
  currentSearchViewResultsPage.value = val
  try{
    let data = {
      keyword: searchKeyword.value,
      page: val
    }
    const response = await viewNetworkApi.searchViews(data)
    searchViewResults.value = response.data.records
    searchViewResultsTotal.value = response.data.total
  }catch{

  }
}
const handleCurrentSubTopicsForSearchPageChange = async(val) =>{
  currentSubTopicsForSearchPage.value = val
  try{
    let data = {
      keyword: currentParentIdForSearch.value,
      page: val
    }
    const response = await topicNetworkApi.loadTopicChildrenTopics(data)
    subTopicsForSearch.value = response.data.records
    subTopicsForSearchTotal.value = response.data.total
  }catch{

  }
}
const handleCurrentViewsForSearchChange = async(val) =>{
  currentViewsForSearchPage.value = val
  try{
    let data = {
      keyword: currentParentIdForSearch.value,
      page: val
    }
    const response = await topicNetworkApi.loadTopicChildrenViews(data)
    viewsForSearch.value = response.data.records
    viewsForSearchTotal.value = response.data.total
  }catch{

  }
}
const handleCurrentSubTopicsChange = async(val) =>{
  currentSubTopicsPage.value = val
  try{
    let data = {
      keyword: currentParentId.value,
      page: val
    }
    const response = await topicNetworkApi.loadTopicChildrenTopics(data)
    subTopics.value = response.data.records
    subTopicsTotal.value = response.data.total
  }catch{

  }
}
const handleCurrentViewsChange = async(val) =>{
  currentViewsPage.value = val
  try{
    let data = {
      keyword: currentParentId.value,
      page: val
    }
    const response = await topicNetworkApi.loadTopicChildrenViews(data)
    searchTopicResults.value = response.data.records
    viewsTotal.value = response.data.total
  }catch{

  }
}
onMounted(()=>{
  initBrowse()
})
</script>

<style scoped>
.topic-browse-page {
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
  padding: 12px 12px;
  display: flex;
  align-items: center;
  gap: 8px;
}

.back-btn {
  padding: 8px;
}

.title {
  font-size: 18px;
  font-weight: 600;
  color: var(--text-primary);
  margin: 0 auto;
}

.main-content {
  flex:1;
  overflow-y: auto;
  padding: 12px;
  -webkit-overflow-scrolling: touch;
}

.topic-list {
  padding-bottom: 20px;
}

.topic-item {
  background: #fff;
  border-radius: 12px;
  padding: 16px;
  margin-bottom: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  cursor: pointer;
  transition: all 0.2s;
}

.topic-item:active {
  transform: scale(0.98);
  background: #f5f5f5;
}

.topic-content {
  overflow: hidden;
}

.topic-title {
  font-size: 16px;
  font-weight: 500;
  color: var(--text-primary);
  margin-bottom: 8px;
}

.topic-desc {
  font-size: 13px;
  color: var(--text-secondary);
  line-height: 1.5;
  max-height: 60px;
  overflow: hidden;
  transition: max-height 0.3s ease;
}

.topic-desc.expanded {
  max-height: 300px;
  overflow-y: auto;
}

.expand-btn {
  font-size: 12px;
  color: var(--primary-color);
  margin-top: 4px;
  cursor: pointer;
  display: inline-block;
}

.topic-meta {
  display: flex;
  gap: 12px;
  margin-top: 8px;
  flex-wrap: wrap;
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
