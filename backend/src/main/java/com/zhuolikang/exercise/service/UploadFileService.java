package com.zhuolikang.exercise.service;

import org.springframework.web.multipart.MultipartFile;

public interface UploadFileService {
    String uploadImage(MultipartFile file);
    String uploadVideo(MultipartFile file);
    String uploadAudio(MultipartFile file);
}
