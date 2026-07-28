<template>
  <div class="article-check">
    <div class="check-container">
      <div class="title">{{ attitude }}</div>
      <div class="detail-header">
        <div class="detail-meta">
          <span class="meta-item">
            <el-icon><User /></el-icon>
            <span class="meta-text">{{ author }}</span>
          </span>
          <span class="meta-item">
            <el-icon><Calendar /></el-icon>
            <span class="meta-text">{{ publishTime }}</span>
          </span>
          <span class="meta-item">
            <el-icon><FolderOpened /></el-icon>
            <span class="meta-text">{{ category }}</span>
          </span>
          <span class="meta-item">
            <el-icon><View /></el-icon>
            <span class="meta-text">{{ viewCount }} 阅读</span>
          </span>
        </div>
      </div>        
      <div class="article-preview">
        <!-- <h3 class="preview-title">文章预览</h3> -->
        <div class="article-content" v-html="reason"></div>
      </div>
      
      <div class="video-preview" v-if="videoUrl">
        <h3 class="preview-title">视频预览</h3>
        <video 
          :src="videoUrl" 
          controls 
          class="video-player"
          controlsList="nodownload"
        >
          您的浏览器不支持视频播放
        </video>
      </div>
      
      <div class="action-buttons">
        <el-button 
          type="primary" 
          size="large"
          :loading="publishing"
          @click="handlePublish"
        >
          确认发布
        </el-button>
        <el-button 
          type="danger" 
          size="large"
          :loading="rejecting"
          @click="handleReject"
        >
          拒绝
        </el-button>
      </div>
    </div>
    
    <!-- 拒绝对话框 -->
    <el-dialog
      v-model="rejectDialogVisible"
      title="拒绝理由"
      width="500px"
      :close-on-click-modal="false"
      :close-on-press-escape="false"
    >
      <el-form :model="rejectForm" :rules="rejectRules" ref="rejectFormRef">
        <el-form-item prop="reason">
          <el-input
            v-model="rejectForm.reason"
            type="textarea"
            :rows="5"
            placeholder="请输入拒绝理由..."
            maxlength="200"
            show-word-limit
          />
        </el-form-item>
      </el-form>
      
      <template #footer>
        <el-button @click="rejectDialogVisible = false">取消</el-button>
        <el-button 
          type="primary" 
          :loading="submittingReject"
          @click="submitReject"
        >
          确认
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted,ref } from 'vue'
import { ElMessage } from 'element-plus'
import { useRoute } from 'vue-router'
import { viewNetworkApi } from '@/api/view'
import { viewPublishApplyApi } from '@/api/viewpublishapply'
import { systemMessageNetworkApi } from '@/api/systemmessage'
const attitude = ref('')
const reason=ref('')
const author = ref('作者名称')
const publishTime = ref(new Date())
const category = ref('技术文章')
const viewCount = ref(1024)
const route = useRoute()
const viewId = route.params.viewId
const applicationId = route.params.applicationId
const userId = ref(route.params.userId)
// // 文章内容（示例数据，实际应该从props或API获取）
// reason.value = `
//   <div class="markdown-body">
//     <h1>Vue 3 组合式 API 最佳实践</h1>
    
//     <h2>引言</h2>
//     <p>Vue 3 的组合式 API 为我们带来了更灵活的代码组织方式。本文将深入探讨组合式 API 的最佳实践，帮助你更好地组织和管理代码。</p>
    
//     <h2>为什么使用组合式 API</h2>
//     <p>组合式 API 解决了 Vue 2 中选项式 API 的一些痛点：</p>
//     <ul>
//       <li>更好的逻辑复用</li>
//       <li>更清晰的代码组织</li>
//       <li>更好的 TypeScript 支持</li>
//       <li>更灵活的逻辑抽离</li>
//     </ul>
    
//     <h2>基本使用</h2>
//     <pre><code>
// import { ref, computed } from 'vue'

// export default {
//   setup() {
//     const count = ref(0)
//     const doubleCount = computed(() => count.value * 2)
    
//     const increment = () => {
//       count.value++
//     }
    
//     return {
//       count,
//       doubleCount,
//       increment
//     }
//   }
// }
//     </code></pre>
    
//     <h2>进阶技巧</h2>
//     <p>在实际开发中，我们可以将相关逻辑抽离成独立的组合式函数：</p>
//     <pre><code>
// // useCounter.js
// import { ref, computed } from 'vue'

// export function useCounter(initialValue = 0) {
//   const count = ref(initialValue)
//   const doubleCount = computed(() => count.value * 2)
  
//   const increment = () => count.value++
//   const decrement = () => count.value--
  
//   return {
//     count,
//     doubleCount,
//     increment,
//     decrement
//   }
// }
//     </code></pre>
    
//     <h2>总结</h2>
//     <p>组合式 API 极大地提升了 Vue 应用的开发体验和代码质量。合理使用组合式函数可以让你的代码更加模块化、可维护性更强。</p>
//   </div>
// `

// 视频地址（示例数据）
const videoUrl = ref('https://example.com/video.mp4')

// 按钮状态
const publishing = ref(false)
const rejecting = ref(false)
const submittingReject = ref(false)

// 拒绝对话框相关
const rejectDialogVisible = ref(false)
const rejectFormRef = ref(null)
const rejectForm = ref({
  reason: '',
  userId: 0
})
rejectForm.value.userId = route.params.userId
const rejectRules = {
  reason: [
    { required: true, message: '请输入拒绝理由', trigger: 'blur' },
    { min: 5, message: '拒绝理由至少需要5个字符', trigger: 'blur' },
    { max: 200, message: '拒绝理由不能超过200个字符', trigger: 'blur' }
  ]
}

