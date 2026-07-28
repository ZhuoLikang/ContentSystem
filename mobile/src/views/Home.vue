<template>
  <div class="home-page" v-loading="isLoading">
    <!-- 顶部导航 -->
    <header class="header">
    <!-- 顶栏 -->
    <div v-if="showTopBar" class="top-bar">
      <el-button 
        v-if="currentParentId !== null" 
        :icon="ArrowLeft" 
        circle 
        @click="goBack"
        class="back-btn"
      />
      <div class="title-area">
        <span  class="root-title">{{ currentRootTitle }}</span>
      </div>
    </div>
    </header>

    <div class="search-type-tabs">
      <div
        class="type-tab"
        :class="{ activeType: type === '专栏' }"
        @click="showChildrenColumns"
      >
        专栏
      </div>
      <div
        class="type-tab"
        :class="{ activeType: type === '文章' }"
        @click="showChildrenAritcles"
      >
        文章
      </div>
    </div>

    <!-- 内容区域 -->
    <main class="main-content">

      <div v-if="type=='专栏'" class="folder-list">
        <div class="items-box">
          <div
            v-for="item in currentColumns"
            :key="item.id"
            class="folder-card"
            @click="handleItemClick(item)"column
          >
            <div class="icon">
              <el-icon v-if="item.type === 'column'"><Folder /></el-icon>
              <el-icon v-else><Document /></el-icon>
            </div>
            <div class="info">
              <div class="name">{{ item.title }}</div>
              <div class="count" v-if="item.type === 'folder'">
                {{ item.children?.length || 0 }} 个项目
              </div>
              <div class="count" v-else>
                {{ formatTime(item.updateTime) }} 更新
              </div>
            </div>
            <div class="arrow">
              <el-icon><ArrowRight /></el-icon>
            </div>
          </div>
        </div>
        <div v-if="currentColumns.length>0" class="pagination">
           <el-pagination
             v-model:current-page="currentColumnPage"
             v-model:page-size="pageSize"             
             :total="columnTotal"
             layout="total,prev, pager, next, jumper"
             @current-change="handleColumnCurrentChange"
           />
         </div>         
      </div>

      <div v-if="type=='文章'" class="folder-list">
        <div class="items-box">
          <div
            v-for="item in currentArticles"
            :key="item.id"
            class="folder-card"
            @click="handleItemClick(item)"column
          >
            <div class="icon">
              <el-icon v-if="item.type === 'column'"><Folder /></el-icon>
              <el-icon v-else><Document /></el-icon>
            </div>
            <div class="info">
              <div class="name">{{ item.title}}</div>
              <div class="count" v-if="item.type === 'folder'">
                {{ item.children?.length || 0 }} 个项目
              </div>
              <div class="count" v-else>
                {{ formatTime(item.updateTime) }} 更新
              </div>
            </div>
            <div class="arrow">
              <el-icon><ArrowRight /></el-icon>
            </div>
          </div>
        </div>
        <div v-if="currentArticles.length>0" class="pagination">
           <el-pagination
             v-model:current-page="currentArticlePage"
             v-model:page-size="pageSize"             
             :total="articleTotal"
             layout="total,prev, pager, next, jumper"
             @current-change="handleArticleCurrentChange"
           />
         </div>         
        
      </div>
      <!-- 空状态 -->
      <div v-if="items.length === 0" class="empty-state">
        <el-icon><FolderOpened /></el-icon>
        <p>暂无内容</p>
      </div>
    </main>

    <!-- 底部标签栏 -->
    <nav class="tab-bar">
      <div class="tab-item active">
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
      <div class="tab-item" @click="$router.push('/help-community')">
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
import { ref, onMounted } from 'vue'
import { debounce } from 'lodash-es'
import { useRouter } from 'vue-router'
import { api } from '@/api'
import { ElMessage } from 'element-plus'
import { columnNetworkApi } from '@/api/column'
import { articleNetworkApi } from '@/api/article'
import { ArrowLeft } from '@element-plus/icons-vue'
const type = ref('')
const router = useRouter()
const items = ref([])
const isLoading = ref(false)

