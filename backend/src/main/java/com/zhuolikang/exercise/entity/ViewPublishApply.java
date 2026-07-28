package com.zhuolikang.exercise.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("view_publish_apply")
public class ViewPublishApply {
    private Long id;
    private Long viewId;
    private Long authorId;
    private LocalDateTime time;
    private String attitude;
    private int status;
}
