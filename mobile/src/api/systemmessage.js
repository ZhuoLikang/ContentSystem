import request from '../utils/request'

export const systemMessageNetworkApi = {
    getSystemMessages(userId){
        return request({
            url:'/getSystemMessage/${userId}',
            method: 'GET'
        })
    },

    sendSystemMessage(data){
        return request({
            url: 'sendSystemMessage',
            method: 'POST',
            data
        })
    }
}