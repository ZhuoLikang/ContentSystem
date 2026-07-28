package com.zhuolikang.exercise.service.impl;

import com.zhuolikang.exercise.mapper.ArticleMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;
import java.net.URL;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;

@Service
public class VideoService {

    @Autowired
    private ArticleMapper articleMapper;

    @Value("${upload.video.path}")
    private String uploadPath; // 配置文件中的上传路径，例如：D:/uploads/

    /**
     * 根据视频URL删除视频
     */
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteVideoByUrl(Long articleId,String videoUrl) throws Exception {
        // 1. 解析URL获取相对路径
        String relativePath = extractPathFromUrl(videoUrl);

        // 2. 构建文件绝对路径
        String absolutePath = uploadPath + relativePath;
        File videoFile = new File(absolutePath);

        // 3. 物理删除文件
        boolean fileDeleted = false;
        if (videoFile.exists()) {
            fileDeleted = videoFile.delete();
            if (!fileDeleted) {
                throw new RuntimeException("文件删除失败");
            }
        } else {
            // 文件不存在，记录日志但继续处理数据库
            System.out.println("文件不存在：" + absolutePath);
        }

        // 4. 更新数据库：将文章中的 videoUrl 字段设为 null
        // 方式一：根据 videoUrl 查找并更新
        articleMapper.updateVideoUrlToNull(articleId,videoUrl);

        // 方式二：根据文章ID更新（推荐，前端同时传 articleId）
        // int updated = articleMapper.updateVideoUrlById(articleId, null);

        return true;
    }

    /**
     * 从URL中提取文件路径
     * 例如：http://localhost:8080/uploads/videos/2024/01/abc123.mp4
     * 提取：/uploads/videos/2024/01/abc123.mp4
     */
    private String extractPathFromUrl(String videoUrl) throws Exception {
        URL url = new URL(videoUrl);
        String path = url.getPath(); // 得到 /uploads/videos/xxx.mp4
        return URLDecoder.decode(path, StandardCharsets.UTF_8.name());
    }
}
