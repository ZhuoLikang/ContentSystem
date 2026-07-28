<!-- ProjectItem.vue 子组件：每个项目卡片的展示与交互 -->
<template>
  <div 
    class="project-card" 
    :class="{ 'is-column': item.type === 'column', 'is-article': item.type === 'article' }"
    @click="handleItemClick"
  >
    <!-- 卡片内容 -->
    <div class="card-content">
      <div class="card-header">
        <div v-if="item.title" class="item-name">{{ item.title }}</div>
        <div v-if="item.username" class="item-name">{{ item.username }}</div>
        <!-- <div class="item-type-badge">
          <el-tag :class="tag" :type="success" size="small">已发布</el-tag>
          <el-tag :type="item.type === 'article' ? 'success' : 'warning'" size="small">
            {{ item.type === 'article' ? '文章' : '专栏' }}
          </el-tag>
        </div> -->
      </div>
      <div class="item-desc" v-if="item.description">{{ item.description }}</div>
    </div>
    <div class="footer">
        <div class="meta-info">
          
            <span class="favourite-btn" @click.stop="handleFavouriteClick">{{favouriteFont}}</span>
            <span>{{item.authorName}}</span>
            <span>80收藏</span>
            <span>2024-12-03</span>
        </div>
    </div>

  </div>
</template>

<script setup>
import { ref, nextTick } from 'vue'
const favouriteFont = ref('收藏')
const emit = defineEmits(['click'])
const props = defineProps({
  item: {
    type: Object,
    required: true
  }
})

const handleItemClick = (e) => {
  emit('click', props.item)
}
const handleFavouriteClick = (e)=>{
    favouriteFont.value='已收藏'
    emit('favourite',props.item)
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
    justify-content: flex-end;
    align-items: center;
    padding: 0 16px;
}
.footer .meta-info{
    color: hsl(220, 4%, 58%);
    font-size: small;
    padding: 2px;
    padding-bottom: 6px;
}
.footer .meta-info span{
    padding: 3px;
    padding-bottom: 10px;
    margin: 4px;
    /* background-color: red; */
    
}

:deep(.tag .el-tag) {
    margin-right: 5px;
}
</style>