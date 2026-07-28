<template>
  <div class="topic-detail-page" v-loading="isLoading">
    <!-- 顶部导航 -->
    <header class="header">
      <div class="header-content">
        <el-button text class="back-btn" @click="goBack">
          <el-icon><ArrowLeft /></el-icon>
        </el-button>
        <div class="topic-title-wrapper">
          <div class="topic-title" :class="{ expanded: titleExpanded }">
            {{ currentTopic }}
          </div>
          <div v-if="currentTopic && currentTopic.length > 50" class="expand-btn" @click="titleExpanded = !titleExpanded">
            {{ titleExpanded ? '收起' : '展开' }}
          </div>
        </div>
      </div>
    </header>
    <div class="search-type-tabs">
      <div
        class="type-tab"
        :class="{ active: type === 'topic' }"
        @click="showChildrenTopics"
      >
        子话题
      </div>
      <div
        class="type-tab"
        :class="{ active: type === 'view' }"
        @click="showChildrenViews"
      >
        看法
      </div>
    </div>
    <!-- 主体内容 -->
    <main class="main-content">

      <!-- 子话题列表 -->
      <div class="section" v-if="subTopics.length > 0&&type=='topic'">
        <div class="section-header">
          <span class="section-title">子话题 ({{ subTopics.length }})</span>
        </div>
        <div class="subtopic-list">
          <div class="items-box">
            <div
              v-for="subtopic in subTopics"
              :key="subtopic.id"
              class="subtopic-item"
              @click="selectTopic(subtopic)"
            >
              <div class="subtopic-content">
                <div class="subtopic-desc" :class="{ expanded: expandedSubtopics.includes(subtopic.id) }">
                  {{ subtopic.content }}
                </div>
                <div v-if="subtopic.content && subtopic.content.length > 80" 
                     class="expand-btn" 
                     @click.stop="toggleSubtopicExpand(subtopic.id)">
                  {{ expandedSubtopics.includes(subtopic.id) ? '收起' : '展开' }}
                </div>
                <!-- <div class="subtopic-meta">
                  <span class="meta-item">
                    <el-icon><ChatDotRound /></el-icon>
                    {{ subtopic.viewCount }} 看法
                  </span>
                </div> -->
              </div>
              <div class="arrow">
                <el-icon><ArrowRight /></el-icon>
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
      </div>

      <!-- 看法列表 -->
      <div class="section" v-if="views.length > 0&&type=='view'">
        <div class="section-header">
          <span class="section-title">看法 ({{ views.length }})</span>
        </div>
        <div class="view-list">
          <div class="items-box">
            <div
              v-for="view in views"
              :key="view.id"
              class="view-item"
              @click="goToViewDetail(view.id)"
            >
              <div class="view-content">
                <div class="view-opinion" :class="{ expanded: expandedViews.includes(view.id) }">
                  {{ view.attitude}}
                </div>
                <div v-if="view.attitude && view.attitude.length > 100" 
                     class="expand-btn" 
                     @click.stop="toggleViewExpand(view.id)">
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
          <div v-if="views.length>0" class="pagination">
             <el-pagination
               v-model:current-page="currentViewsPage"
               v-model:page-size="pageSize"                      
               :total="viewsTotal"
               layout="total,  prev, pager, next, jumper"                      
               @current-change="handleCurrentViewsChange"
             />
           </div>           
        </div>
      </div>

      <!-- 空状态 -->
      <div v-if="subTopics.length === 0 && views.length === 0" class="empty-state">
        <el-icon><ChatDotRound /></el-icon>
        <p>暂无内容</p>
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
import { useRouter, useRoute } from 'vue-router'

const isLoading = ref(false)
const router = useRouter()
const route = useRoute()

const titleExpanded = ref(false)
const descExpanded = ref(false)
const expandedSubtopics = ref([])
const expandedViews = ref([])
const type = ref('')



// 看法列表
const views = ref([])




onMounted(() => {
  const topicId = route.params.id
  loadTopicData(topicId)
})

const _loadTopicData = async (topicId)=>{
  isLoading.value = true
  try{
    const response = await topicNetworkApi.getTopicById(topicId)
    currentTopic.value = response.data.content
    if(topicId=='0'){
      currentParentId.value = null
    }else{
      currentParentId.value = response.data.id
    }
  }catch{

  }finally{
    isLoading.value = false
  }
}
const loadTopicData = debounce(_loadTopicData, 300)

function toggleSubtopicExpand(id) {
  const index = expandedSubtopics.value.indexOf(id)
  if (index > -1) {
    expandedSubtopics.value.splice(index, 1)
  } else {
    expandedSubtopics.value.push(id)
  }
}

function toggleViewExpand(id) {
  const index = expandedViews.value.indexOf(id)
  if (index > -1) {
    expandedViews.value.splice(index, 1)
  } else {
    expandedViews.value.push(id)
  }
}



// function goToViewDetail(viewId) {
//   // 在新标签页打开看法详情
//   const routeData = router.resolve(`/topic/view/${viewId}`)
//   window.open(routeData.href, '_blank')
// }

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

const activeChildrenTabForSearch = ref('')
const currentParentId = ref(null)
const activeTab = ref('browse')
const showTopbarForSearch = ref(false)

