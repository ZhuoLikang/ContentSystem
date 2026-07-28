import request from '../utils/request'

export const columnNetworkApi ={
    searchColumn(data){
        return request({
            url: '/column/searchcolumns',
            method: 'GET',
            params:data
        })
    },
    getColumnById(articleId){
        return request({
            url: '/column/get/${columnId}',
            method: 'GET'
        })
    },

    publishColumn(data){
        return request({
            url: '/column/publishcolumn',
            method: 'POST',
            data:data
        })
    },
    publishColumnByEdit(data){
        return request({
            url: '/column/publishcolumnbyedit',
            method: 'PUT',
            data
        
        })
    },    
    getMyColumnsByUserId(data){
        return request({
            url: '/column/getmycolumns',
            method: 'GET',
            params:data
        })
    },
    getRootSystemColumns(data){
        return request({
            url: '/column/getrootsystemcolumns',
            method: 'GET',
            params:data
        })
    },    
    getMyFavouriteColumns(userId){
        return request({
            url: '/article/${userId}',
            method: 'GET'
        })
    },

    // publishColumn(data){
    //     return request({
    //         url: '/column/publishcolumn/${columnId}',
    //         method: 'PUT'
    //     })
    // },
    getChildrenColumns(data){
        return request({
            url: '/column/getchildrencolumns',
            method: 'GET',
            params: data
        })
    },
    getChildrenArticles(data){
        return request({
            url:'/column/getchildrenarticles',
            method: 'GET',
            params: data
        })
    }

}