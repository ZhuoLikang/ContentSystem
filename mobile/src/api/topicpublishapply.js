import request from '../utils/request'

export const topicPublishApplyApi = {
    save(data) {
        return request({
            url: '/topicPublishApply/save',
            method: 'POST',
            data
        })
    },

    deleteById(id) {
        return request({
            url: `/topicPublishApply/delete/${id}`,
            method: 'DELETE'
        })
    },

    update(data) {
        return request({
            url: '/topicPublishApply/update',
            method: 'PUT',
            data
        })
    },

    getById(id) {
        return request({
            url: `/topicPublishApply/get/${id}`,
            method: 'GET'
        })
    },

    getAll() {
        return request({
            url: '/topicPublishApply/getAll',
            method: 'GET'
        })
    },

    page(current) {
        return request({
            url: `/topicPublishApply/page/${current}`,
            method: 'GET'
        })
    },

    getByStatus(status) {
        return request({
            url: `/topicPublishApply/getByStatus/${status}`,
            method: 'GET'
        })
    },

    approve(id) {
        return request({
            url: `/topicPublishApply/approve/${id}`,
            method: 'PUT'
        })
    },

    reject(id) {
        return request({
            url: `/topicPublishApply/reject/${id}`,
            method: 'PUT'
        })
    },

    getByAuthorId(authorId) {
        return request({
            url: `/topicPublishApply/getByAuthorId/${authorId}`,
            method: 'GET'
        })
    }
}