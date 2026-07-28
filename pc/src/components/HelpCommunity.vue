<template>
  <div class="help-community-container" v-loading="isLoading" element-loading-background="transparent">
    <div class="tabs-header">
      <div class="tabs">
        <div 
          v-for="tab in tabs" 
          :key="tab.key"
          :class="['tab', { active: activeTab === tab.key }]"
          @click="handleTabClick(tab)"
        >
          {{ tab.label }}
        </div>        
      </div>
    </div>

    <div class="content-area">
      <!-- 浏览需求 -->
      <div v-if="activeTab === 'browse'" class="requirements-list">
        <div class="items-box">
          <div v-for="req in requirements" :key="req.id" class="requirement-item">

            <div class="requirement-content" :class="{ expanded: expandedReqs.has(req.id) }">
              <p><strong>我需求：</strong>{{ req.needContent }}</p>
              <p><strong>我能回报的：</strong>{{ req.rewardContent }}</p>
              <p><strong>联系方式：</strong>{{ req.contactInfo }}</p>
            </div>
            <el-button 
              v-if="isContentLong(req)" 
              type="primary" 
              link 
              @click="toggleReqExpand(req.id)"
            >
              {{ expandedReqs.has(req.id) ? '收起' : '展开' }}
            </el-button>
          </div>
        </div>
        <div v-if="requirements.length>0" class="pagination">
           <el-pagination
             v-model:current-page="currentRequirementsPage"
             v-model:page-size="pageSize"            
             :total="requirementsTotal"
             layout="total, prev, pager, next, jumper"             
             @current-change="handleRequirementsCurrentChange"
           />
         </div>        
        <!-- <div v-if="hasNextRequirements" class="load-more">
          <div class="load-more-button" @click="showMoreRequirements">
            loading more
          </div>
        </div>         -->
      </div>

      <!-- 发布需求 -->
      <div v-if="activeTab === 'publish'" class="publish-form">
        <el-form :model="requirementForm" label-width="100px">
          <el-form-item label="我需求" required>
            <el-input 
              v-model="requirementForm.needContent" 
              type="textarea" 
              :rows="4" 
              placeholder="描述您的需求..."
            />
          </el-form-item>
          <el-form-item label="我能回报的">
            <el-input 
              v-model="requirementForm.rewardContent" 
              type="textarea" 
              :rows="4" 
              placeholder="您能提供什么回报..."
            />
          </el-form-item>
          <el-form-item label="联系方式">
            <el-input v-model="requirementForm.contactInfo" placeholder="QQ/微信/电话等" />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="publishRequirement">发布需求</el-button>
          </el-form-item>
        </el-form>
      </div>

      <!-- 我的需求 -->
      <div v-if="activeTab === 'myrequirements'" class="my-requirements">
        <div class="items-box">
          <div v-for="req in myRequirements" :key="req.id" class="requirement-item">
            <div class="requirement-content" :class="{ expanded: expandedReqs.has(req.id) }">
              <p><strong>我需求：</strong>{{ req.needContent }}</p>
              <p><strong>我能回报的：</strong>{{ req.rewardContent }}</p>
              <p><strong>联系方式：</strong>{{ req.contactInfo }}</p>
            </div>
            <el-button 
              v-if="isContentLong(req)" 
              type="primary" 
              link 
              @click="toggleReqExpand(req.id)"
            >
              {{ expandedReqs.has(req.id) ? '收起' : '展开' }}
            </el-button>            
            <div class="requirement-meta">
              <span>状态: {{ getStatusText(req.status) }}</span>
              <span>发布时间: {{ req.createTime }}</span>
            </div>
            <el-button type="danger" @click="deleteRequirement(req.id)">删除</el-button>
          </div>
        </div>
        <div v-if="myRequirements.length>0" class="pagination">
           <el-pagination
             v-model:current-page="currentMyRequirementsPage"
             v-model:page-size="pageSize"             
             :total="myRequirementsTotal"
             layout="total, prev, pager, next, jumper"             
             @current-change="handleMyRequirementsCurrentChange"
           />
         </div>         
        <!-- <div v-if="hasNextMyRequirements" class="load-more">
          <div class="load-more-button" @click="showMoreMyRequirements">
            loading more
          </div>
        </div>         -->
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { debounce } from 'lodash-es'
import { ElMessage, ElMessageBox } from 'element-plus'
import axios from 'axios'
import { requirementNetworkApi } from '@/api/requirement'
import { useAuthStore } from '@/store/auth'

