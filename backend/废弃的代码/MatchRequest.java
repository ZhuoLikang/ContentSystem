package com.zhuolikang.exercise.dto;

import lombok.Data;

@Data
public class MatchRequest {
    String tag;
    String userId;
    String userName;
    int count;
}
