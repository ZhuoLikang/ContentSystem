package com.zhuolikang.exercise.dto;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

//作为文章和专栏公共的适配类
@Data
@EqualsAndHashCode
public class CommonDTO
{
    //article或者column
    private String type;
    //articleId或者columnId，得看type
    private Long id;
    private String title;
    private String description;
    private String authorName;
    private Long authorId;
    private int followerCount;
    private LocalDateTime createTime;

}
