package com.zhuolikang.exercise.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("requirement_publish_apply")
public class RequirementPublishApply {
    private Long id;
    private Long userId;
    private Long requirementId;
    private String content;
    private Integer status;
    private LocalDateTime time;
}
