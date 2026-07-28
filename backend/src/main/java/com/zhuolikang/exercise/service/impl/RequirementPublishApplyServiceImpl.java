package com.zhuolikang.exercise.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zhuolikang.exercise.entity.RequirementPublishApply;
import com.zhuolikang.exercise.mapper.RequirementPublishApplyMapper;
import com.zhuolikang.exercise.service.RequirementPublishApplyService;
import org.springframework.stereotype.Service;

@Service
public class RequirementPublishApplyServiceImpl
        extends ServiceImpl<RequirementPublishApplyMapper, RequirementPublishApply>
        implements RequirementPublishApplyService {

    @Override
    public Page<RequirementPublishApply> getRequirementPublishApplyByPage(int pageNumber){
        QueryWrapper<RequirementPublishApply> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("status",1);
        Page<RequirementPublishApply> page = new Page<>(pageNumber,10);
        return this.page(page,queryWrapper);
    }
}