// 确认发布
const handlePublish = async () => {
  try {
    publishing.value = true
    
    const response = viewPublishApplyApi.approve(applicationId)
    if(response.code==200){
      ElMessage.success('publishing view succeed')
      console.log('publishing view succeed')
    }
    
    ElMessage.success('文章发布成功！')
    // 这里可以跳转或刷新页面
    // router.push('/article-list')
    
  } catch (error) {
    ElMessage.error('发布失败，请重试')
  } finally {
    publishing.value = false
  }
}

// 拒绝按钮点击
const handleReject = () => {
  rejectDialogVisible.value = true
  rejectForm.value.reason = ''
  // 清空验证
  rejectFormRef.value?.clearValidate()
}

// 提交拒绝
const submitReject = async () => {
  if (!rejectFormRef.value) return
  
  await rejectFormRef.value.validate(async (valid) => {
    if (valid) {
      submittingReject.value = true
      
      try {
        const response = viewPublishApplyApi.reject(applicationId)

        const response1 = systemMessageNetworkApi.sendSystemMessage(rejectForm.value)
        
        ElMessage.warning(`文章已拒绝，理由：${rejectForm.value.reason}`)
        rejectDialogVisible.value = false
        
        // 这里可以跳转或刷新页面
        // router.push('/article-list')
        
      } catch (error) {
        ElMessage.error('提交失败，请重试')
      } finally {
        submittingReject.value = false
      }
    }
  })
}
const loadData = async()=>{
    try{
        const response = await viewNetworkApi.loadView(viewId)
        if(response.code==200){
            console.log('loading view succeed')
        }
        reason.value = response.data.reason
        attitude.value = response.data.attitude
        author.value = response.data.authorName
        publishTime.value = response.data.createTime     
    }catch{
        console.log('loading view failed')
    }
}

onMounted(()=>{
  loadData()
})
</script>

<style scoped>
.article-check {
  background-color: #f5f7fa;
  padding: 24px;
  min-height: 100vh;
}

.check-container {
  max-width: 1200px;
  margin: 0 auto;
  background-color: #ffffff;
  border-radius: 12px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  overflow: hidden;
}
.title{
  padding: 24px;
  padding-top: 12px;
}

.detail-header {
padding: 24px;
padding-top: 12px;
  margin-bottom: 30px;
  padding-bottom: 20px;
  border-bottom: 2px solid #f0f0f0;
}

.detail-title {
  font-size: 28px;
  font-weight: 600;
  color: #333;
  margin-bottom: 15px;
  line-height: 1.4;
}

.detail-meta {
  display: flex;
  gap: 25px;
  flex-wrap: wrap;
  align-items: center;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 6px;
  color: #666;
  font-size: 14px;
}

.meta-item .el-icon {
  font-size: 16px;
}

.article-preview,
.video-preview {
  padding: 24px;
  border-bottom: 1px solid #ebeef5;
}

.preview-title {
  font-size: 18px;
  font-weight: 600;
  color: #303133;
  margin: 0 0 20px 0;
  padding-bottom: 12px;
  border-bottom: 2px solid #409eff;
  display: inline-block;
}

.article-content {
  font-size: 15px;
  line-height: 1.8;
  color: #2c3e50;
}

/* 文章内容样式 */
.article-content :deep(h1) {
  font-size: 28px;
  margin: 24px 0 16px;
  color: #303133;
  border-bottom: 1px solid #eaecef;
  padding-bottom: 8px;
}

.article-content :deep(h2) {
  font-size: 24px;
  margin: 20px 0 12px;
  color: #303133;
  border-bottom: 1px solid #eaecef;
  padding-bottom: 6px;
}

.article-content :deep(h3) {
  font-size: 20px;
  margin: 16px 0 10px;
  color: #303133;
}

.article-content :deep(p) {
  margin: 12px 0;
  text-align: justify;
}

.article-content :deep(ul) {
  margin: 12px 0;
  padding-left: 24px;
}

.article-content :deep(li) {
  margin: 6px 0;
  line-height: 1.6;
}

.article-content :deep(pre) {
  background-color: #f6f8fa;
  border-radius: 6px;
  padding: 16px;
  overflow-x: auto;
  margin: 16px 0;
}

.article-content :deep(code) {
  font-family: 'SF Mono', Monaco, 'Cascadia Code', 'Roboto Mono', monospace;
  font-size: 13px;
  background-color: #f6f8fa;
  padding: 2px 6px;
  border-radius: 3px;
  color: #e96900;
}

.article-content :deep(pre code) {
  background-color: transparent;
  padding: 0;
  color: #2c3e50;
}

.article-content :deep(blockquote) {
  margin: 16px 0;
  padding: 0 16px;
  color: #6a737d;
  border-left: 4px solid #dfe2e5;
  background-color: #f6f8fa;
  padding: 12px 16px;
  border-radius: 4px;
}

.video-player {
  width: 100%;
  max-height: 500px;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.action-buttons {
  display: flex;
  justify-content: center;
  gap: 24px;
  padding: 32px 24px;
  background-color: #fafafa;
}

.action-buttons .el-button {
  min-width: 140px;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .article-check {
    padding: 16px;
  }
  
  .article-preview,
  .video-preview {
    padding: 16px;
  }
  
  .action-buttons {
    flex-direction: column;
    align-items: center;
    gap: 16px;
  }
  
  .action-buttons .el-button {
    width: 100%;
    max-width: 300px;
  }
  
  .preview-title {
    font-size: 16px;
  }
  
  .article-content {
    font-size: 14px;
  }
  
  .article-content :deep(h1) {
    font-size: 24px;
  }
  
  .article-content :deep(h2) {
    font-size: 20px;
  }
  
  .article-content :deep(h3) {
    font-size: 18px;
  }
}
</style>