const tabs = [
  { key: 'browse', label: '浏览需求' },
  { key: 'publish', label: '发布需求' },
  { key: 'myrequirements', label: '我的需求' }
]
const userStore = useAuthStore()
const activeTab = ref('browse')
const requirements = ref([])
const myRequirements = ref([])
const expandedReqs = ref(new Set())
const currentRequirementsPage = ref(1)
const currentMyRequirementsPage = ref(1)
const pageSize = ref(10)
const requirementsTotal = ref(0)
const myRequirementsTotal = ref(0)
const requirementForm = ref({
  title: '',
  needContent: '',
  rewardContent: '',
  contactInfo: '',
  userId: userStore.userInfo.id
})

const hasNextRequirements = ref(false)
const isLoading = ref(false)




const handleTabClick = async(tab)=>{
  activeTab.value = tab.key
  if(tab.key=='browse'){
    loadRequirements()
  }
  if(tab.key=='publish'){
    
  }
  if(tab.key=='myrequirements'){
    loadMyRequirements()
  }  
}



// 加载所有需求
const loadRequirements = async () => {
  // const response = await axios.get('/api/requirements/list')
  // requirements.value = response.data.data || []
  currentRequirementsPage.value = 1
  try{
    isLoading.value = true
    const response = await requirementNetworkApi.loadRequirements(1)
    requirements.value = response.data.records
    requirementsTotal.value = response.data.total
  }catch{

  } finally {
    isLoading.value = false
  }
}
const showMoreRequirements = async()=>{
  try{
    currentRequirementsPage++
    const response = await requirementNetworkApi.loadRequirements()
    requirements.value.push(...response.data.data || [])
    hasNextRequirements.value = hasNextPage(response.data.pages,currentPage)
  }catch{

  }
}


const hasNextMyRequirements = ref(false)
// 加载我的需求
const loadMyRequirements = async () => {
  currentMyRequirementsPage.value = 1
  try{
    isLoading.value = true
    let data = {
      userId: userStore.userInfo.id,
      page: 0
    }
    const response = await requirementNetworkApi.loadMyRequirements(data)
    myRequirements.value = response.data.records
    myRequirementsTotal.value = response.data.total
  }catch{

  } finally {
    isLoading.value = false
  }
}
const showMoreMyRequirements = async()=>{
  try{
    currentMyRequirementsPage++
    const response = await requirementNetworkApi.loadMyRequirements()
    myRequirements.value.push(...response.data.data || [])
    hasNextMyRequirements.value = hasNextPage(response.data.pages,currentPage)
  }catch{

  }
}
// 发布需求
const _publishRequirement = async () => {
  if (!requirementForm.value.needContent) {
    ElMessage.warning('请填写需求内容')
    return
  }

  try {
    isLoading.value = true
    const response = await requirementNetworkApi.createRequirement(requirementForm.value)
    if (response.data.code === 200) {
      ElMessage.success('发布成功')
      requirementForm.value = {
        title: '',
        needContent: '',
        rewardContent: '',
        contactInfo: '',
        userId: 1
      }
      activeTab.value = 'my'
      await loadMyRequirements()
    }
  } catch (error) {
    ElMessage.error('发布失败')
  } finally {
    isLoading.value = false
  }
}
const publishRequirement = debounce(_publishRequirement, 300)

