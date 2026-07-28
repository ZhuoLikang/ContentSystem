<template>
  <div class="view-container">
    <div v-if="viewDetail" class="view-detail">
      <div class="view-header">
        <h2 class="attitude">{{ viewDetail.attitude }}</h2>
        <div class="view-reason" v-html="viewDetail.reason"></div>
      </div>

      <div class="view-actions">
        <el-button :type="viewDetail.liked ? 'danger' : 'default'" @click="handleLike">
          <el-icon><Star /></el-icon>
          {{ viewDetail.likeCount }} 点赞
        </el-button>
      </div>

      <div class="comment-section">
        <div class="comment-header">
          <el-button @click="toggleComments" type="primary" link>
            {{ showComments ? '折叠评论' : '展开评论' }}
          </el-button>
          <el-button type="primary" @click="goToCreateComment">发布评论文章</el-button>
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
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Star } from '@element-plus/icons-vue'
import { viewNetworkApi } from '@/api/view'

const route = useRoute()
const viewId = ref(route.params.id)
const viewDetail = ref(null)
const showComments = ref(false)
const comments = ref([])
const expandedCommentIds = ref(new Set())



// 加载看法详情
const loadViewDetail = async() => {
  try{
    console.log('const response = await viewNetworkApi.loadView(viewId)')
    const response = await viewNetworkApi.loadView(viewId.value)
    viewDetail.value = response.data
    console.log(response)
  }catch{

  }
}

// 点赞
const handleLike = () => {
  if (!viewDetail.value.liked) {
    viewDetail.value.likeCount++
    viewDetail.value.liked = true
    ElMessage.success('点赞成功')
  } else {
    ElMessage.warning('您已经点过赞了')
  }
}
let currentCommentsPage = 0
const hasNextComments = ref(false)
// 切换评论显示
const toggleComments = async() => {
  showComments.value = !showComments.value
  try{
    let data = {
      viewId: viewId.value,
      page: 0
    }
    const response = await viewNetworkApi.getViewComments(data)
    comments.value = response.data.records
    console.log(response)
    

  }catch{

  }
}

// 切换评论展开/收起
const toggleCommentExpand = (id) => {
  if (expandedCommentIds.value.has(id)) {
    expandedCommentIds.value.delete(id)
  } else {
    expandedCommentIds.value.add(id)
  }
}

// 跳转到创建评论页面
const goToCreateComment = () => {
  ElMessage.info(`跳转到发布评论文章页面，当前看法ID: ${viewId.value}（演示模式）`)
}

const showMoreComments = ()=>{
  try{
    let data = {
      viewId: viewId.value,
      page: 0
    }
    const response = viewNetworkApi.getViewComments(data)
    comments.value = response.data.records
    hasNextComments.value = response.data.pages-currentCommentsPage

  }catch{

  }
}
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const handleCurrentChange =async (val) => {
  console.log(`当前页: ${val}`)
  // 请求第 val 页的数据
  currentPage.value = val
  currentPage.value = val
  try{
    let data = {
      viewId: viewId.value,
      page: val
    }
    const response = viewNetworkApi.getViewComments(data)
    comments.value = response.data.records
    total.value = response.data.total

  }catch{

  }
}

onMounted(() => {
  loadViewDetail()
})
</script>

<style scoped>
.view-container {
  width: 80%;
  margin: 0 auto;
  padding: 20px;
}

.view-detail {
  background: white;
  border-radius: 8px;
  padding: 30px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
}

.attitude {
  color: #409eff;
  margin-bottom: 20px;
  font-size: 24px;
}

.view-reason {
  line-height: 1.8;
  margin-bottom: 30px;
  color: #606266;
}

.view-reason :deep(p) {
  margin: 10px 0;
}

.view-reason :deep(ul), .view-reason :deep(ol) {
  margin: 10px 0;
  padding-left: 20px;
}

.view-reason :deep(li) {
  margin: 5px 0;
}

.view-actions {
  padding: 20px 0;
  border-top: 1px solid #e4e7ed;
  border-bottom: 1px solid #e4e7ed;
  margin-bottom: 20px;
}

.comment-header {
  display: flex;
  gap: 15px;
  margin-bottom: 20px;
}

.comments-list {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.comment-item {
  background: #f5f7fa;
  padding: 15px;
  border-radius: 8px;
  transition: all 0.3s;
}

.comment-item:hover {
  background: #e9ecef;
}

.comment-header-info {
  display: flex;
  justify-content: space-between;
  margin-bottom: 10px;
  font-size: 12px;
}

.comment-author {
  color: #409eff;
  font-weight: bold;
}

.comment-time {
  color: #909399;
}

.comment-content {
  max-height: 60px;
  overflow: hidden;
  transition: max-height 0.3s;
  line-height: 1.6;
  color: #606266;
  margin-bottom: 8px;
}

.comment-content.expanded {
  max-height: 500px;
}

.comment-meta {
  display: flex;
  gap: 15px;
  color: #909399;
  font-size: 12px;
  margin-bottom: 8px;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .view-container {
    padding: 10px;
  }
  
  .view-detail {
    padding: 15px;
  }
  
  .attitude {
    font-size: 20px;
  }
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
    height: 80vh;
    overflow: auto;
}
.pagination{
    display: flex;
    justify-content: center;
    margin: 0 auto;
}

</style>