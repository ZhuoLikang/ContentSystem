<!-- ProjectItem.vue 子组件：每个项目卡片的展示与交互 -->
<template>
  <div 
    class="project-card" 
    :class="{ 'is-column': item.type === 'column', 'is-article': item.type === 'article' }"
    @click="handleCardClick"
  >
    <!-- 卡片内容 -->
    <div class="card-content">
      <div class="card-header">
        <div v-if="!isRenaming" class="item-name">{{ item.title }}</div>
        <div v-else class="rename-wrapper">
          <el-input 
            v-model="renameValue" 
            size="small" 
            @click.stop 
            @keyup.enter="saveRename"
            ref="renameInputRef"
          />
          <el-button type="primary" size="small" @click.stop="saveRename">保存</el-button>
        </div>
        <div class="item-type-badge">
          <el-tag :class="tag" :type="success" size="small">已发布</el-tag>
          <el-tag :type="item.type === 'article' ? 'success' : 'warning'" size="small">
            {{ item.type === 'article' ? '文章' : '专栏' }}
          </el-tag>
        </div>
      </div>
      <div class="item-desc" v-if="item.description">{{ item.description }}</div>
    </div>
    <div class="footer">
        <div class="meta-info">
            <span>关注</span>
            <span>2024-12-03</span>
        </div>
        <!-- 操作按钮组：悬浮时显示 -->
        <div class="action-buttons">
          <el-button 
            v-if="!item.isRoot" 
            link 
            type="danger" 
            :icon="Delete" 
            @click.stop="handleDelete"
            class="action-btn"
          />
          <el-button  
            link 
            type="primary" 
            :icon="EditPen" 
            @click.stop="handleEdit"
            class="action-btn"
          />      
          <el-button 
            link 
            type="primary" 
            :icon="Edit" 
            @click.stop="handleRename"
            class="action-btn"
          />
        </div>
    </div>

  </div>
</template>

<script setup>
import { ref, nextTick } from 'vue'
import { Delete, Edit,EditPen } from '@element-plus/icons-vue'

const props = defineProps({
  item: {
    type: Object,
    required: true
  }
})

const emit = defineEmits(['delete', 'rename', 'click', 'save-rename','edit'])

// 重命名相关
const isRenaming = ref(false)
const renameValue = ref(props.item.title)
const renameInputRef = ref(null)

const handleDelete = () => {
  emit('delete', props.item)
}

const handleRename = () => {
  if (props.item.isRoot) {
    // 根节点不可重命名，可根据需求决定
    return
  }
  isRenaming.value = true
  renameValue.value = props.item.title
  nextTick(() => {
    renameInputRef.value?.focus()
  })
}
const handleEdit = ()=>{
  emit('edit',props.item)
}
const saveRename = () => {
  const newName = renameValue.value.trim()
  if (!newName) {
    // 名称为空则恢复原样
    isRenaming.value = false
    return
  }
  if (newName !== props.item.title) {
    emit('save-rename', { id: props.item.id, newName })
  }
  isRenaming.value = false
}

const handleCardClick = (e) => {
  // 如果正在重命名，不触发点击
  if (isRenaming.value) return
  emit('click', props.item)
}
</script>

<style scoped>
.project-card {
  position: relative;
  width: 90%;
  background: white;
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
  transition: all 0.2s ease;
  cursor: pointer;
  /* display: inline-flex; */
  flex-direction: column;
  margin-right: 4px;
  vertical-align: top;
  white-space: normal;
  overflow: hidden;
  margin: 0 auto;
  margin-bottom: 5px;
}
.project-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 18px rgba(0, 0, 0, 0.12);
}
/* .project-card.is-article {
  border-left: 4px solid #67c23a;
}
.project-card.is-column {
  border-left: 4px solid #e6a23c;
} */
.card-content {
  padding: 16px;
  flex: 1;
}
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 8px;
}
.item-name {
  font-weight: 600;
  font-size: 16px;
  color: #303133;
  word-break: break-word;
  flex: 1;
  margin-right: 8px;
}
.rename-wrapper {
  display: flex;
  gap: 8px;
  align-items: center;
  flex: 1;
}
.item-desc {
  font-size: 13px;
  color: hsl(220, 4%, 58%);
  line-height: 1.4;
  word-break: break-word;
  margin-top: 8px;
}
.item-type-badge {
  flex-shrink: 0;
}

/* 操作按钮组 - 默认隐藏，悬浮卡片时显示 */
.action-buttons {
  /* position: absolute; */
  bottom: 8px;
  right: 8px;
  display: flex;
  gap: 8px;
  opacity: 0;
  transition: opacity 0.2s;
  background: #ffffffe6;
  border-radius: 20px;
  padding: 4px;
}
.project-card:hover .action-buttons {
  opacity: 1;
}
.action-btn {
  font-size: 18px;
  padding: 4px;
}

.footer{
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 0 16px;
}
.footer .meta-info{
    color: hsl(220, 4%, 58%);
    font-size: small;
    padding: 2px;
}
.footer .meta-info span{
    margin: 4px;
}
:deep(.tag .el-tag) {
    margin-right: 5px;
}
</style>