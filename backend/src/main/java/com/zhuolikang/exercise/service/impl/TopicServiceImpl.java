package com.zhuolikang.exercise.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.Query;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zhuolikang.exercise.entity.Topic;
import com.zhuolikang.exercise.entity.TopicPublishApply;
import com.zhuolikang.exercise.entity.View;
import com.zhuolikang.exercise.dto.TopicDTO;
import com.zhuolikang.exercise.dto.ViewDTO;
import com.zhuolikang.exercise.mapper.TopicMapper;
import com.zhuolikang.exercise.mapper.ViewMapper;
import com.zhuolikang.exercise.service.TopicPublishApplyService;
import com.zhuolikang.exercise.service.TopicService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class TopicServiceImpl extends ServiceImpl<TopicMapper, Topic> implements TopicService {

    @Autowired
    private ViewMapper viewMapper;
    @Autowired
    private TopicMapper topicMapper;

    @Autowired
    TopicPublishApplyService topicPublishApplyService;
//    @Override
//    public IPage<Topic> getRootTopics(int page) {
//        Page<Topic> topicPage = new Page<>(page, 10);
//    }

    @Override
    public List<Topic> getChildrenTopics(Long parentId) {
        LambdaQueryWrapper<Topic> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Topic::getParentTopicId, parentId);
        wrapper.orderByDesc(Topic::getCreateTime);
        return this.list(wrapper);
    }

    @Override
    public TopicDTO getTopicDetail(Long topicId) {
        Topic topic = this.getById(topicId);
        if (topic == null) return null;

        TopicDTO dto = new TopicDTO();
        BeanUtils.copyProperties(topic, dto);

        // 获取子话题
        List<Topic> children = this.getChildrenTopics(topicId);
        List<TopicDTO> childrenDTOs = children.stream().map(child -> {
            TopicDTO childDTO = new TopicDTO();
            BeanUtils.copyProperties(child, childDTO);
            return childDTO;
        }).collect(Collectors.toList());
        dto.setChildren(childrenDTOs);

        // 获取看法
        LambdaQueryWrapper<View> viewWrapper = new LambdaQueryWrapper<>();
        viewWrapper.eq(View::getTopicId, topicId);
        viewWrapper.isNull(View::getParentViewId);
        viewWrapper.orderByDesc(View::getCreateTime);
        List<View> views = viewMapper.selectList(viewWrapper);

        List<ViewDTO> viewDTOs = views.stream().map(view -> {
            ViewDTO viewDTO = new ViewDTO();
            BeanUtils.copyProperties(view, viewDTO);
            return viewDTO;
        }).collect(Collectors.toList());
        dto.setViews(viewDTOs);

        return dto;
    }

    @Override
    public boolean createTopic(Topic topic) {
        topic.setViewCount(0);
        topic.setReplyCount(0);
        TopicPublishApply apply = new TopicPublishApply();
        this.save(topic);
        apply.setTopicId(topic.getId());
        apply.setStatus(0);
        apply.setContent(topic.getContent());
        topicPublishApplyService.save(apply);
        return true;
    }

    @Override
    public IPage<Topic> searchTopics(String keyword,int page) {
        Page<Topic> topicPage = new Page<>(page, 10);
        return topicMapper.searchTopics(topicPage, keyword);
    }

    @Override
    public boolean publishTopic(Long topicId) {
        Topic topic = this.getById(topicId);
        topic.setStatus(2);
        return this.updateById(topic);
    }

    @Override
    @Transactional
    public IPage<Topic> loadTopicChildrenTopics(Long topicId, int page) {
        System.out.println("System.out.println(topicId);");
        System.out.println(topicId);
        QueryWrapper<Topic> wrapper = new QueryWrapper<>();
        if (topicId == null) {
            // 查询顶级节点：parent_topic_id IS NULL
            wrapper.isNull("parent_topic_id");
        } else {
            // 查询子节点：parent_topic_id = ?
            wrapper.eq("parent_topic_id", topicId);
        }
        Page<Topic> topicPage = new Page<>(page, 10);
        System.out.println(this.page(topicPage, wrapper));

        return this.page(topicPage, wrapper);
    }

    @Override
    public IPage<ViewDTO> loadTopicChildrenViews(Long topicId, int page){
        Page<ViewDTO> viewDTOPage = new Page<>(page,10);
        return viewMapper.loadTopicChildrenViews(viewDTOPage,topicId);
    }

}
