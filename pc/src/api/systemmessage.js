import request from '../utils/request'

export const systemMessageNetworkApi = {
    getSystemMessages(data){
        return request({
            url:'/systemMessage/getSystemMessage',
            method: 'GET',
            params: data
        })
    },

    sendSystemMessage(data){
        return request({
            url: '/systemMessage/sendSystemMessage',
            method: 'POST',
            data
        })
    }
}