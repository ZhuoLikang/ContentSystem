<template>
  <div class="browse-detail" v-loading="isLoading" element-loading-background="transparent" v-if="content">
    <!-- 标题区域 -->
    <div class="detail-header">
      <h1 class="detail-title">{{ title }}</h1>
      <div class="detail-meta">
        <span class="meta-item">
          <el-icon><User /></el-icon>
          <span class="meta-text">{{ author }}</span>
        </span>
        <span class="meta-item">
          <el-icon><Calendar /></el-icon>
          <span class="meta-text">{{ formatDate(publishTime) }}</span>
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

    <!-- 内容预览区域 -->
    <div class="preview-content" v-html="content"></div>

    <!-- 视频预览区域 -->
    <div v-if="videoUrl" class="video-preview">
      <video 
        :src="videoUrl" 
        controls 
        controlslist="nodownload"
        preload="metadata"
        class="video-player"
      >
        您的浏览器不支持视频播放
      </video>
    </div>


    <!-- 标签区域 -->
    <div class="detail-tags" v-if="tags && tags.length > 0">
      <el-tag
        v-for="tag in tags"
        :key="tag"
        type="info"
        size="small"
        class="tag-item"
      >
        {{ tag }}
      </el-tag>
    </div>

    <!-- 操作按钮 -->
    <div class="detail-actions">
      <el-button type="success" plain @click="handleLike" :class="{ 'liked': isLiked }">
        <el-icon><Star /></el-icon>
        {{ isLiked ? '已点赞' : '点赞' }} ({{ likeCount }})
      </el-button>
      <!-- <el-button type="info" plain @click="handleCollect" :class="{ 'collected': isCollected }">
        <el-icon><Collection /></el-icon>
        {{ isCollected ? '已收藏' : '收藏' }} ({{ collectCount }})
      </el-button>
      <el-button @click="handleBack">
        <el-icon><Back /></el-icon>
        返回列表
      </el-button> -->
    </div>

    <!-- 评论区域（可选） -->
    <div class="detail-comments" v-if="showComments">
      <h3>评论 ({{ comments.length }})</h3>
      <div class="comment-list">
        <div v-for="comment in comments" :key="comment.id" class="comment-item">
          <div class="comment-header">
            <span class="comment-author">{{ comment.author }}</span>
            <span class="comment-time">{{ formatDate(comment.time) }}</span>
          </div>
          <div class="comment-content">{{ comment.content }}</div>
        </div>
      </div>
    </div>
  </div>

  <!-- 空状态 -->
  <div v-else class="empty-state">
    <el-empty description="暂无内容" />
    <el-button type="primary" @click="handleBack">返回列表</el-button>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { debounce } from 'lodash-es'
import { 
  ElButton, 
  ElTag, 
  ElEmpty,
  ElMessage,
  ElIcon
} from 'element-plus'
import {
  User,
  Calendar,
  FolderOpened,
  View,
  Edit,
  Star,
  Collection,
  Back
} from '@element-plus/icons-vue'
import { articleNetworkApi } from '@/api/article'
import { useRoute } from 'vue-router'
const route = useRoute()
let articleId = route.params.articleId



// 模拟富文本内容数据（在实际应用中，这些数据应该来自API）
const title = ref('示例文章标题')
const author = ref('作者名称')
const publishTime = ref(new Date())
const category = ref('技术文章')
const viewCount = ref(1024)
const content = ref('')
const tags = ref(['Vue3', '富文本', 'Element Plus', '前端开发'])
const likeCount = ref(56)
const collectCount = ref(32)
const isLiked = ref(false)
const isCollected = ref(false)
const comments = ref([])
const showComments = ref(false)
const videoUrl = ref('')
videoUrl.value = 'D:\\手风琴效果.mp4'
const isLoading = ref(false)
// 格式化日期
const formatDate = (date) => {
  if (!date) return ''
  const d = new Date(date)
  return d.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}

