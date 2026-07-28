import request from '../utils/request'

export const articlePublishApplyNetworkApi = {
    approve(id){
        return request({
            url: '/articlepublishapply/approve/${id}',
            method: 'PUT'
        })
    },
    reject(id){
        return request({
            url: '/articlepublishapply/reject/${id}',
            method: 'PUT'
        })
    },
    create(id){
        return request({
            url: '/articlepublishapply/create',
            method: 'POST',
            data: data
        })
    },
    page(page){
        return request({
            url: `/articlepublishapply/page/${page}`,
            method: 'GET',
        })
    },    
}