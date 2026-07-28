<template>
  <div class="create-form" v-loading="isLoading" element-loading-background="transparent">
    <div class="form-container">    
      <!-- 文章标题输入框 -->
      <div v-if="currentEditTab == 'article'"  class="create-form__item">
        <label class="create-form__label">文章标题</label>
        <el-input
          v-model="form.title"
          placeholder="请输入文章标题"
          class="create-form__input"
        />
      </div>
      
      <!-- 专栏名输入框 -->
      <div class="create-form__item">
        <label class="create-form__label">专栏名</label>
        <el-input
          v-model="form.columnName"
          placeholder="请输入专栏名，例如 “java从入门到精通-第一章-第一单元”"
          class="create-form__input"
        />
      </div>
      
      <!-- 文章类别选择 -->
      <div class="create-form__item">

        <label class="create-form__label">文章类别</label>
        <div class="create-form-articlecategories">
          <div class="create-form-grid-container">
            <div
              v-for="category in createFormCategories"
              :key="category.id"
              :class="['create-form-grid-item', { 'selected': form.categoryId === category.id }]"
              @click="handleSelectCategory(category)"
            >
              <div class="create-form-item-title">{{ category.title }}</div>
              <div class="create-form-item-desc">{{ category.desc }}</div>
            </div>
          </div>
        </div>
      </div>
      
      <!-- 富文本编辑器 -->
      <div v-if="currentEditTab == 'article'" class="create-form__item">
        <label class="create-form__label">文章内容</label>
        <QuillEditor
          v-model:content="form.content"
          content-type="html"
          :modules="modules"
          toolbar="full"
          class="create-form__editor"
          @ready="onEditorReady"
        />
      </div>
      
      <!-- 描述文本域 -->
      <div class="create-form__item">
        <label v-if="currentEditTab == 'article'" class="create-form__label">文章描述</label>
        <label v-if="currentEditTab == 'column'" class="create-form__label">专栏描述</label>
        <el-input
          v-model="form.description"
          type="textarea"
          :rows="4"
          placeholder="文章描述"
          class="create-form__textarea"
        />
        
      </div>

      <!-- 视频上传区域 - 仅文章模式下显示 -->
      <div v-if="currentEditTab == 'article'" class="create-form__item">
        <label class="create-form__label">上传视频（可选）</label>
        <div class="video-upload-container">
          <el-upload
            class="video-upload"
            action="#"
            :http-request="handleVideoUpload"
            :show-file-list="false"
            accept="video/mp4,video/mov,video/avi,video/mkv,video/webm"
            :before-upload="beforeVideoUpload"
          >
            <el-button type="primary" :loading="videoUploading">
              {{ videoUploading ? '上传中...' : '点击上传视频' }}
            </el-button>
            <template #tip>
              <div class="el-upload__tip">
                支持 mp4/mov/avi/mkv/webm 格式，大小不超过 100MB
              </div>
            </template>
          </el-upload>
          
          <!-- 视频预览区域 -->
          <div v-if="form.videoUrl" class="video-preview">
            <video 
              :src="form.videoUrl" 
              controls 
              controlslist="nodownload"
              preload="metadata"
              class="video-player"
            >
              您的浏览器不支持视频播放
            </video>
            <div class="video-actions">
              <el-button 
                type="danger" 
                size="small" 
                @click="removeVideo"
                circle
                :icon="Delete"
              />
            </div>
          </div>
        </div>
      </div>
    </div>
    
    <!-- 提交按钮 -->
    <div class="create-form__actions">
      <el-button
        v-if="currentEditTab==='article'"
        @click="handlePublish"
        class="create-form__publish"
      >
        发布
      </el-button>      
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { debounce } from 'lodash-es'
import { QuillEditor } from '@vueup/vue-quill'
import { ElMessage } from 'element-plus'
import { Delete } from '@element-plus/icons-vue'
import axios from 'axios'
import '@vueup/vue-quill/dist/vue-quill.snow.css'
import { useAuthStore } from '@/store/auth'
import BlotFormatter from 'quill-blot-formatter'
import Quill from 'quill'
import { articleNetworkApi } from '@/api/article'
// import 'quill-blot-formatter/dist/quill-blot-formatter.css'
Quill.register('modules/blotFormatter', BlotFormatter)