const expandedItems = ref(new Set())
const currentParentIdForSearch = ref(null)
const currentTopicId = ref(null)
const currentTopicIdForSearch = ref(null)
const currentTopic = ref(null)
const currentTopicPath = ref([])
const subTopics = ref([])
// const views = ref([])
const currentTopicForSearch = ref('')
const subTopicsForSearch = ref([])
const viewsForSearch = ref([])
const searchTopicResults = ref([])
const currentSubTopicsPage = ref(1)
const currentViewsPage = ref(1)
const pageSize = ref(12)
const subTopicsTotal = ref(0)
const viewsTotal = ref(0)
const currentParentIdPath = ref([])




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




// 展开/收起
const toggleExpand = (id) => {
  if (expandedItems.value.has(id)) {
    expandedItems.value.delete(id)
  } else {
    expandedItems.value.add(id)
  }
}




// 选择话题
const selectTopic = (topic) => {
  currentParentId.value = topic.id
  currentParentIdPath.value.push(topic.id)
  currentTopic.value = topic.content
  currentTopicPath.value.push(topic.content)
  views.value = []
  subTopics.value = []  
}






// 跳转到看法详情
const goToViewDetail = (viewId) => {
  window.open(`http://localhost:3000/topic/view/${viewId}`)
}

// 初始化加载根话题
const initBrowse = async() => {
  try{
    const response = await topicNetworkApi.loadRootTopics()
    subTopics.value = response.data.records
  }catch{
    console.log('loading root topics failed')
  }
}
// initBrowse()

const currentTab = ref('view')
const showChildrenViews = async()=>{
    type.value = 'view'
    let params = {
      topicId: currentParentId.value,
      page: 0
    }
    console.log(currentParentId.value)
    const response = await topicNetworkApi.loadTopicChildrenViews(params)
    views.value = response.data.records
    console.log(response)        
}
const showChildrenTopics = async()=>{
    type.value = 'topic'
    let params = {
      topicId: currentParentId.value,
      page: 0
    }
    console.log(currentParentId.value)
    const response = await topicNetworkApi.loadTopicChildrenTopics(params)
    subTopics.value = response.data.records
    console.log(response)    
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
  currentParentIdPath.value.pop()
  // currentParentIdPath.value.pop()
  if(currentTopicPath.value.length==0){
    currentParentId.value = null
    currentTopic.value = ' '
    views.value = []
    subTopics.value = []
    return
  }
  currentParentId.value = currentParentIdPath.value[currentParentIdPath.value.length-1]
  currentTopic.value = currentTopicPath.value[currentTopicPath.value.length-1]
  views.value = []
  subTopics.value = []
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
.topic-detail-page {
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
  align-items: flex-start;
  gap: 8px;
}

.back-btn {
  padding: 8px;
  flex-shrink: 0;
}

.topic-title-wrapper {
  flex: 1;
  overflow: hidden;
}

.topic-title {
  font-size: 18px;
  font-weight: 600;
  color: var(--text-primary);
  line-height: 1.5;
  max-height: 54px;
  overflow: hidden;
  transition: max-height 0.3s ease;
}

.topic-title.expanded {
  max-height: 500px;
  overflow-y: auto;
}

.expand-btn {
  font-size: 12px;
  color: var(--primary-color);
  margin-top: 4px;
  cursor: pointer;
  display: inline-block;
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

.topic-desc-card {
  background: #fff;
  margin: 12px;
  border-radius: 12px;
  padding: 16px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.desc-content {
  font-size: 14px;
  color: var(--text-regular);
  line-height: 1.6;
  max-height: 80px;
  overflow: hidden;
  transition: max-height 0.3s ease;
}

.desc-content.expanded {
  max-height: 500px;
  overflow-y: auto;
}

.section {
  margin-top: 12px;
}

.section-header {
  padding: 12px 16px 8px;
}

.section-title {
  font-size: 15px;
  font-weight: 600;
  color: var(--text-primary);
}

.subtopic-list,
.view-list {
  padding: 0 12px;
}

.subtopic-item {
  background: #fff;
  border-radius: 12px;
  padding: 16px;
  margin-bottom: 8px;
  display: flex;
  align-items: flex-start;
  gap: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  cursor: pointer;
  transition: all 0.2s;
}

.subtopic-item:active {
  transform: scale(0.98);
  background: #f5f5f5;
}

.subtopic-content {
  flex: 1;
  overflow: hidden;
}

.subtopic-title {
  font-size: 15px;
  font-weight: 500;
  color: var(--text-primary);
  margin-bottom: 8px;
}

.subtopic-desc {
  font-size: 13px;
  color: var(--text-secondary);
  line-height: 1.5;
  max-height: 60px;
  overflow: hidden;
  transition: max-height 0.3s ease;
}

.subtopic-desc.expanded {
  max-height: 300px;
  overflow-y: auto;
}

.subtopic-meta {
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

.arrow {
  color: var(--text-secondary);
  flex-shrink: 0;
  margin-top: 4px;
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
    height: 75vh;
    overflow: auto;
}
.pagination{
    display: flex;
    justify-content: center;
    margin: 0 auto;
}

</style>
