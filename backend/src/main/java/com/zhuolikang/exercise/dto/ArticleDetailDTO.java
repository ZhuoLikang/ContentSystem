package com.zhuolikang.exercise.dto;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = false)
public class ArticleDetailDTO {
    private Long id;
    private String title;
    private String content;
    private String authorName;
    private String createTime;
    private String authorId;
    private Long parentId;
}
