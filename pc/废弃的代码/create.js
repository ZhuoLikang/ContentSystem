import request from '../utils/request'

export const createApi = {
    submitArticle(data,token){
        return request({
            url: '/article/savearticle',
            method: 'POST',
            data:data,
            headers: {
                Authorization: `Bearer ${token}`  // 添加这行
            }            
        })
    },
    submitColumn(data){
        return request({
            url: '/column/savecolumn',
            method: 'POST',
            data: data,
            
        })
    }    
}