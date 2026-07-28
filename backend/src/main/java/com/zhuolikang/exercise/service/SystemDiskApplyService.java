package com.zhuolikang.exercise.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.zhuolikang.exercise.entity.SystemDiskApply;

import java.util.List;

public interface SystemDiskApplyService extends IService<SystemDiskApply> {
    void applyForSystemDisk(SystemDiskApply systemDiskApply);
    void handleSystemDiskApply(Long id,int success);

    List<SystemDiskApply> getSystemDiskApplys();

    IPage<SystemDiskApply> getSystemDiskApplyByPage();
}
