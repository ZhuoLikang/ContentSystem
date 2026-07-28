import { ref } from 'vue'
import { defineStore } from 'pinia'
import { login, logout, getUserInfo } from '../api/auth'

export const useAuthStore = defineStore('auth', () => {
  // state - 使用ref
  const token = ref(localStorage.getItem('token') || '')
  const userInfo = ref(JSON.parse(localStorage.getItem('userInfo') || '{}'))

  // getters - 使用computed或普通函数
  const isAuthenticated = () => !!token.value
  const username = () => userInfo.value.username || ''

  // actions
  const loginAction = async (loginForm) => {
    try {
      const response = await login(loginForm)
      token.value = response.data.token
      userInfo.value = response.data.user
      
      // 存储到localStorage
      localStorage.setItem('token', token.value)
      localStorage.setItem('userInfo', JSON.stringify(userInfo.value))
      
      return Promise.resolve(response)
    } catch (error) {
      return Promise.reject(error)
    }
  }
  
  const logoutAction = async () => {
    try {
      await logout()
    } catch (error) {
      console.log(error)
    }
    
    // 清除本地存储
    token.value = ''
    userInfo.value = {}
    localStorage.removeItem('token')
    localStorage.removeItem('userInfo')
  }
  
  const getUserInfoAction = async () => {
    try {
      const response = await getUserInfo()
      userInfo.value = response.data
      localStorage.setItem('userInfo', JSON.stringify(userInfo.value))
      return Promise.resolve(response)
    } catch (error) {
      return Promise.reject(error)
    }
  }

  return {
    // state
    token,
    userInfo,
    // getters
    isAuthenticated,
    username,
    // actions
    login: loginAction,
    logout: logoutAction,
    getUserInfo: getUserInfoAction
  }
})