<template>
  <div class="rich-text-editor-container">
    <div class="rich-text-editor">
      <!-- 工具栏 -->
      <div class="editor-toolbar" v-if="!disabled">
        <button 
          class="toolbar-btn" 
          @click="handleBold"
          title="加粗"
        >
          <strong>B</strong>
        </button>
        <button 
          class="toolbar-btn" 
          @click="handleItalic"
          title="斜体"
        >
          <em>I</em>
        </button>
        <button 
          class="toolbar-btn" 
          @click="handleUnderline"
          title="下划线"
        >
          <u>U</u>
        </button>
        <button 
          class="toolbar-btn" 
          @click="handleList('bullet')"
          title="无序列表"
        >
          • List
        </button>
        <button 
          class="toolbar-btn" 
          @click="handleList('ordered')"
          title="有序列表"
        >
          1. List
        </button>
        <select 
          class="toolbar-select" 
          v-model="headingLevel"
          @change="handleHeading"
        >
          <option value="">正文</option>
          <option value="1">标题 1</option>
          <option value="2">标题 2</option>
          <option value="3">标题 3</option>
        </select>
        <select 
          class="toolbar-select" 
          v-model="fontSize"
          @change="handleFontSize"
        >
          <option value="">字体大小</option>
          <option value="small">小</option>
          <option value="normal">正常</option>
          <option value="large">大</option>
          <option value="huge">特大</option>
        </select>
        <button 
          class="toolbar-btn color-btn" 
          @click="toggleColorPicker"
          title="文字颜色"
        >
          <span class="color-indicator" :style="{ backgroundColor: textColor }"></span>
          颜色
        </button>
        <div v-if="showColorPicker" class="color-picker">
          <div 
            v-for="color in colorOptions" 
            :key="color"
            class="color-option"
            :style="{ backgroundColor: color }"
            @click="handleTextColor(color)"
          ></div>
        </div>
      </div>
      
      <!-- 编辑器区域 -->
      <div 
        ref="editorContainer" 
        class="editor-content" 
        :class="{ 'disabled': disabled }"
        :contenteditable="!disabled"
        @input="handleInput"
        @click="handleEditorClick"
      ></div>
      
      <!-- 控制按钮 -->
      <div class="editor-controls">
        <button 
          class="control-btn save-btn" 
          @click="handleSave"
          :disabled="disabled"
        >
          {{ isSaving ? '保存中...' : '保存内容' }}
        </button>
        <button 
          class="control-btn toggle-btn" 
          @click="toggleEditor"
          :class="{ 'disabled': isSaving }"
        >
          {{ disabled ? '启用编辑' : '禁用编辑' }}
        </button>
      </div>
      
      <!-- 保存状态提示 -->
      <div v-if="saveStatus" class="save-status" :class="saveStatus.type">
        {{ saveStatus.message }}
      </div>
    </div>
    
    <!-- 预览区域 -->
    <div class="content-preview" v-if="previewContent">
      <h3>内容预览：</h3>
      <div class="preview-content" v-html="previewContent"></div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, watch, nextTick } from 'vue'

// 响应式数据
const editorContainer = ref(null)
const disabled = ref(false)
const isSaving = ref(false)
const saveStatus = ref(null)
const previewContent = ref('')
const headingLevel = ref('')
const fontSize = ref('')
const textColor = ref('#000000')
const showColorPicker = ref(false)

// 颜色选项
const colorOptions = [
  '#000000', '#FF0000', '#00FF00', '#0000FF', 
  '#FFFF00', '#FF00FF', '#00FFFF', '#800000',
  '#808000', '#008000', '#800080', '#008080',
  '#000080', '#808080', '#C0C0C0', '#FFFFFF'
]

// 初始化内容
const initialContent = '<h2>欢迎使用富文本编辑器</h2><p>这是一个基于 Vue 3 的富文本编辑器组件，支持<strong>加粗</strong>、<em>斜体</em>、<u>下划线</u>等多种格式。</p><ul><li>列表项 1</li><li>列表项 2</li></ul><p>您可以尝试编辑内容，然后点击保存。</p>'

// 保存内容到 localStorage
const saveToStorage = (content) => {
  try {
    localStorage.setItem('richTextEditorContent', content)
    return true
  } catch (error) {
    console.error('保存内容失败:', error)
    return false
  }
}

