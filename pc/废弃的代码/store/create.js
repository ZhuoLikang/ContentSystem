import {createApi} from '../api/create'
import { defineStore } from 'pinia'
import { useAuthStore } from './auth'

export const useCreateStore = defineStore('create',()=>{

    const userStore = useAuthStore()
    const submitArticle = (data)=>{
        return createApi.submitArticle(data,userStore.token)
    }

    const submitColumn = (data)=>{
        return createApi.submitColumn(data)
    }

    return{
        submitArticle,
        submitColumn
    }
})