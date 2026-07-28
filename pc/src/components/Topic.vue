<template>
  <div class="topic-container" v-loading="isLoading">
    <!-- 创建话题表单 -->
    <div v-if="showCreateForm" class="create-form-container">
      <div class="form-header">
        <el-button @click="debounceCreateNewTopic" :icon="ArrowLeft">返回</el-button>
        <h2>创建新话题</h2>
      </div>
      <el-form :model="newTopic" >
        <el-form-item label="话题内容">
          <el-input
            v-model="newTopic.content"
            type="textarea"
            placeholder="请输入新话题"
            class="create-form__input"
          />
        </el-form-item>
        <el-form-item>
          <el-button class="publishButton" type="primary" @click="debouncePublishTopic">发布</el-button>
        </el-form-item>
      </el-form>
    </div>

    <!-- 主体部分 -->
    <div v-else class="main-content">
      <!-- 左侧Tab -->
      <div class="left-tabs">
        <div 
          v-for="tab in tabs" 
          :key="tab.key"
          :class="['tab-item', { active: activeTab === tab.key }]"
          @click="debounceSwitchTab(tab.key)"
        >
          {{ tab.label }}
        </div>
      </div>

      <!-- 右侧内容 -->
      <div class="right-content">
        <!-- 搜索部分 -->
        <div v-if="activeTab === 'search'" class="search-section">
          <div v-if="!showTopbarForSearch" class="search-main-container">
            <div class="search-header">
              <el-input 
                v-model="searchKeyword" 
                placeholder="请输入搜索关键词" 
                class="search-input"
                @keyup.enter="debounceHandleSearch"
              />
              <el-select v-model="searchType" class="search-type">
                <el-option label="话题" value="话题" />
                <el-option label="看法" value="看法" />
              </el-select>
              <el-button type="primary" @click="debounceHandleSearch" :loading="searching">
                {{ searching ? '搜索中...' : '搜索' }}
              </el-button>
            </div>
            <div class="search-results">
              <div v-if="!searchPerformed" class="empty-state">
                <el-empty description="请输入搜索词" />
              </div>
              <div v-else-if="searchTopicResults.length === 0 && searchViewResults.length === 0" class="empty-state">
                <el-empty description="您搜索的结果为空" />
              </div>

              <div v-else-if="searchType==='话题'" class="results-list">
                <div class="items-box">
                <div v-for="item in searchTopicResults"
                 :key="item.id"
                  @click="debounceSelectTopicForSearch(item)"
                  class="result-item">
                  <div class="item-content" :class="{ expanded: expandedItems.has(item.id) }">
                    {{ item.content }}
                  </div>
                  <el-button 
                    v-if="(item.content) && ((item.content).length > 100)" 
                    type="primary" 
                    link 
                    @click="debounceToggleExpand(item.id)"
                  >
                    {{ expandedItems.has(item.id) ? '收起' : '展开' }}
                  </el-button>
                </div>
                </div>
                <div v-if="searchTopicResults.length>0" class="pagination">
                   <el-pagination
                     v-model:current-page="currentSearchTopicResultsPage"
                     v-model:page-size="pageSize"                     
                     :total="searchTopicResultsTotal"
                     layout="total,  prev, pager, next, jumper"                     
                     @current-change="debounceHandleCurrentSearchTopicResultsChange"
                   />
                 </div>              
              </div>

              <div v-else class="results-list">
                <div class="items-box">
                <div v-for="item in searchViewResults" :key="item.id" class="result-item">
                  <div class="item-content" :class="{ expanded: expandedItems.has(item.id) }">
                    {{ item.attitude}}
                  </div>
                  <el-button 
                    v-if="(item.attitude) && ((item.attitudet).length > 100)" 
                    type="primary" 
                    link 
                    @click="debounceToggleExpand(item.id)"
                  >
                    {{ expandedItems.has(item.id) ? '收起' : '展开' }}
                  </el-button>
                </div>
                </div>
                <div class="pagination">
                   <el-pagination
                     v-model:current-page="currentSearchViewResultsPage"
                     v-model:page-size="pageSize"                     
                     :total="searchViewResultsTotal"
                     layout="total,  prev, pager, next, jumper"                     
                     @current-change="debounceHandleCurrentSearchViewResultsChange"
                   />
                 </div>              
              </div>
            </div>            
          </div>

          <!-- 这一个是点击搜索到的topic之后就是会隐藏搜索栏展示相应的topic顶栏 -->
          <div v-if="showTopbarForSearch" class="browse-header">
            <el-button 
              v-if="currentTopicIdForSearch !== null" 
              :icon="ArrowLeft" 
              circle 
              @click="debounceGoBackForSearch"
              class="back-btn"
            />
            <div v-if="currentTopicForSearch" class="topic-detail">
              {{ currentTopicForSearch }}
            </div>            
          </div>

          <!-- 搜索的时候点击topic的话这里的话就是加载对应的子内容 -->
          <div v-if="showTopbarForSearch" class="browse-content">
            <div class="topic-view-tabs">
              <div class="tab-container">
                <div 
                  v-for="tab in childrenTabsForSearch" 
                  :key="tab.key"
                  :class="['topic-children-tab', { active: activeChildrenTabForSearch === tab.key }]"
                  @click="debounceShowChildrenItemsForSearch(tab)"
                >
                  {{ tab.label }}
                </div>                
              </div>
            </div>
            <div class="children-topics" v-if="subTopicsForSearch.length > 0 && activeChildrenTabForSearch==='topics'">
              <div class="topics-list">
                <div class="items-box">
                <div 
                  v-for="topic in subTopicsForSearch" 
                  :key="topic.id" 
                  class="topic-item"
                  @click="debounceSelectTopicForSearch(topic)"
                >
                  <div class="topic-title">{{ topic.content }}</div>
                  <div class="topic-meta">
                    <span>回复 {{ topic.replyCount }}</span>
                    <span>浏览 {{ topic.viewCount }}</span>
                  </div>
                </div>
                </div>
                <div class="pagination">
                   <el-pagination
                     v-model:current-page="currentSubTopicsForSearchPage"
                     v-model:page-size="pageSize"                       
                     :total="subTopicsForSearchTotal"
                     layout="total,  prev, pager, next, jumper"                       
                     @current-change="debounceHandleCurrentSubTopicsForSearchPageChange"
                   />
                 </div>                  
              </div>
            </div>

            <div class="views-list" v-if="viewsForSearch.length > 0 && activeChildrenTabForSearch==='views'">
              <div class="items-box">
                <div v-for="view in viewsForSearch" :key="view.id" class="view-item" @click="debounceGoToViewDetail(view.id)">
                  <div class="view-attitude">{{ view.attitude }}</div>
                  <div class="view-reason" v-html="view.reason"></div>
                  <div class="view-meta">
                    <span>{{ view.likeCount }} 点赞</span>
                    <span>{{ view.commentCount }} 评论</span>
                  </div>
                </div>
              </div>
              <div class="pagination">
                <el-pagination
                  v-model:current-page="currentViewsForSearchPage"
                  v-model:page-size="pageSize"                      
                  :total="viewsForSearchTotal"
                  layout="total,  prev, pager, next, jumper"                      
                  @current-change="debounceHandleCurrentViewsForSearchChange"
                />
              </div>                
            </div>
          </div>
        </div>

        <!-- 浏览部分 -->
        <div v-if="activeTab === 'browse'" class="browse-section">
          <div class="browse-header">
            <el-button 
              v-if="currentParentId !== null" 
              :icon="ArrowLeft" 
              circle 
              @click="debounceGoBack"
              class="back-btn"
            />
            <div v-if="currentTopic" class="topic-detail">
              {{ currentTopic }}
            </div>            
            <div class="action-buttons">
              <el-button type="primary" @click="debounceCreateNewTopic">创建新话题</el-button>
              <el-button 
                v-if="currentParentId" 
                type="success" 
                @click="debounceGoToCreateView"
              >
                创建看法
              </el-button>
            </div>
          </div>

          <div class="browse-content">
            <div class="topic-view-tabs">
              <div class="tab-container">
                <div 
                  v-for="tab in childrenTabs" 
                  :key="tab.key"
                  :class="['topic-children-tab', { active: activeChildrenTab === tab.key }]"
                  @click="debounceShowChildrenItems(tab)"
                >
                  {{ tab.label }}
                </div>                
              </div>
            </div>
            <div class="children-topics" v-if="activeChildrenTab==='topics'">
              <div class="topics-list">
                <div class="items-box">
                <div 
                  v-for="topic in subTopics" 
                  :key="topic.id" 
                  class="topic-item"
                  @click="debounceSelectTopic(topic)"
                >
                  <div class="topic-title">{{ topic.content }}</div>
                  <div class="topic-meta">
                    <span>回复 {{ topic.replyCount }}</span>
                    <span>浏览 {{ topic.viewCount }}</span>
                  </div>
                </div>
                </div>
                <div v-if="subTopics.length>0" class="pagination">
                  <el-pagination
                    v-model:current-page="currentSubTopicsPage"
                    v-model:page-size="pageSize"                      
                    :total="subTopicsTotal"
                    layout="total,  prev, pager, next, jumper"                      
                    @current-change="debounceHandleCurrentSubTopicsChange"
                  />
                </div>                
              </div>
            </div>

            <div class="views-list" v-if="views.length > 0 && activeChildrenTab==='views'">
              <div class="items-box">
                <div v-for="view in views" :key="view.id" class="view-item" @click="debounceGoToViewDetail(view.id)">
                  <div class="view-attitude">{{ view.attitude }}</div>
                  <div class="view-reason" v-html="view.reason"></div>
                  <div class="view-meta">
                    <span>{{ view.likeCount }} 点赞</span>
                    <span>{{ view.commentCount }} 评论</span>
                  </div>
                </div>
              </div>
              <div v-if="views.length>0" class="pagination">
                <el-pagination
                  v-model:current-page="currentViewsPage"
                  v-model:page-size="pageSize"                      
                  :total="viewsTotal"
                  layout="total,  prev, pager, next, jumper"                      
                  @current-change="debounceHandleCurrentViewsChange"
                />
              </div>              
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { ElMessage, ElStep } from 'element-plus'
import { ArrowLeft } from '@element-plus/icons-vue'
import { QuillEditor } from '@vueup/vue-quill'
import '@vueup/vue-quill/dist/vue-quill.snow.css'
import { topicNetworkApi } from '@/api/topic'
import { viewNetworkApi } from '@/api/view'
import { useAuthStore } from '@/store/auth'

