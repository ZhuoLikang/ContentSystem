package com.zhuolikang.exercise.dto;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode
public class ArticlePublishApplyResultDTO {
    Long id;
    int status;
    int success;
}
