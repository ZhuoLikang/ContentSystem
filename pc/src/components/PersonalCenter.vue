<template>
  <div class="personal-center">
    <!-- 左侧个人信息 -->
    <div class="personal-center-left">
      <div class="personal-center-avatar">J</div>
      <div class="personal-center-name">{{ userStore.userInfo.name }}</div>
      <div class="personal-center-username">@{{ userStore.userInfo.username }}</div>
      
      <!-- 菜单项 -->
      <div 
        v-for="item in menuItems" 
        :key="item.id"
        :class="['menu-item', { 'active': activeMenu === item.id }]"
        @click="debounceHandleMenuClick(item.id)"
      >
        
        <span class="menu-text">{{ item.text }}</span>
        
      </div>
    </div>
    
    <!-- 右侧内容区域 -->
    <div class="personal-center-right" v-loading="isLoading">
      <!-- 编辑信息表单 -->
      <div v-if="activeMenu === 'edit'" class="edit-section">
        <div class="section-header">
          <div class="section-title">个人信息</div>
          
        </div>
        
        <div class="edit-form">
          <div class="form-group">
            <label class="form-label">头像</label>
            <div class="avatar-upload">
              <div class="avatar-preview">
                <div class="avatar-image" :style="{ backgroundColor: avatarColor }">
                  {{ userInfo.name.charAt(0) }}
                </div>
              </div>
              <div class="avatar-actions">
                <button class="action-btn" @click="debounceChangeAvatar">更换头像</button>
                <button class="action-btn secondary" @click="debounceRandomAvatarColor">随机颜色</button>
              </div>
            </div>
          </div>
          
          <div class="form-group">
            <label class="form-label">用户名</label>
              <div class="username">{{ userStore.userInfo.username }}</div>
          </div>
                          
          <div class="form-group">
            <label class="form-label">联系方式</label>
            <div class="username">{{ userStore.userInfo.email }}</div>
          </div>
          
        </div>
      </div>   
      
      <!-- 我的内容 -->
      <div v-if="activeMenu === 'content'" class="content-section">
        <div class="horizontal-project-manager">
          <!-- 顶栏 -->
          <div class="top-bar">
            <el-button 
              v-if="currentParentId !== null" 
              :icon="ArrowLeft" 
              circle 
              @click="debounceGoBackForMyItems"
              class="back-btn"
            />
            <div class="title-area">
              <span class="root-title">{{ currentRootTitle }}</span>
            </div>
          </div>
        
          <!-- 中间内容容器：可滑动项目列表 -->
          <div class="content-container" ref="contentContainer">
            <div class="tab1s">
              <div class="tab1-container">
                <div 
                  v-for="tab in childrenTabs" 
                  :key="tab.key"
                  :class="['tab2', { active: activeChildrenTab === tab.key }]"
                  @click="debounceShowItems(tab)"
                >
                  {{ tab.label }}
                </div> 
              </div>
            </div>
            <div v-if="activeChildrenTab==='articles'" class="items-wrapper">
              <div class="items-box">
                <ProjectItem
                  v-for="item in myArticles"
                  :key="item.id"
                  :item="item"
                  @delete="debounceHandleDeleteMyItem"
                  @edit="debounceHandleEditMyItem"
                  @rename="debounceHandleRenameMyItem"
                  @click="debounceBrowseArticle(item)"
                  @save-rename="debounceHandleSaveRename"
                />
              </div>
              <div class="pagination">
                 <el-pagination
                   v-model:current-page="currentMyArticlePage"
                   v-model:page-size="pageSize"                   
                   :total="myArticleTotal"
                   layout="total,prev, pager, next, jumper"                   
                   @current-change="debounceHandleMyArticleCurrentChange"
                 />
               </div>              
            </div>
            <div v-if="activeChildrenTab==='columns'" class="items-wrapper">
              <div class="items-box">
                <ProjectItem
                  v-for="item in myColumns"
                  :key="item.id"
                  :item="item"
                  @delete="debounceHandleDeleteMyItem"
                  @edit="debounceHandleEditMyItem"
                  @rename="debounceHandleRenameMyItem"
                  @click="debounceLoadChildrenItems"
                  @save-rename="debounceHandleSaveRename"
                />
              </div>
              <div class="pagination">
                 <el-pagination
                   v-model:current-page="currentMyColumnPage"
                   v-model:page-size="pageSize"                   
                   :total="myColumnTotal"
                   layout="total,prev, pager, next, jumper"                   
                   @current-change="debounceHandleMyColumnCurrentChange"
                 />
               </div>               
            </div>            
          </div>
        
          <!-- 底部横版操作栏（表单） -->
          <!-- <div class="action-bar">
            <el-select
              v-model="formData.type"
              placeholder="类型"
              class="action-select"
            >
              <el-option label="文章" value="article" />
              <el-option label="专栏" value="column" />
            </el-select>
            <el-input
              v-model="formData.name"
              placeholder="请输入名称"
              class="action-input"
            />
            <el-input
              v-model="formData.description"
              placeholder="描述"
              class="action-input"
            />
            <el-button type="primary" @click="handleCreate" class="create-btn">
              新建
            </el-button>
          </div> -->
        </div>
      </div>
      <!-- 我的看法 -->
      <div v-if="activeMenu === 'view'" class="my-view">
        <div class="list-container">
          <div class="view-items-box">
          <div 
            v-for="item in views" 
            :key="item.id" 
            class="list-item"
          >
            <div class="item-main" @click="debounceHandleViewClick(item)">
              <div class="item-content">
                <div 
                  class="item-description"
                  :class="{ 'expanded': expandedItems.has(item.id) }"
                >
                  {{ item.attitude }}
                </div>
                <el-button 
                  v-if="item?.attitude?.length > 100"
                  class="expand-btn"
                  type="primary" 
                  link 
                  @click.stop="debounceToggleExpand(item.id)"
                >
                  {{ expandedItems.has(item.id) ? '收起' : '展开' }}
                </el-button>
              </div>

              <div class="item-stats">
                <div class="likes">
                  <el-icon><Star /></el-icon>
                  <span>{{ item.likes }}</span>
                </div>
                <div class="comments">
                  <el-icon><ChatDotRound /></el-icon>
                  <span>{{ item.comments }}</span>
                </div>
                <div class="views">
                  <el-icon><View /></el-icon>
                  <span>{{ item.views }}</span>
                </div>
              </div>
            </div>

            <div class="item-actions" @click.stop>
              <el-button 
                type="primary" 
                :icon="Edit" 
                circle 
                size="small"
                @click="debounceHandleEdit(item)"
              />
              <el-button 
                type="danger" 
                :icon="Delete" 
                circle 
                size="small"
                @click="debounceHandleDelete(item)"
              />
            </div>
          </div>
          </div>
          <div class="pagination">
             <el-pagination
               v-model:current-page="currentViewPage"
               v-model:page-size="pageSize"               
               :total="viewsTotal"
               layout="total,prev, pager, next, jumper"               
               @current-change="debounceHandleViewCurrentChange"
             />
           </div>           
        </div>
      </div>       

    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted,reactive } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useAuthStore } from '@/store/auth'