// 防抖函数
import { debounce } from 'lodash-es'

// Loading 状态
const isLoading = ref(false)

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

const currentParentId = ref(null)
const currentParentIdPath = ref([])
const topicStack = ref([])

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
const currentTopicIdPath = ref([])

const subTopics = ref([])
const views = ref([])
const currentTopicForSearch = ref('')
const userStore = useAuthStore()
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
const mockTopics = {
  root: [
    { id: 1, title: '技术交流', content: '欢迎来到技术交流板块，在这里可以讨论各种技术问题', replyCount: 128, viewCount: 1024, parentTopicId: null },
    { id: 2, title: '生活分享', content: '分享生活中的点点滴滴，记录美好时光', replyCount: 256, viewCount: 2048, parentTopicId: null },
    { id: 3, title: '学习心得', content: '分享学习方法和经验，共同进步', replyCount: 64, viewCount: 512, parentTopicId: null }
  ],
  children: {
    1: [
      { id: 11, title: '前端开发', content: '讨论前端相关技术，包括Vue、React等框架', replyCount: 256, viewCount: 2048, parentTopicId: 1 },
      { id: 12, title: '后端开发', content: 'Java、Python、Go等后端技术讨论', replyCount: 128, viewCount: 1024, parentTopicId: 1 },
      { id: 13, title: '数据库', content: 'MySQL、MongoDB、Redis等数据库技术', replyCount: 96, viewCount: 768, parentTopicId: 1 }
    ],
    2: [
      { id: 21, title: '美食分享', content: '分享各地的美食和烹饪技巧', replyCount: 64, viewCount: 512, parentTopicId: 2 },
      { id: 22, title: '旅行见闻', content: '记录旅行中的所见所闻', replyCount: 48, viewCount: 384, parentTopicId: 2 }
    ],
    3: [
      { id: 31, title: '编程学习', content: '编程学习的方法和经验分享', replyCount: 32, viewCount: 256, parentTopicId: 3 },
      { id: 32, title: '英语学习', content: '英语学习技巧和资源分享', replyCount: 24, viewCount: 192, parentTopicId: 3 }
    ],
    11: [
      { id: 111, title: 'Vue3实战', content: 'Vue3开发实战经验分享', replyCount: 32, viewCount: 256, parentTopicId: 11 },
      { id: 112, title: 'React高级用法', content: 'React高级特性和最佳实践', replyCount: 24, viewCount: 192, parentTopicId: 11 }
    ]
  },
  views: {
    1: [
      { id: 101, attitude: 'Vue3比Vue2好在哪里？', reason: 'Vue3在性能、类型支持、组合式API等方面都有很大提升，特别是composition API让代码组织更加灵活。', likeCount: 45, commentCount: 12, topicId: 1 },
      { id: 102, attitude: 'Java还是Go？', reason: '对于企业级应用，Java生态更完善；对于云原生和并发场景，Go更有优势。选择取决于具体需求。', likeCount: 38, commentCount: 8, topicId: 1 }
    ],
    2: [
      { id: 201, attitude: '分享一个提高生活幸福感的小技巧', reason: '每天花10分钟整理房间，保持环境整洁，心情也会变好。同时建议养成阅读习惯，充实精神世界。', likeCount: 67, commentCount: 23, topicId: 2 },
      { id: 202, attitude: '周末放松的好去处', reason: '推荐去公园散步或者博物馆参观，既能放松身心又能增长见识。', likeCount: 42, commentCount: 15, topicId: 2 }
    ],
    3: [
      { id: 301, attitude: '高效学习法-番茄工作法', reason: '25分钟专注学习，5分钟休息，能有效提高学习效率。配合任务清单使用效果更佳。', likeCount: 89, commentCount: 34, topicId: 3 },
      { id: 302, attitude: '费曼学习法的实践', reason: '通过教别人来学习，把复杂的概念用简单的话解释清楚，能加深理解和记忆。', likeCount: 56, commentCount: 19, topicId: 3 }
    ],
    11: [
      { id: 1101, attitude: 'Vue3组合式API的优势', reason: '组合式API让逻辑复用更加方便，代码组织更加清晰，特别适合大型项目的开发。', likeCount: 34, commentCount: 8, topicId: 11 },
      { id: 1102, attitude: 'Pinia比Vuex更好用', reason: 'Pinia的API更简洁，TypeScript支持更好，是Vue3官方推荐的状态管理方案。', likeCount: 28, commentCount: 6, topicId: 11 }
    ]
  }
}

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

