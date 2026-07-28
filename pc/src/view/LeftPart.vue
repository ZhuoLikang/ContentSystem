<template>
  <div class="body">

    <!-- 左侧边栏 -->
    
    <el-aside width="20%" class="sidebar">        

      <el-menu
        height="40vh"
        
        :default-active="activeMenu"
        class="el-menu-vertical"
        background-color="#333"
        text-color="#fff"
        active-text-color="#ffd04b"
      >
        <el-menu-item class="menu-item" index="1" @click="EnterBrowse">                     
            <span>搜索</span>          
        </el-menu-item>
        <el-menu-item class="menu-item" index="2" @click="EnterCreate">                   
            <span>创建</span>
        </el-menu-item>
        <el-menu-item class="menu-item" index="5" @click="enterSystemDisk">
            <span>系统盘</span>
        </el-menu-item>          
        <el-menu-item class="menu-item" index="3" @click="EnterAccessApply">
            <span>权限申请</span>
        </el-menu-item>
        <el-menu-item class="menu-item" index="4" @click="EnterAccessApprove">
            <span>权限审批</span>
        </el-menu-item>
        <el-menu-item class="menu-item" index="8" @click="enterMessageCenter">
            <span>消息中心</span>
        </el-menu-item>
        <!-- 新增审批通知菜单项 -->
        <el-menu-item class="menu-item" index="9" @click="EnterPersonalCenter">
            <span>个人中心</span>
        </el-menu-item>
      </el-menu>

    </el-aside>
    
    <!-- 右侧 -->


<!-- 浏览部分 -->

<!-- <BrowseFirst v-if="currentIndex == '1'"></BrowseFirst> -->



<!--创建文章  -->



<!-- 权限申请 -->
<!-- <AccessApply v-if="currentIndex == '3'"></AccessApply> -->
<!-- 权限审批 -->
<!-- <access-approve v-if="currentIndex == '4'"></access-approve> -->
<!-- 个人中心 -->
<!-- <personal-center v-if="currentIndex == '9'"></personal-center> -->

<RouterView></RouterView>

    


  </div>  
 
</template>

<script setup>
import AccessApply from '@/components/AccessApply.vue'

import { ref, computed,onMounted } from 'vue'  
import { QuillEditor } from '@vueup/vue-quill'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ElIcon } from 'element-plus'
import { Edit, Delete } from '@element-plus/icons-vue'
import '@vueup/vue-quill/dist/vue-quill.snow.css'  
import { 
  Clock, 
  Star, 
  StarFilled, 
  Collection, 
  // CollectionFilled,
  Document 
} from '@element-plus/icons-vue'
import PersonalCenter from '@/components/PersonalCenter.vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/store/auth'
const router = useRouter()
const userStore = useAuthStore()
const EnterBrowse = () => {
  router.push('/leftpart/browsefirst')
}
const EnterCreate = () => {
  // if(!userStore.token){
  //   ElMessage.warning('请先登录')
  //   return
  // }  
  router.push('/leftpart/createform')
}
const EnterPersonalCenter = () => {
  // if(!userStore.token){
  //   ElMessage.warning('请先登录')
  //   return
  // }
  router.push('/leftpart/personalcenter')
}
const EnterAccessApply = () => {
  router.push('/leftpart/accessapply')
}
const EnterAccessApprove = () => {
  router.push('/leftpart/accessapprove')
}
const EnterUsage = () => {
  router.push('/leftpart/browsedetail')
}
const EnterFindFriend = () => {
  
}
const EnterInformationCenter = () => {
  
}
const enterMessageCenter = () => {
  router.push('/leftpart/messagecenter')
}
const enterSystemDisk = ()=>{
  router.push('/leftpart/systemdisk')
}



// 创建文章





const fruits = [
  { value: 'apple', label: '技术小说' },
  { value: 'banana', label: '题库' },
  { value: 'orange', label: '前沿问题' },
  { value: 'grape', label: '一条龙知识' }
];


// 表单数据
const form = ref({
  name: '',
  title: '',
  description: ''
})

// 模拟列表数据
const listData = ref([
  {
    id: 1,
    title: '项目A访问申请',
    status: '审核中',
    time: '2024-01-15'
  },
  {
    id: 2,
    title: 'gggggggggg',
    status: '同意',
    time: '2024-01-14'
  },
  {
    id: 3,
    title: '服务器部署权限',
    status: '拒绝',
    time: '2024-01-13'
  },
  {
    id: 4,
    title: 'API接口调用权限',
    status: '审核中',
    time: '2024-01-12'
  },
  {
    id: 5,
    title: '项目文档查看权限',
    status: '同意',
    time: '2024-01-10'
  }
])

