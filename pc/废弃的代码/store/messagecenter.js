import { ref } from 'vue'
import { defineStore } from 'pinia'

export const useMessageCenterStore = defineStore('messagecenter',()=>{
    const systemMessages = ref([])
    let systemMessage = {
        
    }
    const loadSystemMessages = ()=>{

    }
})