// 原始函数 - 创建新话题
const createNewTopic = ()=>{
  if(!userStore.isAuthenticated){
    ElMessage.warning('请先登录')
  }else{
    showCreateForm = false
  }
}

// 防抖创建新话题
const debounceCreateNewTopic = debounce(createNewTopic, 300, {
  leading: true,
  trailing: false
})

// 原始函数 - 显示子项（搜索）
const showChildrenItemsForSearch = async(tab)=>{
  activeChildrenTabForSearch.value=tab.key
  console.log(activeChildrenTabForSearch.value)
  isLoading.value = true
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
  isLoading.value = false
}

// 防抖显示子项（搜索）
const debounceShowChildrenItemsForSearch = debounce(showChildrenItemsForSearch, 300, {
  leading: true,
  trailing: false
})

const activeChildrenTab = ref('')

// 原始函数 - 显示子项
const showChildrenItems = async (tab)=>{
  activeChildrenTab.value=tab.key
  console.log(activeChildrenTab.value)
  isLoading.value = true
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
    views.value = response.data.records
    console.log(response)    
  }
  isLoading.value = false
}

// 防抖显示子项
const debounceShowChildrenItems = debounce(showChildrenItems, 300, {
  leading: true,
  trailing: false
})

// 原始函数 - 搜索处理
const handleSearch = async () => {
  if (!searchKeyword.value.trim()) {
    ElMessage.warning('请输入搜索关键词')
    return
  }

  searching.value = true
  searchPerformed.value = true
  isLoading.value = true
  try{
    if(searchType.value=='话题'){
      let data = {
        keyword: searchKeyword.value,
        page: 0
      }      
      const response = await topicNetworkApi.searchTopic(data)
      console.log(response)
      searchTopicResults.value = response.data.records
      searchTopicResultsTotal.value = response.data.total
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
      searchViewResultsTotal.value = response.data.total
    }
  }catch{
    console.log('======================')
    searching.value = false
    
  }finally{
    searching.value = false
    isLoading.value = false
  }
}

