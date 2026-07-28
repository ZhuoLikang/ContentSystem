

<template>
    <div  class="function-grid-container">

      <div v-if="currentModal == 'functiongrid'"  class="function-grid">
        <div
          v-for="item in gridItems" 
          :key="item.id"
          class="grid-item"
          :class="{ 'empty': !item.tag }"
          @click="selectItem(item.tag)"
        >
          <div v-if="item.tag" class="item-content">
            <div class="item-header">
              <h3>{{ item.tag }}</h3>
            </div>
            <div class="item-metacontent">
              <p>{{ item.description }}</p>
            </div>
            <div class="item-footer">
              <span class="item-date">添加于: {{ formatDate(item.date) }}</span>
            </div>
          </div>
          <div v-else class="item-placeholder">
            空位 {{ index + 1 }}
          </div>
        </div>
      </div>
      <div v-if="currentModal == 'detailedlist'" class="function-detailed-list">
        <button class="back-button" @click="handleback">返回</button>
        <div
          v-for="item in currentArticlesList"
          :key="item.id"
          class="article-list-item"
          @click="clickArticle(item.id)"
        >
          <div class="title">{{ item.title }}</div>
          <div class="description">{{ item.description }}</div>
          <div class="footer">
            <div class="meta-info">
              <span>收藏：{{ item.favourites }}</span>
              <span>{{item.author}}</span>
            </div>
            <div class="operation">
              <span>点赞</span>
              <span>收藏</span>
            </div>
          </div>
        </div>
      </div>
    </div>
 
</template>

<script setup>
import {
  Check,
  Calendar,
  Clock,
  Location,
  Search,
  Bell,
} from '@element-plus/icons-vue'
import { ref, computed, onMounted,onUnmounted } from 'vue'  
import { ElSelect, ElOption,ElMessage, ElMessageBox } from 'element-plus'
import 'element-plus/dist/index.css'
import { useRouter } from 'vue-router'
import { articleNetworkApi } from '@/api/article'

const router = useRouter()

const currentModal = ref('detailedlist')
const handleback = ()=>{
  currentModal.value = 'functiongrid'
}
const currentArticlesList = ref([{
  id: 123343,
  title: 'Java从入门到精通',
  description: '本文介绍了有关java的很多内容，是一篇不错的好文',
  author: '啸天虎',
  favourites: 333
},
{
  id: 123323,
  title: 'Java从入门到精通',
  description: '本文介绍了有关java的很多内容，是一篇不错的好文',
  author: '啸天虎',
  favourites: 333  
},
{
  id: 123323,
  title: 'Java从入门到精通',
  description: '本文介绍了有关java的很多内容，是一篇不错的好文',
  author: '啸天虎',
  favourites: 333  
},
{
  id: 123323,
  title: 'Java从入门到精通',
  description: '本文介绍了有关java的很多内容，是一篇不错的好文',
  author: '啸天虎',
  favourites: 333  
},
{
  id: 123323,
  title: 'Java从入门到精通',
  description: '本文介绍了有关java的很多内容，是一篇不错的好文',
  author: '啸天虎',
  favourites: 333  
},
{
  id: 123323,
  title: 'Java从入门到精通',
  description: '本文介绍了有关java的很多内容，是一篇不错的好文',
  author: '啸天虎',
  favourites: 333  
},
{
  id: 123323,
  title: 'Java从入门到精通',
  description: '本文介绍了有关java的很多内容，是一篇不错的好文本文介绍了有关java的很多内容，是一篇不错的好文本文介绍了有关java的很多内容，是一篇不错的好文本文介绍了有关java的很多内容，是一篇不错的好文',
  author: '啸天虎',
  favourites: 333  
},
{
  id: 123323,
  title: 'Java从入门到精通',
  description: '本文介绍了有关java的很多内容，是一篇不错的好文',
  author: '啸天虎',
  favourites: 333  
},
{
  id: 123323,
  title: 'Java从入门到精通',
  description: '本文介绍了有关java的很多内容，是一篇不错的好文',
  author: '啸天虎',
  favourites: 333  
},
])

