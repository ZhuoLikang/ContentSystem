<template>
  <div class="middle-part">
    <el-aside width="20%" class="sidebar">    
  
      <el-menu
        :default-active="activeMenu"
        class="el-menu-vertical"
        background-color="#333"
        text-color="#fff"
        active-text-color="#ffd04b"
      >
        <el-menu-item index="1" @click="enterSystemDisk">
          
            
            <span>System Disk</span>
          
        </el-menu-item>
        <el-menu-item index="2" @click="EnterQingjia">
          
            
            <span>算法题目</span>
          
        </el-menu-item>
        <el-menu-item index="3" @click="EnterCardApplication">
          
            
            <span>开发题目</span>
          
        </el-menu-item>
        <el-menu-item index="4" @click="EnterField">
          
           
            <span>开放题目</span>
          
        </el-menu-item>
        <!-- 新增审批通知菜单项 -->
        <el-menu-item index="5" @click="EnterApprovalNotifications">
          
            
            <span>创建题目</span>
          
        </el-menu-item>
        <el-menu-item index="2" @click="EnterQingjia">
          
           
            <span>申请权限</span>
          
        </el-menu-item>
        <el-menu-item index="3" @click="EnterCardApplication">
          
            
            <span>互助社区</span>
          
        </el-menu-item>
        <el-menu-item index="4" @click="EnterField">
          
            
            <span>外勤申请</span>
         
        </el-menu-item>
        <!-- 新增审批通知菜单项 -->
        <el-menu-item index="5" @click="EnterApprovalNotifications">
          
            
            <span>审批通知</span>
          
        </el-menu-item>
      </el-menu>
    </el-aside>
    <RouterView></RouterView>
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
import { ref, computed } from 'vue' 
import { useRouter } from 'vue-router';
const router = useRouter()
const enterSystemDisk = ()=>{
  router.push('/rightpart/systemdisk')
}


</script>
 
<style scoped>
.middle-part{
  display: flex;
}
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
.el-menu-vertical{
  margin-top: 5vh;
}
</style>