// 防抖搜索处理
const debounceHandleSearch = debounce(handleSearch, 300, {
  leading: true,
  trailing: false
})

// 原始函数 - 展开/收起
const toggleExpand = (id) => {
  if (expandedItems.value.has(id)) {
    expandedItems.value.delete(id)
  } else {
    expandedItems.value.add(id)
  }
}

// 防抖展开/收起
const debounceToggleExpand = debounce(toggleExpand, 300, {
  leading: true,
  trailing: false
})

// 原始函数 - 选择话题
const selectTopic = (topic) => {
  currentParentId.value = topic.id
  currentParentIdPath.value.push(topic.id)
  currentTopic.value = topic.content
  currentTopicPath.value.push(topic.content)
  views.value = []
  subTopics.value = []
}

// 防抖选择话题
const debounceSelectTopic = debounce(selectTopic, 300, {
  leading: true,
  trailing: false
})

// 原始函数 - 选择话题（搜索）
const selectTopicForSearch = (topic) => {
  showTopbarForSearch.value = true
  currentTopicIdForSearch.value = topic.id
  currentTopicPathForSearch.value.push(topic)
  subTopicsForSearch.value = []
  viewsForSearch.value = []
  currentTopicForSearch.value = topic.content
}

// 防抖选择话题（搜索）
const debounceSelectTopicForSearch = debounce(selectTopicForSearch, 300, {
  leading: true,
  trailing: false
})

