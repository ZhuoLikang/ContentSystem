package com.zhuolikang.exercise.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.zhuolikang.exercise.entity.TopicPublishApply;

public interface TopicPublishApplyService extends IService<TopicPublishApply> {
    Page<TopicPublishApply> getTopicPublishApplyByPage(int page);
}
