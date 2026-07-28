<template>
  <div class="content-page" v-loading="loading">
    <!-- 顶部导航 -->
    <header class="header">
      <div class="header-content">
        <el-button text @click="$router.back()">
          <el-icon><ArrowLeft /></el-icon>
        </el-button>
        <h1 class="title">内容详情</h1>
        <div style="width: 60px;"></div>
      </div>
    </header>

    <!-- 内容区域 -->
    <main class="main-content" ref="contentRef">

      <template v-else-if="content">
        <!-- 标题 -->
        <div class="content-header">
          <h1 class="content-title">{{ content.title || content.name }}</h1>
          <div class="content-meta">
            <span v-if="content.createTime">
              <el-icon><Calendar /></el-icon>
              {{ content.createTime }}
            </span>
            <span v-if="content.updateTime">
              <el-icon><Edit /></el-icon>
              更新于 {{ content.updateTime }}
            </span>
          </div>
        </div>

        <!-- 文档部分 -->
        <div class="content-card" v-if="content.content">
          <div class="doc-section">
            <!-- <div class="section-title">
              <el-icon><Document /></el-icon>
              文档
            </div> -->
            <div class="rich-content" v-html="content.content"></div>
          </div>
        </div>

        <!-- 视频部分 -->
        <div class="content-card video-section" v-if="content.video">
          <div class="video-container">
            <div class="section-title">
              <el-icon><VideoPlay /></el-icon>
              视频讲解
            </div>
            <video
              ref="videoRef"
              class="video-player"
              :src="content.video"
              :poster="content.videoPoster"
              controls
              playsinline
              webkit-playsinline
              x5-video-player-type="h5"
              x5-video-player-fullscreen="true"
            >
              您的浏览器不支持视频播放
            </video>
          </div>
        </div>

        <!-- 无视频提示 -->
        <div class="content-card" v-if="!content.video">
          <div class="no-video-tip">
            <el-icon><VideoCamera /></el-icon>
            <p>暂无视频讲解</p>
          </div>
        </div>
      </template>

      <!-- 错误状态 -->
      <div v-else class="empty-state">
        <el-icon><WarningFilled /></el-icon>
        <p>内容不存在或已删除</p>
        <el-button type="primary" @click="$router.back()">返回</el-button>
      </div>
    </main>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { api } from '@/api'
import { ElMessage } from 'element-plus'
import { articleNetworkApi } from '@/api/article'

const route = useRoute()
const router = useRouter()

const content = ref(null)
const loading = ref(false)
const videoRef = ref(null)
const contentRef = ref(null)

onMounted(async () => {
  await loadData()
})

async function loadData() {
  loading.value = true
  try {
    const res = await articleNetworkApi.getArticleById(route.params.id)
    console.log(res)
    if (res.data) {
      content.value = res.data
    } else {
      ElMessage.warning('未找到内容')
    }
  } catch (error) {
    ElMessage.error('加载失败')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.content-page {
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
  padding: 12px 8px;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.title {
  flex: 1;
  font-size: 18px;
  font-weight: 600;
  color: var(--text-primary);
  margin: 0;
  text-align: center;
}

.main-content {
  flex: 1;
  overflow-y: auto;
  -webkit-overflow-scrolling: touch;
  padding-bottom: 20px;
}

.loading-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 60px 20px;
  color: var(--text-secondary);
}

.loading-state .el-icon {
  font-size: 32px;
  margin-bottom: 12px;
}

.content-header {
  background: #fff;
  padding: 20px 16px;
  margin-bottom: 12px;
}

.content-title {
  font-size: 22px;
  font-weight: 600;
  color: var(--text-primary);
  line-height: 1.4;
  margin: 0 0 12px;
}

.content-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 16px;
  font-size: 13px;
  color: var(--text-secondary);
}

.content-meta span {
  display: flex;
  align-items: center;
  gap: 4px;
}

.content-card {
  background: #fff;
  margin: 0 12px 12px;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.doc-section {
  padding: 16px;
}

.section-title {
  font-size: 14px;
  font-weight: 600;
  color: var(--text-secondary);
  margin-bottom: 12px;
  display: flex;
  align-items: center;
  gap: 6px;
}

.video-section .section-title {
  padding: 16px 16px 0;
}

.video-player {
  width: 100%;
  display: block;
  background: #000;
}

.no-video-tip {
  padding: 40px 20px;
  text-align: center;
  color: var(--text-secondary);
}

.no-video-tip .el-icon {
  font-size: 48px;
  color: #dcdfe6;
  margin-bottom: 12px;
}

.no-video-tip p {
  font-size: 14px;
  margin: 0;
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
  margin-bottom: 20px;
}
</style>
