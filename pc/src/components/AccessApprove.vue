<template>
  <div class="application-list">
    <div class="list-container" v-loading="isLoading">
      <div class="title-container">
        <h3 class="list-title">申请列表</h3>
      </div>
      <div class="tab-buttons">
        <button 
          class="tab-btn" 
          :class="{ active: currentTab === 'systemDiskApply' }"
          @click="debounceShowDiskApplications"
        >
          系统盘申请
        </button>        
        <button 
          class="tab-btn" 
          :class="{ active: currentTab === 'articlePublish' }"
          @click="debounceShowArticleApplications"
        >
          文章发布申请
        </button>
        <button 
          class="tab-btn" 
          :class="{ active: currentTab === 'columnPublish' }"
          @click="debounceShowColumnApplications"
        >
          专栏发布申请
        </button>        
        <button 
          class="tab-btn" 
          :class="{ active: currentTab === 'viewPublish' }"
          @click="debounceShowViewApplications"
        >
          看法发布申请
        </button>
        <button 
          class="tab-btn" 
          :class="{ active: currentTab === 'topicPublish' }"
          @click="debounceShowTopicApplications"
        >
          话题发布申请
        </button>   
        <button 
          class="tab-btn" 
          :class="{ active: currentTab === 'requirementPublish' }"
          @click="debounceShowRequirements"
        >
          需求发布申请
        </button>             
      </div>        
      
      <div class="application-items">

        <div v-if="currentTab==='systemDiskApply'" class="disk-items-container">
          <div class="items-box">
          <div 
            v-for="application in diskApplications" 
            :key="application.id" 
            class="application-item"
            @mouseenter="application.showActions = true"
            @mouseleave="application.showActions = false"
          >
            <div class="application-content">
              <div class="application-reason">
                <span class="value">{{ application.reason }}</span>
              </div>
              <div class="application-info">
                <div class="info-item">
                  <span class="label">联系方式：</span>
                  <span class="value">{{ application.contact }}</span>
                </div>
                <div class="info-item">
                  <span class="label">申请时间：</span>
                  <span class="value">{{ application.time }}</span>
                </div>
              </div>
            </div>

            <div class="application-actions" :class="{ 'show': application.showActions }">
              <div class="button-container">
                <el-button 
                  type="success" 
                  size="small"
                  :loading="application.approving === 'approve'"
                  @click="debounceHandleApprove(application)"
                >
                  同意
                </el-button>
                <el-button 
                  type="danger" 
                  size="small"
                  :loading="application.approving === 'reject'"
                  @click="debounceHandleReject(application)"
                >
                  拒绝
                </el-button>
              </div>
            </div>
          </div>
          </div>
          <div class="pagination">
             <el-pagination
               v-model:current-page="currentDiskPage"
               v-model:page-size="pageSize"               
               :total="diskTotal"
               layout="total,prev, pager, next, jumper"               
               @current-change="debounceHandleDiskCurrentChange"
             />
           </div>          
        </div>

        <div v-if="currentTab==='columnPublishApply'" class="disk-items-container">
          <div class="items-box">
            <div 
              v-for="application in columnApplications" 
              :key="application.id" 
              class="application-item"
              @mouseenter="application.showActions = true"
              @mouseleave="application.showActions = false"
            >
              <div class="application-content">
                <div class="application-reason">
                  <span class="value">{{ application.columnName }}</span>
                </div>
                <div class="application-info">
                  <div class="info-item">
                    <span class="label">申请时间：</span>
                    <span class="value">{{ application.time }}</span>
                  </div>
                </div>
              </div>

              <div class="application-actions" :class="{ 'show': application.showActions }">
                <div class="button-container">
                  <el-button 
                    type="success" 
                    size="small"
                    :loading="application.approving === 'approve'"
                    @click="debounceHandleApprove(application)"
                  >
                    同意
                  </el-button>
                  <el-button 
                    type="danger" 
                    size="small"
                    :loading="application.approving === 'reject'"
                    @click="debounceHandleReject(application)"
                  >
                    拒绝
                  </el-button>
                </div>
              </div>
            </div>
          </div>
          <div class="pagination">
             <el-pagination
               v-model:current-page="currentColumnPage"
               v-model:page-size="pageSize"               
               :total="columnTotal"
               layout="total,prev, pager, next, jumper"               
               @current-change="debounceHandleColumnCurrentChange"
             />
           </div>          
        </div>
        
        <div v-if="currentTab==='articlePublishApply'" class="article-items-container">
          <div class="items-box">
          <div 
            v-for="application in articleApplications" 
            :key="application.id" 
            class="application-item"
            @click="enterArticleChecking(application)"
            @mouseenter="application.showActions = true"
            @mouseleave="application.showActions = false"
          >
            <div class="application-content">
              <div class="application-reason">
                <span class="value">{{ application.title }}</span>
              </div>
              <div class="application-info">
                <div class="info-item">
                  <span class="label">申请时间：</span>
                  <span class="value">{{ application.time }}</span>
                </div>
              </div>
            </div>
          
          </div>
          </div>
          <div class="pagination">
             <el-pagination
               v-model:current-page="currentArticlePage"
               v-model:page-size="pageSize"               
               :total="articleTotal"
               layout="total,prev, pager, next, jumper"               
               @current-change="debounceHandleArticleCurrentChange"
             />
           </div>          
        </div>

        <div v-if="currentTab==='topicPublishApply'" class="topic-items-container">
          <div class="items-box">
          <div             
            v-for="application in topicApplications" 
            :key="application.id" 
            class="application-item"
            @mouseenter="application.showActions = true"
            @mouseleave="application.showActions = false"            
          >
            <div class="application-content">
              <div class="application-reason">
                <span class="value">{{ application.content }}</span>
              </div>
              <div class="application-info">
                <div class="info-item">
                  <span class="label">申请时间：</span>
                  <span class="value">{{ application.time }}</span>
                </div>
              </div>
            </div>
            <div class="application-actions" :class="{ 'show': application.showActions }">
              <div class="button-container">
                <el-button 
                  type="success" 
                  size="small"
                  :loading="application.approving === 'approve'"
                  @click="debounceHandleApprove(application)"
                >
                  同意
                </el-button>
                <el-button 
                  type="danger" 
                  size="small"
                  :loading="application.approving === 'reject'"
                  @click="debounceHandleReject(application)"
                >
                  拒绝
                </el-button>
              </div>
            </div>        
          </div>
          </div>
          <div class="pagination">
             <el-pagination
               v-model:current-page="currentTopicPage"
               v-model:page-size="pageSize"               
               :total="topicTotal"
               layout="total,prev, pager, next, jumper"               
               @current-change="debounceHandleTopicCurrentChange"
             />
           </div>          
        </div>

        <div v-if="currentTab==='viewPublishApply'" class="view-items-container">
          <div class="items-box">
          <div 
            
            v-for="application in viewApplications" 
            :key="application.id" 
            class="application-item"
            @click="enterViewChecking(application)"
            @mouseenter="application.showActions = true"
            @mouseleave="application.showActions = false"
          >
            <div class="application-content">
              <div class="application-reason">
                <span class="value">{{ application.attitude }}</span>
              </div>
              <div class="application-info">
                <div class="info-item">
                  <span class="label">申请时间：</span>
                  <span class="value">{{ application.time }}</span>
                </div>
              </div>
            </div>
          
          </div>
          </div>
          <div class="pagination">
             <el-pagination
               v-model:current-page="currentViewPage"
               v-model:page-size="pageSize"               
               :total="viewTotal"
               layout="total,prev, pager, next, jumper"               
               @current-change="debounceHandleViewCurrentChange"
             />
           </div>          
        </div>

        <div v-if="currentTab==='requirementPublishApply'" class="requirement-items-container">
          <div class="items-box">
          <div 
            v-for="req in requirements" 
            :key="req.id" 
            class="application-item"
            @mouseenter="req.showReqActions = true"
            @mouseleave="req.showReqActions = false"            
          >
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
            <div class="application-actions" :class="{ 'show': req.showReqActions }">
              <div class="button-container">
                <el-button 
                  type="success" 
                  size="small"
                  @click="debounceHandleApprove(application)"
                >
                  同意
                </el-button>
                <el-button 
                  type="danger" 
                  size="small"
                  @click="debounceHandleReject(application)"
                >
                  拒绝
                </el-button>
              </div>
            </div>         
          </div>
          </div>
          <div class="pagination">
             <el-pagination
               v-model:current-page="currentRequirementPage"
               v-model:page-size="pageSize"               
               :total="requirementTotal"
               layout="total,prev, pager, next, jumper"               
               @current-change="debounceHandleRequirementCurrentChange"
             />
           </div>          
        </div>        
      </div>
    </div>
    <!-- 拒绝对话框 -->
    <el-dialog
      v-model="rejectDialogVisible"
      title="拒绝理由"
      width="500px"
      :close-on-click-modal="false"
      :close-on-press-escape="false"
    >
      <el-form :model="rejectForm" :rules="rejectRules" ref="rejectFormRef">
        <el-form-item prop="reason">
          <el-input
            v-model="systemMessage.reason"
            type="textarea"
            :rows="5"
            placeholder="请输入拒绝理由..."
            maxlength="200"
            show-word-limit
          />
        </el-form-item>
      </el-form>
      
      <template #footer>
        <el-button @click="rejectDialogVisible = false">取消</el-button>
        <el-button 
          type="primary" 
          :loading="submittingReject"
          @click="debounceSubmitReject"
        >
          确认
        </el-button>
      </template>
    </el-dialog>    
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { systemMessageNetworkApi } from '@/api/systemmessage'
import { systemDiskApplyNetworkApi } from '@/api/systemdiskapply'
import { userNetworkApi } from '@/api/user'
import { topicPublishApplyApi } from '@/api/topicpublishapply'
import { viewNetworkApi } from '@/api/view'
import { requirementNetworkApi } from '@/api/requirement'
import { requirementPublishApplyApi } from '@/api/requirementpublishapply'
import { viewPublishApplyApi } from '@/api/viewpublishapply'
import { articlePublishApplyNetworkApi } from '@/api/articlepublishapply'
import { columnPublishApplyApi } from '@/api/columnpublishapply'

