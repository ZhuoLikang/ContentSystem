package com.zhuolikang.exercise.controller;

import com.zhuolikang.exercise.dto.Result;
import com.zhuolikang.exercise.service.impl.VideoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/video")
public class VideoController {
    @Autowired
    VideoService videoService;
    /**
     * 删除视频
     * @param params 包含 videoUrl 的参数
     * @return 删除结果
     */
    @DeleteMapping("/delete")
    public Result<?> deleteVideo(@RequestBody Map<String, String> params) {
        String videoUrl = params.get("videoUrl");
        Long articleId = Long.valueOf(params.get("articleId"));
        if (videoUrl == null || videoUrl.trim().isEmpty()) {
            return Result.error(400, "视频URL不能为空");
        }

        try {
            boolean success = videoService.deleteVideoByUrl(articleId,videoUrl);
            if (success) {
                return Result.success("视频删除成功");
            } else {
                return Result.error(500, "视频文件不存在或删除失败");
            }
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error(500, "删除视频失败：" + e.getMessage());
        }
    }
}
