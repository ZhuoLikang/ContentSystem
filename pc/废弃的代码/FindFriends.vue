<template>
    <div class="find-friend">
        <div class="find-friend-container">
            <h2 class="find-friend-title">匹配好友</h2>
            
            <!-- 描述输入区域 -->
            <div class="find-friend-input-section">
                <label class="find-friend-input-label">请输入你的匹配描述：</label>
                <textarea 
                    v-model="findFriendDescription" 
                    class="find-friend-textarea" 
                    placeholder="请描述你想匹配的好友类型、兴趣或活动..."
                    maxlength="500"
                ></textarea>
                <div class="find-friend-hint">已输入 {{ findFriendDescription.length }}/500 字</div>
            </div>
            
            <!-- 选择区域 -->
            <div class="find-friend-select-section-container">
                <div class="find-friend-select-section">
                    <label class="find-friend-select-label">选择匹配人数：</label>
                    <el-select 
                        v-model="findFriendPeopleCount" 
                        placeholder="请选择人数"
                        class="find-friend-select"
                    >
                        <el-option 
                            v-for="num in findFriendPeopleOptions" 
                            :key="num" 
                            :label="`${num}人`" 
                            :value="num">
                        </el-option>
                    </el-select>
                </div>
                <div class="find-friend-select-section">
                    <label class="find-friend-select-label">请选择匹配标签：</label>
                    <el-select 
                        v-model="findFriendLabel" 
                        placeholder="请匹配标签"
                        class="find-friend-select"
                    >
                        <el-option 
                            v-for="label in findFriendLabelOptions" 
                            :key="label" 
                            :label="label" 
                            :value="label">
                        </el-option>
                    </el-select>
                </div>              
            </div>
            
            <!-- 匹配按钮 -->
            <div class="find-friend-button-section">
                <button 
                    @click="findFriendStartMatch" 
                    class="find-friend-match-button"
                    :disabled="findFriendMatching"
                    :class="{ 'find-friend-matching': findFriendMatching }"
                >
                    <span v-if="findFriendMatching">
                        <i class="el-icon-loading"></i> 匹配中...
                    </span>
                    <span v-else>开始匹配</span>
                </button>
                <div class="tip">匹配成功之后会跳转消息中心</div>
            </div>
            
            <!-- 倒计时区域 -->
            <div class="find-friend-timer-section" v-if="findFriendTimerActive">
                <div class="find-friend-timer-title">匹配倒计时</div>
                <div class="find-friend-timer">{{ findFriendFormattedTime }}</div>
                <div class="find-friend-hint">倒计时结束后将自动开始聊天</div>
            </div>
        </div>
    </div>  
</template>

<script setup>
import { ref, computed, onUnmounted } from 'vue'  
import { ElSelect, ElOption, ElMessage } from 'element-plus'
import 'element-plus/dist/index.css'
import { matchNetworkApi } from '@/api/match';
import { useAuthStore } from '@/store/auth';

const userStore = useAuthStore()
// 描述输入
const findFriendDescription = ref('');

// 人数选择
const findFriendPeopleCount = ref(2);
const findFriendPeopleOptions = [2, 3, 4, 5, 6];

// 匹配标签
const findFriendLabel = ref('')
const findFriendLabelOptions = ['知识互动', '技能交换', '学习搭子']

// 匹配状态
const findFriendMatching = ref(false);

// 倒计时相关
const findFriendTimerActive = ref(false);
const findFriendTimeLeft = ref(120); // 2分钟 = 120秒
let findFriendTimerInterval = null;

// 格式化倒计时显示
const findFriendFormattedTime = computed(() => {
    const minutes = Math.floor(findFriendTimeLeft.value / 60);
    const seconds = findFriendTimeLeft.value % 60;
    return `${minutes.toString().padStart(2, '0')}:${seconds.toString().padStart(2, '0')}`;
});

