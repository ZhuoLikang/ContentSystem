package com.zhuolikang.exercise.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zhuolikang.exercise.dto.Result;
import com.zhuolikang.exercise.entity.SystemMessage;
import com.zhuolikang.exercise.entity.TopicPublishApply;
import com.zhuolikang.exercise.service.SystemMessageService;
import com.zhuolikang.exercise.service.TopicPublishApplyService;
import com.zhuolikang.exercise.service.TopicService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/topicPublishApply")
public class TopicPublishApplyController {

    @Autowired
    private TopicPublishApplyService topicPublishApplyService;
    @Autowired
    TopicService topicService;
    @Autowired
    SystemMessageService systemMessageService;

    @PostMapping("/save")
    public Result<Boolean> save(@RequestBody TopicPublishApply entity) {
        if (entity.getStatus() == null) {
            entity.setStatus(1);
        }
        return Result.success(topicPublishApplyService.save(entity));
    }

    @DeleteMapping("/delete/{id}")
    public Result<Boolean> deleteById(@PathVariable Long id) {
        return Result.success(topicPublishApplyService.removeById(id));
    }

    @PutMapping("/update")
    public Result<Boolean> update(@RequestBody TopicPublishApply entity) {
        return Result.success(topicPublishApplyService.updateById(entity));
    }

    @GetMapping("/get/{id}")
    public Result<TopicPublishApply> getById(@PathVariable Long id) {
        return Result.success(topicPublishApplyService.getById(id));
    }

    @GetMapping("/getAll")
    public Result<List<TopicPublishApply>> getAll() {
        return Result.success(topicPublishApplyService.list());
    }

    @GetMapping("/page/{page}")
    public Result<Page<TopicPublishApply>> page(
            @PathVariable int page
            ) {
        return Result.success(topicPublishApplyService.getTopicPublishApplyByPage(page));
    }

    @GetMapping("/getByStatus/{status}")
    public Result<List<TopicPublishApply>> getByStatus(@PathVariable Integer status) {
        QueryWrapper<TopicPublishApply> wrapper = new QueryWrapper<>();
        wrapper.eq("status", status);
        return Result.success(topicPublishApplyService.list(wrapper));
    }

    @PutMapping("/approve/{id}")
    public Result<Boolean> approve(@PathVariable Long id) {
        TopicPublishApply entity = topicPublishApplyService.getById(id);
        if (entity != null) {
            SystemMessage systemMessage = new SystemMessage();
            systemMessage.setContent("您的帖子"+entity.getContent()+"申请已通过审核");
            systemMessage.setUserId(entity.getAuthorId());
            systemMessageService.save(systemMessage);
            topicService.publishTopic(entity.getTopicId());
            entity.setStatus(2);
            return Result.success(topicPublishApplyService.updateById(entity));
        }
        return Result.error("记录不存在");
    }

    @PutMapping("/reject/{id}")
    public Result<Boolean> reject(@PathVariable Long id) {
        TopicPublishApply entity = topicPublishApplyService.getById(id);
        if (entity != null) {
            entity.setStatus(0);
            return Result.success(topicPublishApplyService.updateById(entity));
        }
        return Result.error("记录不存在");
    }

    @GetMapping("/getByAuthorId/{authorId}")
    public Result<List<TopicPublishApply>> getByAuthorId(@PathVariable Long authorId) {
        QueryWrapper<TopicPublishApply> wrapper = new QueryWrapper<>();
        wrapper.eq("author_id", authorId);
        return Result.success(topicPublishApplyService.list(wrapper));
    }
}