import { articleNetworkApi } from '@/api/article'
import { columnNetworkApi } from '@/api/column'
import { ArrowLeft } from '@element-plus/icons-vue'
import { Star, ChatDotRound, View, Edit, Delete } from '@element-plus/icons-vue'
import ProjectItem from './ProjectItem.vue'
import ProjectItemReadOnly from './ProjectItemReadOnly.vue'
import { viewNetworkApi } from '@/api/view'
import { userNetworkApi } from '@/api/user'

// 防抖函数
import { debounce } from 'lodash-es'

const childrenTabs = [
  { key: 'columns', label: 'column' },
  { key: 'articles', label: 'article' }
]
const currentRootTitle = ref('')
const currentParentId = ref(null)
const activeChildrenTab = ref('')
const currentViewPage = ref(1)
const currentMyColumnPage = ref(1)
const currentMyArticlePage = ref(1)
const pageSize = ref(10)
const viewsTotal = ref(0)
const myArticleTotal = ref(0)
const myColumnTotal = ref(0)
const userStore = useAuthStore()

// Loading 状态
const isLoading = ref(false)

const stack = []
const userInfo = ref({
  name: '张三',
  username: 'zhangsan',
  bio: '前端开发者，热爱技术分享',
  tags: ['前端', 'Vue', 'JavaScript', '技术分享'],
  contact: 'zhangsan@example.com'
})

const activeMenu = ref('content')

const menuItems = ref([
  { id: 'content', text: '我的内容', icon: '', badge: '12' },
  { id: 'view', text: '我的看法', icon: '', badge: '12' },
  { id: 'edit', text: '个人信息', icon: '', badge: '' }
])

const avatarColor = ref('#667eea')

const newTag = ref('')

const activeContentTab = ref('articles')
const contentTabs = ref([
  { id: 'articles', label: '文章', count: 8 },
  { id: 'columns', label: '专栏', count: 4 }
])

// 原始函数 - 显示项目
const showItems = (tab)=>{
  activeChildrenTab.value = tab.key
  if(tab.key == 'articles'){
    showChildrenAritcles()
  }else{
    showChildrenColumns()
  }
}

// 防抖显示项目
const debounceShowItems = debounce(showItems, 300, {
  leading: true,
  trailing: false
})

const showDateGroup = ref(true)

const myArticles = ref([
  {
    id: 1,
    title: 'Vue 3 Composition API 详解',
    excerpt: '深入讲解Vue3组合式API的使用技巧和最佳实践',
    views: 1245,
    likes: 89,
    comments: 24,
    status: 'published',
    createTime: '2024-01-15T10:30:00'
  },
  {
    id: 2,
    title: 'TypeScript 高级类型编程',
    excerpt: '掌握TypeScript高级类型操作，提升代码质量',
    views: 856,
    likes: 67,
    comments: 18,
    status: 'draft',
    createTime: '2024-01-14T15:20:00'
  },
  {
    id: 3,
    title: '前端性能优化实战',
    excerpt: '从理论到实践，全方位优化前端应用性能',
    views: 1567,
    likes: 112,
    comments: 42,
    status: 'published',
    createTime: '2024-01-12T09:45:00'
  }
])

const myColumns = ref([
  {
    id: 1,
    title: '前端开发指南',
    description: '分享前端开发技术和经验',
    articleCount: 12,
    followers: 345,
    articles: [
      { id: 101, title: 'CSS Grid布局详解', views: 567, date: '2024-01-14' },
      { id: 102, title: 'JavaScript异步编程', views: 432, date: '2024-01-13' },
      { id: 103, title: 'Vue3响应式原理', views: 678, date: '2024-01-12' }
    ]
  },
  {
    id: 2,
    title: '驾校一点通',
    description: '驾照考试技巧和经验分享',
    articleCount: 8,
    followers: 128,
    articles: [
      { id: 201, title: '科目一：交通标志速记', views: 234, date: '2024-01-15' },
      { id: 202, title: '科目二：倒车入库技巧', views: 189, date: '2024-01-14' },
      { id: 203, title: '科目三：路考注意事项', views: 156, date: '2024-01-13' },
      { id: 204, title: '科目四：安全文明驾驶', views: 145, date: '2024-01-12' }
    ]
  },
  {
    id: 3,
    title: '技术面试宝典',
    description: '互联网公司技术面试经验分享',
    articleCount: 6,
    followers: 256,
    articles: [
      { id: 301, title: '算法题解题思路', views: 345, date: '2024-01-13' },
      { id: 302, title: '系统设计面试', views: 278, date: '2024-01-12' }
    ]
  }
])
for(let i=0;i++;i<myColumns.value.length){
  for(let j=0;j++;j<myArticles.value.length){
    if(myArticles.value[j].columnId==myColumns.value[i].id){
      myColumns[i].value.articles.push(myArticles.value[j])
    }
  }
}