// 开始匹配
const findFriendStartMatch = () => {
    if (!findFriendDescription.value.trim()) {
        ElMessage.warning('请输入匹配描述');
        return;
    }
    
    if (!findFriendLabel.value) {
        ElMessage.warning('请选择匹配标签');
        return;
    }
    
    findFriendMatching.value = true;
    

    findFriendMatching.value = false;
    
    // 启动倒计时
    findFriendTimerActive.value = true;
    findFriendTimeLeft.value = 120;
    
    // 开始倒计时
    findFriendTimerInterval = setInterval(() => {
        findFriendTimeLeft.value--;
        
        if (findFriendTimeLeft.value <= 0) {
            clearInterval(findFriendTimerInterval);
            findFriendTimerActive.value = false;
            ElMessage.warning('匹配失败')
            return
        }
    }, 1000);
    const matchRequest = {
        tag: findFriendLabel,
        userId: userStore.userId,
        userName: userStore.username,
        count: findFriendPeopleCount
    }
    try{
        const response = matchNetworkApi.match(matchRequest)
        if(response.code==200){
            ElMessage.success('匹配成功，可以到消息中心进入聊天室进行聊天')
        }
    }catch{
        ElMessage.warning('匹配失败')
    }

   
};

// 清理定时器
onUnmounted(() => {
    if (findFriendTimerInterval) {
        clearInterval(findFriendTimerInterval);
    }
});
</script>

<style scoped>
.find-friend {
    min-height: 70vh;
    width: 80%;
    max-width: 800px;
    background-color: #ffffff;
    margin: 20px auto;
    padding: 40px;
    border-radius: 20px;
    box-shadow: 0 10px 30px rgba(74, 111, 165, 0.15);
    border: 1px solid #e8f4ff;
}

.find-friend-container {
    display: flex;
    flex-direction: column;
    height: 100%;
}

.find-friend-title {
    font-size: 28px;
    font-weight: 700;
    color: #4a6fa5;
    text-align: center;
    margin-bottom: 40px;
    position: relative;
    padding-bottom: 15px;
}

.find-friend-title::after {
    content: '';
    position: absolute;
    bottom: 0;
    left: 50%;
    transform: translateX(-50%);
    width: 80px;
    height: 4px;
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    border-radius: 2px;
}

.find-friend-input-section {
    margin-bottom: 30px;
}

.find-friend-input-label {
    display: block;
    font-size: 16px;
    color: #333;
    margin-bottom: 12px;
    font-weight: 600;
}

.find-friend-textarea {
    width: 100%;
    height: 120px;
    padding: 15px;
    border: 2px solid #e8f4ff;
    border-radius: 10px;
    font-size: 16px;
    line-height: 1.6;
    resize: vertical;
    transition: all 0.3s ease;
    background-color: #f9fbff;
    font-family: inherit;
}

.find-friend-textarea:focus {
    outline: none;
    border-color: #4a6fa5;
    box-shadow: 0 0 0 3px rgba(74, 111, 165, 0.1);
    background-color: #fff;
}

.find-friend-textarea::placeholder {
    color: #a0b4d9;
}

.find-friend-select-section-container {
    display: flex;
    gap: 30px;
    margin-bottom: 30px;
}

.find-friend-select-section {
    flex: 1;
}

.find-friend-select-label {
    display: block;
    font-size: 16px;
    color: #333;
    margin-bottom: 12px;
    font-weight: 600;
}

.find-friend-select {
    width: 100%;
}

:deep(.el-select) {
    width: 100%;
}

:deep(.el-select .el-input__wrapper) {
    background-color: #f9fbff;
    border: 2px solid #e8f4ff;
    border-radius: 10px;
    padding: 0 15px;
    height: 48px;
    transition: all 0.3s ease;
}

:deep(.el-select .el-input__wrapper:hover) {
    border-color: #c2d6ff;
}

:deep(.el-select .el-input__wrapper.is-focus) {
    border-color: #4a6fa5;
    box-shadow: 0 0 0 3px rgba(74, 111, 165, 0.1);
}

:deep(.el-select .el-input__inner) {
    height: 48px;
    line-height: 48px;
    color: #333;
    font-size: 16px;
}

.find-friend-button-section {
    text-align: center;
    margin: 40px 0 20px;
}