// 按时间排序的列表
const sortedList = computed(() => {
  return [...listData.value].sort((a, b) => {
    return new Date(b.time) - new Date(a.time)
  })
})

// 日期格式化
const formatDate = (dateString) => {
  const date = new Date(dateString)
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  return `${year}-${month}-${day}`
}

// 处理提交
const handleSubmit = () => {
  // 表单验证
  if (!form.value.name.trim()) {
    ElMessage.error('请输入名称')
    return
  }
  
  if (!form.value.title.trim()) {
    ElMessage.error('请输入标题')
    return
  }
  
  if (!form.value.description.trim()) {
    ElMessage.error('请输入详细描述')
    return
  }
  
  try {
    // 生成新的申请记录
    const newItem = {
      id: listData.value.length + 1,
      title: form.value.title,
      status: '审核中',
      time: new Date().toISOString().split('T')[0]
    }
    
    // 添加到列表
    listData.value.unshift(newItem)
    
    // 清空表单
    form.value = {
      name: '',
      title: '',
      description: ''
    }
    
    // 成功提示
    ElMessage.success('提交成功，已进入审核流程')
  } catch (error) {
    ElMessage.error('提交失败，请稍后重试')
    console.error('提交失败:', error)
  }
}







const personalCenterItems=[
    { id: 1, title: 'Vue3入门教程', likes: 256, collects: 89 },
    { id: 2, title: 'CSS布局完全指南', likes: 342, collects: 156 },
    { id: 3, title: 'JavaScript高级技巧', likes: 189, collects: 67 },
    { id: 4, title: '响应式设计实践', likes: 421, collects: 203 },
    { id: 5, title: 'TypeScript类型系统', likes: 278, collects: 98 },
    { id: 6, title: '前端性能优化', likes: 512, collects: 245 },
    { id: 7, title: '移动端适配方案', likes: 367, collects: 178 },
    { id: 8, title: 'Webpack配置详解', likes: 194, collects: 76 }
]




// 浏览











    // 处理我的收藏点击事件
    const personalCenterHandleMyFavouriteClick = () => {
      console.log('我的收藏被点击了');
      // 这里可以添加具体的点击逻辑
    };
    
    // 处理我的内容点击事件
    const personalCenterHandleMyContentClick = () => {
      console.log('我的内容被点击了');
      // 这里可以添加具体的点击逻辑
    };  


    

// 响应式数据
const hoverType = ref('')
const isEditActive = ref(false)
const isDeleteActive = ref(false)

// 计算属性
const editIconColor = computed(() => {
  return hoverType.value === 'edit' ? '#409EFF' : '#333'
})

const deleteIconColor = computed(() => {
  return hoverType.value === 'delete' ? '#f56c6c' : '#333'
})

const editHoverStyle = computed(() => {
  return {
    backgroundColor: hoverType.value === 'edit' ? 'rgba(64, 158, 255, 0.1)' : '',
    transform: hoverType.value === 'edit' ? 'scale(1.1)' : 'scale(1)'
  }
})

const deleteHoverStyle = computed(() => {
  return {
    backgroundColor: hoverType.value === 'delete' ? 'rgba(245, 108, 108, 0.1)' : '',
    transform: hoverType.value === 'delete' ? 'scale(1.1)' : 'scale(1)'
  }
})

// 鼠标事件处理
const personalCenterHandleMouseEnter = (type) => {
  hoverType.value = type
}

const personalCenterHandleMouseLeave = () => {
  hoverType.value = ''
}

// 点击事件处理
const personalCenterHandleEdit = () => {
  isEditActive.value = true
  console.log('执行编辑操作')
  
  // 添加点击反馈
  setTimeout(() => {
    isEditActive.value = false
  }, 200)
  
  // 这里可以添加编辑的具体逻辑
  // editMethod()
}

const personalCenterHandleDelete = () => {
  isDeleteActive.value = true
  console.log('执行删除操作')
  
  // 使用 Element Plus 的确认框
  ElMessageBox.confirm('确定要删除吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning',
    beforeClose: (action, instance, done) => {
      if (action === 'confirm') {
        instance.confirmButtonLoading = true
        // 模拟异步操作
        setTimeout(() => {
          done()
          setTimeout(() => {
            isDeleteActive.value = false
          }, 200)
        }, 1000)
      } else {
        done()
        setTimeout(() => {
          isDeleteActive.value = false
        }, 200)
      }
    }
  }).then(() => {
    console.log('确认删除')
    // 这里可以添加删除的具体逻辑
    // deleteMethod()
  }).catch(() => {
    console.log('取消删除')
  })
} 




// 响应式数据
const personalCenterDelicatedAreasList = ref([])

