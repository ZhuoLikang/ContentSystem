import { reactive, ref } from 'vue'
import { defineStore } from 'pinia'

export const useEditStore = defineStore('edit',()=>{
    const currentEditTab = ref('article')
    const currentEditArticle=reactive({})
    const currentEditColumn=reactive({})
    const loadCurrentContent=()=>{
        currentEditTab = JSON.parse(localStorage.getItem('currentEditTab'))
        if(currentEditTab==='article'){
            
        }
    }
    return{
        currentEditTab,
        currentEditArticle,
        currentEditColumn
    }
})