// 防抖函数
import { debounce } from 'lodash-es'

const expandedReqs = ref(new Set())
const submittingReject = ref(false)
const currentTab = ref('systemDiskApply')
const currentUserId = ref(0)
const diskApplications = ref([])
const columnApplications = ref([])
const articleApplications = ref([])
const topicApplications = ref([])
const viewApplications = ref([])
const requirements = ref([])
const currentApplicationId = ref(0)

// Loading 状态
const isLoading = ref(false)

// 拒绝对话框相关
const rejectDialogVisible = ref(false)
const systemMessage = ref({
  content: '',
  userId: 0
})


const pageSize = ref(12)
const diskTotal = ref(0)
const columnTotal = ref(0)
const articleTotal = ref(0)
const topicTotal = ref(0)
const viewTotal = ref(0)
const requirementTotal = ref(0)

const showReqActions = ref(false)
// 申请数据
const applications = ref([
  {
    id: 1,
    reason: '需要安装大型开发工具和数据库，当前系统盘空间不足',
    contact: '13812345678',
    time: '2024-01-15 14:30:25',
    status: 'pending',
    showActions: false,
    approving: null
  },
  {
    id: 2,
    reason: '用于部署测试环境和缓存服务，需要额外的存储空间',
    contact: 'zhangsan@example.com',
    time: '2024-01-15 10:15:42',
    status: 'pending',
    showActions: false,
    approving: null
  },
  {
    id: 3,
    reason: '项目需要安装Docker和多个容器镜像，现有空间不足',
    contact: '13898765432',
    time: '2024-01-14 22:45:18',
    status: 'pending',
    showActions: false,
    approving: null
  },
  {
    id: 4,
    reason: '需要存储大量日志文件和数据分析结果',
    contact: 'lisi@example.com',
    time: '2024-01-14 16:20:33',
    status: 'pending',
    showActions: false,
    approving: null
  },
  {
    id: 5,
    reason: '用于安装机器学习框架和数据集，需要较大存储空间',
    contact: '13900123456',
    time: '2024-01-13 09:05:17',
    status: 'pending',
    showActions: false,
    approving: null
  },
  {
    id: 6,
    reason: '用于安装机器学习框架和数据集，需要较大存储空间',
    contact: '13900123456',
    time: '2024-01-13 09:05:17',
    status: 'pending',
    showActions: false,
    approving: null
  },
  {
    id: 4,
    reason: '需要存储大量日志文件和数据分析结果',
    contact: 'lisi@example.com',
    time: '2024-01-14 16:20:33',
    status: 'pending',
    showActions: false,
    approving: null
  },
  {
    id: 5,
    reason: '用于安装机器学习框架和数据集，需要较大存储空间',
    contact: '13900123456',
    time: '2024-01-13 09:05:17',
    status: 'pending',
    showActions: false,
    approving: null
  },
  {
    id: 6,
    reason: '用于安装机器学习框架和数据集，需要较大存储空间',
    contact: '13900123456',
    time: '2024-01-13 09:05:17',
    status: 'pending',
    showActions: false,
    approving: null
  }     
])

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

