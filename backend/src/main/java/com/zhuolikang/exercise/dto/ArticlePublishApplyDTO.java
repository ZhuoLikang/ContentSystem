package com.zhuolikang.exercise.dto;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode
public class ArticlePublishApplyDTO {
    private Long articleId;
    private Long userId;
    private String title;
    private Long isPassed;
    private LocalDateTime publishTime;

}
