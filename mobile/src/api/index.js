// API 服务
import axios from 'axios'

const BASE_URL = '/api' // 替换为你的实际API地址

export const apiClient = axios.create({
  baseURL: BASE_URL,
  timeout: 10000,
  headers: {
    'Content-Type': 'application/json'
  }
})

// 请求拦截器
apiClient.interceptors.request.use(
  (config) => {
    // 可以在这里添加token等
    return config
  },
  (error) => {
    return Promise.reject(error)
  }
)

// 响应拦截器
apiClient.interceptors.response.use(
  (response) => {
    return response.data
  },
  (error) => {
    ElMessage.error(error.message || '请求失败')
    return Promise.reject(error)
  }
)

// API 方法
export const api = {
  // 获取文件夹内容
  getFolderContent: (folderId) => {
    // TODO: 替换为实际API
    // return apiClient.get(`/folder/${folderId}`)
    return Promise.resolve(getFolderContentMock(folderId))
  },

  // 获取内容详情
  getContentDetail: (contentId) => {
    // TODO: 替换为实际API
    // return apiClient.get(`/content/${contentId}`)
    return Promise.resolve(getContentDetailMock(contentId))
  },

  // 搜索
  search: (keyword) => {
    // TODO: 替换为实际API
    // return apiClient.get('/search', { params: { keyword } })
    return Promise.resolve(searchMock(keyword))
  },

  // 获取面包屑
  getBreadcrumbs: (folderId) => {
    // TODO: 替换为实际API
    return Promise.resolve(getBreadcrumbsMock(folderId))
  }
}

// 模拟数据方法（临时使用）
import { mockData, getFolderContent, getContentDetail, searchContent, getBreadcrumbs } from './mockData'

function getFolderContentMock(folderId) {
  return { data: getFolderContent(folderId) }
}

function getContentDetailMock(contentId) {
  return { data: getContentDetail(contentId) }
}

function searchMock(keyword) {
  return { data: searchContent(keyword) }
}

function getBreadcrumbsMock(folderId) {
  return { data: getBreadcrumbs(folderId) }
}

export default api