// 处理同意 - 原始函数
const handleApprove = async (application) => {
  currentUserId.value = application.userId
  try {
    if(currentTab.value=='systemDiskApply'){
      currentApplicationId.value = application.id
      console.log(application)
      const response = await systemDiskApplyNetworkApi.approve(currentApplicationId.value)
      if(response.code==200){
        console.log('approving diskapply succeed')
      }
      // 从列表中移除
      const index = diskApplications.value.findIndex(item => item.id === application.id)
      if (index !== -1) {
        diskApplications.value.splice(index, 1)
      }
    }

    if(currentTab.value=='topicPublishApply'){
      const response = await topicPublishApplyApi.approve(currentApplicationId.value)
      if(response.code==200){
        ElMessage.success('succeed')
      }
      // 从列表中移除
      const index = topicApplications.value.findIndex(item => item.id === application.id)
      if (index !== -1) {
        topicApplications.value.splice(index, 1)
      }    
    }

    if(currentTab.value=='columnPublishApply'){
      const response = await columnPublishApplyApi.approve(application.id)
      if(response.code==200){
        ElMessage.success('succeed')
      }
      // 从列表中移除
      const index = columnApplications.value.findIndex(item => item.id === application.id)
      if (index !== -1) {
        columnApplications.value.splice(index, 1)
      }    
    }    

    if(currentTab.value=='requirementPublishApply'){
      const response = await requirementPublishApplyApi.approve(currentApplicationId.value)
      if(response.code==200){
        ElMessage.success('succeed')
      }
      // 从列表中移除
      const index = requirementApplications.value.findIndex(item => item.id === application.id)
      if (index !== -1) {
        requirementApplications.value.splice(index, 1)
      }    
    }     
    
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('操作失败，请重试')
    }
  } finally {
    application.approving = null
  }
}

