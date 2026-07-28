<template>
  <div class="story-page">
    <!-- 顶部导航 -->
    <header class="header">
      <div class="header-content">
        <h1 class="title">全部</h1>
      </div>
    </header>

    <!-- 主体内容 -->
    <main class="main-content" v-loading="loadingStories">
      <!-- 故事列表 -->
      <div v-if="stories.length > 0" class="story-list">
        <div class="items-box">
        <div
          v-for="story in stories"
          :key="story.id"
          class="story-item"
          @click="debounceHandleStoryClick(story)"
        >
          <div class="story-header">
            <div class="story-title">{{ story.title }}</div>
            <el-tag v-if="story.isNew" size="small" type="danger" effect="dark">NEW</el-tag>
          </div>
          
          <div class="story-content" :class="{ expanded: expandedStories.includes(story.id) }">
            {{ story.content }}
          </div>
          
          <div v-if="story.content && story.content.length > 150" class="expand-btn" @click.stop="debounceToggleExpand(story.id)">
            {{ expandedStories.includes(story.id) ? '折叠' : '展开' }}
          </div>
          
          <div class="story-footer">
            <span class="meta-item">
              <el-icon><User /></el-icon>
              {{ story.author }}
            </span>
            <span class="meta-item">
              <el-icon><View /></el-icon>
              {{ story.viewCount }}
            </span>
            <span class="meta-item">
              <el-icon><Timer /></el-icon>
              {{ formatTime(story.createTime) }}
            </span>
          </div>
        </div>
        </div>
        <div v-if="stories.length>0" class="pagination">
           <el-pagination
             v-model:current-page="currentStoriesPage"
             v-model:page-size="pageSize"            
             :total="storiesTotal"
             layout="total, prev, pager, next, jumper"             
             @current-change="debounceHandleStoriesCurrentChange"
           />
         </div> 

      </div>

      <!-- 空状态 -->
      <div v-else class="empty-state">
        <el-icon><Reading /></el-icon>
        <p>暂无故事</p>
      </div>
    </main>

    <!-- 底部标签栏 -->
    <nav class="tab-bar">
      <div class="tab-item" @click="debounceRouterPush('/')">
        <el-icon><Folder /></el-icon>
        <span>浏览</span>
      </div>
      <div class="tab-item" @click="debounceRouterPush('/search')">
        <el-icon><Search /></el-icon>
        <span>搜索</span>
      </div>
      <div class="tab-item" @click="debounceRouterPush('/topic')">
        <el-icon><Promotion /></el-icon>
        <span>话题</span>
      </div>
      <div class="tab-item" @click="debounceRouterPush('/help-community')">
        <el-icon><UserFilled /></el-icon>
        <span>互助社区</span>
      </div>
      <div class="tab-item active">
        <el-icon><Reading /></el-icon>
        <span>故事</span>
      </div>
    </nav>
  </div>
</template>

<script setup>
import { debounce } from 'lodash-es'
import { articleNetworkApi } from '@/api/article'
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'

const router = useRouter()
const expandedStories = ref([])
const loadingStories = ref(true)
// 故事列表数据
const stories = ref([])
const storiesTotal = ref(0)

const currentStoriesPage = ref(1)
const pageSize = ref(10)

// 原始函数 - 切换展开
function toggleExpand(id) {
  const index = expandedStories.value.indexOf(id)
  if (index > -1) {
    expandedStories.value.splice(index, 1)
  } else {
    expandedStories.value.push(id)
  }
}

// 防抖切换展开
const debounceToggleExpand = debounce(toggleExpand, 300, {
  leading: true,
  trailing: false
})

// 原始函数 - 点击故事
function handleStoryClick(story) {
  console.log('点击故事:', story.id)
  // 可以在这里添加跳转逻辑
}

// 防抖点击故事
const debounceHandleStoryClick = debounce(handleStoryClick, 300, {
  leading: true,
  trailing: false
})

// 原始函数 - 路由跳转
function routerPush(path) {
  router.push(path)
}

// 防抖路由跳转
const debounceRouterPush = debounce(routerPush, 300, {
  leading: true,
  trailing: false
})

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

let page = 0

// 原始函数 - 加载故事列表
const _loadStories = async () => {
  try{
    loadingStories.value = true
    const response = await articleNetworkApi.getStories(0)
    stories.value = response.data.records
    storiesTotal.value = response.data.total
  }catch{
    console.log('loading stories')
  }finally{
    loadingStories.value = false
  }
}

// 防抖加载故事列表
const loadStories = debounce(_loadStories, 300, {
  leading: true,
  trailing: false
})

const loadMoreStories = ()=>{
  page++
  const response = articleNetworkApi.getStories(page)
}

// 跳转到故事详情
const goToStoryDetail = (id) => {
  console.log('跳转到故事详情页面', id)
}

// 格式化日期
const formatDate = (date) => {
  if (!date) return ''
  return new Date(date).toLocaleDateString()
}

const currentPage = ref(1)
const total = ref(1000)

// 原始函数 - 处理故事分页变化
const _handleStoriesCurrentChange = async(val) => {
  console.log(`当前页: ${val}`)
  currentStoriesPage.value = val
  try{
    loadingStories.value = true
    const response = await articleNetworkApi.getStories(val)
    stories.value = response.data.records
    storiesTotal.value = response.data.total
  }catch{
    console.log('loading stories')
  }finally{
    loadingStories.value = false
  }
}

// 防抖处理故事分页变化
const debounceHandleStoriesCurrentChange = debounce(_handleStoriesCurrentChange, 300, {
  leading: true,
  trailing: false
})

onMounted(() => {
  loadStories()
})
</script>

<style scoped>
.story-page {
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
  flex:1;
  overflow-y: auto;
  padding-bottom: 70px;
  -webkit-overflow-scrolling: touch;
}

.story-list {
  padding: 12px 12px;
}

.story-item {
  background: #fff;
  border-radius: 12px;
  padding: 16px;
  margin-bottom: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  cursor: pointer;
  transition: all 0.2s;
}

.story-item:active {
  transform: scale(0.98);
  background: #f5f5f5;
}

.story-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 12px;
}

.story-title {
  font-size: 16px;
  font-weight: 600;
  color: var(--text-primary);
  flex:1;
  margin-right: 8px;
}

.story-content {
  font-size: 14px;
  color: var(--text-regular);
  line-height: 1.6;
  max-height: 90px;
  overflow: hidden;
  transition: max-height 0.3s ease;
}

.story-content.expanded {
  max-height: 1000px;
  overflow-y: auto;
}

.expand-btn {
  font-size: 12px;
  color: var(--primary-color);
  margin-top: 8px;
  cursor: pointer;
  text-align: center;
}

.story-footer {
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
  flex:1;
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