// 原始函数 - 发布话题
const publishTopic = () => {
  if (!newTopic.value.content) {
    ElMessage.warning('请输入话题内容')
    return
  }

  const newTopicObj = {
    content: newTopic.value.content || '暂无内容',
    parentTopicId: currentTopicId.value,
    creatorId: userStore.userInfo.id
  }

  try{
    const response = topicNetworkApi.createTopic(newTopicObj)
    if(response.code==200){
      console.log('话题发布成功')
    }
  }catch{
    console.log('话题发布失败')
  }

  ElMessage.success('话题发布成功')
  showCreateForm.value = false
  newTopic.value = { title: '', content: '', parentTopicId: null, creatorId: 1 }
}

// 防抖发布话题
const debouncePublishTopic = debounce(publishTopic, 300, {
  leading: true,
  trailing: false
})

// 原始函数 - 跳转到创建看法
const goToCreateView = () => {
  if(!userStore.isAuthenticated){
    ElMessage.warning('请先登录')
  }else{
    window.open(`http://localhost:5173/createview/${currentParentId.value}`)
  }  
}

// 防抖跳转到创建看法
const debounceGoToCreateView = debounce(goToCreateView, 300, {
  leading: true,
  trailing: false
})

// 原始函数 - 跳转到看法详情
const goToViewDetail = (viewId) => {
  window.open(`http://localhost:5174/view/${viewId}`)
}