// 防抖处理同意
const debounceHandleApprove = debounce(handleApprove, 300, {
  leading: true,
  trailing: false
})

// 处理拒绝 - 原始函数
const handleReject = async (application) => {
  try {
    rejectDialogVisible.value=true;
    currentApplicationId.value = application.dd
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('操作失败，请重试')
    }
  } finally {
    application.approving = null
  }
}

// 防抖处理拒绝
const debounceHandleReject = debounce(handleReject, 300, {
  leading: true,
  trailing: false
})

const enterArticleChecking = (application)=>{
  window.open(`http://localhost:5173/articlecheck/${application.articleId}/${application.id}/${application.userId}`)
}

// 提交拒绝 - 原始函数
const submitReject = async()=>{
  if(currentTab.value=='systemDiskApply'){
    const response = await systemDiskApplyNetworkApi.reject(currentApplicationId.value)
    if(response.code==200){
      ElMessage.success('authenticating succeed')
    }
    systemMessage.value.userId = currentUserId
    const response1 = await systemMessageNetworkApi.sendSystemMessage(systemMessage.value) 
    if(response1.code ==200){
      console.log('sending message succeed')
    }   
    // 从列表中移除
    const index = diskApplications.value.findIndex(item => item.id === currentApplicationId.value)
    if (index !== -1) {
      applications.value.splice(index, 1)
    }
  }

  if(currentTab.value=='topicPublish'){
    const response = await columnPublishApplyApi.reject(currentApplicationId.value)
    if(response.data.code==200){
      ElMessage.success('succeed')
    }
    systemMessage.value.userId = currentUserId
    const response1 = await systemMessageNetworkApi.sendSystemMessage(systemMessage.value) 
    if(response1.code ==200){
      console.log('sending message succeed')
    }      
    // 从列表中移除
    const index = columnApplications.value.findIndex(item => item.id === currentApplicationId.value)
    if (index !== -1) {
      columnApplications.value.splice(index, 1)
    }    
  }

  if(currentTab.value=='columnPublish'){
    const response = await topicPublishApplyApi.reject(currentApplicationId.value)
    if(response.code==200){
      ElMessage.success('succeed')
    }
    systemMessage.value.userId = currentUserId
    const response1 = await systemMessageNetworkApi.sendSystemMessage(systemMessage.value) 
    if(response1.code ==200){
      console.log('sending message succeed')
    }      
    // 从列表中移除
    const index = topicApplications.value.findIndex(item => item.id === currentApplicationId.value)
    if (index !== -1) {
      applications.value.splice(index, 1)
    }    
  }

  if(currentTab.value=='requirementPublish'){
    const response = await requirementPublishApplyApi.reject(currentApplicationId)
    if(response.code==200){
      ElMessage.success('succeed')
    }
    systemMessage.value.userId = currentUserId
    const response1 = await systemMessageNetworkApi.sendSystemMessage(systemMessage.value) 
    if(response1.code ==200){
      console.log('sending message succeed')
    }      
    // 从列表中移除
    const index = requirementApplications.value.findIndex(item => item.id === currentApplicationId.value)
    if (index !== -1) {
      applications.value.splice(index, 1)
    }    
  } 

  rejectDialogVisible.value=false     
}

