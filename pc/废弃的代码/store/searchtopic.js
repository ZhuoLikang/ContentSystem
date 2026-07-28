import { defineStore } from "pinia";

export const useSearchTopicStore = defineStore('searchtopic',()=>{
    const searchedTopics = ref([])
    const searchTopic = (keyword)=>{
        if(keyword==''){
            return
        }
        
    }

    const searchViews = ref([])
    const searchView = (keyword)=>{

    }
})