// 初始数据 - 创建3x3网格（9个格子）
const initialGridItems = () => {
  return Array.from({ length: 9 }, (_, i) => {
    // 前几个格子有示例数据
    if (i === 0) return { 
      id: 12321,
      tag: '技术小说', 
      description: '激发即使是跨界者的热情', 
      color: '#4a9eff',
      date: new Date()
    }
    if (i === 1) return {
      id: 12322, 
      tag: '学习理念', 
      description: '传递通用的学习理念', 
      color: '#7b68ee',
      date: new Date()
    }
    if (i === 3) return { 
      id: 12323,
      tag: '数据分析', 
      description: '英语两万词', 
      color: '#7b68ee',
      date: new Date()
    }
    if (i === 2) return { 
      id: 12324,
      tag: 'API bee', 
      description: '系统配置和个性化设置', 
      color: '#32cd32',
      date: new Date()
    }
    if (i === 4) return { 
      id: 12325,
      tag: '留言板', 
      description: '讲一下讲一下你的各种想法', 
      color: '#ff7f50',
      date: new Date()
    }
    if (i === 5) return { 
      id: 12326,
      tag: '未来开发问题体验', 
      description: '这里介绍了就是你未来开发可能会遇到的所有问题---帮你预知未来', 
      color: '#ff7f50',
      date: new Date()
    }
    if (i === 6) return { 
      id: 12327,
      tag: '软件工程生活初体验---文字版', 
      description: '文字方式带你提前体会华南理工大学软件工程友友的开学到毕业的全部关键路程', 
      color: '#ff7f50',
      date: new Date()
    }
    if (i === 7) return { 
      id: 12328,
      tag: '降低知识门槛', 
      description: '通过系统完整化的知识帮助大家尽快到达前沿知识，让更多复杂事物简单化，如操作系统，AI', 
      color: '#ff7f50',
      date: new Date()
    }  
    if (i === 8) return { 
      id: 12329,
      tag: '其它行业知识', 
      description: '让跨界不再困难，并且让跨界产生实际价值', 
      color: '#ff7f50',
      date: new Date()
    }      

    // 其他格子为空
    return { id: 0,tag: '', description: '', color: '', date: null }
  })
}

const gridItems = ref(initialGridItems())