// 防抖提交拒绝
const debounceSubmitReject = debounce(submitReject, 300, {
  leading: true,
  trailing: false
})

// 原始显示函数
const showDiskApplications = ()=>{
  currentTab.value = 'systemDiskApply'
  loadDiskApplication()
}
const showArticleApplications = ()=>{
  currentTab.value = 'articlePublishApply'
  loadArticlePublishApplication()
}
const showColumnApplications = ()=>{
  currentTab.value = 'columnPublishApply'
  loadColumnPublishApplication()
}
const showTopicApplications = ()=>{
  currentTab.value = 'topicPublishApply'
  loadTopicPublishApplication()
}
const showViewApplications = ()=>{
  currentTab.value = 'viewPublishApply'
  loadViewPublishApplication()
}
const showRequirements = ()=>{
  currentTab.value = 'requirementPublishApply'
  loadRequirements()
}

// 防抖显示函数
const debounceShowDiskApplications = debounce(showDiskApplications, 300, {
  leading: true,
  trailing: false
})
const debounceShowArticleApplications = debounce(showArticleApplications, 300, {
  leading: true,
  trailing: false
})
const debounceShowColumnApplications = debounce(showColumnApplications, 300, {
  leading: true,
  trailing: false
})
const debounceShowTopicApplications = debounce(showTopicApplications, 300, {
  leading: true,
  trailing: false
})
const debounceShowViewApplications = debounce(showViewApplications, 300, {
  leading: true,
  trailing: false
})
const debounceShowRequirements = debounce(showRequirements, 300, {
  leading: true,
  trailing: false
})

const enterViewChecking = (application)=>{
  window.open(`http://localhost:5173/viewcheck/${application.viewId}/${application.id}/${application.authorId}`)  
}

let currentDiskPage = 0
const hasNextDisk = ref(false)
const loadDiskApplication = async ()=>{
  isLoading.value = true
  try{
    const response = await systemDiskApplyNetworkApi.getSystemDiskApplications(0)
    diskApplications.value = response.data.records
    diskTotal.value = response.data.total
    console.log(response)
  }catch{
    
  } finally {
    isLoading.value = false
  }
}

