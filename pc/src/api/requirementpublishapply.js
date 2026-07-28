import request from '../utils/request'

export const requirementPublishApplyApi = {
    save(data) {
        return request({
            url: '/requirementPublishApply/save',
            method: 'POST',
            data
        })
    },

    deleteById(id) {
        return request({
            url: `/requirementPublishApply/delete/${id}`,
            method: 'DELETE'
        })
    },

    update(data) {
        return request({
            url: '/requirementPublishApply/update',
            method: 'PUT',
            data
        })
    },

    getById(id) {
        return request({
            url: `/requirementPublishApply/get/${id}`,
            method: 'GET'
        })
    },

    getAll() {
        return request({
            url: '/requirementPublishApply/getAll',
            method: 'GET'
        })
    },

    page(current) {
        return request({
            url: `/requirementPublishApply/page/${current}`,
            method: 'GET'
        })
    },

    getByStatus(status) {
        return request({
            url: `/requirementPublishApply/getByStatus/${status}`,
            method: 'GET'
        })
    },

    approve(id) {
        return request({
            url: `/requirementPublishApply/approve/${id}`,
            method: 'PUT'
        })
    },

    reject(id) {
        return request({
            url: `/requirementPublishApply/reject/${id}`,
            method: 'PUT'
        })
    },

    getByUserId(userId) {
        return request({
            url: `/requirementPublishApply/getByUserId/${userId}`,
            method: 'GET'
        })
    },

}