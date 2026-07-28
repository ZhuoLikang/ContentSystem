import request from '../utils/request'

export const approveNetworkApi = {
    getSystemDiskApplications(){
        return request({
            url: '/systemdiskapply/getSystemDiskApplys',
            method: 'GET'
        })
    },
    getArticlePublishApplications(){
        return request({
            url: '/articlepublishapply/list',
            method: 'GET',
            
        })
    },
    handleSystemDiskApply(data){
        return request({
            url:'/systemdiskapply/handleSystemDiskApply',
            method: 'POST',
            data
        })
    },
    handleArticlePublishedApply(data){
        return request({
            url:'/articlepublishapply/handlearticlepublishedapply',
            method: 'POST',
            data
        })
    }
}