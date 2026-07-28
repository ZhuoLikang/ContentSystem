package com.zhuolikang.exercise.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zhuolikang.exercise.entity.TopicPublishApply;
import com.zhuolikang.exercise.mapper.TopicPublishApplyMapper;
import com.zhuolikang.exercise.service.TopicPublishApplyService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TopicPublishApplyServiceImpl
        extends ServiceImpl<TopicPublishApplyMapper, TopicPublishApply>
        implements TopicPublishApplyService {

    @Override
    @Transactional
    public Page<TopicPublishApply> getTopicPublishApplyByPage(int pageNumber){
        QueryWrapper<TopicPublishApply> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("status",0);
        Page<TopicPublishApply> page = new Page<>(pageNumber,10);
        return this.page(page,queryWrapper);


    }
}
