import { defineStore } from 'pinia'
import {ref} from 'vue'
import { chatNetworkApi } from '../api/chat'
import { ElMessage } from 'element-plus'
export const useChatStore = defineStore('chat',()=>{
    const chatrooms = ref([])
    const messages = ref([])
    const activeRoomId = ref(0)


    const loadChatrooms = ()=>{
        try {
            const repsonse = chatNetworkApi.loadChatrooms()
            chatrooms.value = repsonse.data.list
        } catch (error) {
            console.log('加载聊天室失败')
        }
    }

    const saveMessages = ()=>{
        try {
            const response = chatNetworkApi.sendMessage(data)
            if(response.code == 200){
                ElMessage.warning('sending message failed')
            }else{
                ElMessage.success('sending message is successful!')
            }
        } catch (error) {
            ElMessage.warning('保存消息失败')
        }
    }

    const loadMessages = (roomId)=>{
        try {
            const reponse = chatNetworkApi.loadMessages(roomId)
            if(reponse.code == 200){
                messages.value=reponse.data.list
            }else{
                ElMessage.warning('加载消息出错')
            }
        } catch (error) {
            ElMessage.warning('加载消息出错')
        }
    }

    const setActiveRoomId = (value)=>{
        activeRoomId.value = value
    }

    return{
        chatrooms,
        messages,
        activeRoomId,


        loadChatrooms,
        saveMessages,
        loadMessages,
        setActiveRoomId

    }
})