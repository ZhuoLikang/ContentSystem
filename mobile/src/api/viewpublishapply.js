import request from '../utils/request'

export const viewPublishApplyApi = {
    save(data) {
        return request({
            url: '/viewPublishApply/save',
            method: 'POST',
            data
        })
    },

    deleteById(id) {
        return request({
            url: `/viewPublishApply/delete/${id}`,
            method: 'DELETE'
        })
    },

    update(data) {
        return request({
            url: '/viewPublishApply/update',
            method: 'PUT',
            data
        })
    },

    getById(id) {
        return request({
            url: `/viewPublishApply/get/${id}`,
            method: 'GET'
        })
    },

    getAll() {
        return request({
            url: '/viewPublishApply/getAll',
            method: 'GET'
        })
    },

    page(current) {
        return request({
            url: `/viewPublishApply/page/${current}`,
            method: 'GET'
        })
    },

    getByStatus(status) {
        return request({
            url: `/viewPublishApply/getByStatus/${status}`,
            method: 'GET'
        })
    },

    approve(id) {
        return request({
            url: `/viewPublishApply/approve/${id}`,
            method: 'PUT'
        })
    },

    reject(id) {
        return request({
            url: `/viewPublishApply/reject/${id}`,
            method: 'PUT'
        })
    },

    getByAuthorId(authorId) {
        return request({
            url: `/viewPublishApply/getByAuthorId/${authorId}`,
            method: 'GET'
        })
    }
}