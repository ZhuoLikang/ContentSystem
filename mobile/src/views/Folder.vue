<template>
  <div class="folder-page" v-loading="loading">
    <!-- 顶部导航 -->
    <header class="header">
      <div class="header-content">
        <div class="left">
          <el-button text @click="$router.back()">
            <el-icon><ArrowLeft /></el-icon>
          </el-button>
        </div>
        <h1 class="title">{{ folderName }}</h1>
        <el-button text @click="$router.push('/search')">
          <el-icon><Search /></el-icon>
        </el-button>
      </div>
    </header>


    <!-- 内容区域 -->
    <main class="main-content">
      <div class="folder-list">
        <!-- 子文件夹 -->
        <div
          v-for="item in subFolders"
          :key="item.id"
          class="folder-card"
          @click="handleItemClick(item)"
        >
          <div class="icon">
            <el-icon><Folder /></el-icon>
          </div>
          <div class="info">
            <div class="name">{{ item.name }}</div>
            <div class="count">
              {{ item.children?.length || 0 }} 个项目
            </div>
          </div>
          <div class="arrow">
            <el-icon><ArrowRight /></el-icon>
          </div>
        </div>

        <!-- 内容项 -->
        <div
          v-for="item in contentItems"
          :key="item.id"
          class="folder-card"
          @click="handleItemClick(item)"
        >
          <div class="icon content-icon">
            <el-icon><Document /></el-icon>
          </div>
          <div class="info">
            <div class="name">{{ item.name }}</div>
            <div class="count">
              {{ formatTime(item.updateTime) }} 更新
              <el-tag v-if="item.video" size="small" type="success">含视频</el-tag>
            </div>
          </div>
          <div class="arrow">
            <el-icon><ArrowRight /></el-icon>
          </div>
        </div>
      </div>

      <!-- 空状态 -->
      <div v-if="items.length === 0 && !loading" class="empty-state">
        <el-icon><FolderOpened /></el-icon>
        <p>此文件夹为空</p>
      </div>
    </main>

    <!-- 底部标签栏 -->
    <nav class="tab-bar">
      <div class="tab-item active">
        <el-icon><Folder /></el-icon>
        <span>浏览</span>
      </div>
      <div class="tab-item" @click="$router.push('/search')">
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
        <span>故事</span>
      </div>
    </nav>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { api } from '@/api'
import { ElMessage } from 'element-plus'

const route = useRoute()
const router = useRouter()

const folderName = ref('')
const items = ref([])
const breadcrumbs = ref([])
const loading = ref(false)

const subFolders = computed(() => {
  return items.value.filter(item => item.type === 'folder')
})

const contentItems = computed(() => {
  return items.value.filter(item => item.type === 'content')
})

onMounted(async () => {
  await loadData()
})

watch(() => route.params.id, async () => {
  await loadData()
})

async function loadData() {
  loading.value = true
  try {
    const folderId = route.params.id || 'root'
    
    const [folderRes, breadcrumbRes] = await Promise.all([
      api.getFolderContent(folderId),
      api.getBreadcrumbs(folderId)
    ])

    if (folderRes.data) {
      folderName.value = folderRes.data.name
      items.value = folderRes.data.children || []
    }
    
    breadcrumbs.value = breadcrumbRes.data || []
  } catch (error) {
    ElMessage.error('加载数据失败')
  } finally {
    loading.value = false
  }
}

function handleItemClick(item) {
  if (item.type === 'folder') {
    router.push(`/folder/${item.id}`)
  } else {
    router.push(`/content/${item.id}`)
  }
}



function formatTime(time) {
  if (!time) return ''
  return time.split(' ')[0]
}
</script>

<style scoped>
.folder-page {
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

.left {
  width: 60px;
}

.title {
  flex: 1;
  font-size: 18px;
  font-weight: 600;
  color: var(--text-primary);
  margin: 0;
  text-align: center;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.breadcrumb-container {
  background: #fff;
  padding: 10px 16px;
  border-bottom: 1px solid var(--border-color);
}

.breadcrumb-link {
  font-size: 13px;
  color: var(--text-secondary);
  cursor: pointer;
}

.breadcrumb-link.active {
  color: var(--primary-color);
  font-weight: 500;
}

.main-content {
  flex: 1;
  overflow-y: auto;
  padding-bottom: 70px;
  -webkit-overflow-scrolling: touch;
}

.folder-list {
  padding-top: 8px;
}

.content-icon {
  color: #67C23A;
}

.count {
  display: flex;
  align-items: center;
  gap: 8px;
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
