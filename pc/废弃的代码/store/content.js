import { ref } from 'vue'
import { defineStore } from 'pinia'

export const useContentStore = defineStore('content',()=>{

    const currentArticle = ref({

    })
    const loadCurrentArticle=()=>{
        if(JSON.parse(localStorage.getItem('currentArticleId'))){
            
        }
    }
    return{
        currentArticle
    }



    const columns = ref([])
    const articleMetaList = ref([])
    const loadColumnChildrens = ()=>{

    }
















    const topics = ref([])
    const viewMetaList = ref([])
    const loadTopicChildrens = ()=>{

    }
    

})