<template>
  <div class="view-page" v-loading="isLoading">
    <!-- 顶部导航 -->
    <header class="header">
      <div class="header-content">
        <div class="view-title-header">看法详情</div>
      </div>
    </header>

    <!-- 主体内容 -->
    <main class="main-content">
      <!-- 观点展示 -->
      <div class="section-card">
        <div class="section-label">观点</div>
        <div class="opinion-content">
          {{ viewDetail.attitude }}
        </div>
      </div>

      <!-- 论据展示 -->
      <div class="section-card">
        <div class="section-label">论据</div>
        <div class="evidence-content" v-html="viewDetail.reason"></div>
      </div>

      <div class="comment-section">
        <div class="comment-header">
          <el-button @click="toggleComments" type="primary" link>
            {{ showComments ? '折叠评论' : '展开评论' }}
          </el-button>
          
        </div>

        <div v-if="showComments" class="comments-list">
          <div class="items-box">
            <div v-for="comment in comments" :key="comment.id" class="comment-item">
              <div class="comment-header-info">
                <span class="comment-author">{{ comment.author }}</span>
                <span class="comment-time">{{ comment.createTime }}</span>
              </div>
              <div class="comment-content" :class="{ expanded: expandedCommentIds.has(comment.id) }">
                {{ comment.attitude }}
              </div>
              <div class="comment-meta">
                <span>{{ comment.likeCount }} 点赞</span>
              </div>
              <el-button 
                v-if="comment.attitude.length > 100" 
                type="primary" 
                link 
                @click="toggleCommentExpand(comment.id)"
              >
                {{ expandedCommentIds.has(comment.id) ? '收起' : '展开' }}
              </el-button>
            </div>
          </div>
          <div v-if="comments.length>0" class="pagination">
             <el-pagination
               v-model:current-page="currentPage"
               v-model:page-size="pageSize"            
               :total="total"
               layout="total, prev, pager, next, jumper"             
               @current-change="handleCurrentChange"
             />
           </div>           
          <!-- <div v-if="hasNextComments" class="load-more">
            <div class="load-more-button" @click="showMoreComments">
              loading more
            </div>
          </div>             -->
        </div>
      </div>

      <!-- 空状态 -->
      <div v-if="showComments && comments.length === 0" class="empty-state">
        <el-icon><ChatRound /></el-icon>
        <p>暂无评论</p>
      </div>
      
    </main>
  </div>
</template>

