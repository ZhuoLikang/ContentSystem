package com.zhuolikang.exercise.controller;

import com.zhuolikang.exercise.dto.CommonDTO;
import com.zhuolikang.exercise.dto.Result;
import com.zhuolikang.exercise.service.PersonalCenterService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/personalCenter")
public class PersonalCenterController {

    @Autowired
    PersonalCenterService personalCenterService;

    @GetMapping("/getMyFavouriteItems/{userId}")
    public Result<?> getMyFavouriteItems(@PathVariable Long userId){
        try{
            return Result.success(personalCenterService.getMyFavouriteItems(userId));
        }catch(Exception e){
            return Result.error("获取我的收藏失败");
        }
    }

    @GetMapping("/getMyItems/{userId}")
    public Result<?> getMyItems(@PathVariable Long userId){
        try{
            return Result.success(personalCenterService.getMyItems(userId));
        }catch(Exception e){
            return Result.error("获取我的内容失败");
        }
    }

    @GetMapping("/getUserDetailedInfo/{userId}")
    public Result<?> getUserDetailedInfo(@PathVariable Long userId){
        try{
            return Result.success(personalCenterService.getUserDetailInfoByUserId(userId));
        }catch(Exception e){
            return Result.error("获取用户信息失败");
        }
    }

}
