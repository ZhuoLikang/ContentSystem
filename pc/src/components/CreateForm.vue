<template>
  <div class="create-form">
    <div class="form-container">
      <!-- Tab 按钮区 -->
      <div class="tab-buttons">
        <button 
          class="tab-btn" 
          :class="{ active: currentTab === 'article' }"
          @click="currentTab = 'article'"
        >
          文章
        </button>
        <button 
          class="tab-btn" 
          :class="{ active: currentTab === 'column' }"
          @click="currentTab = 'column'"
        >
          专栏
        </button>
      </div>      
      <!-- 文章标题输入框 -->
      <div v-if="currentTab == 'article'"  class="create-form__item">
        <label class="create-form__label">请输入标题</label>
        <el-input
          v-model="form.title"
          placeholder="请输入标题"
          class="create-form__input"
        />
      </div>
      
      <!-- 专栏名输入框 -->
      <div class="create-form__item">
        <label class="create-form__label">请输入专栏名</label>
        <el-input
          v-model="form.columnName"
          placeholder="请输入专栏名，例如 “java从入门到精通-第一章-第一单元”"
          class="create-form__input"
        />
      </div>
      
      <!-- 类别选择 -->
      <div class="create-form__item">
        <label class="create-form__label">请选择文章类别</label>
        <div class="create-form-articlecategories">
          <div class="create-form-grid-container">
            <div
              v-for="category in createFormCategories"
              :key="category.id"
              :class="['create-form-grid-item', { 'selected': form.categoryId === category.id }]"
              @click="handleSelectCategory(category.id,category.title)"
            >
              <div class="create-form-item-title">{{ category.title }}</div>
              <div class="create-form-item-desc">{{ category.desc }}</div>
            </div>
          </div>
        </div>
      </div>
      
      <!-- 富文本编辑器 -->
      <div v-if="currentTab == 'article'" class="create-form__item">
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
      <!-- <div class="create-form__item">
        <label v-if="currentTab == 'article'" class="create-form__label">文章描述</label>
        <label v-if="currentTab == 'column'" class="create-form__label">专栏描述</label>
        <el-input
          v-model="form.description"
          type="textarea"
          :rows="4"
          placeholder="请输入文章描述"
          class="create-form__textarea"
        />
        <div class="create-form__hint">可以在个人中心界面编辑</div>
      </div> -->

      <!-- 视频上传区域 - 仅文章模式下显示 -->
      <div v-if="currentTab == 'article'" class="create-form__item">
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
        type="primary"
        @click="debouncPublish"
        class="create-form__submit"
      >
        publish
      </el-button>      
      <el-button
        @click="handleReset"
        class="create-form__reset"
      >
        重置
      </el-button>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive,onMounted } from 'vue'
import { QuillEditor } from '@vueup/vue-quill'
import { ElMessage } from 'element-plus'
import { Delete } from '@element-plus/icons-vue'
import axios from 'axios'
import '@vueup/vue-quill/dist/vue-quill.snow.css'
import { useAuthStore } from '@/store/auth'
import BlotFormatter from 'quill-blot-formatter'
import Quill from 'quill'
import { onBeforeRouteLeave } from 'vue-router'
import { articleNetworkApi } from '@/api/article'
import { columnNetworkApi } from '@/api/column'
import { debounce } from 'lodash-es'
// import 'quill-blot-formatter/dist/quill-blot-formatter.css'
Quill.register('modules/blotFormatter', BlotFormatter)


const userStore = useAuthStore()
// 文章类别数据
const createFormCategories = ref([
  { id: 1, title: '系统专栏', desc: '系统完整汇总知识', icon: '📚' },
  { id: 2, title: '公共', desc: '公共资源', icon: '✍️' },
  { id: 3, title: '故事', desc: '故事给人启迪', icon: '📝' },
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
  categoryId: null,
  categoryName: null,
  content: '',
  description: '',
  videoUrl: '' // 新增视频URL字段
})

let article = {
  title: '',
  column: '',
  categoryName: '',
  content: '',
  description: '',
  videoUrl: '',

  authorId: 0,
  authorName: ''
}

let column ={
  title: '',
  description: '',
  categoryName: '',
  authorId: 0,
  authorName: ''  
}




// 视频上传状态
const videoUploading = ref(false)

// 当前选中的tab，默认为'文章'
const currentTab = ref('article')

