package com.zhuolikang.exercise.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zhuolikang.exercise.entity.SystemDiskApply;
import com.zhuolikang.exercise.entity.SystemMessage;
import com.zhuolikang.exercise.mapper.SystemDiskApplyMapper;
import com.zhuolikang.exercise.mapper.SystemMessageMapper;
import com.zhuolikang.exercise.service.SystemDiskApplyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class SystemDiskApplyServiceImpl extends ServiceImpl<SystemDiskApplyMapper, SystemDiskApply> implements SystemDiskApplyService {
    @Autowired
    SystemDiskApplyMapper systemDiskApplyMapper;
    @Autowired
    SystemMessageMapper systemMessageMapper;
    @Override
    @Transactional
    public void applyForSystemDisk(SystemDiskApply systemDiskApply){
        System.out.println(systemDiskApply);
        String reason = systemDiskApply.getReason();
        String contact_way = systemDiskApply.getContactWay();
        systemDiskApplyMapper.applyForSystemDisk(reason,contact_way);
    }
    @Override
    public void handleSystemDiskApply(Long id,int success){
        systemDiskApplyMapper.handleSystemDiskApply(id,1);
        SystemMessage systemMessage = new SystemMessage();
        if(success==1){
            systemMessage.setContent("您的系统盘申请已通过审核");
        }else{
            systemMessage.setContent("您的系统盘申请未通过审核");
        }
        systemMessage.setId(id);
        systemMessageMapper.insert(systemMessage);
    }
    @Override
    public List<SystemDiskApply> getSystemDiskApplys(){
        return systemDiskApplyMapper.getSystemDiskApplys();
    }

    @Override
    @Transactional
    public IPage<SystemDiskApply> getSystemDiskApplyByPage(){
        QueryWrapper<SystemDiskApply> queryWrapper = new QueryWrapper<SystemDiskApply>();
        queryWrapper.eq("status",0);
        Page<SystemDiskApply> page = new Page<>();
        return this.page(page,queryWrapper);
    }
}
