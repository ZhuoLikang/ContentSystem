package com.zhuolikang.exercise.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zhuolikang.exercise.entity.Requirement;
import com.zhuolikang.exercise.mapper.RequirementMapper;
import com.zhuolikang.exercise.service.RequirementService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class RequirementServiceImpl extends ServiceImpl<RequirementMapper, Requirement> implements RequirementService {

    @Override
    public Page<Requirement> getAllRequirements(int pageNumber) {
        LambdaQueryWrapper<Requirement> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Requirement::getStatus, 1);
        wrapper.orderByDesc(Requirement::getCreateTime);
        Page<Requirement> page = new Page<>(pageNumber,10);
        return this.page(page,wrapper);
    }

    @Override
    public IPage<Requirement> getRequirementsByUserId(Long userId, int pageNumber) {
        Page<Requirement> page = new Page<>(pageNumber,10);
        LambdaQueryWrapper<Requirement> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Requirement::getUserId, userId);
        wrapper.orderByDesc(Requirement::getCreateTime);
        return this.page(page,wrapper);
    }

    @Override
    @Transactional
    public boolean createRequirement(Requirement requirement) {
        requirement.setStatus(1);
        requirement.setViewCount(0);
        return this.save(requirement);
    }

    @Override
    public boolean deleteRequirement(Long id) {
        return this.removeById(id);
    }

    @Override
    public boolean publishRequirement(Long requirementId){
        Requirement requirement = this.getById(requirementId);
        requirement.setStatus(2);
        return this.updateById(requirement);
    }
}
