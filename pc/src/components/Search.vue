<template>
    <div class="browse">
        <div class="browse-header">
            
            <div v-if="!showTopBar" class="browse-search-container">
                <input 
                    type="text" 
                    class="browse-search-input" 
                    placeholder="输入关键词搜索..." 
                    v-model="searchQuery"
                    @keyup.enter="performSearch"
                >
                <el-select v-model="searchType" class="search-type">
                  <el-option label="文章" value="文章" />
                  <el-option label="专栏" value="专栏" />
                  <el-option label="用户" value="用户" />
                </el-select>                
                <button class="browse-search-button" @click="performSearch">
                    {{ isSearching ? '搜索中...' : '搜索' }}
                </button>
                
            </div>
            <!-- 顶栏 -->
            <div v-if="showTopBar" class="top-bar">
              <el-button 
                v-if="showTopBar"
                :icon="ArrowLeft" 
                circle 
                @click="goBack"
                class="back-btn"
              />
              <div class="title-area">
                <span class="root-title">{{ currentRootTitle }}</span>
              </div>
            </div>
                        

        </div>
        
        <div class="browse-content">
            <div class="horizontal-project-manager">          
              <!-- 中间内容容器：可滑动项目列表 -->
              <div class="content-container" ref="contentContainer">
                <div class="tabs-container" v-if="showTopBar">
                    <div class="tabs2">
                        <div 
                          v-for="tab in childrenTabs" 
                          :key="tab.key"
                          :class="['tab2', { active: activeChildrenTab === tab.key }]"
                          @click="activeChildrenTab = tab.key"
                        >
                          {{ tab.label }}
                        </div>                           
                    </div>

                 
                </div>
                <div v-if="currentTab==='article'&&showTopBar" class="items-wrapper">
                   <div class="items-box">
                    <ProjectItemReadOnly
                      v-loading="loading"                    
                      element-loading-background="transparent"
                      v-for="item in currentArticles"
                      :key="item.id"
                      :item="item"
                      @click="handleItemClick"                    
                    />
                  </div>
                  <div class="pagination">
                    <el-pagination
                      v-model:current-page="currentCurrentArticlesPage"
                      v-model:page-size="pageSize"                    
                      :total="currentArticlesTotal"
                      layout="total, prev, pager, next, jumper"                    
                      @current-change="handleCurrentArticlesCurrentChange"
                    />
                   </div>


                </div>
                <div v-if="currentTab==='column'&&showTopBar" class="items-wrapper">
                    <div class="items-box">
                  <ProjectItemReadOnly
                    v-loading="loading"                    
                    element-loading-background="transparent"
                    v-for="item in currentColumns"
                    :key="item.id"
                    :item="item"
                    @click="handleItemClick"                    
                  />
                  </div>
                  <div v-if="currentColumns.length>0" class="pagination">
                     <el-pagination
                       v-model:current-page="currentCurrentColumnsPage"
                       v-model:page-size="pageSize"                      
                       :total="currentColumnsTotal"
                       layout="total, prev, pager, next, jumper"                      
                       @current-change="handleCurrentColumnsCurrentChange"
                     />
                   </div>                  
                  <!-- <div class="load-more">
                    <el-button
                     @click="loadMoreChildrenColumns"
                     class="load-more-button">
                        loading more
                    </el-button>
                  </div> -->
                </div>                
                <div v-if="!showTopBar" class="items-wrapper">
                 <div class="items-box">
                  <ProjectItemReadOnly
                    v-loading="loading"                    
                    element-loading-background="transparent"
                    v-for="item in searchResultItems"
                    :key="item.id"
                    :item="item"
                    @click="handleItemClick"                    
                  />
                 </div>
                 <div v-if="searchResultItems.length>0" class="pagination">
                    <el-pagination
                      v-model:current-page="currentSarchResultItemsPage"
                      v-model:page-size="pageSize"                      
                      :total="searchResultItemsTotal"
                      layout="total, prev, pager, next, jumper"                      
                      @current-change="handleSearchResultItemsCurrentChange"
                    />
                  </div>
                </div>
              </div>
            </div>            
            


        </div>
    </div>  
 
