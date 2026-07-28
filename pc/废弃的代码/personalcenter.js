import request from '../utils/request'

export const personalCenterNetworkApi = {
    getArticlesByUserId(userId){
        return request({
            url: '/articles/${userId}',
            method: 'GET'
        })
    },
    getColumnsByUserId(userId){
        return request({
            url: '/coumns/${userId}',
            method: 'GET'
        })
    },
    getFavouriteArticlesByUserId(userId){
        return request({
            url: '/favourites-articles/${userId}',
            method: 'GET'
        })
    },
    getFavouriteColumnsByUserId(userId){
        return request({
            url: '/favourite-columns/${userId}',
            method: 'GET'
        })
    },
    getMyItems(userId){
        return request({
            url: '/getMyItems/${userId}',
            method: 'GET'
        })
    },
    getMyFavouriteItems(userId){
        return request({
            url: '/getMyFavouriteItems/${userId}',
            method: 'GET'
        })
    },
    getUserDetailedInfo(userId){
        return request({
            url: '/getUserDetailedInfo/${userId}',
            method: 'GET'
        })
    }
}