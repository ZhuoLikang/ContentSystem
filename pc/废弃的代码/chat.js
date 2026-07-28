import request from '../utils/request'

export const chatNetworkApi = {
    loadChatrooms(data){
        return request({
            url: '/chat/load-chatrooms',
            method: 'GET',
            data
        })
    },
    loadMessages(roomId){
        return request({
            url: '/chat/load-messages/${roomId}',
            method: 'GET'
        })
    },
    sendMessage(data){
        return request({
            url: '/chat/save-message',
            method: 'post',
            data
        })
    }
}