import AccessApply from '@/components/AccessApply.vue'
import AccessApprove from '@/components/AccessApprove.vue'
import ArticleCheck from '@/components/ArticleCheck.vue'
import BrowseDetail from '@/components/BrowseDetail.vue'
import CreateForm from '@/components/CreateForm.vue'
import CreateView from '@/components/CreateView.vue'
import Edit from '@/components/Edit.vue'
import EditMyView from '@/components/EditMyView.vue'
import HelpCommunity from '@/components/HelpCommunity.vue'
import LoginAndRegister from '@/components/LoginAndRegister.vue'
import MessageCenter from '@/components/MessageCenter.vue'
import PersonalCenter from '@/components/PersonalCenter.vue'
import Search from '@/components/Search.vue'
import Story from '@/components/Story.vue'
import Suggestion from '@/components/Suggestion.vue'
import SystemDisk from '@/components/SystemDisk.vue'
import Topic from '@/components/Topic.vue'
import View from '@/components/View.vue'
import ViewCheck from '@/components/ViewCheck.vue'
import LeftPart from '@/view/LeftPart.vue'
import MainMenu from '@/view/MainMenu.vue'
import component from 'element-plus/es/components/tree-select/src/tree-select-option.mjs'
import {createRouter,createWebHistory} from 'vue-router'
const routes = [
    {
        path: '/',
        name: 'mainmenu',
        component: MainMenu,
        children: [
            {
                path: 'leftpart',  // 改为相对路径
                name: 'leftpart',
                component: LeftPart,
                children: [
                    {
                        path: 'accessapply',  // 改为相对路径
                        name: 'accessapply',
                        component: AccessApply
                    },
                    {
                        path: 'accessapprove',  // 注意：这里拼写可能是 accessapprove？
                        name: 'accessapprove',
                        component: AccessApprove
                    },
                    {
                        path: 'personalcenter',
                        name: 'personalcenter',
                        component: PersonalCenter
                    },
                    {
                        path: 'createform',
                        name: 'createform',
                        component: CreateForm
                    },
                    {
                        path: 'search',
                        name: 'search',
                        component: Search
                    },
                    {
                        path: 'messagecenter',
                        name: 'messagecenter',
                        component: MessageCenter
                    },
                    {
                        path: 'systemdisk',
                        name: 'systemdisk',
                        component: SystemDisk
                    }                  
                ]
            },
            {
                path: 'accessapply',  // 改为相对路径
                name: 'accessapply',
                component: AccessApply
            },
            {
                path: 'accessapprove',  // 注意：这里拼写可能是 accessapprove？
                name: 'accessapprove',
                component: AccessApprove
            },
            {
                path: 'personalcenter',
                name: 'personalcenter',
                component: PersonalCenter
            },
            {
                path: 'createform',
                name: 'createform',
                component: CreateForm
            },
            {
                path: 'search',
                name: 'search',
                component: Search
            },
            {
                path: 'messagecenter',
                name: 'messagecenter',
                component: MessageCenter
            },
            {
                path: 'systemdisk',
                name: 'systemdisk',
                component: SystemDisk
            },
            {
                path: 'view/:id',
                name: 'view',
                component: View
            },
            {
                path: 'helpcommunity',
                name: 'helpcommunity',
                component: HelpCommunity
            },
            {
                path: 'topic',
                name: 'topic',
                component: Topic
            },
            {
                path: 'suggestion',
                name: 'suggestion',
                component: Suggestion
            },
            {
                path: 'story',
                name: 'story',
                component: Story

            },
            {
                path: 'createview/:topicId',
                name: 'createview',
                component: CreateView
            },
            {
                path: 'editmyview/:id',
                name: 'editmyview',
                component: EditMyView
            }  

        ]
    },
    {
        path: '/loginandregister',
        name: 'loginandregister',
        component: LoginAndRegister
    },
    {
        path: '/editarticle',
        name: 'editarticle',
        component: Edit
    },
    {
        path: '/browsedetail/:articleId',
        name: 'browsedetail',
        component: BrowseDetail
    }, 
    {
        path: '/articlecheck/:id/:applicationId/:userId',
        name: 'articlecheck',
        component: ArticleCheck
    }, 
    {
        path: '/viewcheck/:viewId/:applicationId/:userId',
        name: 'viewcheck',
        component: ViewCheck
    },    
]

const router = createRouter({
  history: createWebHistory('/'),
  routes,
})

export default router