// 从 localStorage 加载内容
const loadFromStorage = () => {
  try {
    return localStorage.getItem('richTextEditorContent') || initialContent
  } catch (error) {
    console.error('加载内容失败:', error)
    return initialContent
  }
}

// 处理输入
const handleInput = (event) => {
  if (!disabled.value) {
    previewContent.value = event.target.innerHTML
  }
}

// 处理编辑器点击
const handleEditorClick = () => {
  if (showColorPicker.value) {
    showColorPicker.value = false
  }
}

// 处理保存
const handleSave = async () => {
  if (disabled.value || !editorContainer.value) return
  
  isSaving.value = true
  const content = editorContainer.value.innerHTML
  
  // 模拟 API 调用延迟
  await new Promise(resolve => setTimeout(resolve, 500))
  
  const success = saveToStorage(content)
  
  if (success) {
    saveStatus.value = {
      type: 'success',
      message: '内容保存成功！'
    }
  } else {
    saveStatus.value = {
      type: 'error',
      message: '内容保存失败，请重试。'
    }
  }
  
  isSaving.value = false
  
  // 3秒后清除状态提示
  setTimeout(() => {
    saveStatus.value = null
  }, 3000)
}

// 切换编辑状态
const toggleEditor = () => {
  if (isSaving.value) return
  disabled.value = !disabled.value
  
  // 如果禁用编辑，保存当前内容
  if (disabled.value) {
    const content = editorContainer.value.innerHTML
    saveToStorage(content)
    previewContent.value = content
    
    saveStatus.value = {
      type: 'info',
      message: '编辑器已禁用，内容已自动保存。'
    }
    
    setTimeout(() => {
      saveStatus.value = null
    }, 3000)
  }
}

// 格式化工具函数
const handleBold = () => {
  document.execCommand('bold', false, null)
}

const handleItalic = () => {
  document.execCommand('italic', false, null)
}

const handleUnderline = () => {
  document.execCommand('underline', false, null)
}

const handleList = (type) => {
  document.execCommand(type === 'bullet' ? 'insertUnorderedList' : 'insertOrderedList')
}

const handleHeading = () => {
  if (headingLevel.value) {
    document.execCommand('formatBlock', false, `<h${headingLevel.value}>`)
  } else {
    document.execCommand('formatBlock', false, '<p>')
  }
}

const handleFontSize = () => {
  let sizeClass = ''
  switch (fontSize.value) {
    case 'small': sizeClass = 'font-small'; break
    case 'large': sizeClass = 'font-large'; break
    case 'huge': sizeClass = 'font-huge'; break
    default: sizeClass = ''; break
  }
  
  if (sizeClass) {
    document.execCommand('styleWithCSS', false, true)
    document.execCommand('fontSize', false, 7) // 使用假值来应用自定义样式
    // 清除默认的 font 标签，添加自定义类
    const selection = window.getSelection()
    if (selection.rangeCount) {
      const range = selection.getRangeAt(0)
      const selectedText = range.extractContents()
      const span = document.createElement('span')
      span.className = sizeClass
      span.appendChild(selectedText)
      range.insertNode(span)
    }
  } else {
    document.execCommand('removeFormat', false, null)
  }
}

const toggleColorPicker = () => {
  showColorPicker.value = !showColorPicker.value
}

const handleTextColor = (color) => {
  textColor.value = color
  document.execCommand('foreColor', false, color)
  showColorPicker.value = false
}

// 初始化编辑器
const initEditor = () => {
  if (editorContainer.value) {
    const savedContent = loadFromStorage()
    editorContainer.value.innerHTML = savedContent
    previewContent.value = savedContent
  }
}

// 监听编辑状态变化
watch(disabled, (newVal) => {
  if (editorContainer.value) {
    editorContainer.value.contentEditable = !newVal
  }
})

// 生命周期钩子
onMounted(() => {
  initEditor()
  
  // 点击外部关闭颜色选择器
  document.addEventListener('click', (e) => {
    if (!e.target.closest('.color-btn') && !e.target.closest('.color-picker')) {
      showColorPicker.value = false
    }
  })
})

onUnmounted(() => {
  document.removeEventListener('click', () => {})
})
</script>

<style scoped>
.rich-text-editor-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 20px;
  min-height: 100vh;
  background-color: #f5f5f5;
}