// 防抖跳转到看法详情
const debounceGoToViewDetail = debounce(goToViewDetail, 300, {
  leading: true,
  trailing: false
})

// 原始函数 - 切换Tab
const switchTab = (tabKey) => {
  activeTab.value = tabKey
}

// 防抖切换Tab
const debounceSwitchTab = debounce(switchTab, 300, {
  leading: true,
  trailing: false
})

// 初始化加载根话题
const initBrowse = () => {
  try{
    const response = topicNetworkApi.loadRootTopics()
    subTopics.value = response.data
  }catch{
    console.log('loading root topics failed')
  }
}

const currentTab = ref('view')
const showChildrenViews = ()=>{
    currentTab.value = 'view'
}
const showChildrenTopics = ()=>{
    currentTab.value = 'topic'
}

// 原始函数 - 返回上级
const goBack = () => {
  if (currentParentId.value === null) return
  currentTopicPath.value.pop()
  currentParentIdPath.value.pop()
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

// 防抖返回上级
const debounceGoBack = debounce(goBack, 300, {
  leading: true,
  trailing: false
})

const currentTopicPathForSearch = ref([])

// 原始函数 - 返回上级（搜索）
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

// 防抖返回上级（搜索）
const debounceGoBackForSearch = debounce(goBackForSearch, 300, {
  leading: true,
  trailing: false
})

// 原始函数 - 处理搜索话题结果分页
const handleCurrentSearchTopicResultsChange = async(val) =>{
  currentSearchTopicResultsPage.value = val
  isLoading.value = true
  try{
    let data = {
      keyword: searchKeyword.value,
      page: val
    }
    const response = await topicNetworkApi.searchTopic(data)
    searchTopicResults.value = response.data.records
    searchTopicResultsTotal.value = response.data.total
  }catch{

  } finally {
    isLoading.value = false
  }
}

// 防抖处理搜索话题结果分页
const debounceHandleCurrentSearchTopicResultsChange = debounce(handleCurrentSearchTopicResultsChange, 300, {
  leading: true,
  trailing: false
})

// 原始函数 - 处理搜索看法结果分页
const handleCurrentSearchViewResultsChange = async(val) =>{
  currentSearchViewResultsPage.value = val
  isLoading.value = true
  try{
    let data = {
      keyword: searchKeyword.value,
      page: val
    }
    const response = await viewNetworkApi.searchViews(data)
    searchViewResults.value = response.data.records
    searchViewResultsTotal.value = response.data.total
  }catch{

  } finally {
    isLoading.value = false
  }
}

// 防抖处理搜索看法结果分页
const debounceHandleCurrentSearchViewResultsChange = debounce(handleCurrentSearchViewResultsChange, 300, {
  leading: true,
  trailing: false
})

// 原始函数 - 处理搜索子话题分页
const handleCurrentSubTopicsForSearchPageChange = async(val) =>{
  currentSubTopicsForSearchPage.value = val
  isLoading.value = true
  try{
    let data = {
      keyword: currentParentIdForSearch.value,
      page: val
    }
    const response = await topicNetworkApi.loadTopicChildrenTopics(data)
    subTopicsForSearch.value = response.data.records
    subTopicsForSearchTotal.value = response.data.total
  }catch{

  } finally {
    isLoading.value = false
  }
}

// 防抖处理搜索子话题分页
const debounceHandleCurrentSubTopicsForSearchPageChange = debounce(handleCurrentSubTopicsForSearchPageChange, 300, {
  leading: true,
  trailing: false
})

// 原始函数 - 处理搜索看法分页
const handleCurrentViewsForSearchChange = async(val) =>{
  currentViewsForSearchPage.value = val
  isLoading.value = true
  try{
    let data = {
      keyword: currentParentIdForSearch.value,
      page: val
    }
    const response = await topicNetworkApi.loadTopicChildrenViews(data)
    viewsForSearch.value = response.data.records
    viewsForSearchTotal.value = response.data.total
  }catch{

  } finally {
    isLoading.value = false
  }
}

// 防抖处理搜索看法分页
const debounceHandleCurrentViewsForSearchChange = debounce(handleCurrentViewsForSearchChange, 300, {
  leading: true,
  trailing: false
})

// 原始函数 - 处理子话题分页
const handleCurrentSubTopicsChange = async(val) =>{
  currentSubTopicsPage.value = val
  isLoading.value = true
  try{
    let data = {
      keyword: currentParentId.value,
      page: val
    }
    const response = await topicNetworkApi.loadTopicChildrenTopics(data)
    subTopics.value = response.data.records
    subTopicsTotal.value = response.data.total
  }catch{

  } finally {
    isLoading.value = false
  }
}

// 防抖处理子话题分页
const debounceHandleCurrentSubTopicsChange = debounce(handleCurrentSubTopicsChange, 300, {
  leading: true,
  trailing: false
})

// 原始函数 - 处理看法分页
const handleCurrentViewsChange = async(val) =>{
  currentViewsPage.value = val
  isLoading.value = true
  try{
    let data = {
      keyword: currentParentId.value,
      page: val
    }
    const response = await topicNetworkApi.loadTopicChildrenViews(data)
    searchTopicResults.value = response.data.records
    viewsTotal.value = response.data.total
  }catch{

  } finally {
    isLoading.value = false
  }
}

// 防抖处理看法分页
const debounceHandleCurrentViewsChange = debounce(handleCurrentViewsChange, 300, {
  leading: true,
  trailing: false
})


</script>

<style scoped>
.topic-container {
  display: flex;
  height: 75vh;
  width: 80%;
  border: 1px solid #e4e7ed;
  border-radius: 8px;
  margin: 0 auto;
  margin-top: 5vh;
  background: white;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
}

.main-content {
  width: 100%;
  display: flex;
}

.left-tabs {
  width: 20%;
  background: #f8f9fa;
  border-right: 1px solid #e4e7ed;
  display: flex;
  margin: auto 0;
  flex-direction: column;
  justify-content: space-around;
  border-radius: 8px 0 0 8px;
  height: 40vh;
}

.tab-item {
  padding: 20px;
  cursor: pointer;
  transition: all 0.3s;
  text-align: center;
  font-size: 16px;
  font-weight: 500;
  border-bottom: 1px solid #e4e7ed;
}

.tab-item:last-child {
  border-bottom: none;
}

.tab-item:hover {
  background: #e9ecef;
}

.tab-item.active {
  background: #ecf5ff;
  color: #409eff;
}

.right-content {
  width: 80%;
  padding: 20px;
  overflow-y: auto;
}

.search-header {
  display: flex;
  gap: 15px;
  margin-bottom: 30px;
}

.search-input {
  flex: 1;
}

.search-type {
  width: 120px;
}

.search-results {
  min-height: 400px;
}

.empty-state {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 400px;
}

.results-list {
  display: flex;
  flex-direction: column;
  gap: 15px;
  height: 100%;
}

.result-item {
  background: white;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  border: 1px solid #e4e7ed;
  transition: all 0.3s;
}

.result-item:hover {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.item-header {
  margin-bottom: 10px;
}

.item-type {
  display: inline-block;
  padding: 2px 8px;
  background: #409eff;
  color: white;
  border-radius: 4px;
  font-size: 12px;
  margin-right: 10px;
}

.item-title {
  font-weight: bold;
  font-size: 16px;
  color: #303133;
}

.item-content {
  max-height: 60px;
  overflow: hidden;
  transition: max-height 0.3s;
  color: #666;
  line-height: 1.6;
}

.item-content.expanded {
  max-height: 500px;
}

.browse-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 4px;
  padding-bottom: 20px;
  border-bottom: 1px solid #e4e7ed;
}
.topic-detail{
  margin: 0 auto;
}
.back-btn {
  margin-right: 16px;
}
.topic-breadcrumb {
  flex: 1;
}

.topic-breadcrumb :deep(.el-breadcrumb__item) {
  cursor: pointer;
}

.topic-breadcrumb :deep(.el-breadcrumb__item:last-child) {
  cursor: default;
  color: #409eff;
}

.action-buttons {
  display: flex;
  gap: 10px;
}

.topic-item {
  padding: 15px;
  background: #f8f9fa;
  border-radius: 8px;
  margin-bottom: 10px;
  cursor: pointer;
  transition: all 0.3s;
  border: 1px solid #e4e7ed;
}

.topic-item:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  background: white;
}