// 格式化日期
const formatDate = (date) => {
  if (!date) return '未设置'
  const d = new Date(date)
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`
}


const selectItem = (tag)=>{
  currentModal.value='functiongrid'
  try{
    const response = articleNetworkApi.getArticlesByTag(tag)
    currentArticlesList.value = response.data.tagArticles
  }catch{
    ElMessage.warning('articles loading failed')
  }
}

const clickArticle = (articleId)=>{
  localStorage.setItem('articleId',JSON.stringify(articleId))
  window.open('http://localhost:5173/browsedetail')

}

// 组件挂载时，如果有空位，可以自动填充更多示例数据
onMounted(() => {
  // 可以在这里添加初始化逻辑
})




</script>

<style scoped>
.function-grid-container {
  /* position: relative; */
  width: 80%;
  max-width: 1200px;
  margin: 0 auto;
  margin-top: 20px;
  padding: 20px;
  font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
  color: #333;
}


.function-grid {
  margin: 0 auto;
  width: 800px;
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
  gap: 10px;
  margin-bottom: 30px;
}

.grid-item {
  border-radius: 12px;
  overflow-y: auto;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
  transition: all 0.3s ease;
  height: 200px;
  display: flex;
  flex-direction: column;
  background-color: white;
  border: 2px solid transparent;
}
.grid-item .item-metacontent{
  overflow-y: auto;
}
.grid-item:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 20px rgba(0, 0, 0, 0.12);
}

.grid-item.empty {
  background-color: #f8f9fa;
  border: 2px dashed #dee2e6;
}

.grid-item.empty .item-placeholder {
  display: flex;
  align-items: center;
  justify-content: center;
  height: 100%;
  color: #adb5bd;
  font-size: 18px;
}

.function-grid-container .item-content {
  padding: 20px;
  height: 100%;
  display: flex;
  flex-direction: column;
  background-color: var(--item-color, #f8f9fa);
}

.function-grid-container .item-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 10px;
}

.function-grid-container .item-header h3 {
  margin: 0;
  color: #0d4a94;
  font-size: 18px;
  flex: 1;
}


.item-content p {
  flex: 1;
  margin: 10px 0;
  color: #555;
  line-height: 1.5;
  overflow: hidden;
  display: -webkit-box;
  
  -webkit-box-orient: vertical;
}

.item-footer {
  margin-top: auto;
  padding-top: 10px;
  border-top: 1px solid rgba(0, 0, 0, 0.05);
}

.item-date {
  font-size: 12px;
  color: #7f8c8d;
}

.add-item {
  background-color: #f8f9fa;
  border: 2px dashed #adb5bd;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.3s ease;
}

.add-item:hover {
  background-color: #e9ecef;
  border-color: #4a9eff;
}

.add-button-content {
  text-align: center;
  color: #495057;
}

.plus-icon {
  font-size: 48px;
  font-weight: 300;
  display: block;
  margin-bottom: 10px;
  color: #4a9eff;
}

.add-button-content p {
  margin: 0;
  font-size: 16px;
  font-weight: 500;
}

/* 弹窗样式 */
.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
  padding: 20px;
}

.modal-content {
  background-color: white;
  border-radius: 12px;
  width: 100%;
  max-width: 500px;
  box-shadow: 0 10px 40px rgba(0, 0, 0, 0.2);
  overflow: hidden;
  animation: modalFadeIn 0.3s ease;
}

@keyframes modalFadeIn {
  from {
    opacity: 0;
    transform: translateY(-20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px 25px;
  background-color: #f8f9fa;
  border-bottom: 1px solid #dee2e6;
}

.modal-header h2 {
  margin: 0;
  color: #2c3e50;
  font-size: 22px;
}

.close-btn {
  background: none;
  border: none;
  font-size: 28px;
  cursor: pointer;
  color: #7f8c8d;
  line-height: 1;
  padding: 0;
  width: 32px;
  height: 32px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 4px;
}

.close-btn:hover {
  background-color: rgba(0, 0, 0, 0.05);
  color: #e74c3c;
}

.modal-body {
  padding: 25px;
}

.form-group {
  margin-bottom: 20px;
}

.form-group label {
  display: block;
  margin-bottom: 8px;
  font-weight: 600;
  color: #495057;
}

.form-group input,
.form-group textarea {
  width: 100%;
  padding: 12px 15px;
  border: 1px solid #ced4da;
  border-radius: 6px;
  font-size: 16px;
  transition: border-color 0.2s;
  box-sizing: border-box;
}

.form-group input:focus,
.form-group textarea:focus {
  outline: none;
  border-color: #4a9eff;
  box-shadow: 0 0 0 3px rgba(74, 158, 255, 0.2);
}

.color-options {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.color-option {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  cursor: pointer;
  border: 3px solid transparent;
  transition: transform 0.2s;
}

.color-option:hover {
  transform: scale(1.1);
}

.color-option.selected {
  border-color: #333;
  transform: scale(1.1);
}

.modal-footer {
  display: flex;
  justify-content: flex-end;
  gap: 15px;
  margin-top: 30px;
}

.btn {
  padding: 12px 24px;
  border: none;
  border-radius: 6px;
  font-size: 16px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s;
}

.btn-cancel {
  background-color: #f8f9fa;
  color: #495057;
}

.btn-cancel:hover {
  background-color: #e9ecef;
}

.btn-confirm {
  background-color: #4a9eff;
  color: white;
}

.btn-confirm:hover:not(:disabled) {
  background-color: #3a8eef;
}

.btn-confirm:disabled {
  background-color: #a0c8ff;
  cursor: not-allowed;
}

.grid-stats {
  text-align: center;
  padding: 15px;
  background-color: #f8f9fa;
  border-radius: 8px;
  color: #495057;
  font-size: 15px;
  margin-top: 20px;
}

/* 响应式调整 */
@media (max-width: 768px) {
  .function-grid {
    grid-template-columns: repeat(auto-fill, minmax(250px, 1fr));
  }
  
  .modal-content {
    max-width: 95%;
  }
}

@media (max-width: 576px) {
  .function-grid {
    grid-template-columns: 1fr;
  }
  
  .modal-footer {
    flex-direction: column;
  }
  
  .btn {
    width: 100%;
  }
}



.function-detailed-list{
  width: 100%;
  position:relative;
  overflow-y: auto;
  height: 80vh;
}
.article-list-item{
  border: 2px solid green;
  width: 80%;
  margin: 0 auto;
  border-radius: 3px;
  padding: 4px;
  margin-bottom: 10px;
  box-shadow: 0 4px 15px rgba(102, 126, 234, 0.4);
}
.article-list-item:hover{
  transform: translateY(-2px);
  background: rgba(255, 255, 255, 0.15);
}
.back-button{
  border: 2px solid yellow;
  position:absolute;
  width: 50px;
}
.article-list-item .description{
  color:#495057;
  font-size: 14px;
  margin-left: 10px;
}
.article-list-item .title{
  margin-left: 10px;
  margin-bottom: 5px;
}
.article-list-item .footer{
  display: flex;
  justify-content: space-between;
  font-size: 14px;
  color: rgb(153, 226, 25);
}
.article-list-item .footer .meta-info{
  margin-top: 5px;
  margin-left: 10px;
}
.article-list-item .footer .operation{
  margin-right: 10px;
  margin-top: 5px;
}
.article-list-item .footer .operation span{
  padding:5px;
}
.article-list-item .footer .meta-info span{
  padding: 5px;
}
</style>