const hasNextArticle = ref(false)
let currentArticlePage = 0
const loadArticlePublishApplication = async()=>{
  isLoading.value = true
  try{
    const response = await articlePublishApplyNetworkApi.page(0)
    articleApplications.value=response.data.records
    articleTotal.value = response.data.total
  }catch{

  } finally {
    isLoading.value = false
  }
}

const hasNextColumn = ref(false)
let currentColumnPage = 0
const loadColumnPublishApplication = async()=>{
  isLoading.value = true
  try{
    const response = await columnPublishApplyApi.page(0)
    columnApplications.value=response.data.records
    columnTotal.value = response.data.total   
  }catch{

  } finally {
    isLoading.value = false
  }
}

const hasNextTopic = ref(false)
let currentTopicPage = 0
const loadTopicPublishApplication = async()=>{
  isLoading.value = true
  try{
    const response = await topicPublishApplyApi.page(0)
    topicApplications.value = response.data.records
    topicTotal.value = response.data.total
  }catch{
    console.log(response)
  } finally {
    isLoading.value = false
  }
}

const hasNextView = ref(false)
let currentViewPage = 0
const loadViewPublishApplication = async ()=>{
  isLoading.value = true
  try{
    const response = await viewPublishApplyApi.page(0)
    viewApplications.value = response.data.records
    viewTotal.value = response.data.total
  }catch{
    console.log(response)
  } finally {
    isLoading.value = false
  }
}

const hasNextRequirement = ref(false)
let currentRequirementPage = 0
const loadRequirements = async()=>{
  isLoading.value = true
  try{
    const response = await requirementNetworkApi.loadRequirements(0)
    requirements.value = response.data.records
    requirementTotal.value = response.data.total
  }catch{
    console.log(response)
  } finally {
    isLoading.value = false
  }
}

const hasNextPage = (pages,currentPage)=>{
  return (pages-currentPage)>0
}

// 原始分页处理函数
const handleDiskCurrentChange = async(val) => {
  console.log(`当前页: ${val}`)
  isLoading.value = true
  try{
    const response = await systemDiskApplyNetworkApi.getSystemDiskApplications(val)
    diskApplications.value = response.data.records
    diskTotal.value = response.data.total
    console.log(response)
  }catch{
    
  } finally {
    isLoading.value = false
  }  
}
const handleArticleCurrentChange = async(val) => {
  console.log(`当前页: ${val}`)
  isLoading.value = true
  try{
    const response = await articlePublishApplyNetworkApi.page(val)
    articleApplications.value=response.data.records
    articleTotal.value = response.data.total
  }catch{

  } finally {
    isLoading.value = false
  }
}
const handleColumnCurrentChange = async(val) => {
  console.log(`当前页: ${val}`)
  isLoading.value = true
  try{
    const response = await columnPublishApplyApi.page(val)
    columnApplications.value=response.data.records
    columnTotal.value = response.data.total 
  }catch{

  } finally {
    isLoading.value = false
  }  
}
const handleViewCurrentChange = async(val) => {
  console.log(`当前页: ${val}`)
  isLoading.value = true
  try{
    const response = await viewPublishApplyApi.page(val)
    viewApplications.value = response.data.records
    viewTotal.value = response.data.total
  }catch{
    console.log(response)
  } finally {
    isLoading.value = false
  }  
}
const handleTopicCurrentChange = async(val) => {
  console.log(`当前页: ${val}`)
  isLoading.value = true
  try{
    const response = await topicPublishApplyApi.page(val)
    topicApplications.value = response.data.records
    topicTotal.value = response.data.total
  }catch{
    console.log(response)
  } finally {
    isLoading.value = false
  }
}
const handleRequirementCurrentChange = async(val) => {
  isLoading.value = true
  try{
    const response = await requirementNetworkApi.loadRequirements(val)
    requirements.value = response.data.records
    requirementTotal.value = response.data.total
  }catch{
    console.log(response)
  } finally {
    isLoading.value = false
  }
}