</template>

<script setup>
import { ref, computed,onMounted } from 'vue'  
import { debounce } from 'lodash-es'  
import { QuillEditor } from '@vueup/vue-quill'
import { ElButton, ElMessage, ElMessageBox } from 'element-plus'
import { ElIcon } from 'element-plus'
import { Edit, Delete } from '@element-plus/icons-vue'
import '@vueup/vue-quill/dist/vue-quill.snow.css'  
import ProjectItemReadOnly from './ProjectItemReadOnly.vue'
import { ArrowLeft,Loading } from '@element-plus/icons-vue'
import { articleNetworkApi } from '@/api/article'
import { columnNetworkApi } from '@/api/column'
import { userNetworkApi } from '@/api/user.js'
const loading = ref(true)
const isLoading = ref(false)
const childrenTabs = [
  { key: 'columns', label: 'column' },
  { key: 'articles', label: 'article' }
]
const currentColumns = ref([])
const searchQuery = ref('')
const searchType = ref('文章')
const itemsNumber = ref(0)
const activeChildrenTab = ref('')
const articleItems = ref([])
const isSearching = ref(false)
const columnItems = ref([])
const searchResultItems = ref([])
let currentSearchResultPage = 0
let searchData = {
    keyword: '',
    page: 0
}
const currentArticles = ref([])
const stack = []
const currentCurrentArticlesPage = ref(1)
const currentCurrentColumnsPage = ref(1)
const currentSarchResultItemsPage = ref(1)
const pageSize = ref(12)
const currentArticlesTotal = ref(0)
const currentColumnsTotal = ref(0)
const searchResultItemsTotal = ref(0)




// 搜索方法
const _performSearch = async () => {
    isSearching.value = true;
    try{
        if(searchType.value=='文章'){
            searchData.keyword = searchQuery.value
            console.log(searchData)
            const response = await articleNetworkApi.searchArticle(searchData)
            console.log(response)
            //注意因为es返回的好像不是records而是content
            searchResultItems.value = response.data.content
            if(response.code==200){
                searchResultItems.value = response.data.content
                console.log(searchResultItems.value)
            }else{
                console.log(response)
                console.log('searching articles failed')
            }
            isSearching.value = false
            searchResultItemsTotal.value = response.data.total
        }else if(searchType.value=='专栏'){
            searchData.keyword = searchQuery.value

            const response = await columnNetworkApi.searchColumn(searchData)
            if(response.code == 200){
                searchResultItems.value = response.data.records
                console.log(response)
            }else{
                console.log(response)
                console.log('searching columns failed')
            }
            isSearching.value = false
            searchResultItemsTotal.value = response.data.total
        }else{
            searchData.keyword = searchQuery.value

            const response = await userNetworkApi.searchUser(searchData)
            if(response.code == 200){
                searchResultItems.value = response.data.records
                console.log(response)
            }else{
                console.log(response)
                console.log('searching columns failed')
            }
            isSearching.value = false
            searchResultItemsTotal.value = response.data.total
        }
    }catch{
        console.log('performing searching failed')
        isSearching.value = false
    }
    
};
const performSearch = debounce(_performSearch, 300)
const loadMoreSearchResult = ()=>{

}


// +++++++++++++++++++++++++
const showTopBar = computed(()=>{
    return searchItems.value.length!=0&&searchItems.value[searchItems.value.length-1].parentId&&currentParentId.value
})
// const searchItems = computed(()=>{
//     return searchStore.searchItems
// })
const searchItems = ref([])
searchItems.value = [
  {
    id: 'root_1',
    title: 'Root',
    description: '根目录',
    type: 'column', // 根也视作专栏类型，展示
    parentId: null,
    isRoot: true, // 标记为根节点，不可删除等
  },
  {
    id: 'item_1',
    title: 'Vue3 入门',
    description: '学习Vue3的基础知识',
    type: 'article',
    parentId: 'root_1',
  },
  {
    id: 'item_2',
    title: 'Element Plus 实战',
    description: '组件库的使用技巧',
    type: 'article',
    parentId: 'root_1',
  },
  {
    id: 'col_1',
    title: '前端进阶',
    description: '深入前端技术',
    type: 'column',
    parentId: 'root_1',
    
  },
  {
    id: 'col_1_item_1',
    title: 'JavaScript 高级',
    description: '原型链，闭包等',
    type: 'article',
    parentId: 'col_1',
  },
]