// 原始函数 - 浏览文章
const browseArticle = (item)=>{
  window.open(`http://localhost:5173/browsedetail/${item.id}`)
}

// 防抖浏览文章
const debounceBrowseArticle = debounce(browseArticle, 300, {
  leading: true,
  trailing: false
})

// 原始函数 - 菜单点击
const handleMenuClick = (menuId) => {
  activeMenu.value = menuId
  if(menuId==='content'){
      fetchMyArticles()
      fecthMyColumns()
  }
  if(menuId==='view'){
      loadMyViews()
  }
}

// 防抖菜单点击
const debounceHandleMenuClick = debounce(handleMenuClick, 300, {
  leading: true,
  trailing: false
})

// 原始函数 - 更换头像
const changeAvatar = () => {
  ElMessage.info('头像上传功能待实现')
}

// 防抖更换头像
const debounceChangeAvatar = debounce(changeAvatar, 300, {
  leading: true,
  trailing: false
})

// 原始函数 - 随机头像颜色
const randomAvatarColor = () => {
  const colors = ['#667eea', '#764ba2', '#f093fb', '#4facfe', '#00f2fe', '#43e97b', '#38f9d7', '#fa709a']
  avatarColor.value = colors[Math.floor(Math.random() * colors.length)]
}

// 防抖随机头像颜色
const debounceRandomAvatarColor = debounce(randomAvatarColor, 300, {
  leading: true,
  trailing: false
})

const getStatusText = (status) => {
  const statusMap = {
    'published': '已发布',
    'draft': '草稿',
    'review': '审核中',
    'rejected': '已拒绝'
  }
  return statusMap[status] || status
}

const editArticle = (id) => {
  ElMessage.info(`编辑文章 ${id}`)
}

const deleteArticle = (id) => {
  ElMessageBox.confirm('确定要删除这篇文章吗？', '删除确认', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    myArticles.value = myArticles.value.filter(article => article.id !== id)
    ElMessage.success('文章删除成功')
  })
}

const deleteColumn = (id) => {
  ElMessageBox.confirm('确定要删除这个专栏吗？', '删除确认', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    myColumns.value = myColumns.value.filter(column => column.id !== id)
    ElMessage.success('专栏删除成功')
  })
}

const formatDate = (dateString) => {
  const date = new Date(dateString)
  const now = new Date()
  const diffTime = Math.abs(now - date)
  const diffDays = Math.floor(diffTime / (1000 * 60 * 60 * 24))
  
  if (diffDays === 0) {
    return '今天'
  } else if (diffDays === 1) {
    return '昨天'
  } else if (diffDays < 7) {
    return `${diffDays}天前`
  } else {
    return date.toLocaleDateString('zh-CN', {
      month: '2-digit',
      day: '2-digit'
    })
  }
}

const hasNextAritcles = ref(false)

// 原始函数 - 获取我的文章
const fetchMyArticles = async() =>{
  isLoading.value = true
  try{
    let data={
      userId: userStore.userInfo.id,
      page: 0
    }
    const response = await articleNetworkApi.getMyArticles(data)
    myArticles.value = response.data.records
    myArticleTotal.value = response.data.total
    console.log('const response = articleNetworkApi.getMyArticles(data)')
    console.log(response)
  }catch{
    ElMessage.warning('获取my articles失败')
  } finally {
    isLoading.value = false
  }
}

// 防抖获取我的文章
const debounceFetchMyArticles = debounce(fetchMyArticles, 300, {
  leading: true,
  trailing: false
})

let currentArticlePage=0
const loadMoreArticles = ()=>{
  try{
    let data={
      userId: userStore.userInfo.id,
      page: currentArticlePage
    }
    const response = articleNetworkApi.getMyArticles(data)
    myArticles.value.push(...response.data.getRecords())
    hasNextAritcles.value = hasNextPage(response.data.data.pages,currentArticlePage)
  }catch{

  }
}

const hasNextColumns = ref(false)
let currentColumnPage=0

// 原始函数 - 获取我的专栏
const fecthMyColumns = async()=>{
  isLoading.value = true
  try{
    let data={
      userId: userStore.userInfo.id,
      page: currentColumnPage
    }    
    const response = await columnNetworkApi.getMyColumnsByUserId(data)
    myColumns.value = response.data.records
    myColumnTotal.value = response.data.total
    console.log('const response = columnNetworkApi.getMyColumnsByUserId(data)')
    console.log(response)
  }catch{
    ElMessage.warning('获取my columns失败')
  } finally {
    isLoading.value = false
  }
}

// 防抖获取我的专栏
const debounceFecthMyColumns = debounce(fecthMyColumns, 300, {
  leading: true,
  trailing: false
})

const loadMoreColumns = ()=>{
  currentColumnPage++
  try{
    let data={
      userId: userStore.userInfo.id,
      page: currentColumnPage
    }    
    const response = columnNetworkApi.getMyColumnsByUserId(data)
    myColumns.value.push(...response.data.getRecords())
    hasNextColumns.value = hasNextPage(response.data.data.pages,currentColumnPage)
  }catch{
    ElMessage.warning('获取my columns失败')
  }  
}

let hasNextChildrenAritcles = ref(false)
let currentChildrenAritclePages = 0

// 原始函数 - 显示子文章
const showChildrenAritcles = ()=>{
    isLoading.value = true
    if(!currentParentId.value){
      fetchMyArticles()
      return
    }
    try{
      let data = {
        columnId:currentParentId.value,
        page: 0
      }
      const response = columnNetworkApi.getChildrenArticles(data)
      myArticles.value = response.data.records
      myArticleTotal.value = response.data.total
      
    }catch{

    } finally {
      isLoading.value = false
    }
}