.rich-text-editor {
  display: flex;
  flex-direction: column;
  margin: auto;
  margin-top: 5vh;
  height: 80vh;
  width: 70%;
  background-color: gold;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.editor-toolbar {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 8px;
  padding: 12px;
  background-color: #333;
  color: white;
  min-height: 60px;
}

.toolbar-btn {
  padding: 6px 12px;
  background-color: #555;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  transition: background-color 0.2s;
}

.toolbar-btn:hover {
  background-color: #777;
}

.toolbar-btn:active {
  background-color: #999;
}

.toolbar-btn.color-btn {
  display: flex;
  align-items: center;
  gap: 6px;
}

.color-indicator {
  width: 16px;
  height: 16px;
  border-radius: 50%;
  border: 1px solid white;
}

.toolbar-select {
  padding: 6px 12px;
  background-color: #555;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
}

.color-picker {
  position: absolute;
  top: 100px;
  left: 50%;
  transform: translateX(-50%);
  display: grid;
  grid-template-columns: repeat(8, 1fr);
  gap: 4px;
  padding: 10px;
  background-color: white;
  border: 1px solid #ccc;
  border-radius: 4px;
  box-shadow: 0 4px 8px rgba(0, 0, 0, 0.2);
  z-index: 100;
}

.color-option {
  width: 24px;
  height: 24px;
  border-radius: 4px;
  cursor: pointer;
  border: 1px solid #ddd;
}

.color-option:hover {
  transform: scale(1.1);
}

.editor-content {
  flex: 1;
  padding: 20px;
  overflow-y: auto;
  background-color: white;
  outline: none;
}

.editor-content.disabled {
  background-color: #f0f0f0;
  color: #666;
  cursor: not-allowed;
}

.editor-content:focus {
  box-shadow: inset 0 0 0 2px #4a9eff;
}

.editor-controls {
  display: flex;
  justify-content: center;
  gap: 20px;
  padding: 15px;
  background-color: #444;
}

.control-btn {
  padding: 10px 24px;
  border: none;
  border-radius: 6px;
  font-weight: bold;
  cursor: pointer;
  transition: all 0.3s;
}

.save-btn {
  background-color: #4CAF50;
  color: white;
}

.save-btn:hover:not(:disabled) {
  background-color: #45a049;
  transform: translateY(-2px);
}

.save-btn:disabled {
  background-color: #cccccc;
  cursor: not-allowed;
}

.toggle-btn {
  background-color: #2196F3;
  color: white;
}

.toggle-btn:hover:not(.disabled) {
  background-color: #0b7dda;
  transform: translateY(-2px);
}

.toggle-btn.disabled {
  background-color: #cccccc;
  cursor: not-allowed;
}

.save-status {
  padding: 10px;
  text-align: center;
  font-weight: bold;
  border-radius: 4px;
  margin: 0 15px 15px;
}

.save-status.success {
  background-color: #d4edda;
  color: #155724;
  border: 1px solid #c3e6cb;
}

.save-status.error {
  background-color: #f8d7da;
  color: #721c24;
  border: 1px solid #f5c6cb;
}

.save-status.info {
  background-color: #d1ecf1;
  color: #0c5460;
  border: 1px solid #bee5eb;
}

.content-preview {
  width: 70%;
  margin-top: 30px;
  padding: 20px;
  background-color: white;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.content-preview h3 {
  margin-top: 0;
  color: #333;
  border-bottom: 2px solid #4CAF50;
  padding-bottom: 10px;
}

.preview-content {
  max-height: 300px;
  overflow-y: auto;
  padding: 15px;
  border: 1px solid #eee;
  border-radius: 4px;
  background-color: #fafafa;
}

/* 字体大小样式 */
.font-small {
  font-size: 12px;
}

.font-large {
  font-size: 18px;
}

.font-huge {
  font-size: 24px;
}

/* 响应式设计 */
@media (max-width: 1024px) {
  .rich-text-editor, .content-preview {
    width: 90%;
  }
}

@media (max-width: 768px) {
  .rich-text-editor {
    height: 70vh;
    margin-top: 2vh;
  }
  
  .editor-toolbar {
    justify-content: center;
  }
  
  .editor-controls {
    flex-direction: column;
    align-items: center;
    gap: 10px;
  }
  
  .control-btn {
    width: 80%;
  }
}
</style>