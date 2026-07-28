import { ref } from 'vue'
import { defineStore } from 'pinia'
import { applyNetworkApi } from '@/api/apply'
import { approveNetworkApi } from '@/api/approve'
import { ElMessage } from 'element-plus'

export const useApproveStore = defineStore('approve',()=>{
    const diskApplications=ref([])
    const articleApplications=ref([])

    const loadApplications = ()=>{
        try{
            const response = approveNetworkApi.getArticlePublishApplications()
            if(response.code===200){
                articleApplications=response.data
            }
            response = approveNetworkApi.getSystemDiskApplications()
            if(response.code===200){
                diskApplications=response.data
            }
        }catch{
            ElMessage.warning('loading application failed')
        }
    }

    return {
        diskApplications,
        articleApplications,

        loadApplications
    }
})