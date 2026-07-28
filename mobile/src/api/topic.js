import request from '../utils/request'
export const topicNetworkApi = {
    searchTopic(data){
        return request({
            url: 'topic/searchtopic',
            method: 'GET',
            params: data
        })
    },
    loadRootTopics(page){
        return request({
            url: `topic/loadroottopics/${page}`,
            method: 'GET'
        })
    },
    loadTopicChildrenTopics(data){
        return request({
            url: 'topic/loadtopicchildrentopics',
            method: 'GET',
            params: data
        })
    },
    loadTopicChildrenViews(data){
        return request({
            url: 'topic/loadtopicchildrenviews',
            method: 'GET',
            params: data
        })
    },
    createTopic(data){
        return request({
            url: '/topic/createtopic',
            method: 'POST',
            data: data
        })
    },
    getTopicById(id){
        return request({
            url: `/topic/get/${id}`,
            method: 'GET',
            
        })
    },
    loadToBeApprovedTopics(){
        return request({
            url: '/topic/gettobeapprovedtopics',
            method: 'GET'
        })
    },
    approveTopic(topicId){
        return request({
            url: `/topic/approvetopic/${topicId}`,
            method: 'PUT'
        })
    },
    denyTopic(topicId){
        return request({
            url: `/topic/denytopic/${topicId}`,
            method: 'PUT'
        })
    },
    publishTopic(topicId){
        return request({
            url: `/topic/publishtopic/${topicId}`,
            method: 'PUT'
        })
    }


}