const _loadData = async () => {
  isLoading.value = true
  try {
    const res = await api.getFolderContent('root')
    items.value = res.data.children || []
  } catch (error) {
    ElMessage.error('加载数据失败')
  } finally {
    isLoading.value = false
  }
}
const loadData = debounce(_loadData, 300)

onMounted(async () => {
  await loadData()
})



// function handleItemClick(item) {
//   if (item.type === 'folder') {
//     router.push(`/folder/${item.id}`)
//   } else {
//     router.push(`/content/${item.id}`)
//   }
// }

function formatTime(time) {
  if (!time) return ''
  return time.split(' ')[0]
}



const showChildrenAritcles = ()=>{
  type.value = '文章'
  if(!currentParentId.value){
    fetchRootSystemArticles()
  }else{
    showChildrenAritcles()
  }
  
}

const showChildrenColumns = ()=>{
  type.value = '专栏'
  if(!currentParentId.value){
    fetchRootSystemColumns()
  }else{
    showChildrenColumns()
  }    

}



















const showTopBar = ref(true)
const childrenTabs = [
  { key: 'columns', label: 'column' },
  { key: 'articles', label: 'article' }
]
const currentRootTitlePath = ref([])
const currentParentIdPath = ref([])
const currentColumns = ref([])
const currentArticles = ref([])
const activeChildrenTab = ref('')
// 当前所在的父节点ID，null 表示根级（Root）
const currentParentId = ref(null)
const currentColumnPage = ref(1)
const currentArticlePage = ref(1)
const pageSize = ref(12)
const articleTotal = ref(0)
const columnTotal = ref(0)
// 获取当前显示的标题：如果是根级显示 "Root"，否则显示当前专栏的名称
const currentRootTitle = ref('知识库')



const _fetchRootSystemArticles = async()=>{
  isLoading.value = true
  try{
    let data={
      userId: 0,
      page: 0
    }
    const response = await articleNetworkApi.getRootSystemArticles(data)
    currentArticles.value=response.data.records
    articleTotal.value = response.data.total
  }catch{
  }finally{
    isLoading.value = false
  }
}
const fetchRootSystemArticles = debounce(_fetchRootSystemArticles, 300)
const _fetchRootSystemColumns = async()=>{
  isLoading.value = true
  try{
    let data={
      userId: 0,
      page: 0
    }    
    const response = await columnNetworkApi.getRootSystemColumns(data)
    currentColumns.value = response.data.records
    columnTotal.value = response.data.total
    console.log('const response = columnNetworkApi.getMyColumnsByUserId(data)')
    console.log(response)
  }catch{
    ElMessage.warning('获取my columns失败')
  }finally{
    isLoading.value = false
  }
}
const fetchRootSystemColumns = debounce(_fetchRootSystemColumns, 300)


// 点击项目：如果是文章，留空给父组件实现（你可以添加自己的逻辑）；如果是专栏，则进入该专栏内部
const handleItemClick = (item) => {
  if (type.value === '专栏') {
    // 进入专栏，更新 currentParentId
    currentParentId.value = item.id
    showTopBar.value = true
    currentRootTitle.value = item.title
    currentParentIdPath.value.push(currentParentId.value)
    currentRootTitlePath.value.push(currentRootTitle.value) 
    currentArticles.value = []
    currentColumns.value = []
    type.value = ''    
  } else {
    // 文章点击，可自定义，例如弹出详情等
    window.open(`http://localhost:3000/content/${item.id}`)
  }
}

// 返回上级
const goBack = () => {
  // if (currentParentId.value === null){
  //   showTopBar.value = false
  //   return
  // }
  // 找到当前父级的父级
  // const currentParent = systemItems.value.find(item => item.id === currentParentId.value)
  // if (currentParent) {
  //   currentParentId.value = currentParent.parentId
  // } else {
  //   currentParentId.value = null
  // }
  currentParentIdPath.value.pop()
  currentRootTitlePath.value.pop()
  if(currentParentIdPath.value.length==0){
    showTopBar.value = true
    currentArticles.value = []
    currentColumns.value = []
    currentParentId.value = null
    currentRootTitle.value = '知识库'
    type.value = ''    
  }else{
    currentParentId.value = currentParentIdPath.value[currentParentIdPath.value.length-1]
    currentRootTitle.value = currentRootTitlePath.value[currentRootTitlePath.value.length-1]
    currentArticles.value = []
    currentColumns.value = []    
    type.value = ''    
  }

}