.find-friend-match-button {
    padding: 16px 50px;
    font-size: 18px;
    font-weight: 600;
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    color: white;
    border: none;
    border-radius: 30px;
    cursor: pointer;
    transition: all 0.3s ease;
    display: inline-flex;
    align-items: center;
    justify-content: center;
    gap: 8px;
    min-width: 180px;
    position: relative;
    overflow: hidden;
}

.find-friend-match-button:hover:not(:disabled) {
    transform: translateY(-3px);
    box-shadow: 0 6px 20px rgba(102, 126, 234, 0.4);
}

.find-friend-match-button:active:not(:disabled) {
    transform: translateY(-1px);
}

.find-friend-match-button:disabled {
    opacity: 0.6;
    cursor: not-allowed;
    transform: none !important;
    box-shadow: none !important;
}

.find-friend-match-button::after {
    content: '';
    position: absolute;
    top: 50%;
    left: 50%;
    width: 5px;
    height: 5px;
    background: rgba(255, 255, 255, 0.5);
    opacity: 0;
    border-radius: 100%;
    transform: scale(1, 1) translate(-50%);
    transform-origin: 50% 50%;
}

.find-friend-match-button:focus:not(:active)::after {
    animation: ripple 1s ease-out;
}

@keyframes ripple {
    0% {
        transform: scale(0, 0);
        opacity: 0.5;
    }
    100% {
        transform: scale(40, 40);
        opacity: 0;
    }
}

.find-friend-matching {
    background: linear-gradient(135deg, #4a6fa5 0%, #667eea 100%);
}

.find-friend-matching i {
    animation: rotate 1s linear infinite;
}

@keyframes rotate {
    from {
        transform: rotate(0deg);
    }
    to {
        transform: rotate(360deg);
    }
}

.tip {
    color: #ff6b6b;
    font-size: 14px;
    margin-top: 12px;
    text-align: center;
    font-weight: 500;
    padding: 8px;
    background-color: #fff5f5;
    border-radius: 6px;
    border: 1px solid #ffd6d6;
}

.find-friend-timer-section {
    margin-top: 30px;
    text-align: center;
    padding: 25px;
    background: linear-gradient(135deg, #f9fbff 0%, #f0f5ff 100%);
    border-radius: 15px;
    border: 2px solid #e8f4ff;
    animation: fadeIn 0.5s ease;
}

@keyframes fadeIn {
    from {
        opacity: 0;
        transform: translateY(10px);
    }
    to {
        opacity: 1;
        transform: translateY(0);
    }
}

.find-friend-timer-title {
    font-size: 18px;
    color: #4a6fa5;
    margin-bottom: 15px;
    font-weight: 600;
}

.find-friend-timer {
    font-size: 48px;
    font-weight: 700;
    color: #ff6b6b;
    font-family: 'Courier New', monospace;
    background: white;
    padding: 15px 30px;
    border-radius: 12px;
    display: inline-block;
    box-shadow: 0 4px 15px rgba(255, 107, 107, 0.15);
    margin-bottom: 10px;
    letter-spacing: 2px;
    animation: pulse 2s infinite;
}

@keyframes pulse {
    0% {
        box-shadow: 0 4px 15px rgba(255, 107, 107, 0.15);
    }
    50% {
        box-shadow: 0 4px 25px rgba(255, 107, 107, 0.3);
    }
    100% {
        box-shadow: 0 4px 15px rgba(255, 107, 107, 0.15);
    }
}

.find-friend-hint {
    color: #666;
    font-size: 14px;
    margin-top: 10px;
    text-align: center;
}

/* 响应式设计 */
@media (max-width: 768px) {
    .find-friend {
        width: 90%;
        padding: 25px;
        margin: 10px auto;
    }
    
    .find-friend-select-section-container {
        flex-direction: column;
        gap: 20px;
    }
    
    .find-friend-timer {
        font-size: 36px;
        padding: 12px 20px;
    }
    
    .find-friend-match-button {
        padding: 14px 40px;
        font-size: 16px;
        min-width: 160px;
    }
}

@media (max-width: 480px) {
    .find-friend {
        padding: 20px;
    }
    
    .find-friend-title {
        font-size: 24px;
        margin-bottom: 30px;
    }
    
    .find-friend-timer {
        font-size: 28px;
        padding: 10px 16px;
    }
}
</style>