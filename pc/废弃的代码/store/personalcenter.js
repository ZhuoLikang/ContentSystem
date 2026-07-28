import { ref } from 'vue'
import { defineStore } from 'pinia'
import { useAriaProps } from 'element-plus'
import { useAuthStore } from './auth'
import { personalCenterNetworkApi } from '@/api/personalcenter'

export const usePersonalCenterStore = defineStore('personalcenter',()=>{
    const userStore = useAuthStore()

    const favouriteItems = ref([])
    const myItems = ref([])
    const fetchFavouriteItems = ()=>{
        try{
            const response = personalCenterNetworkApi.getMyFavouriteItems()
            if(response.code===200){
                favouriteItems.value = response.data
            }
        }catch{
            console.log('loading my favourite items failed')
        }
    }
    const fetchMyItems = ()=>{
        try{
            const response = personalCenterNetworkApi.getMyItems()
            if(response.code===200){
                myItems.value=response.data
            }
        }catch{
            console.log('loading my items failed')
        }
    }
    const fetchUserDetailedInfo = ()=>{
        try{
            const response = personalCenterNetworkApi.getUserDetailedInfo()
            if(response.code===200){
                
            }
        }catch{

        }
    }
    

    return {
        favouriteItems,
        myItems,

        fetchFavouriteItems,
        fetchMyItems,
        
    }
})