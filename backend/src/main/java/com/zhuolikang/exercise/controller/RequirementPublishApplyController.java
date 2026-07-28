package com.zhuolikang.exercise.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zhuolikang.exercise.dto.Result;
import com.zhuolikang.exercise.entity.RequirementPublishApply;
import com.zhuolikang.exercise.entity.SystemMessage;
import com.zhuolikang.exercise.service.RequirementPublishApplyService;
import com.zhuolikang.exercise.service.RequirementService;
import com.zhuolikang.exercise.service.SystemMessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/requirementPublishApply")
public class RequirementPublishApplyController {

    @Autowired
    private RequirementPublishApplyService requirementPublishApplyService;
    @Autowired
    RequirementService requirementService;
    @Autowired
    SystemMessageService systemMessageService;

    @PostMapping("/save")
    public Result<Boolean> save(@RequestBody RequirementPublishApply entity) {
        if (entity.getStatus() == null) {
            entity.setStatus(1);
        }
        return Result.success(requirementPublishApplyService.save(entity));
    }

    @DeleteMapping("/delete/{id}")
    public Result<Boolean> deleteById(@PathVariable Long id) {
        return Result.success(requirementPublishApplyService.removeById(id));
    }

    @PutMapping("/update")
    public Result<Boolean> update(@RequestBody RequirementPublishApply entity) {
        return Result.success(requirementPublishApplyService.updateById(entity));
    }

    @GetMapping("/get/{id}")
    public Result<RequirementPublishApply> getById(@PathVariable Long id) {
        return Result.success(requirementPublishApplyService.getById(id));
    }

    @GetMapping("/getAll")
    public Result<List<RequirementPublishApply>> getAll() {
        return Result.success(requirementPublishApplyService.list());
    }

    @GetMapping("/page/{page}")
    public Result<Page<RequirementPublishApply>> page(
            @PathVariable int page) {
        return Result.success(requirementPublishApplyService.getRequirementPublishApplyByPage(page));
    }

    @GetMapping("/getByStatus/{status}")
    public Result<List<RequirementPublishApply>> getByStatus(@PathVariable Integer status) {
        QueryWrapper<RequirementPublishApply> wrapper = new QueryWrapper<>();
        wrapper.eq("status", status);
        return Result.success(requirementPublishApplyService.list(wrapper));
    }

    @PutMapping("/approve/{id}")
    public Result<Boolean> approve(@PathVariable Long id) {
        RequirementPublishApply entity = requirementPublishApplyService.getById(id);
        if (entity != null) {

            SystemMessage systemMessage = new SystemMessage();
            String message = "您提交的需求" + entity.getContent() + "申请已通过";
            systemMessageService.save(systemMessage);
            entity.setStatus(2);
            return Result.success(requirementPublishApplyService.updateById(entity));
        }
        return Result.error("记录不存在");
    }

    @PutMapping("/reject/{id}")
    public Result<Boolean> reject(@PathVariable Long id) {
        RequirementPublishApply entity = requirementPublishApplyService.getById(id);
        if (entity != null) {
            entity.setStatus(0);
            return Result.success(requirementPublishApplyService.updateById(entity));
        }
        return Result.error("记录不存在");
    }

    @GetMapping("/getByUserId/{userId}")
    public Result<List<RequirementPublishApply>> getByUserId(@PathVariable Long userId) {
        QueryWrapper<RequirementPublishApply> wrapper = new QueryWrapper<>();
        wrapper.eq("user_id", userId);
        return Result.success(requirementPublishApplyService.list(wrapper));
    }
}