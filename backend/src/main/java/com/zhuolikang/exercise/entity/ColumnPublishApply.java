package com.zhuolikang.exercise.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("column_publish_apply")
public class ColumnPublishApply {
    private Long id;
    private Long columnId;
    private Long authorId;
    private String columnName;
    private LocalDateTime time;
    private Integer status;
}
