package com.zhuolikang.exercise.controller;

import com.zhuolikang.exercise.dto.Result;
import com.zhuolikang.exercise.entity.SystemMessage;
import com.zhuolikang.exercise.service.SystemMessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/systemMessage")
public class SystemMessageController {

    @Autowired
    SystemMessageService systemMessageService;

    @GetMapping("/getSystemMessage")
    public Result<?> getSystemMessage(
            @RequestParam("userId") Long userId,
            @RequestParam("page") int page
    ){
        try{
            return Result.success(systemMessageService.getSystemMessageList(userId,page));
        }catch(Exception e){
            return Result.error("获取系统消息失败");
        }
    }

    @PostMapping("/sendSystemMessage")
    public Result<?> sendSystemMessage(@RequestBody SystemMessage systemMessage){
        try{
            systemMessageService.save(systemMessage);
            return Result.success("发送系统消息成功");
        }catch(Exception e){
            return Result.error("发送系统消息失败");
        }
    }
}
