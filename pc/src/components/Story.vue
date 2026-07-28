<template>
  <div class="story-container" v-loading="isLoading" element-loading-background="transparent">
    <div class="stories-list">
      <div class="items-box">
        <div 
          v-for="story in stories" 
          :key="story.id" 
          class="story-item"
          @click="goToStoryDetail(story.id)"
        >
          <div class="story-cover" v-if="story.coverImage">
            <img :src="story.coverImage" :alt="story.title">
          </div>
          <div class="story-info">
            <h3 class="story-title">{{ story.title }}</h3>
            <p class="story-summary">{{ story.summary }}</p>
            <div class="story-meta">
              <span>作者: {{ story.author }}</span>
              <span>时间: {{ formatDate(story.createTime) }}</span>
              <span>浏览: {{ story.viewCount }}</span>
              <span>点赞: {{ story.likeCount }}</span>
            </div>
          </div>
        </div>
      </div>
        <div v-if="stories.length>0" class="pagination">
           <el-pagination
             v-model:current-page="currentStoriesPage"
             v-model:page-size="pageSize"            
             :total="storiesTotal"
             layout="total, prev, pager, next, jumper"             
             @current-change="handleStoriesCurrentChange"
           />
         </div>    

    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { debounce } from 'lodash-es'
import axios from 'axios'
import { articleNetworkApi } from '@/api/article'

const stories = ref([])
const loadingStories = ref(true)
const isLoading = ref(false)
// 故事列表数据

const storiesTotal = ref(0)

const currentStoriesPage = ref(1)
const pageSize = ref(10)
let page = 0
// 加载故事列表
const loadStories = async () => {
  try{
    isLoading.value = true
    // loadingStories.value = true
    const response = await articleNetworkApi.getStories(0)
    stories.value = response.data.records
    // loadingStories.value = false
  }catch{
    // loadingStories.value = false
    console.log('loading stories')
    
  } finally {
    isLoading.value = false
  }
  
}
const loadMoreStories = ()=>{
  page++
  const response = articleNetworkApi.getStories(page)
  
}
// 跳转到故事详情
const goToStoryDetail = (id) => {
  // 这个方法由您自己实现
  window.open(`http://localhost:5173/browsedetail/${id}`)
}

// 格式化日期
const formatDate = (date) => {
  if (!date) return ''
  return new Date(date).toLocaleDateString()
}



const currentPage = ref(1)

const total = ref(1000)


const handleStoriesCurrentChange = async(val) => {
  console.log(`当前页: ${val}`)
  // 请求第 val 页的数据
  currentStoriesPage.value = val
  try{
    isLoading.value = true
    const response = await articleNetworkApi.getStories(val)
    stories.value = response.data.records
    storiesTotal.value = response.data.total
  }catch{
    console.log('loading stories')
    
  } finally {
    isLoading.value = false
  }  
}
onMounted(() => {
  loadStories()
})

</script>

<style scoped>
.story-container {
  /* max-width: 1000px; */
  width: 80%;
  margin: 0 auto;
  padding: 20px;
  border: 1px solid greenyellow;
  height: 75vh;
  margin-top: 5vh;
}

.stories-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.story-item {
  display: flex;
  gap: 20px;
  background: white;
  padding: 20px;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.story-item:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.story-cover {
  width: 200px;
  height: 150px;
  overflow: hidden;
  border-radius: 8px;
}

.story-cover img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.story-info {
  flex: 1;
}

.story-title {
  margin: 0 0 10px 0;
  color: #303133;
}

.story-summary {
  color: #606266;
  line-height: 1.6;
  margin-bottom: 15px;
}

.story-meta {
  display: flex;
  gap: 20px;
  color: #909399;
  font-size: 12px;
}


.items-box{
    height: 65vh;
    overflow: auto;
}
.pagination{
    display: flex;
    justify-content: center;
    margin: 0 auto;
}

</style>