// 模拟数据
const personalCenterDelicatedAreasMockData = [
  {
    id: 1,
    title: 'Vue 3 高级开发技巧',
    createTime: '2024-01-15 10:30',
    likes: 156,
    collects: 89,
    isLiked: true,
    isCollected: false,
    isTop: true,
    hover: false
  },
  {
    id: 2,
    title: 'TypeScript 类型体操指南',
    createTime: '2024-01-14 15:20',
    likes: 234,
    collects: 145,
    isLiked: false,
    isCollected: true,
    isTop: false,
    hover: false
  },
  {
    id: 3,
    title: 'Element Plus 组件深度解析',
    createTime: '2024-01-13 09:45',
    likes: 89,
    collects: 42,
    isLiked: false,
    isCollected: false,
    isTop: false,
    hover: false
  },
  {
    id: 4,
    title: '前端性能优化实战',
    createTime: '2024-01-12 14:10',
    likes: 312,
    collects: 198,
    isLiked: true,
    isCollected: true,
    isTop: false,
    hover: false
  },
  {
    id: 5,
    title: 'Node.js 后端开发实践',
    createTime: '2024-01-11 11:25',
    likes: 178,
    collects: 76,
    isLiked: false,
    isCollected: false,
    isTop: false,
    hover: false
  }
]

// 初始化数据
onMounted(() => {
  personalCenterDelicatedAreasList.value = [...personalCenterDelicatedAreasMockData]
})

// 鼠标悬停效果
const personalCenterDelicatedAreasHandleMouseEnter = (id) => {
  const item = personalCenterDelicatedAreasList.value.find(item => item.id === id)
  if (item) {
    item.hover = true
  }
}

const personalCenterDelicatedAreasHandleMouseLeave = (id) => {
  const item = personalCenterDelicatedAreasList.value.find(item => item.id === id)
  if (item) {
    item.hover = false
  }
}

// 列表项点击
const personalCenterDelicatedAreasHandleItemClick = (id) => {
  console.log('点击项目:', id)
  ElMessage.info(`查看项目 ${id}`)
}

// 点赞处理
const personalCenterDelicatedAreasHandleLike = (id) => {
  const item = personalCenterDelicatedAreasList.value.find(item => item.id === id)
  if (item) {
    item.isLiked = !item.isLiked
    item.likes = item.isLiked ? item.likes + 1 : item.likes - 1
    ElMessage.success(item.isLiked ? '点赞成功！' : '取消点赞')
  }
}

// 收藏处理
const personalCenterDelicatedAreasHandleCollect = (id) => {
  const item = personalCenterDelicatedAreasList.value.find(item => item.id === id)
  if (item) {
    item.isCollected = !item.isCollected
    item.collects = item.isCollected ? item.collects + 1 : item.collects - 1
    ElMessage.success(item.isCollected ? '收藏成功！' : '取消收藏')
  }
}

// 编辑处理
const personalCenterDelicatedAreasHandleEdit = (id) => {
  console.log('编辑项目:', id)
  ElMessage.info(`编辑项目 ${id}`)
}

// 删除处理
const personalCenterDelicatedAreasHandleDelete = (id) => {
  ElMessageBox.confirm('确定要删除这个项目吗？', '删除确认', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning',
    beforeClose: (action, instance, done) => {
      if (action === 'confirm') {
        instance.confirmButtonLoading = true
        setTimeout(() => {
          done()
          // 从列表中移除
          personalCenterDelicatedAreasList.value = personalCenterDelicatedAreasList.value.filter(
            item => item.id !== id
          )
          ElMessage.success('删除成功！')
        }, 800)
      } else {
        done()
      }
    }
  })
}


</script>

<style scoped>



/* ++++++左侧边栏++++++ */


.home-title {
  color: #333;
  font-weight: 300;
  margin-bottom: 1.5rem;
  margin: 0 auto;
  margin-top: 10px;
  font-size: 28px;
  text-align: center;
  position: relative;
  
}
.el-menu-vertical{
  border-radius: 5px;
  margin-top: 5vh;
  margin-left: 5%;
}
.menu-item{
  font-size: 14px;
  /* --el-menu-item-height: 8vh; */

}    
.search-bar {
  margin: 0 auto;
  margin-top: 10px;
  display: flex;
  width: 100%;
  max-width: 600px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
  border-radius: 4px;
  overflow: hidden;
  margin-bottom: 20px;
}
.search-input {
  background-color: #333;
  flex: 1;
  padding: 0.8rem 1rem;
  border: none;
  font-size: 1rem;
  outline: none;
  color: #fff;
}
.search-button {
  
  background-color: #333;
  color: #fff;
  transition: background-color 0.2s;
}
.body{
    display: flex;
} 




/* ++++++富文本编辑器++++++ */








/* 创建文章 */


































/* 个人中心 */







/* 浏览部分 */




</style>