package com.zhuolikang.exercise.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ArticleCreateDTO {

    private String title;
    private String description;
    private Long authorId;
    private String authorName;
    private String content;
    private String categoryName;
    private String columnName;
    private String videoUrl;

}
