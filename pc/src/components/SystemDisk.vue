<template>
  <div class="horizontal-project-manager" v-loading="isLoading">
    <!-- 顶栏 -->
    <div v-if="showTopBar" class="top-bar">
      <el-button 
        v-if="currentParentId !== null" 
        :icon="ArrowLeft" 
        circle 
        @click="debounceGoBack"
        class="back-btn"
      />
      <div class="title-area">
        <span  class="root-title">{{ currentRootTitle }}</span>
      </div>
    </div>

    <!-- 中间内容容器：可滑动项目列表 -->
    <div class="content-container" ref="contentContainer">
      <div class="tabs">
        <div class="tab-container">
          <div 
            v-for="tab in childrenTabs" 
            :key="tab.key"
            :class="['tab2', { active: currentTab === tab.key }]"
            @click="debounceShowChildrenItems(tab)"
          >
            {{ tab.label }}
          </div> 
        </div>
      </div>
      <div v-if="currentTab==='columns'" class="items-wrapper">
        <div class="items-box">
          <ProjectItem
            v-for="item in currentColumns"
            :key="item.id"
            :item="item"
            @delete="debounceHandleDeleteItem"
            @rename="debounceHandleRenameItem"
            @click="debounceHandleItemClick"
            @save-rename="debounceHandleSaveRename"
          />
        </div>
        <div v-if="currentColumns.length>0" class="pagination">
           <el-pagination
             v-model:current-page="currentColumnPage"
             v-model:page-size="pageSize"             
             :total="columnTotal"
             layout="total,prev, pager, next, jumper"
             @current-change="debounceHandleColumnCurrentChange"
           />
         </div>        
      </div>
      <div v-if="currentTab==='articles'" class="items-wrapper">
        <div class="items-box">
          <ProjectItem
            v-for="item in currentArticles"
            :key="item.id"
            :item="item"
            @delete="debounceHandleDeleteItem"
            @rename="debounceHandleRenameItem"
            @click="debounceHandleItemClick"
            @save-rename="debounceHandleSaveRename"
          />
        </div>
        <div v-if="currentArticles.length>0" class="pagination">
           <el-pagination
             v-model:current-page="currentArticlePage"
             v-model:page-size="pageSize"             
             :total="articleTotal"
             layout="total,prev, pager, next, jumper"
             @current-change="debounceHandleArticleCurrentChange"
           />
         </div>        
      </div>      
    </div>

  </div>
</template>

<script setup>
import { ref, reactive, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ArrowLeft } from '@element-plus/icons-vue'
import ProjectItem from './ProjectItem.vue'
import { articleNetworkApi } from '@/api/article'
import { columnNetworkApi } from '@/api/column'
import { useAuthStore } from '@/store/auth.js'

// 防抖函数
import { debounce } from 'lodash-es'

// Loading 状态
const isLoading = ref(false)

const showTopBar = ref(false)
const childrenTabs = [
  { key: 'columns', label: 'column' },
  { key: 'articles', label: 'article' }
]
const currentRootTitlePath = ref([])
const currentParentIdPath = ref([])
const currentColumns = ref([])
const currentArticles = ref([])
const activeChildrenTab = ref('')
const currentParentId = ref(null)
const currentColumnPage = ref(1)
const currentArticlePage = ref(1)
const pageSize = ref(12)
const articleTotal = ref(0)
const columnTotal = ref(0)
const currentRootTitle = ref('')
const userStore = useAuthStore()

// 原始函数 - 删除项目
const handleDeleteItem = async (item) => {
  if (item.isRoot) {
    ElMessage.warning('根节点不可删除')
    return
  }
  try {
    await ElMessageBox.confirm(`确定删除“${item.title}”吗？如果是专栏，其下所有子项也将被删除。`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
    })
    const deleteRecursive = (id) => {
      const children = systemItems.value.filter(i => i.parentId === id)
      children.forEach(child => {
        deleteRecursive(child.id)
      })
      const index = systemItems.value.findIndex(i => i.id === id)
      if (index !== -1) systemItems.value.splice(index, 1)
    }
    deleteRecursive(item.id)
    ElMessage.success('删除成功')
  } catch {
    // 取消删除
  }
}

// 防抖删除项目
const debounceHandleDeleteItem = debounce(handleDeleteItem, 300, {
  leading: true,
  trailing: false
})

// 原始函数 - 重命名
const handleRenameItem = (item) => {
  // 子组件会进入编辑模式，我们不需要额外动作
}

// 防重重命名
const debounceHandleRenameItem = debounce(handleRenameItem, 300, {
  leading: true,
  trailing: false
})

// 原始函数 - 显示子项
const showChildrenItems = async (tab)=>{
  currentTab.value = tab.key
  if(tab.key=='columns'){
    if(!currentParentId.value){
      fetchRootSystemColumns()
    }else{
      showChildrenColumns()
    }    
  }else{
    if(!currentParentId.value){
      fetchRootSystemArticles()
    }else{
      showChildrenAritcles()
    }
  }
}

// 防抖显示子项
const debounceShowChildrenItems = debounce(showChildrenItems, 300, {
  leading: true,
  trailing: false
})

// 原始函数 - 获取根系统文章
const fetchRootSystemArticles = async()=>{
  isLoading.value = true
  try{
    let data={
      userId: userStore.userInfo.id,
      page: 0
    }
    const response = await articleNetworkApi.getRootSystemArticles(data)
    currentArticles.value=response.data.records
    articleTotal.value = response.data.total
  }catch{
  } finally {
    isLoading.value = false
  }
}

