package com.zhuolikang.exercise.controller;

import com.zhuolikang.exercise.dto.Result;
import com.zhuolikang.exercise.dto.SystemDiskApplyResultDTO;
import com.zhuolikang.exercise.entity.SystemDiskApply;
import com.zhuolikang.exercise.entity.SystemMessage;
import com.zhuolikang.exercise.service.SystemDiskApplyService;
import com.zhuolikang.exercise.service.SystemMessageService;
import com.zhuolikang.exercise.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/systemdiskapply")
public class SystemDiskApplyController {
    @Autowired
    SystemMessageService systemMessageService;
    @Autowired
    UserService userService;
    @Autowired
    SystemDiskApplyService systemDiskApplyService;
    @GetMapping("/getSystemDiskApplys")
    public Result<List<SystemDiskApply>> getSystemDiskApplications(){
        try{
            return Result.success(systemDiskApplyService.getSystemDiskApplys());
        }catch(Exception e){
            return Result.error("获取系统盘请求失败");
        }
    }

    @PostMapping("/applyForSystemDisk")
    public Result<?> applyForSystemDisk(@RequestBody SystemDiskApply systemDiskApply){
        try{
            systemDiskApplyService.applyForSystemDisk(systemDiskApply);
            return Result.success("申请系统盘成功");
        }catch(Exception e){
            return Result.error("申请系统盘失败");
        }
    }
    @PostMapping("/handleSystemDiskApply")
    public Result<?> handleSystemDiskApply(@RequestBody SystemDiskApplyResultDTO systemDiskApplyResultDTO){
        try{
            Long id = systemDiskApplyResultDTO.getId();
            int status = systemDiskApplyResultDTO.getSuccess();
            systemDiskApplyService.handleSystemDiskApply(id,status);
            return Result.success("处理系统盘请求成功");
        }catch(Exception e){
            return Result.error("处理系统盘请求失败");
        }
    }

    @PutMapping("/approve/{id}")
    public Result<?> approveSystemDiskApply(@PathVariable Long id){
        System.out.println("System.out.println(id);");
        System.out.println(id);
        System.out.println("SystemDiskApply systemDiskApply=systemDiskApplyService.getById(id);");
        SystemDiskApply systemDiskApply=systemDiskApplyService.getById(id);
        System.out.println("System.out.println(systemDiskApply);");
        System.out.println(systemDiskApply);
        SystemMessage systemMessage = new SystemMessage();
        systemMessage.setUserId(systemDiskApply.getUserId());
        systemMessage.setContent("you are a manager now");
        systemMessageService.save(systemMessage);
        userService.becomeManager(systemDiskApply.getUserId());
        systemDiskApply.setStatus(2);
        systemDiskApplyService.updateById(systemDiskApply);
        return Result.success("批准成功");
    }
    @PutMapping("/reject/{id}")
    public Result<?> rejectSystemDiskApply(@PathVariable Long id){
        SystemDiskApply systemDiskApply=systemDiskApplyService.getById(id);
        systemDiskApply.setStatus(2);
        return Result.success("拒绝成功");
    }

    @GetMapping("/page/{page}")
    public Result<?> getSystemDiskApplications(@PathVariable int page){
        return Result.success(systemDiskApplyService.getSystemDiskApplyByPage());
    }

}
