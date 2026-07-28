import request from '../utils/request'

export const matchNetworkApi = {
    match(data){
        return request({
            url: '/match',
            method: 'POST',
            data
        })
    }
}