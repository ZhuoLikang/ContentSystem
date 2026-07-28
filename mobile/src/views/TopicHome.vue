<template>
  <div class="topic-home-page">
    <!-- 顶部导航 -->
    <header class="header">
      <div class="header-content">
        <h1 class="title">话题</h1>
      </div>
    </header>

    <!-- 功能模块入口 -->
    <main class="main-content">
      <!-- 搜索模块入口 -->
      <div class="function-card" @click="$router.push('/topic/search')">
        <div class="function-icon search-icon">
          <el-icon><Search /></el-icon>
        </div>
        <div class="function-info">
          <div class="function-name">搜索</div>
          <div class="function-desc">搜索话题和看法</div>
        </div>
        <div class="arrow">
          <el-icon><ArrowRight /></el-icon>
        </div>
      </div>

      <!-- 浏览模块入口 -->
      <div class="function-card" @click="handleBrowseClick">
        <div class="function-icon browse-icon">
          <el-icon><Compass /></el-icon>
        </div>
        <div class="function-info">
          <div class="function-name">浏览</div>
          <div class="function-desc">浏览热门话题</div>
        </div>
        <div class="arrow">
          <el-icon><ArrowRight /></el-icon>
        </div>
      </div>


    </main>

    <!-- 底部标签栏 -->
    <nav class="tab-bar">
      <div class="tab-item" @click="$router.push('/')">
        <el-icon><Folder /></el-icon>
        <span>浏览</span>
      </div>
      <div class="tab-item" @click="$router.push('/search')">
        <el-icon><Search /></el-icon>
        <span>搜索</span>
      </div>
      <div class="tab-item active">
        <el-icon><Promotion /></el-icon>
        <span>话题</span>
      </div>
      <div class="tab-item" @click="$router.push('/help-community')">
        <el-icon><UserFilled /></el-icon>
        <span>互助社区</span>
      </div>
      <div class="tab-item" @click="$router.push('/story')">
        <el-icon><Reading /></el-icon>
        <span>故事</span>
      </div>
    </nav>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'

const router = useRouter()


function handleBrowseClick() {
  // 浏览功能：显示所有话题列表
  router.push('/topic/detail/0')
}



</script>

<style scoped>
.topic-home-page {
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
  padding: 16px 16px 12px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.title {
  font-size: 20px;
  font-weight: 600;
  color: var(--text-primary);
  margin: 0;
}

.main-content {
  flex: 1;
  overflow-y: auto;
  padding-bottom: 70px;
  -webkit-overflow-scrolling: touch;
}

.function-card {
  background: #fff;
  margin: 12px;
  border-radius: 12px;
  padding: 16px;
  display: flex;
  align-items: center;
  gap: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  cursor: pointer;
  transition: all 0.2s;
}

.function-card:active {
  transform: scale(0.98);
  background: #f5f5f5;
}

.function-icon {
  width: 48px;
  height: 48px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
}

.search-icon {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
}

.browse-icon {
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
  color: #fff;
}

.function-info {
  flex: 1;
}

.function-name {
  font-size: 16px;
  font-weight: 600;
  color: var(--text-primary);
  margin-bottom: 4px;
}

.function-desc {
  font-size: 12px;
  color: var(--text-secondary);
}

.arrow {
  color: var(--text-secondary);
}

.section {
  margin-top: 12px;
}

.section-header {
  padding: 12px 16px 8px;
}

.section-title {
  font-size: 15px;
  font-weight: 600;
  color: var(--text-primary);
}

.topic-list,
.view-list {
  padding: 0 12px;
}

.topic-item {
  background: #fff;
  border-radius: 12px;
  padding: 16px;
  margin-bottom: 8px;
  display: flex;
  align-items: center;
  gap: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  cursor: pointer;
  transition: all 0.2s;
}

.topic-item:active {
  transform: scale(0.98);
  background: #f5f5f5;
}

.topic-content {
  flex: 1;
  overflow: hidden;
}

.topic-title {
  font-size: 15px;
  font-weight: 500;
  color: var(--text-primary);
  margin-bottom: 8px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.topic-meta {
  display: flex;
  gap: 12px;
}

.meta-item {
  font-size: 12px;
  color: var(--text-secondary);
  display: flex;
  align-items: center;
  gap: 4px;
}

.view-item {
  background: #fff;
  border-radius: 12px;
  padding: 16px;
  margin-bottom: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  cursor: pointer;
  transition: all 0.2s;
}

.view-item:active {
  transform: scale(0.98);
  background: #f5f5f5;
}

.view-content {
  overflow: hidden;
}

.view-title {
  font-size: 15px;
  font-weight: 500;
  color: var(--text-primary);
  margin-bottom: 8px;
}

.view-preview {
  font-size: 13px;
  color: var(--text-secondary);
  line-height: 1.5;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  /* -webkit-line-clamp: 2; */
  -webkit-box-orient: vertical;
  margin-bottom: 8px;
}

.view-meta {
  display: flex;
  gap: 12px;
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
</style>