const userStore = useAuthStore()
// 文章类别数据
const createFormCategories = ref([
  { id: 1, title: '系统专栏', desc: '系统完整汇总知识', icon: '📚' },
  { id: 2, title: '诗歌', desc: '诗词歌赋创作', icon: '✍️' },
  { id: 3, title: '散文', desc: '抒情记叙文章', icon: '📝' },
  { id: 4, title: '评论', desc: '观点评论分析', icon: '💬' },
  { id: 5, title: '随笔', desc: '生活感悟记录', icon: '📓' },
  { id: 6, title: '日记', desc: '个人日常记录', icon: '📅' },
  { id: 7, title: '游记', desc: '旅行见闻分享', icon: '🌍' },
  { id: 8, title: '科普', desc: '科学知识普及', icon: '🔬' },
  { id: 9, title: '教程', desc: '技能教学指南', icon: '📖' },
  { id: 10, title: '访谈', desc: '人物对话记录', icon: '🎤' },
  { id: 11, title: '报告', desc: '研究报告分析', icon: '📊' },
  { id: 12, title: '书评', desc: '书籍评价推荐', icon: '⭐' },
  { id: 13, title: '影评', desc: '影视作品评论', icon: '🎬' },
  { id: 14, title: '音乐', desc: '音乐艺术相关', icon: '🎵' },
  { id: 15, title: '绘画', desc: '美术绘画创作', icon: '🎨' },
  { id: 16, title: '摄影', desc: '摄影作品展示', icon: '📸' },
  { id: 17, title: '美食', desc: '烹饪饮食文化', icon: '🍜' },
  { id: 18, title: '健身', desc: '运动健康知识', icon: '💪' },
  { id: 19, title: '科技', desc: '科技前沿动态', icon: '💻' },
  { id: 20, title: '历史', desc: '历史人文研究', icon: '🏛️' }
])

// 表单数据
const form = reactive({
  title: '',
  columnName: '',
  categoryName: null,
  content: '',
  description: '',
  videoUrl: '' // 新增视频URL字段
})

let article = {
  title: '',
  column: '',
  categoryId: '',
  content: '',
  description: '',
  videoUrl: '',

  authorId: 0,
  authorName: ''
}

let column ={
  title: '',
  description: '',

  authorId: 0,
  authorName: ''  
}




// 视频上传状态
const videoUploading = ref(false)
const isLoading = ref(false)

// 当前选中的tab，默认为'文章'
const currentEditTab = ref('article')

let quillInstance = null

// 选择文章类别
const handleSelectCategory = (category) => {
  if (form.categoryName === category.title) {
    form.categoryName = null // 取消选择
  } else {
    form.categoryName = category.title // 选择
  }
}

// 视频上传前的验证
const beforeVideoUpload = (file) => {
  const allowedTypes = ['video/mp4', 'video/mov', 'video/avi', 'video/mkv', 'video/webm']
  const maxSize = 100 * 1024 * 1024 // 100MB
  
  if (!allowedTypes.includes(file.type)) {
    ElMessage.error('请上传正确的视频格式（mp4/mov/avi/mkv/webm）')
    return false
  }
  
  if (file.size > maxSize) {
    ElMessage.error('视频大小不能超过100MB')
    return false
  }
  
  return true
}

// 处理视频上传
const handleVideoUpload = async (options) => {
  const { file } = options
  videoUploading.value = true
  
  const formData = new FormData()
  formData.append('file', file)
  
  try {
    // 这里替换为你的实际视频上传接口
    const response = await axios.post('/api/upload/video', formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
    })
    
    // 假设返回的数据格式为 { url: '视频访问地址' }
    form.videoUrl = response.data.url
    ElMessage.success('视频上传成功')
  } catch (error) {
    console.error('视频上传失败:', error)
    ElMessage.error('视频上传失败，请重试')
  } finally {
    videoUploading.value = false
  }
}

// 移除视频
const removeVideo = () => {
  form.videoUrl = ''
  ElMessage.success('视频已移除')
}

