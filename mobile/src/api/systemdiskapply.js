import request from '../utils/request'

export const systemDiskApplyNetworkApi = {
    applyForSystemDisk(data){
        return request({
            url: '/systemdiskapply/applyForSystemDisk',
            method: 'POST',
            data:data
        })
    },
    getSystemDiskApplications(page){
        return request({
            url: `/systemdiskapply/page/${page}`,
            method: 'GET'
        })
    },
    handleSystemDiskApply(data){
        return request({
            url:'/systemdiskapply/handleSystemDiskApply',
            method: 'POST',
            data
        })
    },
    approve(applicationId){
        return request({
            url: `/systemdiskapply/approve/${applicationId}`,
            method: 'PUT'
        })
    },
    reject(applicationId){
        return request({
            url: '/systemdiskapply/reject/${applicationId}',
            method: 'PUT'
        })
    }        
}