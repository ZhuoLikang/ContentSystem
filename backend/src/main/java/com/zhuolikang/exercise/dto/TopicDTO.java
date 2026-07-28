package com.zhuolikang.exercise.dto;

import lombok.Data;
import java.util.List;

@Data
public class TopicDTO {
    private Long id;
    private String title;
    private String content;
    private Long parentTopicId;
    private Long creatorId;
    private Integer viewCount;
    private Integer replyCount;
    private List<TopicDTO> children;
    private List<ViewDTO> views;
}
