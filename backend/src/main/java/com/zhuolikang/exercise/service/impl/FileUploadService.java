package com.zhuolikang.exercise.service.impl;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@Service
@Slf4j
public class FileUploadService {

    @Value("${upload.image.path}")
    private String imageUploadPath;

    @Value("${upload.video.path}")
    private String videoUploadPath;

    @Value("${server.address:localhost}")
    private String serverAddress;

    @Value("${server.port:8080}")
    private String serverPort;

    /**
     * 上传文件通用方法
     */
    public String uploadFile(MultipartFile file, String type) throws IOException {
        // 1. 验证文件
        validateFile(file, type);

        // 2. 确定存储路径
        String uploadPath = type.equals("image") ? imageUploadPath : videoUploadPath;

        // 3. 生成文件名
        String originalFilename = file.getOriginalFilename();
        String extension = getFileExtension(originalFilename);
        String fileName = generateFileName(type, extension);

        // 4. 创建目录
        File uploadDir = new File(uploadPath);
        if (!uploadDir.exists()) {
            uploadDir.mkdirs();
        }

        // 5. 保存文件
        File destFile = new File(uploadPath + fileName);
        file.transferTo(destFile);

        // 6. 生成访问URL
        String fileUrl = generateFileUrl(fileName, type);

        log.info("文件上传成功: {}, URL: {}", originalFilename, fileUrl);

        return fileUrl;
    }

    /**
     * 验证文件
     */
    private void validateFile(MultipartFile file, String type) {
        if (file.isEmpty()) {
            throw new IllegalArgumentException("文件不能为空");
        }

        String originalFilename = file.getOriginalFilename();
        String extension = getFileExtension(originalFilename).toLowerCase();

        if (type.equals("image")) {
            // 验证图片格式
            List<String> allowedImageTypes = Arrays.asList("jpg", "jpeg", "png", "gif", "bmp", "webp");
            if (!allowedImageTypes.contains(extension)) {
                throw new IllegalArgumentException("不支持的图片格式: " + extension);
            }

            // 验证图片大小（例如限制5MB）
            if (file.getSize() > 5 * 1024 * 1024) {
                throw new IllegalArgumentException("图片大小不能超过5MB");
            }
        } else if (type.equals("video")) {
            // 验证视频格式
            List<String> allowedVideoTypes = Arrays.asList("mp4", "avi", "mov", "wmv", "flv", "mkv", "webm");
            if (!allowedVideoTypes.contains(extension)) {
                throw new IllegalArgumentException("不支持的视频格式: " + extension);
            }

            // 验证视频大小（例如限制100MB）
            if (file.getSize() > 100 * 1024 * 1024) {
                throw new IllegalArgumentException("视频大小不能超过100MB");
            }
        }
    }

    /**
     * 获取文件扩展名
     */
    private String getFileExtension(String filename) {
        if (filename == null || filename.lastIndexOf(".") == -1) {
            return "";
        }
        return filename.substring(filename.lastIndexOf(".") + 1);
    }

    /**
     * 生成文件名
     */
    private String generateFileName(String type, String extension) {
        String timestamp = String.valueOf(System.currentTimeMillis());
        String uuid = UUID.randomUUID().toString().replace("-", "").substring(0, 8);
        return String.format("%s_%s_%s.%s", type, timestamp, uuid, extension);
    }

    /**
     * 生成文件访问URL
     */
    private String generateFileUrl(String fileName, String type) {
        String urlPrefix = type.equals("image") ? "/images/" : "/videos/";

        // 开发环境
        if ("localhost".equals(serverAddress)) {
            return "http://localhost:" + serverPort + urlPrefix + fileName;
        }

        // 生产环境
        return "https://" + serverAddress + urlPrefix + fileName;
    }
}
