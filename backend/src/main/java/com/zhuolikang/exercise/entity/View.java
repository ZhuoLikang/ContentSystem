// View.java
package com.zhuolikang.exercise.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("view")
public class View {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String attitude;
    private String reason;
    private Long topicId;
    private Long parentViewId;
    private Long userId;
    private Integer likeCount;
    private Integer commentCount;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    private int status;
}
