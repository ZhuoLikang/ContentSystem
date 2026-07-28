package com.zhuolikang.exercise.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zhuolikang.exercise.dto.Result;
import com.zhuolikang.exercise.entity.SystemMessage;
import com.zhuolikang.exercise.entity.ViewPublishApply;
import com.zhuolikang.exercise.service.SystemMessageService;
import com.zhuolikang.exercise.service.ViewPublishApplyService;
import com.zhuolikang.exercise.service.ViewService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/viewPublishApply")
public class ViewPublishApplyController {

    @Autowired
    private ViewPublishApplyService viewPublishApplyService;
    @Autowired
    SystemMessageService systemMessageService;
    @Autowired
    ViewService viewService;

    @PostMapping("/save")
    public Result<Boolean> save(@RequestBody ViewPublishApply entity) {
        if (entity.getStatus() == 0) {
            entity.setStatus(1);
        }
        return Result.success(viewPublishApplyService.save(entity));
    }

    @DeleteMapping("/delete/{id}")
    public Result<Boolean> deleteById(@PathVariable Long id) {
        return Result.success(viewPublishApplyService.removeById(id));
    }

    @PutMapping("/update")
    public Result<Boolean> update(@RequestBody ViewPublishApply entity) {
        return Result.success(viewPublishApplyService.updateById(entity));
    }

    @GetMapping("/get/{id}")
    public Result<ViewPublishApply> getById(@PathVariable Long id) {
        return Result.success(viewPublishApplyService.getById(id));
    }

    @GetMapping("/getAll")
    public Result<List<ViewPublishApply>> getAll() {
        return Result.success(viewPublishApplyService.list());
    }

    @GetMapping("/page/{page}")
    public Result<Page<ViewPublishApply>> page(
            @PathVariable int page) {
        return Result.success(viewPublishApplyService.getViewPublishApplyByPage(page));
    }

    @GetMapping("/getByStatus/{status}")
    public Result<List<ViewPublishApply>> getByStatus(@PathVariable Integer status) {
        QueryWrapper<ViewPublishApply> wrapper = new QueryWrapper<>();
        wrapper.eq("status", status);
        return Result.success(viewPublishApplyService.list(wrapper));
    }

    @PutMapping("/approve/{id}")
    public Result<Boolean> approve(@PathVariable Long id) {
        ViewPublishApply entity = viewPublishApplyService.getById(id);
        if (entity != null) {
            Long viewId = entity.getViewId();
            String attitude = entity.getAttitude();
            SystemMessage systemMessage = new SystemMessage();
            String message = "您提交的看法" + attitude + "申请已通过";
            systemMessage.setContent(message);
            systemMessage.setUserId(entity.getAuthorId());
            systemMessageService.save(systemMessage);
            viewService.publishView(viewId);
            entity.setStatus(2);
            return Result.success(viewPublishApplyService.updateById(entity));
        }

        return Result.error("记录不存在");
    }

    @PutMapping("/reject/{id}")
    public Result<Boolean> reject(@PathVariable Long id) {
        ViewPublishApply entity = viewPublishApplyService.getById(id);
        if (entity != null) {
            entity.setStatus(0);
            return Result.success(viewPublishApplyService.updateById(entity));
        }
        return Result.error("记录不存在");
    }

    @GetMapping("/getByAuthorId/{authorId}")
    public Result<List<ViewPublishApply>> getByAuthorId(@PathVariable Long authorId) {
        QueryWrapper<ViewPublishApply> wrapper = new QueryWrapper<>();
        wrapper.eq("author_id", authorId);
        return Result.success(viewPublishApplyService.list(wrapper));
    }
}