import request from '../utils/request'
export const viewNetworkApi = {
    searchViews(data){
        return request({
            url: 'view/searchview',
            method: 'GET',
            params:data
        })
    },
    loadView(viewId){
        return request({
            url: `view/detail/${viewId}`,
            method: 'GET'
        })
    },
    createView(data){
        return request({
            url: '/view/createview',
            method: 'POST',
            data: data
        })
    },
    loadToBeApprovedView(){
        return request({
            url: '/view/gettobeapprovedviews',
            method: 'GET'
        })
    },
    approveView(viewId){
        return request({
            url: '/view/approveview/${viewId}',
            method: 'PUT'
        })
    },
    denyView(viewId){
        return request({
            url: 'view/denyview/${viewId}',
            method: 'PUT'
        })
    },
    publishView(viewId){
        return request({
            url: '/view/publishview/${viewId}',
            method: 'PUT'
        })
    },
    publishViewByData(data){
        return request({
            url: '/view/publishview',
            method: 'POST',
            data: data
        })        
    },
    publishViewByEdit(data){
        return request({
            url: '/view/publishviewbyedit',
            method: 'PUT',
            data: data
        })        
    },    
    getMyView(data){
        return request({
            url: '/view/getmyviews',
            method: 'GET',
            params:data
        })
    },
    getViewComments(data){
        return request({
            url: '/view/getviewcomments',
            method: 'GET',
            params: data
        })
    },            
}