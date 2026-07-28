package com.zhuolikang.exercise.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = false)
@TableName("columntable")
public class ColumnEntity {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    @TableField("title")
    private String title;

    private String description;

    private String categoryName;
    @TableField("author_id")
    private Long authorId;

    @TableField("author_name")
    private String authorName;


    @TableField("follower_count")
    private Integer followerCount;

    //是否是系统盘的内容
    @TableField("is_official")
    private Integer isOfficial;

    @TableField("is_recommend")
    private Integer isRecommend;

    private Long parentId;
    private Integer status;

    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}