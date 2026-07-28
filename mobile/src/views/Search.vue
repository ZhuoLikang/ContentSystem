<template>
  <div class="search-page" v-loading="isLoading">
    <!-- 顶部搜索栏 -->
    <header class="header">
      <div class="search-bar">
        <div class="search-input-wrapper">
          <el-input
            ref="inputRef"
            v-model="searchQuery"
            placeholder="搜索文档、视频..."
            clearable
            @keyup.enter="performSearch"
            @clear="handleClear"
          >
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>
        </div>
        <el-button type="primary" @click="performSearch">搜索</el-button>
      </div>
    </header>



    <!-- 搜索结果 -->
    <main class="main-content" v-if="searchQuery">
      <div class="result-header">
        <span>找到 {{ searchResultItems.length }} 个结果</span>
      </div>

      <div class="folder-list">
        <div class="items-box">
        <!-- 内容结果 -->
        <div
          v-for="item in searchResultItems"
          :key="item.id"
          class="folder-card"
          @click="handleItemClick(item)"
        >
          <div class="icon content-icon">
            <el-icon><Document /></el-icon>
          </div>
          <div class="info">
            <div class="name">{{ item.title }}</div>
            <div class="path">
              {{ item.path.join(' > ') }}
            </div>
            <div class="count" v-if="item.video">
              <el-tag size="small" type="success">含视频</el-tag>
            </div>
          </div>
          <div class="arrow">
            <el-icon><ArrowRight /></el-icon>
          </div>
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

      <!-- 空状态 -->
      <div v-if="searchResultItems.length === 0 && !isSearching" class="empty-state">
        <el-icon><Search /></el-icon>
        <p>未找到相关结果</p>
        <p class="tip">换个关键词试试吧</p>
      </div>
    </main>

    <!-- 底部标签栏 -->
    <nav class="tab-bar" v-if="!searchQuery">
      <div class="tab-item" @click="$router.push('/')">
        <el-icon><Folder /></el-icon>
        <span>浏览</span>
      </div>
      <div class="tab-item active">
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
import { ref, computed, onMounted, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import { api } from '@/api'
import { ElMessage } from 'element-plus'
import { columnNetworkApi } from '@/api/column'
import { articleNetworkApi } from '@/api/article'
import { userNetworkApi } from '@/api/user'
import { debounce } from 'lodash-es'

const isLoading = ref(false)
const searchQuery = ref('')
const searchType = ref('文章')
const isSearching = ref(false)
const searchResultItems = ref([])
let searchData = {
    keyword: '',
    page: 0
}
const currentSearchItemsTotal = ref(0)
const currentItems = ref([])
const showTopBar = ref(false)
const currentSarchResultItemsPage = ref(1)
const pageSize = ref(12)
const searchResultItemsTotal = ref(0)


function handleClear() {
  searchResultItems.value = []
}






// 搜索方法（防抖处理）
const _performSearch = async () => {
    isLoading.value = true;
    isSearching.value = true;
    try{
        if(searchType.value=='文章'){
            searchData.keyword = searchQuery.value
            console.log(searchData)
            const response = await articleNetworkApi.searchArticle(searchData)
            console.log(response)
            //注意因为es返回的好像不是records而是content
            searchResultItems.value = response.data.content
            if(response.data.code===200){
                currentItems.value = response.data
            }else{
                console.log(response)
                console.log('searching articles failed')
            }
            isSearching.value = false
            searchResultItemsTotal.value = response.data.total
        }else if(searchType.value=='专栏'){
            searchData.keyword = searchQuery.value

            const response = await columnNetworkApi.searchColumn(searchData)
            if(response.data.code == 200){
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
            if(response.data.code == 200){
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
    }finally{
        isLoading.value = false
    }
    
};

const performSearch = debounce(_performSearch, 300);

// 点击项目：如果是文章，留空给父组件实现（你可以添加自己的逻辑）；如果是专栏，则进入该专栏内部
const handleItemClick = (item) => {


    // 文章点击，可自定义，例如弹出详情等
    ElMessage.info(`点击了文章: ${item.title}，你可以在这里实现自定义逻辑`)
    window.open(`http://localhost:5173/browsedetail/${item.id}`)

}

const handleSearchResultItemsCurrentChange = async(val) => {
  console.log(`当前页: ${val}`)
  currentSarchResultItemsPage.value = val
  // 请求第 val 页的数据
  try{
      if(searchType.value=='文章'){
          searchData.keyword = searchQuery.value
          searchData.page = val
          console.log(searchData)
          const response = await articleNetworkApi.searchArticle(searchData)
          console.log(response)
          searchResultItems.value = response.data.records
          if(response.data.code==200){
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
          if(response.data.code == 200){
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
  }

}




</script>

<style scoped>
.search-page {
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

.result-header {
  padding: 12px 16px;
  font-size: 13px;
  color: var(--text-secondary);
}

.history-section,
.recommend-section {
  background: #fff;
  padding: 16px;
  margin-bottom: 12px;
}

.section-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 12px;
}

.section-title {
  font-size: 15px;
  font-weight: 600;
  color: var(--text-primary);
}

.history-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.history-tag {
  cursor: pointer;
}

.main-content {
  flex: 1;
  overflow-y: auto;
  padding-bottom: 70px;
  -webkit-overflow-scrolling: touch;
}

.folder-list {
  padding: 0 12px;
}

.content-icon {
  color: #67C23A;
}

.path {
  font-size: 12px;
  color: var(--text-secondary);
  margin-top: 4px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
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

.empty-state .tip {
  color: var(--text-secondary);
  margin-top: 8px !important;
  opacity: 0.7;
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
