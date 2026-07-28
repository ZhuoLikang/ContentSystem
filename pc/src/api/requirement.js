import request from '../utils/request'

export const requirementNetworkApi = {
    loadRequirements(page){
        return request({
            url: `/requirements/list/${page}`,
            method: 'GET'
        })
    },
    loadMyRequirements(data){
        return request({
            url: 'requirements/getmyrequirements',
            method: 'GET',
            params: data
        })
    },

    createRequirement(data){
        return request({
            url: 'requirements/create',
            method: 'POST',
            data: data
        })
    },
    deleteMyRequirement(requirementId){
        return request({
            url: 'requirements/deletemyrequirement/${requirementId}',
            method: 'DELETE'
        })
    },
    publishRequirement(requirementId){
        return request({
            url: '/requirements/publishrequirement/${requirementId}',
            method: 'PUT'
        })
    }
}