// 防抖分页处理函数
const debounceHandleDiskCurrentChange = debounce(handleDiskCurrentChange, 300, {
  leading: true,
  trailing: false
})
const debounceHandleArticleCurrentChange = debounce(handleArticleCurrentChange, 300, {
  leading: true,
  trailing: false
})
const debounceHandleColumnCurrentChange = debounce(handleColumnCurrentChange, 300, {
  leading: true,
  trailing: false
})
const debounceHandleViewCurrentChange = debounce(handleViewCurrentChange, 300, {
  leading: true,
  trailing: false
})
const debounceHandleTopicCurrentChange = debounce(handleTopicCurrentChange, 300, {
  leading: true,
  trailing: false
})
const debounceHandleRequirementCurrentChange = debounce(handleRequirementCurrentChange, 300, {
  leading: true,
  trailing: false
})
</script>

<style scoped>
.application-list {
  padding: 20px;
  padding-top: 0px;
  min-height: 500px;
  width: 80%;
  margin: 0 auto;
  margin-top: 15px;
}

.list-container {
  max-width: 900px;
  margin: 0 auto;
  background-color: #ffffff;
  border-radius: 8px;
  border: palegreen 1px solid;
}

.list-title {
  font-size: 20px;
  font-weight: 500;
  color: #303133;
  margin: 0 auto;
  padding: 20px 24px;
  padding-top: 5px;
  padding-bottom: 5px;
  border-bottom: 1px solid #ebeef5;
  background-color: #ffffff;
}

.title-container{
  display: flex;
  justify-content: center;
}

.tab-buttons {
  display: flex;
  width: 80%;
  justify-content: space-between;
  gap: 10px;
  border-bottom: 2px solid #eee;
  padding-bottom: 10px;
  margin: 0 auto;
}

.tab-btn {
  padding: 10px 30px;
  font-size: 13px;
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
  margin-bottom: -5px;
}
.application-items {
  max-height: 600px;
  overflow-y: auto;
  overflow-x: hidden;
}
.disk-items-container{
  width: 100%;
}
.article-items-container{
  width: 100%;
}
.topic-items-container{
  width: 100%;
}
.view-items-container{
  width: 100%;
}

.requirement-items-container{
  width: 100%;
}

.application-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px 24px;
  border-bottom: 1px solid #ebeef5;
  transition: all 0.3s ease;
}

.application-item:hover {
  background-color: #fafafa;
  transform: translateX(2px);
}

.application-content {
  width: 70%;
  margin-right: 20px;
}

.application-reason {
  margin-bottom: 12px;
}

.application-reason .label,
.info-item .label {
  font-size: 13px;
  color: #909399;
  font-weight: 500;
  display: inline-block;
  min-width: 70px;
}

.application-reason .value {
  font-size: 14px;
  color: #303133;
  line-height: 1.5;
  font-weight: 500;
}

.application-info {
  display: flex;
  gap: 24px;
  flex-wrap: wrap;
}

.info-item .value {
  font-size: 13px;
  color: #606266;
}

.application-actions {
  display: flex;
  gap: 12px;
  width: 30%;
  opacity: 0;
  transition: all 0.3s ease;
  justify-content: center;
}

.application-actions.show {
  opacity: 1;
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
  font-size: 13px;
}
.empty-state {
  padding: 40px;
  text-align: center;
}

@media (max-width: 768px) {
  .application-item {
    flex-direction: column;
    align-items: flex-start;
    gap: 16px;
  }
  
  .application-content {
    margin-right: 0;
    width: 100%;
  }
  
  .application-info {
    flex-direction: column;
    gap: 8px;
  }
  
  .application-actions {
    width: 100%;
    justify-content: flex-end;
  }
  
  .application-actions.show {
    opacity: 1;
    visibility: visible;
  }
}

.has-more{
  width: 100%;
}
.has-more-button{
  width: 30%;
  text-align: center;
  background-color: grey;
  margin: 0 auto;
  height: 40px;
}

.items-box{
    height: 60vh;
    overflow: auto;
    overflow-x: hidden;
}
.pagination{
    display: flex;
    justify-content: center;
    margin: 0 auto;
}
</style>