package com.zhuolikang.exercise.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = false)
@TableName("article")
public class Article {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private String title;

    private String content;
    private String columnName;
    private String description;
    private Long columnId;
    @TableField("cover_image")
    private String coverImage;

    @TableField("author_id")
    private Long authorId;

    @TableField("author_name")
    private String authorName;
    @TableField("parent_id")
    private Long parentId;
    @TableField("category_name")
    private String categoryName;


    @TableField("view_count")
    private Integer viewCount;

    @TableField("like_count")
    private Integer likeCount;

    @TableField("collect_count")
    private Integer collectCount;

    @TableField("comment_count")
    private Integer commentCount;

    @TableField("is_top")
    private Integer isTop;

    @TableField("is_recommend")
    private Integer isRecommend;

    private Integer status;

    @TableField("publish_time")
    private LocalDateTime publishTime;

    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}