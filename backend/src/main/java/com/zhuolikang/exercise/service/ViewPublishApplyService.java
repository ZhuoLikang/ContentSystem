package com.zhuolikang.exercise.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.zhuolikang.exercise.entity.ViewPublishApply;

public interface ViewPublishApplyService extends IService<ViewPublishApply> {
    Page<ViewPublishApply> getViewPublishApplyByPage(int page);
}