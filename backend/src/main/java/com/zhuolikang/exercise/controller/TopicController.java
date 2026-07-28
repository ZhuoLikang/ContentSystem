package com.zhuolikang.exercise.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.zhuolikang.exercise.dto.Result;
import com.zhuolikang.exercise.entity.Topic;
import com.zhuolikang.exercise.service.TopicService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/topic")
public class TopicController {

    @Autowired
    private TopicService topicService;

//    @GetMapping("/loadroottopics")
//    public Result<IPage<Topic>> getRootTopics(
//            @RequestParam int page
//    ) {
//        return Result.success(topicService.getRootTopics(page));
//    }

    @GetMapping("/children/{parentId}")
    public Result<List<Topic>> getChildrenTopics(@PathVariable Long parentId) {
        return Result.success(topicService.getChildrenTopics(parentId));
    }

    @GetMapping("/detail/{id}")
    public Result<?> getTopicDetail(@PathVariable Long id) {
        return Result.success(topicService.getTopicDetail(id));
    }

    @PostMapping("/createtopic")
    public Result<Boolean> createTopic(@RequestBody Topic topic) {
        return Result.success(topicService.createTopic(topic));
    }

    @GetMapping("/searchtopic")
    public Result<?> searchTopics(
            @RequestParam String keyword,
            @RequestParam int page
    ) {
        System.out.println("System.out.println(keyword);");
        System.out.println(keyword);
        return Result.success(topicService.searchTopics(keyword,page));
    }

    @PutMapping("/publishtopic/{topicId}")
    public Result<?> publishTopic(@PathVariable Long topicId) {
        return Result.success(topicService.publishTopic(topicId));
    }
    @GetMapping("/loadtopicchildrentopics")
    public Result<?> loadTopicChildrenTopics(
            @RequestParam(required = false) Long topicId,
            @RequestParam int page
    ) {
        System.out.println(topicId);
        System.out.println("@GetMapping(\"/loadtopicchildrentopics\")");
        return Result.success(topicService.loadTopicChildrenTopics(topicId, page));
    }

    @GetMapping("/loadtopicchildrenviews")
    public Result<?> loadTopicChildrenViews(
            @RequestParam(required = false) Long topicId,
            @RequestParam int page
    ) {
        System.out.println("System.out.println(topicId);");
        System.out.println(topicId);
        return Result.success(topicService.loadTopicChildrenViews(topicId, page));
    }
    @GetMapping("/get/{id}")
    public Result<?> getTopic(@PathVariable Long id) {
        return Result.success(topicService.getById(id));
    }
}