const currentTab = ref('article')
const _loadChildrenAritcles = async()=>{
  isLoading.value = true
    let data = {
      columnId: currentParentId.value,
      page: 0
    }
    try{
      const response = await columnNetworkApi.getChildrenArticles(data)
      currentArticles.value = response.data.records
      articleTotal.value = response.data.total

    }catch{

    }finally{
      isLoading.value = false
    }

}
const loadChildrenAritcles = debounce(_loadChildrenAritcles, 300)

const _loadChildrenColumns = async()=>{
  isLoading.value = true
    try{
      let data = {
        columnId:currentParentId.value,
        page: 0
      }
      const response = await columnNetworkApi.getChildrenColumns(data)
      currentColumns.value=response.data.records
      columnTotal.value = response.data.total
    }catch{

    }finally{
      isLoading.value = false
    }      
}
const loadChildrenColumns = debounce(_loadChildrenColumns, 300)




const _handleArticleCurrentChange = async(val) => {
  console.log(`当前页: ${val}`)
  // 请求第 val 页的数据
  isLoading.value = true
  currentArticlePage.value = val
  if(!currentParentId.value){
    try{
      let data={
        userId: 0,
        page: val
      }
      const response = await articleNetworkApi.getRootSystemArticles(data)
      currentArticles.value=response.data.records
      articleTotal.value = response.data.total
    }catch{

    }
  }else{
    try{
      let data = {
        columnId:currentParentId.value,
        page: val
      }
      const response = await columnNetworkApi.getChildrenArticles(data)
      currentArticles.value=response.data.records
      articleTotal.value = response.data.total
    }catch{

    }
  }
  isLoading.value = false
}
const handleArticleCurrentChange = debounce(_handleArticleCurrentChange, 300)

const _handleColumnCurrentChange = async(val) => {
  console.log(`当前页: ${val}`)
  // 请求第 val 页的数据
  isLoading.value = true
  currentColumnPage.value = val
  if(!currentParentId.value){
    try{
      let data={
        userId: 0,
        page: val
      }    
      const response = await columnNetworkApi.getRootSystemColumns(data)
      currentColumns.value = response.data.records
      columnTotal.value = response.data.total
      console.log('const response = columnNetworkApi.getMyColumnsByUserId(data)')
      console.log(response)
    }catch{
      ElMessage.warning('获取my columns失败')
    }
  }else{
    try{
      let data = {
        columnId:currentParentId.value,
        page: val
      }
      const response = await columnNetworkApi.getChildrenColumns(data)
      currentColumns.value = response.data.records
      columnTotal.value = response.data.total
    }catch{

    }  
  }
  isLoading.value = false
}
const handleColumnCurrentChange = debounce(_handleColumnCurrentChange, 300)


</script>

<style scoped>
.home-page {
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
.top-bar {
  display: flex;
  align-items: center;
  padding: 12px 20px;
  background: white;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08);
  z-index: 10;
  position: relative;
  text-align: center;
}
.back-btn {
  margin-right: 16px;
}
.title-area {
  flex: 1;
  text-align: center;
}
.root-title {
  font-size: 18px;
  font-weight: 600;
  color: #303133;
}
.header-content {
  padding: 16px 16px 12px;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.title {
  font-size: 20px;
  font-weight: 600;
  color: var(--text-primary);
  margin: 0 auto;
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

.type-tab.activeType {
  color: var(--primary-color);
  border-bottom-color: var(--primary-color);
  font-weight: 600;
}
.main-content {
  flex: 1;
  overflow-y: auto;
  padding-bottom: 70px;
  -webkit-overflow-scrolling: touch;
}

.folder-list {
  padding-top: 8px;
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
    height: 75vh;
    overflow: auto;
}
.pagination{
    display: flex;
    justify-content: center;
    margin: 0 auto;
}

</style>