let quillInstance = null
// 存储图片上传的映射 { 临时URL: { file, loading: true } }
const pendingImages = new Map()
// 选择文章类别
const handleSelectCategory = (categoryId,categoryName) => {
  if (form.categoryId === categoryId) {
    form.categoryId = null // 取消选择
    form.categoryName = null
  } else {
    form.categoryId = categoryId // 选择
    form.categoryName = categoryName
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
    console.log('执行到const response = await axios.post')
    // 这里替换为你的实际视频上传接口
    const response = await axios.post('http://localhost:8080/api/upload/video', formData, {
      headers: { 'Content-Type': 'multipart/form-data' ,Authorization: `Bearer ${userStore.token}`}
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



const handlePublish = async () => {
  // 表单验证
  if (currentTab.value === 'article') {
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
  if (currentTab.value === 'column') {
    if (!form.columnName.trim()) {
      ElMessage.warning('请输入文章标题')
      return
    }
    

    

  }  
  try {
    
    if(currentTab.value=='article'){
      article.authorId=userStore.userInfo.id
      console.log(userStore.userInfo)
      article.authorName=userStore.userInfo.username
      article.categoryName=form.categoryName
      article.content=form.content
      article.columnName=form.columnName
      article.description=form.description
      article.videoUrl=form.videoUrl
      article.title=form.title
      console.log(article)
      const response = articleNetworkApi.publishArticleByData(article)
      if(response.code==200){
        console.log('提交文章成功')
      }
     
     
    }
    if(currentTab.value=='column'){
      column.authorId=userStore.userInfo.id
      column.authorName=userStore.userInfo.username
      column.categoryName=form.categoryName
      column.columnName=form.columnName
      column.description=form.description
      column.title=form.title
      const response = columnNetworkApi.publishColumn(column)
      if(response.code==200){
        console.log('提交专栏失败')
      }

    }
    

    ElMessage.success('提交成功')
    // handleReset()
  } catch (error) {
    ElMessage.error('提交失败，请重试')
    console.error('提交失败:', error)
  }
}

const debouncPublish = debounce(handlePublish,300,{
  leading: true,
  trailing: false
})
// 重置表单
const handleReset = () => {
  form.title = ''
  form.column = ''
  form.categoryId = null
  form.content = ''
  form.description = ''
  form.videoUrl = ''
}

const onEditorReady = (quill) => {
  quillInstance = quill
  // ========== 1. 禁用粘贴图片（关键！） ==========
  // 监听粘贴事件，阻止图片被粘贴进去
  quill.root.addEventListener('paste', (e) => {
    const items = Array.from(e.clipboardData.items)
    const hasImage = items.some(item => item.type.indexOf('image/') === 0)
    
    if (hasImage) {
      e.preventDefault()
      ElMessage.warning('请使用工具栏的图片按钮上传图片')
      return false
    }
  })  
  // 获取工具栏，自定义图片上传行为
  const toolbar = quill.getModule('toolbar')
  if (toolbar) {
    toolbar.handlers.image = function() {
      const input = document.createElement('input')
      input.setAttribute('type', 'file')
      input.setAttribute('accept', 'image/*')
      input.click()
      
      input.onchange = async () => {
        const file = input.files[0]
        if (!file) return
        
        const range = quill.getSelection(true)
        if (!range) return
        
        try {
          // 1. 转成 Base64 本地URL，立即插入显示
          const localUrl = await fileToBase64(file)
          quill.insertEmbed(range.index, 'image', localUrl)
          quill.setSelection(range.index + 1, 0)
          
          // 2. 标记为上传中
          pendingImages.set(localUrl, { file, uploading: true })
          
          // 3. 异步上传到服务器
          const serverUrl = await uploadImageToServer(file)
          
          // 4. 上传成功后，替换本地URL为服务器URL
          if (serverUrl && pendingImages.has(localUrl)) {
            replaceImageInEditor(localUrl, serverUrl)
            pendingImages.delete(localUrl)
          }
        } catch (error) {
          console.error('图片上传失败:', error)
          ElMessage.error('图片上传失败')
          pendingImages.delete(localUrl)
        }
      }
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


// 将文件转为 Base64（本地预览用）
const fileToBase64 = (file) => {
  return new Promise((resolve, reject) => {
    const reader = new FileReader()
    reader.onload = () => resolve(reader.result)
    reader.onerror = reject
    reader.readAsDataURL(file)
  })
}

// 上传图片到服务器
const uploadImageToServer = async (file) => {
  const formData = new FormData()
  formData.append('file', file)
  
  const response = await axios.post('http://localhost:8080/api/upload/image', formData, {
    headers: { 'Content-Type': 'multipart/form-data' }
  })
  return response.data.url
}

// 替换编辑器中的图片URL
const replaceImageInEditor = (tempUrl, serverUrl) => {
  if (!quillInstance) return
  
  const delta = quillInstance.getContents()
  const newOps = delta.ops.map(op => {
    if (op.insert && op.insert.image === tempUrl) {
      return { insert: { image: serverUrl } }
    }
    return op
  })
  
  quillInstance.setContents({ ops: newOps })
}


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

onBeforeRouteLeave(()=>{
  sessionStorage.setItem('form',JSON.stringify(form))
})

onMounted(()=>{
  const saved = sessionStorage.getItem('form')
  if(saved){
    Object.assign(form,JSON.parse(saved))
  }
})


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
.create-form__reset {
  padding: 10px 24px;
  border-radius: 4px;
  font-weight: 500;
  transition: all 0.3s ease;
}

.create-form__submit:hover {
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(64, 158, 255, 0.3);
}

.create-form__reset:hover {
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

/* 代码块样式覆盖 - 浅灰色背景 */
:deep(.ql-syntax) {
  background-color: #f5f5f5 !important;
  color: #333 !important;
  border: 1px solid #e0e0e0 !important;
  border-radius: 4px !important;
  padding: 12px !important;
  font-family: 'Monaco', 'Menlo', 'Ubuntu Mono', monospace !important;
  font-size: 13px !important;
}

/* 覆盖 highlight.js 的背景色（如果有使用） */
:deep(.hljs) {
  background-color: #f5f5f5 !important;
}

/* 保持深色文字以便在浅灰背景上清晰可见 */
:deep(.ql-syntax .keyword),
:deep(.ql-syntax .hljs-keyword) {
  color: #d73a49 !important;
}

:deep(.ql-syntax .string),
:deep(.ql-syntax .hljs-string) {
  color: #032f62 !important;
}

:deep(.ql-syntax .comment),
:deep(.ql-syntax .hljs-comment) {
  color: #6a737d !important;
}

:deep(.ql-syntax .function),
:deep(.ql-syntax .hljs-function) {
  color: #6f42c1 !important;
}

:deep(.ql-syntax .number),
:deep(.ql-syntax .hljs-number) {
  color: #005cc5 !important;
}

:deep(.ql-syntax .operator),
:deep(.ql-syntax .hljs-operator) {
  color: #d73a49 !important;
}
</style>