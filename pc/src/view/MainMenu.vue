<template>
  <body>
  <el-header class="header">
      <el-menu
        :default-active="activeMenu"
        class="el-menu-horizontal"
        background-color="#f8f9fa"
        text-color="black"
        active-text-color="#ffd04b"
      >
        <el-menu-item index="1" class="el-menu-item" @click="enterSearch">
            <div class="menu-item">搜索</div>
        </el-menu-item>
        <el-menu-item index="2" @click="enterCreation">
            <div class="menu-item">创建</div>
        </el-menu-item>
        <el-menu-item index="3" @click="enterSystemDisk">
            <div class="menu-item">系统盘</div>
        </el-menu-item>
        <el-menu-item index="4" @click="enterApply">
            <div class="menu-item">权限申请</div>
        </el-menu-item>
        <el-menu-item index="5" @click="enterApprove">
            <div class="menu-item">权限审批</div>
        </el-menu-item>
        <el-menu-item index="6" @click="enterMessageCenter">
            <div class="menu-item">消息中心</div>
        </el-menu-item>
        <el-menu-item index="7" @click="enterTopic">
            <div class="menu-item">话题</div>
        </el-menu-item> 
        <el-menu-item index="8">
            <div class="menu-item" @click="enterHelpCommunity">互助社区</div>
        </el-menu-item>         
        <el-menu-item index="9">
            <div class="menu-item" @click="enterStory">全部</div>
        </el-menu-item>
        <el-menu-item index="10">
            <div class="menu-item" @click="enterSuggestionBox">建议箱</div>
        </el-menu-item>                
        <el-menu-item index="11" @click="enterPersonalCenter">
            <div class="menu-item">个人中心</div>
        </el-menu-item>                                 
        <el-menu-item index="12">
            <div class="menu-item" v-if="!userStore.isAuthenticated" @click="EnterLoginPart">登录</div>
            <div class="menu-item" v-if="userStore.isAuthenticated">已登录</div>
        </el-menu-item>      
      </el-menu>
  </el-header>  
  <div class="mainbody">
    <RouterView></RouterView>
  </div>
  </body>
 
</template>

<script setup>
import { useAuthStore } from '@/store/auth'
import {
  Check,
  Calendar,
  Clock,
  Location,
  Search,
  Bell,
} from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { ref, computed } from 'vue'
import { useRouter } from 'vue-router'
const userStore = useAuthStore()
const activeMenu = ref('1')

const router = useRouter()
const EnterLeftPart = async () => {
  router.push('/leftpart')
}
const EnterRightPart = async () => {
  router.push('/rightpart')
}
const EnterMiddlePart = async () => {
  router.push('/middlepart')
}
const EnterLoginPart = async () => {
  router.push('/loginandregister')
}



const enterApply = async ()=>{ 
  if(userStore.isAuthenticated){
    router.push('/accessapply')
  }else{
    ElMessage.success('请先登录')
  }  
}
const enterApprove = async ()=>{
  router.push('/accessapprove')
}
const enterCreation = async ()=>{
  if(userStore.isAuthenticated){
    router.push('/createform')
  }else{
    ElMessage.success('请先登录')
  }
  
}
const enterMessageCenter = async ()=>{
  if(userStore.isAuthenticated){
    router.push('/messagecenter')
  }else{
    ElMessage.success('请先登录')
  }  
}
const enterPersonalCenter = async ()=>{  
  if(userStore.isAuthenticated){
    router.push('/personalcenter')
  }else{
    ElMessage.success('请先登录')
  }   
}
const enterSystemDisk = async ()=>{
  router.push('/systemdisk')
}
const enterSearch = async ()=>{
  router.push('/search')
}
const enterHelpCommunity = async ()=>{
  router.push('/helpcommunity')
}

const enterStory = async ()=>{
  router.push('/story')
}

const enterTopic = async ()=>{
  router.push('/topic')
}

const enterSuggestionBox = async ()=>{
  router.push('/suggestion')
}

</script>

<style scoped>
    .body{
      height: 100vh;
      /* overflow: hidden; */
      overscroll-behavior: none;
    }
    /* .mainbody{
      height: 80vh;
      padding-top: 5vh;
    } */
    .header{
        padding: 0;
        
    }
    .el-menu-horizontal{
        margin: 0;
        display: flex;
        justify-content: center;
        border-radius: 5px;
        height: 8vh;
        
        
    }
    .el-menu-item{
      --el-menu-item-height: 8vh;
    }

    *
    {
      margin:0px;
      padding:0px;
    }  
    .menu-item{
      text-align: center;
      margin-right: 20px;
    } 
</style>