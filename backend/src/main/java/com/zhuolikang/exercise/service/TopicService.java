package com.zhuolikang.exercise.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.zhuolikang.exercise.dto.ViewDTO;
import com.zhuolikang.exercise.dto.ViewDetailDTO;
import com.zhuolikang.exercise.entity.Topic;
import com.zhuolikang.exercise.dto.TopicDTO;
import java.util.List;

public interface TopicService extends IService<Topic> {
//    IPage<Topic> getRootTopics(int page);
    List<Topic> getChildrenTopics(Long parentId);
    TopicDTO getTopicDetail(Long topicId);
    boolean createTopic(Topic topic);
    IPage<Topic> searchTopics(String keyword,int page);

    boolean publishTopic(Long topicId);
    IPage<Topic> loadTopicChildrenTopics(Long topicId, int page);
    IPage<ViewDTO> loadTopicChildrenViews(Long topicId, int page);
}