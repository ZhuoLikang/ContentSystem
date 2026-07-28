package com.zhuolikang.exercise.dto;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class ViewDetailDTO {
    private Long id;
    private String attitude;
    private String reason;
    private Long topicId;
    private Long parentViewId;
    private Long userId;
    private Integer likeCount;
    private Integer commentCount;
    private LocalDateTime createTime;
    private List<ViewDTO> comments;
    private Boolean liked;
}
