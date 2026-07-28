package com.zhuolikang.exercise.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.zhuolikang.exercise.entity.Requirement;
import java.util.List;

public interface RequirementService extends IService<Requirement> {
    Page<Requirement> getAllRequirements(int page);
    IPage<Requirement> getRequirementsByUserId(Long userId, int page);
    boolean createRequirement(Requirement requirement);
    boolean deleteRequirement(Long id);

    boolean publishRequirement(Long requirementId);
}
