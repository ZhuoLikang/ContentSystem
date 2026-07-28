<template>
  <div class="create-view-container" v-loading="isLoading" element-loading-background="transparent">
    <h2>发布看法</h2>
    <el-form :model="viewForm" label-width="100px">
      <el-form-item label="看法" required>
        <el-input 
          v-model="viewForm.attitude" 
          type="textarea" 
          :rows="3" 
          placeholder="请输入您的看法..."
        />
      </el-form-item>

      <el-form-item label="依据理由">
        <!-- <quill-editor v-model:content="viewForm.reason" content-type="html" theme="snow" /> -->
         <div class="editor">
          <QuillEditor
            v-model:content="viewForm.reason"
            content-type="html"
            :modules="modules"
            toolbar="full"
            class="create-form__editor"
            @ready="onEditorReady"
          />  
        </div>       
      </el-form-item>

      <el-form-item>
        <el-button type="primary" @click="handlePublish">发布</el-button>
        <el-button @click="handleReset">重置</el-button>
      </el-form-item>
    </el-form>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { debounce } from 'lodash-es'
import { ElMessage } from 'element-plus'
import { QuillEditor } from '@vueup/vue-quill'
import BlotFormatter from 'quill-blot-formatter'
import Quill from 'quill'
import '@vueup/vue-quill/dist/vue-quill.snow.css'
import { viewNetworkApi } from '@/api/view'
import { viewPublishApplyApi } from '@/api/viewpublishapply'
import { useRoute } from 'vue-router'
import { useAuthStore } from '@/store/auth'
// modules 属于 QuillEditor的配置项
const userStore = useAuthStore()
let quillInstance = null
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
const modules = {
  name: 'blotFormatter', // 名称
  module: BlotFormatter, // 模块
  options: toolbar //工具栏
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

const isLoading = ref(false)
const viewForm = ref({
  attitude: '',
  reason: '',
  topicId: null,
  parentViewId: null,
  userId: 1
})
const route = useRoute()
let topicId = route.params.topicId
viewForm.value.topicId = topicId
viewForm.value.userId = userStore.userInfo.id
console.log(topicId)
// 发布
const _handlePublish = async () => {
  if (!viewForm.value.attitude) {
    ElMessage.warning('请输入看法内容')
    return
  }

  try {
    isLoading.value = true
    const response = await viewNetworkApi.publishViewByData(viewForm.value)
    console.log(response)
    if (response.code === 200) {
      ElMessage.success('发布成功')
      handleReset()
    }
  } catch (error) {
    ElMessage.error('发布失败')
  } finally {
    isLoading.value = false
  }
}
const handlePublish = debounce(_handlePublish, 300)


// 重置
const handleReset = () => {
  viewForm.value = {
    attitude: '',
    reason: '',
    topicId: null,
    parentViewId: null,
    userId: 1
  }
}

// 加载草稿
// const loadDraft = () => {
//   const draft = localStorage.getItem('viewDraft')
//   if (draft) {
//     viewForm.value = JSON.parse(draft)
//   }
// }

// loadDraft()
</script>

<style scoped>
.create-view-container {
  max-width: 800px;
  margin: 0 auto;
  padding: 20px;
  background: white;
  border-radius: 8px;
}
.create-form__editor {
  height: 300px;
  margin-bottom: 10px;
}
.editor{
  width: 100%;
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