// 删除需求
const _deleteRequirement = async (id) => {
  try {
    await ElMessageBox.confirm('确定要删除这个需求吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    isLoading.value = true
    const response = await requirementNetworkApi.deleteMyRequirement(id)
    if (response.data.code === 200) {
      ElMessage.success('删除成功')
      await loadMyRequirements()
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  } finally {
    isLoading.value = false
  }
}
const deleteRequirement = debounce(_deleteRequirement, 300)

// 判断内容是否过长
const isContentLong = (req) => {
  const content = `${req.needContent}${req.rewardContent}${req.contactInfo}`
  return content.length > 150
}

// 切换展开/收起
const toggleReqExpand = (id) => {
  if (expandedReqs.value.has(id)) {
    expandedReqs.value.delete(id)
  } else {
    expandedReqs.value.add(id)
  }
}

// 获取状态文本
const getStatusText = (status) => {
  const statusMap = { 1: '进行中', 2: '已完成', 3: '已关闭' }
  return statusMap[status] || '未知'
}
const hasNextPage = (pages,currentPage)=>{
  retrun (pages-currentPage)>0
}



const handleMyRequirementsCurrentChange =async (val) => {
  console.log(`当前页: ${val}`)
  // 请求第 val 页的数据
  currentRequirementsPage.value = val
  try{
    isLoading.value = true
    let data = {
      userId: userStore.userInfo.id,
      page: val
    }
    const response = await requirementNetworkApi.loadMyRequirements(data)
    myRequirements.value = response.data.records
    myRequirementsTotal.value = response.data.total
  }catch{

  } finally {
    isLoading.value = false
  }  
}
const handleRequirementsCurrentChange =async (val) => {
  console.log(`当前页: ${val}`)
  // 请求第 val 页的数据
  currentMyRequirementsPage.value = val
  try{
    isLoading.value = true
    const response = await requirementNetworkApi.loadRequirements(val)
    requirements.value = response.data.records
    requirementsTotal.value = response.data.total
  }catch{

  } finally {
    isLoading.value = false
  }  
}





onMounted(() => {
  loadRequirements()
  loadMyRequirements()
})
</script>

<style scoped>
.help-community-container {
  width: 80%;
  height: 75vh;
  margin: 0 auto;
  padding: 20px;
  border: 1px solid greenyellow;
  margin-top: 5vh;
}

.tabs-header {
  display: flex;
  gap: 10px;
  border-bottom: 2px solid #e4e7ed;
  margin: 0 auto;
  margin-bottom: 20px;
  width: 100%;
}
.tabs{
  width: 60%;
  margin: 0 auto;
  display: flex;
  justify-content: space-around;
}
.tab {
  padding: 10px 20px;
  cursor: pointer;
  transition: all 0.3s;
}

.tab:hover {
  color: #409eff;
}

.tab.active {
  color: #409eff;
  border-bottom: 2px solid #409eff;
  margin-bottom: -2px;
}

.requirements-list,
.my-requirements {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.requirement-item {
  background: white;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.requirement-title {
  font-size: 18px;
  font-weight: bold;
  margin-bottom: 10px;
  color: #303133;
}

.requirement-content {
  max-height: 150px;
  overflow: hidden;
  transition: max-height 0.3s;
  color: #606266;
  line-height: 1.6;
}

.requirement-content.expanded {
  max-height: 500px;
}

.requirement-content p {
  margin: 10px 0;
}

.requirement-meta {
  margin: 10px 0;
  color: #909399;
  font-size: 12px;
}

.publish-form {
  background: white;
  padding: 30px;
  border-radius: 8px;
  max-width: 600px;
  margin: 0 auto;
}
.load-more{
  width: 100%;

}
.load-more-button{
  height: 40px;
  width: 80px;
  text-align: center;
  background-color: grey;
  margin: 0 auto;
}

.items-box{
    height: 50vh;
    overflow: auto;
}
.pagination{
    display: flex;
    justify-content: center;
    margin: 0 auto;
}

</style>