// 防抖显示子文章
const debounceShowChildrenAritcles = debounce(showChildrenAritcles, 300, {
  leading: true,
  trailing: false
})

const showMoreChildrenAritcles = ()=>{
    if(!currentParentId.value){
      loadMoreArticles()
    }
    currentChildrenAritclePages++
    try{
      let data = {
        columnId:currentParentId.value,
        page: currentChildrenAritclePages
      }
      const response = columnNetworkApi.getChildrenArticles(data)
      myAritcleItems.value.push(...response.data.data.records)
      hasNextChildrenAritcles.value = hasNextPage(response.data.data.pages,currentChildrenAritclePages)
    }catch{

    }
}

let hasNextChildrenColumns = ref(false)
let currentChildrenAritcleColumns = 0

// 原始函数 - 显示子专栏
const showChildrenColumns = ()=>{
    isLoading.value = true
    if(!currentParentId.value){
      fecthMyColumns()
      return 
    }
    try{
      let data = {
        columnId:currentParentId.value,
        page: 0
      }
      const response = columnNetworkApi.getChildrenColumns(data)
      myColumns.value = response.data.records
      myColumnTotal.value = response.data.total
    }catch{

    } finally {
      isLoading.value = false
    }
}

// 防抖显示子专栏
const debounceShowChildrenColumns = debounce(showChildrenColumns, 300, {
  leading: true,
  trailing: false
})

const showMoreChildrenColumns = ()=>{
    if(!currentParentId.value){
      loadMoreColumns()
      return 
    }  
    currentChildrenAritcleColumns++

    try{
      let data = {
        columnId:currentParentId.value,
        page: currentChildrenAritcleColumns
      }
      const response = columnNetworkApi.getChildrenColumns(data)
      myColumnItems.value.push(...response.data.data.records)
      hasNextChildrenAritcles.value = hasNextPage(response.data.data.pages,currentChildrenAritcleColumns)
    }catch{

    }    
}

let hasNextViewPages = ref(false)
let currentViewPages = 0

// 原始函数 - 加载我的看法
const loadMyViews = async()=>{
    isLoading.value = true
    try{
      let data = {
        userId:userStore.userInfo.id,
        page: 0
      }
      const response = await viewNetworkApi.getMyView(data)
      console.log('const response = await viewNetworkApi.getMyView(data)')
      console.log(response)
      views.value = response.data.records
      viewsTotal.value = response.data.total
    }catch{

    } finally {
      isLoading.value = false
    }
}

// 防抖加载我的看法
const debounceLoadMyViews = debounce(loadMyViews, 300, {
  leading: true,
  trailing: false
})

const loadMoreViews = ()=>{
  currentViewPages++
    try{
      let data = {
        userId:userStore.userInfo.userId,
        page: currentViewPages
      }
      const response = viewNetworkApi.getMyView(data)
      myViewItems.value.push(...response.data.data.records)
      hasNextViewPages.value = hasNextPage(response.data.data.pages,currentViewPages)
    }catch{

    }  
}
const hasNextPage = (pages,currentPage)=>{
  return (pages-currentPage)>0
}

// 底部表单数据
const formData = reactive({
  type: 'article',
  title: '',
  description: '',
})

// 生成简单ID
const generateId = () => Date.now() + '-' + Math.random().toString(36).substr(2, 6)

// 创建新项目
const handleCreate = () => {
  if (!formData.title.trim()) {
    ElMessage.warning('请填写名称')
    return
  }
  const newItem = {
    id: generateId(),
    title: formData.title.trim(),
    description: formData.description.trim(),
    type: formData.type,
    parentId: currentParentId.value,
  }

  ElMessage.success('创建成功')
}

// 原始函数 - 删除我的项目
const handleDeleteMyItem = async (item) => {
  if (item.isRoot) {
    ElMessage.warning('根节点不可删除')
    return
  }
  try {
    await ElMessageBox.confirm(`确定删除"${item.title}"吗？如果是专栏，其下所有子项也将被删除。`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
    })
    ElMessage.success('删除成功')
  } catch {
    // 取消删除
  }
}

// 防抖删除我的项目
const debounceHandleDeleteMyItem = debounce(handleDeleteMyItem, 300, {
  leading: true,
  trailing: false
})

const handleRenameMyItem = (item) => {
  // 子组件会进入编辑模式，我们不需要额外动作
}

// 防抖重命名
const debounceHandleRenameMyItem = debounce(handleRenameMyItem, 300, {
  leading: true,
  trailing: false
})

// 原始函数 - 保存重命名
const handleSaveRename = ({ id, newName }) => {
  const target = allItems.value.find(item => item.id === id)
  if (target) {
    target.title = newName
    ElMessage.success('重命名成功')
  }
}

// 防抖保存重命名
const debounceHandleSaveRename = debounce(handleSaveRename, 300, {
  leading: true,
  trailing: false
})

const handleEditMyItem=()=>{
  
}

// 防抖编辑
const debounceHandleEditMyItem = debounce(handleEditMyItem, 300, {
  leading: true,
  trailing: false
})

// 原始函数 - 返回上级
const goBackForMyItems = () => {
  stack.pop()
  if(stack.length==0){
    currentRootTitle.value = ''
    currentParentId.value = null
    myArticles.value = []
    myColumns.value = []
  }else{
    let item = stack[stack.length-1]
    currentRootTitle.value = item.title
    currentParentId.value = item.id
    myArticles.value = []
    myColumns.value = []    
  }
}

// 防抖返回上级
const debounceGoBackForMyItems = debounce(goBackForMyItems, 300, {
  leading: true,
  trailing: false
})