// 提交表单
const _handlePublish = async () => {
  // 表单验证
  if (currentEditTab.value === 'article') {
    if (!form.title.trim()) {
      ElMessage.warning('请输入文章标题')
      return
    }
    
    if (!form.categoryId) {
      ElMessage.warning('请选择文章类别')
      return
    }
    
    if (!form.content.trim()) {
      ElMessage.warning('请输入文章内容')
      return
    }
  }
  if (currentEditTab.value === 'column') {
    if (!form.title.trim()) {
      ElMessage.warning('请输入文章标题')
      return
    }
    
    if (!form.description) {
      ElMessage.warning('请选择文章description')
      return
    }
    
    if (!form.categoryId) {
      ElMessage.warning('请输入文章类别')
      return
    }
  }  
  try {
    isLoading.value = true
    if(currentEditTab=='article'){
      article.authorId=userStore.userInfo.id
      article.authorName=userStore.username
      article.categoryName=form.categoryName
      article.content=form.content
      article.column=form.column
      article.description=form.description
      article.videoUrl=form.videoUrl
      article.title=form.title
      const response = articleNetworkApi.publishArticleByEdit(article)
    }
    if(currentEditTab=='column'){
      column.authorId=userStore.userInfo.id
      column.authorName=userStore.username
      column.categoryName=form.categoryName
      column.description=form.description
      column.title=form.title
      const response = columnNetworkApi.publishColumnByEdit(column)
      
    }
    

    ElMessage.success('提交成功')
    handleReset()
  } catch (error) {
    ElMessage.error('提交失败，请重试')
    console.error('提交失败:', error)
  } finally {
    isLoading.value = false
  }
}
const handlePublish = debounce(_handlePublish, 300)

// 重置表单
const handleReset = () => {
  form.title = ''
  form.column = ''
  form.categoryId = null
  form.content = ''
  form.description = ''
  form.videoUrl = ''
}

// 处理粘贴事件
const onEditorReady = (quill) => {
  quillInstance = quill
  quill.root.addEventListener('paste', handlePaste)
}

const handlePaste = async (event) => {
  const items = Array.from(event.clipboardData.items)
  const imageItem = items.find(item => item.type.indexOf('image/') === 0)
  
  if (imageItem) {
    event.preventDefault()
    
    try {
      const file = imageItem.getAsFile()
      const url = await uploadFile(file, 'image')
      insertMedia(url, 'image')
    } catch (error) {
      console.error('上传失败:', error)
    }
  }
}

// 通用上传函数
const uploadFile = (file, type = 'image') => {
  const formData = new FormData()
  formData.append('file', file)
  
  const uploadUrl = type === 'image' ? '/api/upload/image' : '/api/upload/video'
  
  return axios.post(uploadUrl, formData, {
    headers: { 'Content-Type': 'multipart/form-data' }
  }).then(res => res.data.url)
}

// 插入媒体到编辑器
const insertMedia = (url, type = 'image') => {
  if (!quillInstance) return
  
  const range = quillInstance.getSelection(true)
  quillInstance.insertEmbed(range.index, type, url)
}

// 配置编辑器选项
// const editorOptions = {
//   theme: 'snow',
//   modules: {
//     toolbar: [
//       ['bold', 'italic', 'underline'],
//       [{ 'header': [1, 2, 3] }],
//       [{ 'list': 'ordered' }, { 'list': 'bullet' }],
//       [{ 'align': [] }],
//       ['link', 'image'],
//       ['clean']
//     ],
//         // 添加 blotFormatter 模块配置
//   },
//   placeholder: '请输入文章内容...'
// }


// 声明文本框能使用的工具
const toolbar = ref([
  'background',
  'bold',
  'color',
  'font',
  'code',
  'italic',
  'link',
  'size',
  'strike',
  'script',
  'underline',
  'blockquote',
  'header',
  'indent',
  'list',
  'align',
  'direction',
  'code-block',
  'image',
  'video'
])
// modules 属于 QuillEditor的配置项
const modules = {
  name: 'blotFormatter', // 名称
  module: BlotFormatter, // 模块
  options: toolbar //工具栏
}
</script>

<style scoped>
.create-form {
  display: flex;
  flex-direction: column;
  width: 70%;
  margin: auto;
  margin-top: 2vh;
  background-color: #f8f9fa;
  min-height: 80vh;
  padding: 20px;
  border-radius: 8px;
}

.form-container {
  flex: 1;
}

.create-form__item {
  margin-bottom: 20px;
  width: 100%;
}