// 当前所在的父节点ID，null 表示根级（Root）
const currentParentId = ref(null)

// 根据当前父级ID获取子项
const currentItems = computed(() => {
  return searchItems.value.filter(item => item.parentId === currentParentId.value)
})

// 获取当前显示的标题：如果是根级显示 "Root"，否则显示当前专栏的名称
// const currentRootTitle = computed(() => {
//   if (currentParentId.value === null) {
//     return ''
//   }
//   const parent = searchItems.value.find(item => item.id === currentParentId.value)
//   return parent ? parent.title : ''
// })



const currentRootTitle = ref('')


// 点击项目：如果是文章，留空给父组件实现（你可以添加自己的逻辑）；如果是专栏，则进入该专栏内部
const handleItemClick = (item) => {
  if (searchType.value === '专栏') {
    // 进入专栏，更新 currentParentId
    currentParentId.value = item.id
    showTopBar.value = true
    currentRootTitle.value = item.title
    stack.push(item)
  } else if(searchType.value === '文章') {

    window.open(`http://localhost:5173/browsedetail/${item.id}`)
    
  }else{

  }
}

// 返回上级
const goBack = () => {
  stack.pop()
  if(stack.length==0){
    currentRootTitle.value = ''
    currentParentId.value = null
    currentArticles.value = []
    currentColumns.value = []
  }else{
    let item = stack[stack.length-1]
    currentRootTitle.value = item.title
    currentParentId.value = item.id
    currentArticles.value = []
    currentColumns.value = []    
  }
}

const currentTab = ref('article')
const showChildrenAritcles = ()=>{
    currentTab.value = 'article'
    try{

    }catch{

    }
}
const loadMoreChildrenArticles = ()=>{

}

const showChildrenColumns = ()=>{
    currentTab.value = 'column'
    try{

    }catch{
        
    }    
}
const loadMoreChildrenColumns = ()=>{

}

const handleCurrentArticlesCurrentChange = async(val) => {
  currentCurrentArticlesPage.value = val
  console.log(`当前页: ${val}`)
  // 请求第 val 页的数据
  try{
    isLoading.value = true
    let data = {
      columnId:currentParentId.value,
      page: val
    }
    const response = await columnNetworkApi.getChildrenArticles(data)
    currentArticles.value=response.data.records
    currentArticlesTotal.value = response.data.total
  }catch{

  } finally {
    isLoading.value = false
  }  
}
const handleCurrentColumnsCurrentChange = async(val) => {
  currentCurrentColumnsPage.value = val
  console.log(`当前页: ${val}`)
  // 请求第 val 页的数据
    try{
      isLoading.value = true
      let data = {
        columnId:currentParentId.value,
        page: val
      }
      const response = await columnNetworkApi.getChildrenColumns(data)
      currentColumns.value = response.data.records
      currentColumnsTotal.value = response.data.total
    }catch{

    } finally {
      isLoading.value = false
    }    
}
const handleSearchResultItemsCurrentChange = async(val) => {
  console.log(`当前页: ${val}`)
  currentSarchResultItemsPage.value = val
  // 请求第 val 页的数据
  try{
      isLoading.value = true
      if(searchType.value=='文章'){
          searchData.keyword = searchQuery.value
          searchData.page = val
          console.log(searchData)
          const response = await articleNetworkApi.searchArticle(searchData)
          console.log(response)
          searchResultItems.value = response.data.records
          if(response.code==200){
              currentItems.value = response.data
          }else{
              console.log(response)
              console.log('searching articles failed')
          }
          isSearching.value = false
          currentSearchItemsTotal.value = response.data.total
      }else{
          searchData.keyword = searchQuery.value
          searchData.page = val 
          const response = await columnNetworkApi.searchColumn(searchData)
          if(response.code == 200){
              searchResultItems.value = response.data.records
              console.log(response)
          }else{
              console.log(response)
              console.log('searching columns failed')
          }
          isSearching.value = false
          currentSearchItemsTotal.value = response.data.total
      }
  }catch{
      console.log('performing searching failed')
      isSearching.value = false
  } finally {
    isLoading.value = false
  }

}
</script>