// 原始函数 - 加载子项目
const loadChildrenItems = async(item)=>{
  currentParentId.value = item.id
  stack.push(item)
  currentRootTitle.value = item.title
  myArticles.value = []
  myColumns.value = []    
  console.log(item)  
}

// 防抖加载子项目
const debounceLoadChildrenItems = debounce(loadChildrenItems, 300, {
  leading: true,
  trailing: false
})

// 初始化
onMounted(() => {
  fetchMyArticles()
  fecthMyColumns()
})

// 模拟数据
const views = ref([
  {
    id: 1,
    title: 'Vue3 组合式API最佳实践',
    attitude: 'Vue3的组合式API提供了更好的代码组织和复用能力。本文将详细介绍如何使用组合式API构建大型应用，包括响应式数据的处理、生命周期钩子的使用、自定义组合函数的创建等。同时还会分享一些高级技巧和常见问题的解决方案，帮助开发者充分发挥Vue3的潜力。',
    likes: 1234,
    comments: 89,
    views: 4567
  },
  {
    id: 2,
    title: 'Element Plus 组件库深度解析',
    attitude: 'Element Plus是Vue3生态中最受欢迎的UI组件库之一。本文将从组件设计理念、核心组件用法、主题定制、性能优化等维度进行深入解析，帮助开发者更高效地使用Element Plus构建美观的企业级应用。',
    likes: 892,
    comments: 45,
    views: 3456
  },
  {
    id: 3,
    title: '前端工程化实践指南',
    attitude: '现代前端开发离不开工程化工具的支持。本文涵盖了Webpack、Vite、Rollup等构建工具的选择与配置，以及代码规范、Git工作流、CI/CD、性能监控等工程化最佳实践，适合正在搭建或优化前端基础设施的团队参考。',
    likes: 567,
    comments: 32,
    views: 2345
  },
  {
    id: 4,
    title: 'TypeScript 类型体操进阶',
    attitude: 'TypeScript的类型系统非常强大，掌握高级类型技巧可以让代码更加健壮。本文将介绍条件类型、映射类型、模板字面量类型等高级特性，并通过实际案例展示如何构建类型安全的工具函数和组件。',
    likes: 2345,
    comments: 123,
    views: 7890
  },
  {
    id: 5,
    title: 'Pinia 状态管理实战',
    attitude: 'Pinia已成为Vue官方推荐的状态管理方案。本文将通过一个完整的电商项目案例，展示如何使用Pinia管理用户状态、购物车、订单等复杂数据，并涵盖持久化插件、中间件、测试等进阶内容。',
    likes: 678,
    comments: 56,
    views: 4567
  }
])

// 控制展开/收起的状态
const expandedItems = ref(new Set())

// 原始函数 - 切换展开/收起
const toggleExpand = (id) => {
  if (expandedItems.value.has(id)) {
    expandedItems.value.delete(id)
  } else {
    expandedItems.value.add(id)
  }
}

// 防抖切换展开/收起
const debounceToggleExpand = debounce(toggleExpand, 300, {
  leading: true,
  trailing: false
})

// 原始函数 - 处理列表项点击
const handleViewClick = (item) => {
  console.log('点击了列表项:', item.title)
  ElMessage.info(`跳转到详情页：${item.title}`)
}

// 防抖处理列表项点击
const debounceHandleViewClick = debounce(handleViewClick, 300, {
  leading: true,
  trailing: false
})

// 原始函数 - 处理编辑
const handleEdit = (item) => {
  window.open(`http://localhost:5174/editmyview/${item.id}`)
}

// 防抖处理编辑
const debounceHandleEdit = debounce(handleEdit, 300, {
  leading: true,
  trailing: false
})

// 原始函数 - 处理删除
const handleDelete = (item) => {
  ElMessageBox.confirm(
    `确定要删除"${item.title}"吗？`,
    '删除确认',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
    }
  )
    .then(() => {
      const index = views.value.findIndex(i => i.id === item.id)
      if (index !== -1) {
        views.value.splice(index, 1)
        ElMessage.success('删除成功')
      }
    })
    .catch(() => {})
}

// 防抖处理删除
const debounceHandleDelete = debounce(handleDelete, 300, {
  leading: true,
  trailing: false
})

// 原始函数 - 处理看法分页变化
const handleViewCurrentChange = async(val) => {
  console.log(`当前页: ${val}`)
  currentViewPage.value = val
  isLoading.value = true
  try{
    let data = {
      userId:userStore.userInfo.id,
      page: currentViewPage.value
    }
    const response = await viewNetworkApi.getMyView(data)
    views.value = response.data.records
    viewsTotal.value = response.data.total
  }catch{
  } finally {
    isLoading.value = false
  }    
}

// 防抖处理看法分页变化
const debounceHandleViewCurrentChange = debounce(handleViewCurrentChange, 300, {
  leading: true,
  trailing: false
})

// 原始函数 - 处理我的专栏分页变化
const handleMyColumnCurrentChange = async(val) => {
  console.log(`当前页: ${val}`)
  currentMyColumnPage.value = val
  isLoading.value = true
  if(!currentParentId.value){
    try{
      let data={
        userId: userStore.userInfo.id,
        page: val
      }    
      const response = await columnNetworkApi.getMyColumnsByUserId(data)
      myColumns.value = response.data.records
      myColumnTotal.value = response.data.total
      console.log('const response = columnNetworkApi.getMyColumnsByUserId(data)')
      console.log(response)
    }catch{
      ElMessage.warning('获取my columns失败')
    } finally {
      isLoading.value = false
    }
  }else{
    try{
      let data = {
        columnId:currentParentId.value,
        page: val
      }
      const response = await columnNetworkApi.getChildrenColumns(data)
      myColumns.value = response.data.records
      myColumnTotal.value = response.data.total
    }catch{

    } finally {
      isLoading.value = false
    }
  }
}

