import request from '../utils/request'

export const columnPublishApplyApi = {
    save(data) {
        return request({
            url: '/columnPublishApply/save',
            method: 'POST',
            data
        })
    },

    deleteById(id) {
        return request({
            url: `/columnPublishApply/delete/${id}`,
            method: 'DELETE'
        })
    },

    update(data) {
        return request({
            url: '/columnPublishApply/update',
            method: 'PUT',
            data
        })
    },

    getById(id) {
        return request({
            url: `/columnPublishApply/get/${id}`,
            method: 'GET'
        })
    },

    getAll() {
        return request({
            url: '/columnPublishApply/getAll',
            method: 'GET'
        })
    },

    page(page) {
        return request({
            url: `/columnPublishApply/page/${page}`,
            method: 'GET',
        })
    },

    getByStatus(status) {
        return request({
            url: `/columnPublishApply/getByStatus/${status}`,
            method: 'GET'
        })
    },

    approve(id) {
        return request({
            url: `/columnPublishApply/approve/${id}`,
            method: 'PUT'
        })
    },

    reject(id) {
        return request({
            url: `/columnPublishApply/reject/${id}`,
            method: 'PUT'
        })
    },

    getByAuthorId(authorId) {
        return request({
            url: `/columnPublishApply/getByAuthorId/${authorId}`,
            method: 'GET'
        })
    }
}