.create-form__label {
  display: block;
  margin-bottom: 8px;
  font-weight: 500;
  color: #333;
  font-size: 14px;
}

.create-form__input :deep(.el-input__inner) {
  width: 100%;
  border-radius: 4px;
  transition: border-color 0.3s ease;
}

.create-form__input :deep(.el-input__inner:hover) {
  border-color: #c0c4cc;
}

.create-form__input :deep(.el-input__inner:focus) {
  border-color: #409eff;
  outline: none;
  box-shadow: 0 0 0 2px rgba(64, 158, 255, 0.1);
}

.create-form__textarea :deep(.el-textarea__inner) {
  width: 100%;
  border-radius: 4px;
  border: 1px solid #dcdfe6;
  resize: vertical;
  min-height: 80px;
  font-family: inherit;
  transition: border-color 0.3s ease;
}

.create-form__textarea :deep(.el-textarea__inner:hover) {
  border-color: #c0c4cc;
}

.create-form__textarea :deep(.el-textarea__inner:focus) {
  border-color: #409eff;
  outline: none;
  box-shadow: 0 0 0 2px rgba(64, 158, 255, 0.1);
}

.create-form__editor {
  height: 300px;
  margin-bottom: 10px;
}

.create-form__hint {
  margin-top: 8px;
  font-size: 13px;
  color: #909399;
  font-style: italic;
}

.create-form__actions {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 15px;
  margin-top: 30px;
  padding-top: 20px;
  border-top: 1px solid #e8e8e8;
}

.create-form__submit,
.create-form__publish {
  padding: 10px 24px;
  border-radius: 4px;
  font-weight: 500;
  transition: all 0.3s ease;
}

.create-form__submit:hover {
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(64, 158, 255, 0.3);
}

.create-form__publish:hover {
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.create-form-articlecategories {
  width: 100%;
  background-color: #fff;
}

.create-form-grid-container {
  display: grid;
  grid-template-columns: repeat(5, 1fr);
  gap: 10px;
  margin-top: 10px;
  max-height: 200px;
  overflow-y: auto;
  padding: 5px;
}

.create-form-grid-item {
  background-color: #f8f9fa;
  border: 2px solid #e9ecef;
  border-radius: 8px;
  padding: 15px 10px;
  text-align: center;
  cursor: pointer;
  transition: all 0.3s ease;
  user-select: none;
}

.create-form-grid-item:hover {
  transform: translateY(-5px);
  box-shadow: 0 6px 12px rgba(0, 0, 0, 0.15);
  background-color: #e9ecef;
  border-color: #dee2e6;
}

.create-form-grid-item.selected {
  background-color: #007bff;
  color: white;
  border-color: #0056b3;
  transform: translateY(-2px);
  box-shadow: 0 4px 8px rgba(0, 123, 255, 0.3);
}

.create-form-item-title {
  font-weight: 600;
  font-size: 14px;
  margin-bottom: 5px;
}

.create-form-item-desc {
  font-size: 11px;
  color: #666;
  opacity: 0.8;
}

.create-form-grid-item.selected .create-form-item-desc {
  color: rgba(255, 255, 255, 0.9);
}

.tab-buttons {
  display: flex;
  width: 30%;
  justify-content: space-between;
  gap: 10px;
  border-bottom: 2px solid #eee;
  padding-bottom: 10px;
  margin: 0 auto;
}

.tab-btn {
  padding: 10px 30px;
  font-size: 16px;
  border: none;
  background: none;
  cursor: pointer;
  color: #666;
  border-radius: 6px 6px 0 0;
  transition: all 0.2s;
}

.tab-btn:hover {
  background-color: #f5f5f5;
}

.tab-btn.active {
  color: #2d7aff;
  font-weight: bold;
  border-bottom: 3px solid #2d7aff;
  margin-bottom: -12px;
}

/* 视频上传相关样式 */
.video-upload-container {
  width: 100%;
}

.video-upload {
  margin-bottom: 15px;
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
  max-height: 400px;
  display: block;
  background-color: #000;
}

.video-actions {
  position: absolute;
  top: 10px;
  right: 10px;
  z-index: 10;
}

.el-upload__tip {
  font-size: 12px;
  color: #909399;
  margin-top: 5px;
}
</style>