// 防抖处理我的专栏分页变化
const debounceHandleMyColumnCurrentChange = debounce(handleMyColumnCurrentChange, 300, {
  leading: true,
  trailing: false
})

// 原始函数 - 处理我的文章分页变化
const handleMyArticleCurrentChange = async(val) => {
  console.log(`当前页: ${val}`)
  currentMyArticlePage.value = val
  isLoading.value = true
  if(!currentParentId.value){
    try{
      let data={
        userId: userStore.userInfo.id,
        page: val
      }
      const response = await articleNetworkApi.getMyArticles(data)
      myArticles.value=response.data.records
      myArticleTotal.value = response.data.total
    }catch{

    } finally {
      isLoading.value = false
    }
  }else{
    try{
      let data = {
        columnId:currentParentId.value,
        page: val
      }
      const response = await columnNetworkApi.getChildrenArticles(data)
      myAritcles.value=response.data.records
      myArticleTotal.value = response.data.total
    }catch{

    } finally {
      isLoading.value = false
    }
  }
}

// 防抖处理我的文章分页变化
const debounceHandleMyArticleCurrentChange = debounce(handleMyArticleCurrentChange, 300, {
  leading: true,
  trailing: false
})

</script>

<style scoped>
.personal-center {
  display: flex;
  margin: auto;
  margin-top: 5vh;
  height: 80vh;
  width: 80%;
  max-width: 1200px;
  background: linear-gradient(135deg, #f5f7fa 0%, #c3cfe2 100%);
  overflow: hidden;
  border: palegreen 1px solid;
}

/* 左侧菜单 */
.personal-center-left {
  width: 280px;
  padding: 40px 20px;
  background: #f8f9fa;
  display: flex;
  flex-direction: column;
  align-items: center;
}

.personal-center-avatar {
  width: 100px;
  height: 100px;
  border-radius: 50%;
  background: v-bind(avatarColor);
  margin-bottom: 20px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-size: 40px;
  font-weight: bold;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.2);
  border: 4px solid rgba(255, 255, 255, 0.2);
}

.personal-center-name {
  font-size: 22px;
  font-weight: bold;
  color: #666666;
  margin-bottom: 5px;
  text-align: center;
}

.personal-center-username {
  color: #666666;
  font-size: 14px;
  margin-bottom: 30px;
  text-align: center;
}

.menu-item {
  width: 100%;
  padding: 14px 20px;
  margin: 8px 0;
  display: flex;
  align-items: center;
  background: rgba(255, 255, 255, 0.1);
  border: none;
  border-radius: 12px;
  cursor: pointer;
  color: #666;
  font-size: 16px;
  font-weight: 500;
  transition: all 0.3s ease;
  position: relative;
}

.menu-item:hover {
  background: rgba(255, 255, 255, 0.15);
  transform: translateX(5px);
}

.menu-item.active {
  background: rgb(249, 246, 246);
  color: #666;
}

.menu-icon {
  font-size: 18px;
  margin-right: 12px;
}

.menu-text {
  flex: 1;
  text-align: center;
}

.menu-badge {
  background: rgba(231, 76, 60, 0.9);
  color: white;
  font-size: 12px;
  padding: 2px 8px;
  border-radius: 10px;
  min-width: 24px;
  text-align: center;
}

/* 右侧内容区域 */
.personal-center-right {
  flex: 1;
  padding: 30px;
  padding-top: 0px;
  background: white;
  overflow-y: auto;
  overflow: hidden;
}

/* 公共样式 */
.section-header {
  margin-top: 20px;
  margin-bottom: 30px;
  padding-bottom: 15px;
  border-bottom: 2px solid #f0f2f5;
}

.section-title {
  margin: 0 0 8px 0;
  font-size: 24px;
  font-weight: 700;
  color: #1a1a1a;
}

.section-subtitle {
  color: #666;
  font-size: 14px;
}

.tab-nav {
  position: relative;
  display: flex;
  gap: 18px;
  justify-content: center;
  margin-bottom: 25px;
  padding-bottom: 15px;
  border-bottom: 1px solid #e8e8e8;
}

.tab-btn {
  padding: 8px 20px;
  background: #f5f5f5;
  border: none;
  border-radius: 20px;
  cursor: pointer;
  font-size: 14px;
  color: #666;
  transition: all 0.3s ease;
}

.tab-btn:hover {
  background: #e8e8e8;
  color: #333;
}

.tab-btn.active {
  background: rgb(198, 197, 197);
  color: white;
  box-shadow: 0 2px 8px rgba(102, 126, 234, 0.3);
}

/* 编辑信息表单 */
.edit-form {
  max-width: 600px;
}

.form-group {
  margin-bottom: 24px;
}
.username{
  color: grey;
}
.form-label {
  display: block;
  margin-bottom: 8px;
  font-weight: 500;
  color: #333;
}

.form-input,
.form-textarea {
  width: 100%;
  padding: 12px 16px;
  border: 2px solid #e8e8e8;
  border-radius: 8px;
  font-size: 14px;
  transition: all 0.3s ease;
  box-sizing: border-box;
}

.form-input:focus,
.form-textarea:focus {
  outline: none;
  border-color: #667eea;
  box-shadow: 0 0 0 3px rgba(102, 126, 234, 0.1);
}

.avatar-upload {
  display: flex;
  align-items: center;
  gap: 20px;
}

.avatar-preview .avatar-image {
  width: 80px;
  height: 80px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-size: 32px;
  font-weight: bold;
}

