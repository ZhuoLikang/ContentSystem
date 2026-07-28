package com.zhuolikang.exercise.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.zhuolikang.exercise.entity.SystemMessage;
import com.zhuolikang.exercise.entity.ViewPublishApply;

import java.util.List;

public interface SystemMessageService extends IService<SystemMessage> {
    IPage<SystemMessage> getSystemMessageList(Long userId, int page);




}
