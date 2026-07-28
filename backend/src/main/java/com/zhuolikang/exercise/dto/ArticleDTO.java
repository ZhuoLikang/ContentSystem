package com.zhuolikang.exercise.dto;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode
public class ArticleDTO {
    private Long id;
    private String title;
    private String description;
    private Long authorId;
    private String authorName;
    private Long parentId;
    private int collectCount;
    private int isDraft;
    private LocalDateTime createTime;
}
