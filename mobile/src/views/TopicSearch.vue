<template>
  <div class="topic-search-page" v-loading="searching">
    <!-- 顶部搜索栏 -->
    <header class="header">
      <div class="search-bar">
        <el-button text class="back-btn" @click="$router.push('/topic')">
          <el-icon><ArrowLeft /></el-icon>
        </el-button>
        <div class="search-input-wrapper">
          <el-input
            ref="inputRef"
            v-model="searchKeyword"
            placeholder="请输入搜索关键词"
            clearable
            @keyup.enter="handleSearch"
            @clear="handleClear"
          >
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>
        </div>
        <el-button type="primary" @click="handleSearch">搜索</el-button>
      </div>
      
      <!-- 搜索类型选择 -->
      <div class="search-type-tabs">
        <div
          class="type-tab"
          :class="{ active: searchType === 'topic' }"
          @click="searchType = 'topic'"
        >
          话题
        </div>
        <div
          class="type-tab"
          :class="{ active: searchType === 'view' }"
          @click="searchType = 'view'"
        >
          看法
        </div>
      </div>
    </header>

    <!-- 搜索结果 -->
    <main class="main-content" v-if="hasSearched">
      <!-- 话题搜索结果 -->
      <div v-if="searchType === 'topic'">
        <div v-if="searchTopicResults.length > 0" class="result-header">
          <span>找到 {{ searchTopicResults.length }} 个话题</span>
        </div>
        <div v-else class="empty-state">
          <el-icon><Search /></el-icon>
          <p>搜索结果为空</p>
        </div>

        <div class="topic-list">
          <div
            v-for="topic in searchTopicResults"
            :key="topic.id"
            class="topic-item"
            @click="goToTopicDetail(topic.id)"
          >
            <div class="topic-content">
              <div class="topic-desc" :class="{ expanded: expandedTopics.includes(topic.id) }">
                {{ topic.content }}
              </div>
              <div v-if="topic.content.length > 100" class="expand-btn" @click.stop="toggleExpand(topic.id, 'topic')">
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
              </div> -->
            </div>
          </div>
        </div>
      </div>

      <!-- 看法搜索结果 -->
      <div v-if="searchType === 'view'">
        <div v-if="searchViewResults.length > 0" class="result-header">
          <span>找到 {{ searchViewResults.length }} 个看法</span>
        </div>
        <div v-else class="empty-state">
          <el-icon><Search /></el-icon>
          <p>搜索结果为空</p>
        </div>

        <div class="view-list">
          <div
            v-for="view in searchViewResults"
            :key="view.id"
            class="view-item"
            @click="goToViewDetail(view.id)"
          >
            <div class="view-content">
              <!-- <div class="view-title">{{ view.attitude }}</div> -->
              <div class="view-opinion" :class="{ expanded: expandedViews.includes(view.id) }">
                {{ view.attitude }}
              </div>
              <div v-if="view.attitude.length > 100" class="expand-btn" @click.stop="toggleExpand(view.id, 'view')">
                {{ expandedViews.includes(view.id) ? '收起' : '展开' }}
              </div>
              <!-- <div class="view-meta">
                <span class="meta-item">
                  <el-icon><ChatRound /></el-icon>
                  {{ view.commentCount }} 评论
                </span>
                <span class="meta-item">{{ formatTime(view.createTime) }}</span>
              </div> -->
            </div>
          </div>
        </div>
      </div>
    </main>

    <!-- 初始状态 -->
    <div v-else class="initial-state">
      <el-icon><EditPen /></el-icon>
      <p>请输入搜索关键词</p>
    </div>
  </div>
</template>

