import request from '../utils/request'

export const articleNetworkApi ={
    getArticleById(articleId){
        return request({
            url: `/article/get/${articleId}`,
            method: 'GET'
        })
    },
    saveArticle(data){
        return request({
            url: '/article/saveArticle',
            method: 'POST',
            data
        })
    },
    searchArticle(data){
        return request({
            url: '/article/searcharticles',
            method: 'GET',
            params:data
        })
    },    
    getMyArticles(data){
        return request({
            url: '/article/getmyarticles',
            method: 'GET',
            params: data
        })
    },
    getRootSystemArticles(data){
        return request({
            url: '/article/getrootsystemarticles',
            method: 'GET',
            params: data
        })
    },    
    getMyFavouriteArticles(userId){
        return request({
            url: '/article/${userId}',
            method: 'GET'
        })
    },
    getArticlesByTag(){
        return request({
            url: '/article/${tag}',
            method: 'GET'
        })
    },
    updateArticle(data){
        return request({
            url: '/article/edit',
            method: 'PUT',
            data
        })
    },
    getStories(page){
        return request({
            url: `/article/getstories/${page}`,
            method: 'GET'
        })
    },
    publishArticle(articleId){
        return request({
            url: '/article/publisharticle/${articleId}',
            method: 'PUT'
        })
    },
    publishArticleByData(data){
        return request({
            url: '/article/publisharticle',
            method: 'POST',
            data: data
        })
    }, 
    publishArticleByEdit(data){
        return request({
            url: '/article/publisharticlebyedit',
            method: 'POST',
            data: data
        })
    },             
}