// 防抖获取根系统文章
const debounceFetchRootSystemArticles = debounce(fetchRootSystemArticles, 300, {
  leading: true,
  trailing: false
})

// 原始函数 - 获取根系统专栏
const fetchRootSystemColumns = async()=>{
  isLoading.value = true
  try{
    let data={
      userId: userStore.userInfo.id,
      page: 0
    }    
    const response = await columnNetworkApi.getRootSystemColumns(data)
    currentColumns.value = response.data.records
    columnTotal.value = response.data.total
    console.log('const response = columnNetworkApi.getMyColumnsByUserId(data)')
    console.log(response)
  }catch{
    ElMessage.warning('获取my columns失败')
  } finally {
    isLoading.value = false
  }
}

// 防抖获取根系统专栏
const debounceFetchRootSystemColumns = debounce(fetchRootSystemColumns, 300, {
  leading: true,
  trailing: false
})

// 原始函数 - 保存重命名
const handleSaveRename = ({ id, newName }) => {
  const target = systemItems.value.find(item => item.id === id)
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

// 原始函数 - 点击项目
const handleItemClick = (item) => {
  if (currentTab.value === 'columns') {
    currentParentId.value = item.id
    showTopBar.value = true
    currentRootTitle.value = item.title
    currentParentIdPath.value.push(currentParentId.value)
    currentRootTitlePath.value.push(currentRootTitle.value) 
    currentArticles.value = []
    currentColumns.value = []
    
  } else {
    window.open(`http://localhost:5173/browsedetail/${item.id}`)
  }
}

// 防抖点击项目
const debounceHandleItemClick = debounce(handleItemClick, 300, {
  leading: true,
  trailing: false
})

// 原始函数 - 返回上级
const goBack = () => {
  currentParentIdPath.value.pop()
  currentRootTitlePath.value.pop()
  if(currentParentIdPath.value.length==0){
    showTopBar.value = false
    currentArticles.value = []
    currentColumns.value = []
    currentParentId.value = null
  }else{
    currentParentId.value = currentParentIdPath.value[currentParentIdPath.length-1]
    currentRootTitle.value = currentRootTitlePath.value[currentRootTitlePath.value.length-1]
    currentArticles.value = []
    currentColumns.value = []    
  }
}

// 防抖返回上级
const debounceGoBack = debounce(goBack, 300, {
  leading: true,
  trailing: false
})

const currentTab = ref('article')

// 原始函数 - 显示子文章
const showChildrenAritcles = ()=>{
  isLoading.value = true
  let data = {
    columnId: currentParentId.value,
    page: 0
  }
  try{
    const response = columnNetworkApi.getChildrenArticles(data)
    currentArticles.value = response.data.records
    articleTotal.value = response.data.total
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

// 原始函数 - 显示子专栏
const showChildrenColumns = ()=>{
  isLoading.value = true
  try{
    let data = {
      columnId:currentParentId.value,
      page: 0
    }
    const response = columnNetworkApi.getChildrenColumns(data)
    currentColumns.value=response.data.records
    columnTotal.value = response.data.total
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

// 原始函数 - 处理文章分页变化
const handleArticleCurrentChange = async(val) => {
  console.log(`当前页: ${val}`)
  currentArticlePage.value = val
  isLoading.value = true
  if(!currentParentId.value){
    try{
      let data={
        userId: userStore.userInfo.id,
        page: val
      }
      const response = await articleNetworkApi.getRootSystemArticles(data)
      currentArticles.value=response.data.records
      articleTotal.value = response.data.total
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
      aritcles.value=response.data.records
      articleTotal.value = response.data.total
    }catch{

    } finally {
      isLoading.value = false
    }
  }  
}

// 防抖处理文章分页变化
const debounceHandleArticleCurrentChange = debounce(handleArticleCurrentChange, 300, {
  leading: true,
  trailing: false
})

// 原始函数 - 处理专栏分页变化
const handleColumnCurrentChange = async(val) => {
  console.log(`当前页: ${val}`)
  currentColumnPage.value = val
  isLoading.value = true
  if(!currentParentId.value){
    try{
      let data={
        userId: userStore.userInfo.id,
        page: val
      }    
      const response = await columnNetworkApi.getRootSystemColumns(data)
      currentColumns.value = response.data.records
      columnTotal.value = response.data.total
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
      currentColumns.value = response.data.records
      columnTotal.value = response.data.total
    }catch{

    } finally {
      isLoading.value = false
    }
  }  
}

// 防抖处理专栏分页变化
const debounceHandleColumnCurrentChange = debounce(handleColumnCurrentChange, 300, {
  leading: true,
  trailing: false
})
</script>

<style scoped>
.horizontal-project-manager {
  display: flex;
  flex-direction: column;
  height: 75vh;
  background: #f5f7fa;
  overflow: hidden;
  width: 70%;
  margin: 0 auto;
  margin-top: 5vh;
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
  padding-top: 3px;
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


.tabs{
  width: 100%;
}
.tab-container{
  width: 40%;
    display: flex;
    width: 50%;
    margin: 0 auto;
    justify-content: space-around;  
}
.tab{
  width: 80px;
  height: 40px;
  text-align: center;
  background-color: black;
}
.tab:hover{
  background-color: yellowgreen;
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


.items-box{
    height: 57vh;
    overflow: auto;
}
.pagination{
    display: flex;
    justify-content: center;
    margin: 0 auto;
}
</style>