// 模拟加载富文本内容
const _loadContent = async() => {
  // 这里模拟从API获取富文本内容
  // 实际应用中，这里应该是调用API获取数据
  content.value = `
    <h1>富文本内容展示示例</h1>
    
    <p>这是一个展示富文本编辑器保存内容的组件示例。</p>
    
    <h2>1. 文章标题</h2>
    <p>富文本编辑器保存的内容会被完整地渲染在这里。</p>
    
    <h2>2. 文字样式</h2>
    <p>可以使用<strong>加粗</strong>、<em>斜体</em>、<u>下划线</u>等文字样式。</p>
    
    <h2>3. 列表展示</h2>
    <h3>有序列表：</h3>
    <ol>
      <li>第一项内容</li>
      <li>第二项内容</li>
      <li>第三项内容</li>
    </ol>
    
    <h3>无序列表：</h3>
    <ul>
      <li>项目一</li>
      <li>项目二</li>
      <li>项目三</li>
    </ul>
    
    <h2>4. 引用和代码</h2>
    <blockquote>
      这是一个引用区块，用于突出显示重要的内容或引用。
    </blockquote>
    
    <pre><code>// 代码示例
function helloWorld() {
  console.log('Hello, ffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffWorld!');
}</code></pre>
    
    <h2>5. 对齐方式</h2>
    <p style="text-align: left;">左对齐文本</p>
    <p style="text-align: center;">居中对齐文本</p>
    <p style="text-align: right;">右对齐文本</p>
    
    <h2>6. 链接和图片</h2>
    <p>访问 <a href="https://example.com" target="_blank">示例网站</a> 了解更多。</p>
    <p>图片展示：</p>
    <p><img src="https://via.placeholder.com/600x300.png/007bff/ffffff?text=示例图片" alt="示例图片" style="max-width: 100%; height: auto; border-radius: 8px;"></p>
    
    <h2>7. 表格示例</h2>
    <table style="width: 100%; border-collapse: collapse;">
      <thead>
        <tr>
          <th style="border: 1px solid #ddd; padding: 8px;">名称</th>
          <th style="border: 1px solid #ddd; padding: 8px;">数量</th>
          <th style="border: 1px solid #ddd; padding: 8px;">价格</th>
        </tr>
      </thead>
      <tbody>
        <tr>
          <td style="border: 1px solid #ddd; padding: 8px;">商品A</td>
          <td style="border: 1px solid #ddd; padding: 8px;">10</td>
          <td style="border: 1px solid #ddd; padding: 8px;">¥100</td>
        </tr>
        <tr>
          <td style="border: 1px solid #ddd; padding: 8px;">商品B</td>
          <td style="border: 1px solid #ddd; padding: 8px;">5</td>
          <td style="border: 1px solid #ddd; padding: 8px;">¥200</td>
        </tr>
      </tbody>
    </table>
    
    <p>感谢阅读这篇文章！</p>
  `

  try {
    isLoading.value = true
    const response = await articleNetworkApi.getArticleById(articleId)
    console.log(response)
    content.value=response.data.content
    title.value = response.data.title
    author.value = response.data.authorName
    publishTime.value = response.data.createTime
  } catch (error) {
    ElMessage.warning('loading article by articleId failed')
  } finally {
    isLoading.value = false
  }
}
const loadContent = debounce(_loadContent, 300)

// 点赞功能
const handleLike = () => {
  if (isLiked.value) {
    likeCount.value--
    ElMessage.info('已取消点赞')
  } else {
    likeCount.value++
    ElMessage.success('点赞成功')
  }
  isLiked.value = !isLiked.value
}

// 收藏功能
const handleCollect = () => {
  if (isCollected.value) {
    collectCount.value--
    ElMessage.info('已取消收藏')
  } else {
    collectCount.value++
    ElMessage.success('收藏成功')
  }
  isCollected.value = !isCollected.value
}


// 返回列表
const handleBack = () => {
  ElMessage.info('返回到列表页面')
  // 实际应用中这里应该是路由跳转
  // router.back() 或 router.push({ name: 'list' })
}

// 模拟加载评论
const loadComments = () => {
  comments.value = [
    { id: 1, author: '用户A', time: new Date('2024-01-15'), content: '这篇文章写得很好！' },
    { id: 2, author: '用户B', time: new Date('2024-01-16'), content: '非常有帮助，谢谢分享！' },
    { id: 3, author: '用户C', time: new Date('2024-01-17'), content: '期待更多这样的内容。' }
  ]
}

// 组件挂载时加载数据
onMounted(() => {
  loadContent()
  loadComments()
})
</script>

<style scoped>
.browse-detail {
  width: 90%;
  max-width: 1000px;
  margin: auto;
  padding: 30px 20px;
  background-color: #fff;
  border-radius: 12px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
}

