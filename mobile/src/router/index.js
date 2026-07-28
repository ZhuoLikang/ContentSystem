import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/',
    name: 'Home',
    component: () => import('@/views/Home.vue')
  },
  {
    path: '/folder/:id',
    name: 'Folder',
    component: () => import('@/views/Folder.vue')
  },
  {
    path: '/content/:id',
    name: 'Content',
    component: () => import('@/views/Content.vue')
  },
  {
    path: '/search',
    name: 'Search',
    component: () => import('@/views/Search.vue')
  },
  // 话题模块路由
  {
    path: '/topic',
    name: 'TopicHome',
    component: () => import('@/views/TopicHome.vue')
  },
  {
    path: '/topic/browse',
    name: 'TopicBrowse',
    component: () => import('@/views/TopicBrowse.vue')
  },
  {
    path: '/topic/search',
    name: 'TopicSearch',
    component: () => import('@/views/TopicSearch.vue')
  },
  {
    path: '/topic/detail/:id',
    name: 'TopicDetail',
    component: () => import('@/views/TopicDetailed.vue')
  },
  {
    path: '/topic/view/:id',
    name: 'View',
    component: () => import('@/views/View.vue')
  },
  // 互助社区模块路由
  {
    path: '/help-community',
    name: 'HelpCommunity',
    component: () => import('@/views/HelpCommunity.vue')
  },
  // 故事模块路由
  {
    path: '/story',
    name: 'Story',
    component: () => import('@/views/Story.vue')
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

export default router