<script setup>
import { ref, nextTick, watch, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { topicNetworkApi } from '@/api/topic'
import { viewNetworkApi } from '@/api/view'

const router = useRouter()
const keyword = ref('')

const searchType = ref('topic')
const hasSearched = ref(false)
const inputRef = ref(null)
const expandedTopics = ref([])
const expandedViews = ref([])

// 模拟话题搜索结果
const topicResults = ref([])

// 模拟看法搜索结果
const viewResults = ref([])


onMounted(() => {
  nextTick(() => {
    inputRef.value?.focus()
  })
})

// 监听搜索类型切换，重新搜索
watch(searchType, () => {
  if (keyword.value.trim()) {
    handleSearch()
  }
})

// function handleSearch() {
//   if (!keyword.value.trim()) {
//     ElMessage.warning('请输入搜索关键词')
//     return
//   }

//   hasSearched.value = true
//   expandedTopics.value = []
//   expandedViews.value = []

//   // 模拟搜索延迟
//   setTimeout(() => {
//     if (searchType.value === 'topic') {
//       // 模拟话题搜索
//       topicResults.value = mockTopicData.filter(item =>
//         item.title.includes(keyword.value) || item.description.includes(keyword.value)
//       )
//     } else {
//       // 模拟看法搜索
//       viewResults.value = mockViewData.filter(item =>
//         item.title.includes(keyword.value) || item.opinion.includes(keyword.value)
//       )
//     }
//   }, 300)
// }

function handleClear() {
  topicResults.value = []
  viewResults.value = []
  hasSearched.value = false
}

function toggleExpand(id, type) {
  if (type === 'topic') {
    const index = expandedTopics.value.indexOf(id)
    if (index > -1) {
      expandedTopics.value.splice(index, 1)
    } else {
      expandedTopics.value.push(id)
    }
  } else {
    const index = expandedViews.value.indexOf(id)
    if (index > -1) {
      expandedViews.value.splice(index, 1)
    } else {
      expandedViews.value.push(id)
    }
  }
}

function goToTopicDetail(topicId) {
  // router.push(`/topic/detail/${topicId}`)
  window.open(`http://localhost:3000/topic/detail/${topicId}`)
}

function goToViewDetail(viewId) {
  const routeData = router.resolve(`/topic/view/${viewId}`)
  window.open(routeData.href, '_blank')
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
// const searchType = ref('话题')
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
const handleSearch = async () => {
  if (!searchKeyword.value.trim()) {
    ElMessage.warning('请输入搜索关键词')
    return
  }
  expandedTopics.value = []
  expandedViews.value = []
  searching.value = true
  searchPerformed.value = true
  try{
    if(searchType.value=='topic'){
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
    hasSearched.value = true
  }finally{
    searching.value = false
    hasSearched.value = true
  }
}

// 展开/收起
// const toggleExpand = (id) => {
//   if (expandedItems.value.has(id)) {
//     expandedItems.value.delete(id)
//   } else {
//     expandedItems.value.add(id)
//   }
// }








// 跳转到看法详情
// const goToViewDetail = (viewId) => {
//   ElMessage.info(`跳转到看法详情页面，ID: ${viewId}（演示模式）`)
// }

// 初始化加载根话题
const initBrowse = async() => {
  try{
    const response = await topicNetworkApi.loadRootTopics()
    subTopics.value = response.data
  }catch{
    console.log('loading root topics failed')
  }
}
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
</script>

<style scoped>
.topic-search-page {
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

.search-bar {
  padding: 12px 12px;
  display: flex;
  align-items: center;
  gap: 8px;
}

.back-btn {
  padding: 8px;
}

.search-input-wrapper {
  flex: 1;
}

.search-type-tabs {
  display: flex;
  padding: 0 12px 12px;
  gap: 8px;
}

.type-tab {
  flex: 1;
  text-align: center;
  padding: 8px 0;
  font-size: 14px;
  color: var(--text-secondary);
  border-bottom: 2px solid transparent;
  cursor: pointer;
  transition: all 0.3s;
}

.type-tab.active {
  color: var(--primary-color);
  border-bottom-color: var(--primary-color);
  font-weight: 600;
}

.main-content {
  flex: 1;
  overflow-y: auto;
  padding-bottom: 20px;
  -webkit-overflow-scrolling: touch;
}

.result-header {
  padding: 12px 16px;
  font-size: 13px;
  color: var(--text-secondary);
}

.topic-list,
.view-list {
  padding: 0 12px;
}

.topic-item {
  background: #fff;
  border-radius: 12px;
  padding: 16px;
  margin-bottom: 8px;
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
  font-size: 15px;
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
  max-height: 500px;
  overflow-y: auto;
}

.expand-btn {
  font-size: 12px;
  color: var(--primary-color);
  margin-top: 4px;
  cursor: pointer;
}

.topic-meta {
  display: flex;
  gap: 12px;
  margin-top: 8px;
}

.meta-item {
  font-size: 12px;
  color: var(--text-secondary);
  display: flex;
  align-items: center;
  gap: 4px;
}

.view-item {
  background: #fff;
  border-radius: 12px;
  padding: 16px;
  margin-bottom: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  cursor: pointer;
  transition: all 0.2s;
}

.view-item:active {
  transform: scale(0.98);
  background: #f5f5f5;
}

.view-content {
  overflow: hidden;
}

.view-title {
  font-size: 15px;
  font-weight: 500;
  color: var(--text-primary);
  margin-bottom: 8px;
}

.view-opinion {
  font-size: 13px;
  color: var(--text-secondary);
  line-height: 1.5;
  max-height: 60px;
  overflow: hidden;
  transition: max-height 0.3s ease;
}

.view-opinion.expanded {
  max-height: 500px;
  overflow-y: auto;
}

.view-meta {
  display: flex;
  gap: 12px;
  margin-top: 8px;
}

.empty-state,
.initial-state {
  padding: 60px 20px;
  text-align: center;
  color: var(--text-secondary);
}

.empty-state .el-icon,
.initial-state .el-icon {
  font-size: 64px;
  color: #dcdfe6;
  margin-bottom: 16px;
}

.empty-state p,
.initial-state p {
  font-size: 14px;
  margin: 0;
}
</style>
