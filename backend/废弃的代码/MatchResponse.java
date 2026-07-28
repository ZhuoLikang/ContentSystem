package com.zhuolikang.exercise.dto;

import lombok.Data;

@Data
public class MatchResponse {
    private boolean success;
    private Long chatroomId;
    private String chatroomName;
}
