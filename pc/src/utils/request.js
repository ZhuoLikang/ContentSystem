import axios from 'axios'
import { ElMessage } from 'element-plus'
import router from '../router'

// 创建axios实例
const service = axios.create({
  baseURL: 'http://localhost:8081/api', // 后端API地址
  timeout: 10000 // 请求超时时间
})

// 请求拦截器
service.interceptors.request.use(
  config => {
    // 在发送请求之前做些什么
    const token = localStorage.getItem('token')
    if (token) {
      config.headers['Authorization'] = 'Bearer ' + token
    }
    return config
  },
  error => {
    // 对请求错误做些什么
    console.log(error)
    return Promise.reject(error)
  }
)

// 响应拦截器
service.interceptors.response.use(
  response => {
    const res = response.data
    console.log('service.interceptors.response.use')
    console.log(res)
    // 如果返回的状态码不是200，则判断为错误
    if (res.code !== 200 && res.code !== undefined) {
      ElMessage({
        message: res.message || 'Error',
        type: 'error',
        duration: 5 * 1000
      })
      
      // 401: 未登录或token过期
      if (res.code === 401) {
        localStorage.removeItem('token')
        localStorage.removeItem('userInfo')
        router.push('/loginandregister')
        console.log('token expired')
      }
      if (res.code === 403) {
        localStorage.removeItem('token')
        localStorage.removeItem('userInfo')
        router.push('/loginandregister')
        console.log('token expired')
      }      
      return Promise.reject(new Error(res.message || 'Error'))
    } else {
      return res
    }
  },
  error => {
    
    // 处理 HTTP 错误（包括 401, 403）
    if (error.response) {
      const { status, data } = error.response
      
      if (status === 401 || status === 403) {
        localStorage.removeItem('token')
        localStorage.removeItem('userInfo')
        router.push('/loginandregister')
        console.log(`HTTP ${status}: 未授权或禁止访问`)
      }
      
      // 显示错误消息
      ElMessage({
        message: data?.message || error.message || '请求失败',
        type: 'error',
        duration: 5 * 1000
      })
    } else {
      // 网络错误等
      ElMessage({
        message: '网络连接异常',
        type: 'error',
        duration: 5 * 1000
      })
    }



    return Promise.reject(error)
  }
)

export default service