<style scoped>
.browse {
    width: 70%;
    height: 75vh;
    /* background-color: gold; */
    margin: auto;
    margin-top: 5vh;
    /* border-radius: 12px; */
    overflow: hidden;
    /* box-shadow: 0 10px 30px rgba(0, 0, 0, 0.15); */
    display: flex;
    flex-direction: column;
     user-select: none; /* 让点击时不会意外选中文字 */
     border: palegreen 1px solid;
}

.browse-header {
    background: #f5f7fa;
    padding: 20px 30px;
    padding-bottom: 0px;
    border-bottom: 3px solid rgba(255, 255, 255, 0.2);
}

.browse-title {
    color: white;
    font-size: 24px;
    margin-bottom: 15px;
    font-weight: 600;
}

.browse-search-container {
    display: flex;
    gap: 12px;
}

.browse-search-input {
    flex: 1;
    padding: 12px 18px;
    border: none;
    border-radius: 8px;
    font-size: 16px;
    outline: none;
    box-shadow: inset 0 2px 5px rgba(0, 0, 0, 0.1);
    transition: all 0.3s ease;
}

.browse-search-input:focus {
    box-shadow: inset 0 2px 5px rgba(0, 0, 0, 0.1), 0 0 0 3px rgba(255, 215, 0, 0.4);
}
.search-type{
    width: 120px;
    
}
.browse-search-button {
    background: #bdbdbd;
    border: none;
    border-radius: 8px;
    padding: 12px 25px;
    font-size: 16px;
    font-weight: 600;
    color: #1a2a6c;
    cursor: pointer;
    transition: all 0.3s ease;
    box-shadow: 0 4px 8px rgba(0, 0, 0, 0.2);
}

.browse-search-button:hover {
    transform: translateY(-2px);
    box-shadow: 0 6px 12px rgba(0, 0, 0, 0.25);
}

.browse-search-button:active {
    transform: translateY(0);
    box-shadow: 0 3px 6px rgba(0, 0, 0, 0.2);
}

.browse-content {
    display: flex;
    overflow: hidden;
    /* padding: 25px; */
    background-color: #f9f9f9;
    height: 100%;
}

.browse-grid {
    display: grid;
    grid-template-columns: repeat(4, 1fr);
    gap: 20px;
    width: 100%;
}

.browse-grid-item {
    background-color: white;
    border-radius: 10px;
    overflow: hidden;
    box-shadow: 0 5px 15px rgba(0, 0, 0, 0.08);
    transition: all 0.3s ease;
    cursor: pointer;
    height: 220px;
    display: flex;
    flex-direction: column;
    position: relative;
}

.browse-grid-item:hover {
    transform: translateY(-8px) scale(1.02);
    box-shadow: 0 12px 25px rgba(0, 0, 0, 0.15);
}

