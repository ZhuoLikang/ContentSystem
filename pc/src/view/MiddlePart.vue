<template>
    <!-- 左侧边栏 -->
  <div class="body">   
    <el-aside width="20%" class="sidebar"> 
      <el-menu
        :default-active="activeMenu"
        class="el-menu-vertical"
        background-color="#333"
        text-color="#fff"
        active-text-color="#ffd04b"
      >
        <el-menu-item index="1" @click="EnterEdgeProblem">
            <span>趣味问题</span>
        </el-menu-item>
        <el-menu-item index="2" @click="EnterInterestingCompetence">
            <span>趣味比赛</span>
        </el-menu-item>
        <el-menu-item index="3" @click="EnterEnglishLearning">
            <span>英语字典</span>
        </el-menu-item>
        <el-menu-item index="4" @click="EnterCampusInformation">
            <span>校园先知</span>
        </el-menu-item>
        <!-- 新增审批通知菜单项 -->
        <el-menu-item index="5" @click="EnterFinalExams">
            <span>期末spring</span>
        </el-menu-item>
        <el-menu-item index="6" @click="EnterFindFriend">
            <span>众里寻他</span>
        </el-menu-item>
        <el-menu-item index="7" @click="EnterInformationCenter">
            <span>消息中心</span>
        </el-menu-item>
        <el-menu-item index="8" @click="EnterOther">
            <span>看看其他</span>
        </el-menu-item>
        <!-- 新增审批通知菜单项 -->
        <el-menu-item index="9" @click="EnterHelpConmunity">
            <span>互助社区</span>
        </el-menu-item>
      </el-menu>
    </el-aside>

<!-- 校园信息 -->
<!-- <div v-if="currentIndex === '4'" class="campus-information"></div> -->
<!-- 寻找队友 -->
<!-- <find-friends v-if="currentIndex === '6'"></find-friends> -->
<!-- 看看其他 -->
<!-- <look-others v-if="currentIndex === '8'"></look-others> -->
<!-- 消息中心 -->
<!-- <chatroom v-if="currentIndex === '7'"></chatroom>    -->
<router-view></router-view>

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
import { ref, computed, onMounted,onUnmounted } from 'vue'  
import { ElSelect, ElOption,ElMessage, ElMessageBox } from 'element-plus'
import 'element-plus/dist/index.css'
import FindFriends from '@/components/FindFriends.vue'
import Chatroom from '@/components/Chatroom.vue'
import LookOthers from '@/components/LookOthers.vue'

import { useRouter } from 'vue-router'
const router = useRouter()







//子导航切换部分
const currentIndex = ref('1')

const EnterEdgeProblem = () => {
 router.push('/middlepart/browse')
}
const EnterInterestingCompetence = () => {
  
}
const EnterEnglishLearning = () => {
  
}
const EnterCampusInformation = () => {
 
}
const EnterFinalExams = () => {
 
}
const EnterFindFriend = async() => {
  router.push('/middlepart/findfriends')
}
const EnterInformationCenter = () => {
  router.push('/middlepart/chatroom')
}
const EnterOther = () => {
  router.push('/middlepart/lookothers')
}
const EnterHelpConmunity = ()=>{
  router.push('/middlepart/helpcommunity')
}



// 寻找队友

</script>

<style scoped>

  /*++++++侧边栏++++++*/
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
  /* flex: 1; */
  width: 85%;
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
.el-menu-vertical{
  margin-top: 5vh;
}

/*++++++ 消息中心 ++++++*/








 /*++++++看看其他++++++ */



/* 寻找队友 */




.campus-information{
  width: 70%;
  height: 75vh;
  background-color: greenyellow;
  margin: 0 auto;
  margin-top: 5vh;
}
</style>