.avatar-actions {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.tags-input {
  border: 2px solid #e8e8e8;
  border-radius: 8px;
  padding: 12px;
}

.tags-list {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-bottom: 12px;
}

.tag-item {
  background: rgb(198, 197, 197);
  color: white;
  padding: 6px 12px;
  border-radius: 16px;
  font-size: 13px;
  display: flex;
  align-items: center;
  gap: 6px;
}

.tag-remove {
  cursor: pointer;
  font-size: 16px;
  line-height: 1;
  opacity: 0.8;
}

.tag-remove:hover {
  opacity: 1;
}

.tag-input {
  width: 100%;
  border: none;
  outline: none;
  font-size: 14px;
  padding: 8px;
}

.form-actions {
  display: flex;
  gap: 12px;
  margin-top: 30px;
}
.form-actions .button-container{
  margin: 0 auto;
}

.btn-secondary {
  background: #f5f5f5;
  color: #666;
}

.btn-secondary:hover {
  background: #e8e8e8;
}

/* 内容列表 */
.content-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
  height: 55vh;
  overflow-y: auto;
}

.content-item {
  background: #fff;
  border: 1px solid #e8e8e8;
  border-radius: 12px;
  padding: 20px;
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  transition: all 0.3s ease;
  cursor: pointer;
  margin-top: 5px;
}

.content-item:hover {
  border-color: #667eea;
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.1);
  transform: translateY(-2px);
}

.content-main {
  flex: 1;
}

.content-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 10px;
}

.content-title {
  margin: 0;
  font-size: 16px;
  font-weight: 600;
  color: #333;
}

.content-source {
  color: #666;
  font-size: 13px;
}

.content-excerpt {
  color: #666;
  font-size: 14px;
  margin-bottom: 12px;
  line-height: 1.5;
}

.content-meta {
  display: flex;
  gap: 16px;
  font-size: 12px;
  color: #999;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 4px;
}

.status-badge {
  font-size: 12px;
  padding: 4px 8px;
  border-radius: 4px;
  font-weight: 500;
}

.status-published {
  background: #e8f5e8;
  color: #52c41a;
}

.status-draft {
  background: #fff7e6;
  color: #fa8c16;
}

.status-review {
  background: #e6f7ff;
  color: #1890ff;
}

.content-actions {
  display: flex;
  gap: 8px;
}

.action-btn {
  padding: 8px 16px;
  border: 1px solid #d9d9d9;
  border-radius: 6px;
  background: white;
  color: #666;
  font-size: 13px;
  cursor: pointer;
  transition: all 0.3s ease;
}

.action-btn:hover {
  border-color: #667eea;
  color: #667eea;
}

.action-btn.small {
  padding: 6px 12px;
  font-size: 12px;
}

.action-btn.delete:hover {
  border-color: #f56c6c;
  color: #f56c6c;
}

/* 专栏相关 */
.columns-section {
  margin-top: 20px;
}

.columns-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 20px;
  margin-bottom: 30px;
}

.column-card {
  background: white;
  border: 1px solid #e8e8e8;
  border-radius: 12px;
  padding: 20px;
  transition: all 0.3s ease;
}

.column-card:hover {
  border-color: #667eea;
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.1);
}

.column-card-header {
  display: flex;
  align-items: flex-start;
  gap: 15px;
  margin-bottom: 15px;
}

.column-avatar {
  width: 50px;
  height: 50px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-size: 20px;
  font-weight: bold;
  flex-shrink: 0;
}
.column-item{
  margin-top: 5px;
  border: 1px solid #e8e8e8;
  border-radius: 12px;
  padding: 10px;
}
.column-item:hover{
  border-color: #667eea;
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.1);
  transform: translateY(-2px);
}
.column-header{
  display: flex;
}

.column-info {
  padding-right: 10px;
  flex: 1;
}
.column-author{
  font-size: 14px;
  color: #999999;
}
.column-title {
  margin: 0 0 5px 0;
  font-size: 16px;
  font-weight: 600;
  color: #333;
}

.column-desc {
  color: #666;
  font-size: 13px;
  line-height: 1.4;
}

.column-stats {
  display: flex;
  gap: 15px;
  margin: 15px 0;
  font-size: 12px;
  color: #999;
}

.stat-item {
  display: flex;
  align-items: center;
  gap: 4px;
}

.column-articles {
  margin: 20px 0;
}

.articles-header {
  font-size: 14px;
  font-weight: 500;
  color: #333;
  margin-bottom: 10px;
  padding-bottom: 5px;
  border-bottom: 1px solid #f0f0f0;
}

.articles-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.article-item {
  padding: 8px;
  border-radius: 6px;
  cursor: pointer;
  transition: all 0.3s ease;
}

.article-item:hover {
  background: #f5f7fa;
}

.article-title {
  font-size: 13px;
  color: #333;
  margin-bottom: 4px;
}

.article-meta {
  display: flex;
  justify-content: space-between;
  font-size: 11px;
  color: #999;
}

.column-actions {
  display: flex;
  gap: 8px;
  height: 30px;
}

/* 历史记录 */
.history-actions {
  display: flex;
  gap: 10px;
  margin-bottom: 20px;
}

.history-group {
  margin-bottom: 25px;
  background: #f8f9fa;
  border-radius: 12px;
  overflow: hidden;
}

