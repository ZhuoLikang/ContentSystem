package com.zhuolikang.exercise.dto;

import lombok.Data;

@Data
public class ArticleSavingDTO {


    String title;
    String content;
    Long authorId;
    String authorName;
    String description;
    String videoUrl;
    String columnName;
}