.browse-grid-item-header {
    height: 120px;
    background: linear-gradient(135deg, #2a3c8c, #3a5ca9);
    display: flex;
    align-items: center;
    justify-content: center;
    position: relative;
}

.browse-grid-item-icon {
    color: rgba(255, 255, 255, 0.9);
    font-size: 40px;
}

.browse-grid-item-content {
    padding: 15px;
    flex: 1;
    display: flex;
    flex-direction: column;
}

.browse-grid-item-title {
    font-size: 18px;
    font-weight: 600;
    color: #2a3c8c;
    margin-bottom: 8px;
    line-height: 1.3;
}

.browse-grid-item-description {
    font-size: 14px;
    color: #666;
    line-height: 1.4;
    flex: 1;
}

.browse-grid-item-footer {
    display: flex;
    justify-content: space-between;
    padding: 10px 15px;
    background-color: #f0f0f0;
    font-size: 12px;
    color: #888;
    border-top: 1px solid #e0e0e0;
}

.browse-no-results {
    text-align: center;
    padding: 40px;
    color: #666;
    font-size: 18px;
    grid-column: 1 / span 4;
}

.browse-search-info {
    margin-bottom: 20px;
    color: #555;
    font-size: 14px;
    padding: 10px 15px;
    background-color: rgba(255, 215, 0, 0.1);
    border-radius: 6px;
    border-left: 4px solid greenyellow;
}

/* 响应式设计 */
@media (max-width: 1200px) {
    .browse {
        width: 85%;
    }
    .browse-grid {
        grid-template-columns: repeat(3, 1fr);
    }
    .browse-no-results {
        grid-column: 1 / span 3;
    }
}

@media (max-width: 900px) {
    .browse {
        width: 95%;
    }
    .browse-grid {
        grid-template-columns: repeat(2, 1fr);
    }
    .browse-no-results {
        grid-column: 1 / span 2;
    }
}

@media (max-width: 600px) {
    .browse {
        width: 100%;
        height: 85vh;
        margin-top: 2vh;
    }
    .browse-grid {
        grid-template-columns: 1fr;
    }
    .browse-no-results {
        grid-column: 1;
    }
    .browse-search-container {
        flex-direction: column;
    }
}
/* 每一个tab选项 */
.tab {
    flex: 1;                    /* 左中右均分宽度 */
    text-align: center;
    padding: 12px 8px;
    padding-bottom: 0px;
    font-size: 1.1rem;
    font-weight: 520;
    color: #4e5a6b;
    border-radius: 40px;         
    cursor: pointer;
    transition: all 0.2s ease;
    line-height: 1;
    background-color: transparent;
    border: none;
    outline: none;
    /* 去掉默认按钮背景 */
    background: none;
}
/* 激活的那个tab —— 颜色切换就在这儿 */
.tab.active {
    /* background-color: #2d7aff;   干净的蓝色 */
    color: yellowgreen;
    /* box-shadow: 0 2px 8px rgba(45, 122, 255, 0.25); */
}

.tab-bar {
    width: 6%;
    display: flex;
    /* background-color: #f0f2f5; */
    /* border-radius: 60px;         */
    /* padding: 5px; */
    /* margin-bottom: 30px; */
    flex-direction: column;
    gap: 4px;
    /* margin: auto 0; */
    height: 100%;
    border: palegreen 1px solid;
}
.browse-load-more{
    margin: 0 auto;

}

.items-wrapper .el-loading-spinner .path{
    stroke: red 
}


/* new css part as we moved the systemdisk part to here */
.horizontal-project-manager {
  display: flex;
  flex-direction: column;
  /* height: 75vh; */
  background: #f5f7fa;
  overflow: hidden;
  width: 100%;
  margin: 0 auto;
  /* margin-top: 5vh; */
  border: palegreen 1px solid;
  border-top: 0px;
}

/* 顶栏 */
.top-bar {
  display: flex;
  align-items: center;
  padding: 12px 20px;
  padding-bottom: 0px;
  /* background: white; */
  /* box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08); */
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
  white-space: nowrap; /* 让子元素横向排列 */
}
.tabs-container{
    width: 100%;
}
.tabs2{
    display: flex;
    width: 50%;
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
  /* border-left: 3px solid #409eff; */
}












.items-wrapper {
  /* display: inline-flex; */
  gap: 20px;
  height: 100%;
  align-items: flex-start;
  white-space: normal; /* 内部卡片内容正常换行 */
}
.items-box{
    height: 52vh;
}
.pagination{
    display: flex;
    justify-content: center;
    margin: 0 auto;
}
.load-more{
    width: 100%;
}
.load-more-button{
    margin: 0 auto;
    width: 80px;
    height: 40px;
    background-color: greenyellow;
    text-align: center;
}
</style>