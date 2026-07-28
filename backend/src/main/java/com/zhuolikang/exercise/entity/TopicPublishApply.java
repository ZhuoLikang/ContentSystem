package com.zhuolikang.exercise.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("topic_publish_apply")
public class TopicPublishApply {
    private Long id;
    private Long topicId;
    private Long authorId;
    private String content;
    private Integer status;
    private LocalDateTime time;
}