.topic-title {
  font-size: 16px;
  font-weight: bold;
  margin-bottom: 8px;
  color: #303133;
}

.topic-meta {
  display: flex;
  gap: 15px;
  color: #909399;
  font-size: 12px;
}

.view-item {
  background: #f8f9fa;
  padding: 20px;
  border-radius: 8px;
  margin-bottom: 15px;
  cursor: pointer;
  transition: all 0.3s;
  border: 1px solid #e4e7ed;
}

.view-item:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  background: white;
}

.view-attitude {
  font-size: 18px;
  font-weight: bold;
  margin-bottom: 10px;
  color: #409eff;
}

.view-reason {
  margin-bottom: 10px;
  line-height: 1.6;
  color: #606266;
}

.view-meta {
  display: flex;
  gap: 15px;
  color: #909399;
  font-size: 12px;
}

.create-form-container {
  background: white;
  padding: 30px;
  border-radius: 8px;
  width: 100%;
  overflow-y: auto;
}

.form-header {
  display: flex;
  align-items: center;
  gap: 20px;
  margin-bottom: 30px;
}

.form-header h2 {
  margin: 0;
  color: #303133;
}
.publishButton{
  margin: 0 auto;
}

.topic-content {
  color: #606266;
  line-height: 1.8;
}
.topic-view-tabs{
  width: 100%;
}
.tab-container{
  width: 50%;
  display: flex;
  margin: 0 auto;
  justify-content: space-around;
}

.topic-children-tab {
  padding: 10px;
  width: 50px;
  cursor: pointer;
  transition: all 0.3s;
  text-align: center;
  font-size: 14px;
  font-weight: 500;
  border-bottom: 1px solid #e4e7ed;
}

.topic-children-tab:last-child {
  border-bottom: none;
}

.topic-children-tab:hover {
  background: #e9ecef;
}

.topic-children-tab.active {
  background: #ecf5ff;
  color: #409eff;
}

.children-topics h3,
.views-list h3 {
  color: #303133;
  margin-bottom: 15px;
  font-size: 18px;
}

/* 滚动条样式 */
.right-content::-webkit-scrollbar {
  width: 6px;
}

.right-content::-webkit-scrollbar-track {
  background: #f1f1f1;
  border-radius: 3px;
}

.right-content::-webkit-scrollbar-thumb {
  background: #c1c1c1;
  border-radius: 3px;
}

.right-content::-webkit-scrollbar-thumb:hover {
  background: #a8a8a8;
}

.items-box{
    height: 52vh;
    overflow: auto;
}
.pagination{
    display: flex;
    justify-content: center;
    margin: 0 auto;
}
</style>