package com.zhuolikang.exercise.dto;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode
public class ColumnDTO {

    private Long id;
    private String title;
    private String description;
    private Long authorId;
    private String authorName;
    private LocalDateTime createTime;
    private int followerCount;

}
