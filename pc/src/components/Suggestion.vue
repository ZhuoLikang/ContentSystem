<template>
  <div class="suggestion-container" v-loading="isLoading" element-loading-background="transparent">
    <h2>意见建议</h2>
    <el-form :model="suggestionForm" label-width="100px">

      <el-form-item label="建议内容" required>
        <el-input 
          v-model="suggestionForm.content" 
          type="textarea" 
          :rows="6" 
          placeholder="请详细描述您的建议..."
        />
      </el-form-item>


      <el-form-item>
        <el-button type="primary" @click="submitSuggestion">提交建议</el-button>
        <el-button @click="resetForm">重置</el-button>
      </el-form-item>
    </el-form>


  </div>
</template>

<script setup>
import { debounce } from 'lodash-es'
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import axios from 'axios'
import { systemMessageNetworkApi } from '@/api/systemmessage'
const userId = 0
const suggestionForm = ref({
  content: '',
  userId: 0
})

const suggestions = ref([])
const isLoading = ref(false)

// 提交建议
const _submitSuggestion = async () => {
  if (!suggestionForm.value.title || !suggestionForm.value.content) {
    ElMessage.warning('请填写建议标题和内容')
    return
  }

  try {
    isLoading.value = true
    const response = await systemMessageNetworkApi.sendSystemMessage(suggestionForm.value)
    if (response.code === 200) {
      ElMessage.success('建议提交成功')
      resetForm()
      
    }
  } catch (error) {
    ElMessage.error('提交失败')
  } finally {
    isLoading.value = false
  }
}
const submitSuggestion = debounce(_submitSuggestion, 300)

// 重置表单
const resetForm = () => {
  suggestionForm.value = {
    title: '',
    category: '',
    content: '',
    contactInfo: '',
    userId: 1
  }
}

</script>

<style scoped>
.suggestion-container {
  max-width: 800px;
  margin: 0 auto;
  padding: 20px;
}

.suggestions-list {
  margin-top: 50px;
}

.suggestion-item {
  background: #f5f7fa;
  padding: 20px;
  border-radius: 8px;
  margin-bottom: 15px;
}

.suggestion-title {
  font-size: 16px;
  font-weight: bold;
  margin-bottom: 10px;
}

.suggestion-content {
  color: #606266;
  line-height: 1.6;
  margin-bottom: 10px;
}

.suggestion-meta {
  display: flex;
  gap: 20px;
  color: #909399;
  font-size: 12px;
}
</style>