<script setup>
import { debounce } from 'lodash-es'
import { viewNetworkApi } from '@/api/view'
import { ElMessage } from 'element-plus'
import { ref, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'

const isLoading = ref(false)
const route = useRoute()
const viewId = ref(route.params.id)
const viewDetail = ref({
  attitude: '',
  reason: ''
})
const showComments = ref(false)
const comments = ref([])
const expandedCommentIds = ref(new Set())



// 加载看法详情
const _loadViewDetail = async() => {
  isLoading.value = true
  try{
    console.log('const response = await viewNetworkApi.loadView(viewId)')
    const response = await viewNetworkApi.loadView(viewId.value)
    viewDetail.value = response.data
    console.log(response)
  }catch{

  }finally{
    isLoading.value = false
  }
}
const loadViewDetail = debounce(_loadViewDetail, 300)

// // 点赞
// const handleLike = () => {
//   if (!viewDetail.value.liked) {
//     viewDetail.value.likeCount++
//     viewDetail.value.liked = true
//     ElMessage.success('点赞成功')
//   } else {
//     ElMessage.warning('您已经点过赞了')
//   }
// }
let currentCommentsPage = 0
const hasNextComments = ref(false)
// 切换评论显示
const _toggleComments = async() => {
  showComments.value = !showComments.value
  isLoading.value = true
  try{
    let data = {
      viewId: viewId.value,
      page: 0
    }
    const response = await viewNetworkApi.getViewComments(data)
    comments.value = response.data.records
    console.log(response)
  }catch{

  }finally{
    isLoading.value = false
  }
}
const toggleComments = debounce(_toggleComments, 300)

// 切换评论展开/收起
const toggleCommentExpand = (id) => {
  if (expandedCommentIds.value.has(id)) {
    expandedCommentIds.value.delete(id)
  } else {
    expandedCommentIds.value.add(id)
  }
}

const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const _handleCurrentChange =async (val) => {
  console.log(`当前页: ${val}`)
  // 请求第 val 页的数据
  isLoading.value = true
  currentPage.value = val
  try{
    let data = {
      viewId: viewId.value,
      page: val
    }
    const response = await viewNetworkApi.getViewComments(data)
    comments.value = response.data.records
    total.value = response.data.total
  }catch{

  }finally{
    isLoading.value = false
  }
}
const handleCurrentChange = debounce(_handleCurrentChange, 300)

onMounted(() => {
  loadViewDetail()
})
</script>

<style scoped>
.view-page {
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
  align-items: center;
  gap: 8px;
}

.back-btn {
  padding: 8px;
}

.view-title-header {
  font-size: 16px;
  font-weight: 600;
  color: var(--text-primary);
}

.main-content {
  flex: 1;
  overflow-y: auto;
  padding-bottom: 20px;
  -webkit-overflow-scrolling: touch;
}

.section-card {
  background: #fff;
  margin: 12px;
  border-radius: 12px;
  padding: 16px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.section-label {
  font-size: 13px;
  font-weight: 600;
  color: var(--text-secondary);
  margin-bottom: 12px;
  display: flex;
  align-items: center;
  gap: 6px;
}

.opinion-content {
  font-size: 16px;
  font-weight: 500;
  color: var(--text-primary);
  line-height: 1.6;
  padding: 12px;
  background: #f8f9fa;
  border-radius: 8px;
  /* border-left: 4px solid var(--primary-color); */
}

.evidence-content {
  font-size: 14px;
  color: var(--text-regular);
  line-height: 1.8;
}

.evidence-content :deep(p) {
  margin-bottom: 12px;
}

.evidence-content :deep(ul),
.evidence-content :deep(ol) {
  padding-left: 24px;
  margin-bottom: 12px;
}

.evidence-content :deep(li) {
  margin-bottom: 6px;
}

.section {
  margin-top: 12px;
}

.section-header {
  padding: 12px 16px 8px;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.section-title {
  font-size: 15px;
  font-weight: 600;
  color: var(--text-primary);
}

.comment-list {
  padding: 0 12px;
}

.comment-item {
  background: #fff;
  border-radius: 12px;
  padding: 16px;
  margin-bottom: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.comment-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 8px;
}

.comment-author {
  font-size: 14px;
  font-weight: 500;
  color: var(--text-primary);
  display: flex;
  align-items: center;
  gap: 4px;
}

.comment-time {
  font-size: 12px;
  color: var(--text-secondary);
}

.comment-content {
  font-size: 13px;
  color: var(--text-regular);
  line-height: 1.6;
  max-height: 60px;
  overflow: hidden;
  transition: max-height 0.3s ease;
}

.comment-content.expanded {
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

.comment-actions {
  display: flex;
  gap: 16px;
  margin-top: 8px;
  padding-top: 8px;
  border-top: 1px solid #f0f0f0;
}

.action-item {
  font-size: 12px;
  color: var(--text-secondary);
  display: flex;
  align-items: center;
  gap: 4px;
  cursor: pointer;
}

.action-item:hover {
  color: var(--primary-color);
}

.empty-state {
  padding: 40px 20px;
  text-align: center;
  color: var(--text-secondary);
}

.empty-state .el-icon {
  font-size: 48px;
  color: #dcdfe6;
  margin-bottom: 12px;
}

.empty-state p {
  font-size: 14px;
  margin: 0;
}
</style>