.detail-header {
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

.preview-content {
  line-height: 1.8;
  font-size: 16px;
  color: #333;
  min-height: 200px;
  margin-bottom: 30px;
}

.preview-content :deep(*) {
  margin-top: 0;
  margin-bottom: 1.2em;
}

.preview-content :deep(h1) {
  font-size: 26px;
  color: #333;
  margin: 25px 0 15px 0;
  padding-bottom: 10px;
  /* border-bottom: 2px solid #409eff; */
}

.preview-content :deep(h2) {
  font-size: 22px;
  color: #444;
  margin: 20px 0 12px 0;
}

.preview-content :deep(h3) {
  font-size: 18px;
  color: #555;
  margin: 18px 0 10px 0;
}

.preview-content :deep(p) {
  text-align: justify;
}

.preview-content :deep(blockquote) {
  border-left: 4px solid #409eff;
  padding: 12px 20px;
  margin: 20px 0;
  background-color: #f0f8ff;
  border-radius: 0 6px 6px 0;
  color: #555;
  font-style: italic;
}

.preview-content :deep(ul),
.preview-content :deep(ol) {
  padding-left: 30px;
  margin: 15px 0;
}

.preview-content :deep(li) {
  margin-bottom: 8px;
}

.preview-content :deep(img) {
  max-width: 100%;
  height: auto;
  border-radius: 8px;
  margin: 15px 0;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.preview-content :deep(a) {
  color: #409eff;
  text-decoration: none;
  transition: color 0.3s;
}

.preview-content :deep(a:hover) {
  color: #79bbff;
  text-decoration: underline;
}

.preview-content :deep(table) {
  width: 100%;
  margin: 20px 0;
  border-collapse: collapse;
  border: 1px solid #ddd;
}

.preview-content :deep(th) {
  background-color: #f5f7fa;
  font-weight: 600;
}

.preview-content :deep(th),
.preview-content :deep(td) {
  padding: 12px 15px;
  border: 1px solid #ddd;
}

.preview-content :deep(pre) {
  background-color: #f5f5f5;
  padding: 15px;
  border-radius: 6px;
  overflow-x: auto;
  font-family: 'Consolas', 'Monaco', monospace;
  font-size: 14px;
  margin: 15px 0;
}

.preview-content :deep(code) {
  background-color: #f5f5f5;
  padding: 2px 6px;
  border-radius: 4px;
  font-family: 'Consolas', 'Monaco', monospace;
}

.detail-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  margin-bottom: 30px;
  padding-top: 20px;
  border-top: 1px solid #f0f0f0;
}

.tag-item {
  transition: all 0.3s;
}

.tag-item:hover {
  transform: translateY(-2px);
}

.detail-actions {
  display: flex;
  gap: 15px;
  margin-top: 30px;
  padding-top: 20px;
  border-top: 1px solid #f0f0f0;
}

.detail-actions .el-button {
  padding: 10px 20px;
  border-radius: 6px;
}

.detail-actions .el-button:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(64, 158, 255, 0.2);
}

.detail-actions .liked {
  background-color: #fff2f0;
  border-color: #ffccc7;
  color: #ff4d4f;
}

.detail-actions .collected {
  background-color: #f6ffed;
  border-color: #b7eb8f;
  color: #52c41a;
}

.detail-comments {
  margin-top: 40px;
  padding-top: 30px;
  border-top: 2px solid #f0f0f0;
}

.detail-comments h3 {
  font-size: 20px;
  color: #333;
  margin-bottom: 20px;
}

.comment-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.comment-item {
  padding: 15px;
  background-color: #f9f9f9;
  border-radius: 8px;
  border: 1px solid #eee;
}

.comment-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

.comment-author {
  font-weight: 600;
  color: #333;
}

.comment-time {
  font-size: 12px;
  color: #999;
}

.comment-content {
  color: #555;
  line-height: 1.6;
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 60vh;
}


.video-preview {
  position: relative;
  width: 100%;
  margin-top: 15px;
  border-radius: 8px;
  overflow: hidden;
  background-color: #f5f7fa;
  border: 1px solid #dcdfe6;
}
.video-player {
  width: 100%;
  /* max-height: 400px; */
  display: block;
  background-color: #000;
}
</style>