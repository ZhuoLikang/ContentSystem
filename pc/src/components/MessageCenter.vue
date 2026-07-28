<template>
  <div class="message-center" v-loading="isLoading" element-loading-background="transparent">
    <div class="message-list">
      <div class="items-box">
      <div 
        v-for="message in currentMessages" 
        :key="message.id" 
        class="message-item"
      >
        <div class="message-content">
          <span v-html="message.content"></span>
        </div>
        <div class="message-time">{{ message.time }}</div>
      </div>
      </div>
      
      <div v-if="currentMessages.length === 0" class="empty-state">
        暂无消息
      </div>
          <div v-if="currentMessages.length>0" class="pagination">
             <el-pagination
               v-model:current-page="currentPage"
               v-model:page-size="pageSize"            
               :total="total"
               layout="total, prev, pager, next, jumper"             
               @current-change="handleCurrentChange"
             />
           </div>       
      <!-- <div v-if="hasNextAritcles" class="load-more">
        <div class="load-more-button" @click="showMoreChildrenColumns">
          loading more
        </div>
      </div>       -->
    </div>
  </div>
</template>

<script setup>

import { useAuthStore } from '@/store/auth'
import { ref, computed, onMounted } from 'vue'
import { debounce } from 'lodash-es'
import { ElMessage } from 'element-plus'
import { systemMessageNetworkApi } from '@/api/systemmessage'
const userStore = useAuthStore()
let userId = userStore.userInfo.id
// 消息数据
const messages = ref([
  {
    id: 1,
    content: '创建<span style="color: #409eff;">《Vue3最佳实践》</span>失败，原因是不符合规创建<span style="color: #409eff;">《Vue3最佳实践》</span>失败，原因是不符合规定创建<span style="color: #409eff;">《Vue3最佳实践》</span>失败，原因是不符合规定定',
    time: '2024-01-15 14:30:25'
  },
  {
    id: 2,
    content: '创建<span style="color: #409eff;">《Element Plus使用指南》</span>成功，已发布',
    time: '2024-01-15 10:15:42'
  },
  {
    id: 3,
    content: '创建<span style="color: #409eff;">《组件库开发》</span>失败，原因是内容包含敏感词',
    time: '2024-01-14 22:45:18'
  },
  {
    id: 4,
    content: '创建<span style="color: #409eff;">《前端工程化》</span>失败，原因是标题长度超过限制',
    time: '2024-01-14 16:20:33'
  },
  {
    id: 5,
    content: '创建<span style="color: #409eff;">《TypeScript进阶》</span>成功，已发布',
    time: '2024-01-13 09:05:17'
  }
])
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
// 按时间倒序排序（最新的在前）
const currentMessages = ref([])
const isLoading = ref(false)
const fetchSystemMessages = async()=>{
  try{
    isLoading.value = true
    let data = {
      userId: userId,
      page: 0
    }
    const response = await systemMessageNetworkApi.getSystemMessages(data)
    currentMessages.value = response.data.records
    total.value = response.data.total
  }catch{
    ElMessage.warning('获取系统信息失败')
  } finally {
    isLoading.value = false
  }
}

const handleCurrentChange =async (val) => {
  console.log(`当前页: ${val}`)
  // 请求第 val 页的数据
  currentPage.value = val

  try{
    isLoading.value = true
    const response = await systemMessageNetworkApi.getSystemMessages(data)
    currentMessages.value = response.data.records
    total.value = response.data.total
  }catch{
    ElMessage.warning('获取系统信息失败')
  } finally {
    isLoading.value = false
  }
}
onMounted(()=>{
  fetchSystemMessages()
})
</script>

<style scoped>
.message-center {
  
  width: 70%;
  margin: 0 auto;
  background-color: #ffffff;
  border-radius: 8px;
  /* box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1); */
  overflow: hidden;
  padding: 20px;
  margin-top: 5vh;
  border: palegreen 1px solid;
}

.message-list {
  max-height: 600px;
  overflow-y: auto;
}

.message-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 20px;
  border: 1px solid #ebeef5;
  transition: background-color 0.3s;
  cursor: pointer;
  margin: 5px;
}

.message-item:hover {
  background-color: #f5f7fa;
}

.message-content {
  flex: 1;
  font-size: 14px;
  color: #606266;
  line-height: 1.5;
  margin-right: 16px;
}

.message-content :deep(span) {
  font-weight: 500;
}

.message-time {
  font-size: 12px;
  color: #909399;
  white-space: nowrap;
}

.empty-state {
  text-align: center;
  padding: 40px;
  color: #909399;
  font-size: 14px;
}

/* 滚动条样式 */
.message-list::-webkit-scrollbar {
  width: 6px;
}

.message-list::-webkit-scrollbar-track {
  background: #f1f1f1;
  border-radius: 3px;
}

.message-list::-webkit-scrollbar-thumb {
  background: #c1c1c1;
  border-radius: 3px;
}

.message-list::-webkit-scrollbar-thumb:hover {
  background: #a8a8a8;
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
    height: 65vh;
    overflow: auto;
}
.pagination{
    display: flex;
    justify-content: center;
    margin: 0 auto;
}
</style>
