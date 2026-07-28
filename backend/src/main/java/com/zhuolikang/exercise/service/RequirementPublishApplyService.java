package com.zhuolikang.exercise.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.zhuolikang.exercise.entity.RequirementPublishApply;

public interface RequirementPublishApplyService extends IService<RequirementPublishApply> {
    Page<RequirementPublishApply> getRequirementPublishApplyByPage(int page);
}
