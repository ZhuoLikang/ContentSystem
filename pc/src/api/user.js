import request from '../utils/request'
export const userNetworkApi = {
    approveDisk(userId){
        return request({
            url: '/auth/becomemanager/${userId}',
            method: 'PUT'
        })
    },
    rejectDisk(userId){
        return request({
            url: '/auth/rejectmanager/${userId}',
            method: 'PUT'
        })
    },
    updateUser(data){
        return request({
            url: '/auth/updateuser',
            method: 'PUT',
            data: data
        })
    },
    searchUser(data){
        return request({
            url: '/auth/searchuser',
            method: 'GET',
            params: data
        })
    }    
    
   
}