.group-header {
 background: rgb(249, 246, 246);
  color: #666;
  padding: 12px 20px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.group-date {
  font-weight: 600;
  font-size: 15px;
}

.group-count {
  font-size: 13px;
  opacity: 0.9;
}

.group-items {
  padding: 15px;
}

.history-item {
  display: flex;
  align-items: center;
  padding: 12px;
  background: white;
  border-radius: 8px;
  margin-bottom: 8px;
  cursor: pointer;
  transition: all 0.3s ease;
  border: 1px solid transparent;
}

.history-item:hover {
  border-color: #667eea;
  transform: translateX(5px);
}

.history-type {
  font-size: 20px;
  margin-right: 15px;
  flex-shrink: 0;
}

.history-content {
  flex: 1;
}

.history-title {
  font-size: 14px;
  font-weight: 500;
  color: #333;
  margin-bottom: 4px;
}

.history-info {
  display: flex;
  gap: 8px;
  font-size: 12px;
  color: #999;
}

.history-remove {
  width: 24px;
  height: 24px;
  border: none;
  background: #f5f5f5;
  border-radius: 50%;
  color: #999;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.3s ease;
  flex-shrink: 0;
}

.history-remove:hover {
  background: #f56c6c;
  color: white;
}

/* 空状态 */
.empty-state {
  text-align: center;
  padding: 60px 20px;
  color: #999;
}

.empty-icon {
  font-size: 48px;
  margin-bottom: 16px;
  opacity: 0.5;
}

.empty-text {
  font-size: 16px;
  margin: 0 0 8px 0;
}

.empty-subtext {
  font-size: 14px;
  margin: 0;
  opacity: 0.7;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .personal-center {
    flex-direction: column;
    height: auto;
    min-height: 100vh;
  }
  
  .personal-center-left {
    width: 100%;
    flex-direction: row;
    flex-wrap: wrap;
    padding: 20px;
  }
  
  .personal-center-avatar {
    width: 60px;
    height: 60px;
    font-size: 24px;
    margin-right: 15px;
    margin-bottom: 0;
  }
  
  .personal-center-name,
  .personal-center-username {
    text-align: left;
    margin-bottom: 0;
  }
  
  .menu-item {
    margin: 5px;
    flex: 1;
    min-width: 120px;
  }
  
  .personal-center-right {
    padding: 20px;
  }
  
  .columns-grid {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 480px) {
  .personal-center {
    width: 95%;
  }
  
  .tab-nav {
    flex-wrap: wrap;
  }
  
  .content-item {
    flex-direction: column;
    gap: 15px;
  }
  
  .content-actions {
    width: 100%;
    justify-content: flex-end;
  }
}

/* 文件夹 */
.horizontal-project-manager {
  display: flex;
  flex-direction: column;
  height: 75vh;
  background: #f5f7fa;
  overflow: hidden;
  width: 100%;
  margin: 0 auto;
  border: palegreen 1px solid;
}
.favourites-horizontal-project-manager {
  display: flex;
  flex-direction: column;
  height: 70vh;
  background: #f5f7fa;
  overflow: hidden;
  width: 100%;
  margin: 0 auto;
  border: palegreen 1px solid;
}
/* 顶栏 */
.top-bar {
  display: flex;
  align-items: center;
  padding: 12px 20px;
  background: white;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08);
  z-index: 10;
  position: relative;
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

/* 中间内容区域：可左右滑动 */
.content-container {
  flex: 1;
  overflow-x: auto;
  overflow-y: hidden;
  padding: 20px;
  white-space: nowrap;
}
.items-wrapper {
  gap: 20px;
  height: 100%;
  align-items: flex-start;
  white-space: normal;
}

/* 底部横版操作栏 */
.action-bar {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 16px 24px;
  background: white;
  border-top: 1px solid #e4e7ed;
  box-shadow: 0 -1px 4px rgba(0, 0, 0, 0.05);
}
.action-select {
  width: 120px;
}
.action-input {
  width: 30%;
}
.create-btn {
  width: 80px;
}
.favourite-back-btn{
  position: absolute;
  top: 50%;
  transform: translateY(-66%);
  left: 0;
}

/* 滚动条样式（可选） */
.content-container::-webkit-scrollbar {
  height: 8px;
}
.content-container::-webkit-scrollbar-track {
  background: #e4e7ed;
  border-radius: 4px;
}
.content-container::-webkit-scrollbar-thumb {
  background: #c0c4cc;
  border-radius: 4px;
}
.content-container::-webkit-scrollbar-thumb:hover {
  background: #909399;
}
.tab1s{
  width: 100%;
}
.tab1-container{
  width: 40%;
  display: flex;
      margin: 0 auto;
    justify-content: space-around;
}
.tab2 {
  padding: 10px;
  cursor: pointer;
  transition: all 0.3s;
  text-align: center;
  font-size: 16px;
  font-weight: 500;
  border-bottom: 1px solid #e4e7ed;
}

.tab2:last-child {
  border-bottom: none;
}

.tab2:hover {
  background: #e9ecef;
}

.tab2.active {
  background: #ecf5ff;
  color: #409eff;
}

.my-view {
  padding: 20px;
  background: #f5f7fa;
  min-height: 100vh;
}

.list-container {
  max-width: 1200px;
  margin: 0 auto;
}
.view-items-box{
    height: 70vh;
    overflow: auto;  
}

.list-item {
  background: white;
  border-radius: 12px;
  margin-bottom: 16px;
  padding: 20px;
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  transition: all 0.3s ease;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  
  &:hover {
    box-shadow: 0 4px 16px rgba(0, 0, 0, 0.1);
    transform: translateY(-2px);
  }
}

.item-main {
  flex: 1;
  cursor: pointer;
  margin-right: 20px;
}

.item-content {
  margin-bottom: 12px;
}

.item-title {
  font-size: 18px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 8px;
  line-height: 1.4;
}

.item-description {
  font-size: 14px;
  color: #606266;
  line-height: 1.6;
  
}

.expand-btn {
  margin-top: 8px;
  padding: 0;
  font-size: 13px;
}

.item-stats {
  display: flex;
  gap: 20px;
  
  .likes, .comments, .views {
    display: flex;
    align-items: center;
    gap: 4px;
    font-size: 13px;
    color: #909399;
    
    .el-icon {
      font-size: 16px;
    }
  }
}

.item-actions {
  display: flex;
  gap: 8px;
  flex-shrink: 0;
}

.load-more{
  width: 100%;

}
.load-more-button{
  height: 40px;
  width: 80px;
  text-align: center;
  background-color: grey;
  margin: 0 auto;
}

.items-box{
    height: 55vh;
    overflow: auto;
}
.pagination{
    display: flex;
    justify-content: center;
    margin: 0 auto;
}
</style>