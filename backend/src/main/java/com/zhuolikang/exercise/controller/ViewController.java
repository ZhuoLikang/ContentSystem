package com.zhuolikang.exercise.controller;

import com.zhuolikang.exercise.dto.Result;
import com.zhuolikang.exercise.entity.View;
import com.zhuolikang.exercise.service.ViewService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/view")
public class ViewController {

    @Autowired
    private ViewService viewService;

    @GetMapping("/topic/{topicId}")
    public Result<?> getViewsByTopicId(@PathVariable Long topicId) {
        return Result.success(viewService.getViewsByTopicId(topicId));
    }

    @GetMapping("/detail/{id}")
    public Result<?> getViewDetail(@PathVariable Long id) {
        return Result.success(viewService.getViewDetail(id));
    }

    @PostMapping("/create")
    public Result<Boolean> createView(@RequestBody View view) {
        return Result.success(viewService.createView(view));
    }

    @PostMapping("/like/{id}")
    public Result<Boolean> likeView(@PathVariable Long id) {
        return Result.success(viewService.likeView(id));
    }

    @GetMapping("/searchview")
    public Result<?> searchViews(
            @RequestParam String keyword,
            @RequestParam int page
    ) {
        return Result.success(viewService.searchViews(keyword, page));
    }

    @PutMapping("/publishview/{viewId}")
    public Result<?> publishView(@PathVariable Long viewId) {
        return Result.success(viewService.publishView(viewId));
    }
    @PostMapping("/publishview")
    public Result<?> publishViewByData(@RequestBody View view) {
        viewService.publishViewByData(view);
        return Result.success();
    }
    @PutMapping("/publishviewbyedit")
    public Result<?> publishViewByEdit(@RequestBody View view) {
        viewService.publishViewByEdit(view);
        return Result.success();
    }

    @GetMapping("/getmyviews")
    public Result<?> getMyViews(@RequestParam Long userId,@RequestParam int page){
        return Result.success(viewService.getMyViews(userId,page));
    }
    @GetMapping("/getviewcomments")
    public Result<?> getViewComments(
            @RequestParam Long viewId,
            @RequestParam int page
    ){
        return Result.success(viewService.getViewComments(viewId,page));
    }





}
