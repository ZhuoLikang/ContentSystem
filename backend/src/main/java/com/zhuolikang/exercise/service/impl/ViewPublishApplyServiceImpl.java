package com.zhuolikang.exercise.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zhuolikang.exercise.entity.ViewPublishApply;
import com.zhuolikang.exercise.mapper.ViewPublishApplyMapper;
import com.zhuolikang.exercise.service.ViewPublishApplyService;
import org.springframework.stereotype.Service;

@Service
public class ViewPublishApplyServiceImpl
        extends ServiceImpl<ViewPublishApplyMapper, ViewPublishApply>
        implements ViewPublishApplyService {
    @Override
    public Page<ViewPublishApply> getViewPublishApplyByPage(int pageNumber){
        QueryWrapper<ViewPublishApply> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("status",0);
        Page<ViewPublishApply> page = new Page<>(pageNumber,10);
        return this.page(page,queryWrapper);
    }
}