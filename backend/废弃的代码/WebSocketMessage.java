package com.zhuolikang.exercise.dto;

import lombok.Data;

@Data
public class WebSocketMessage {
    private String type; // 消息类型: JOIN, LEAVE, MESSAGE, NOTICE
    private Long roomId;
    private Long senderId;
    private String senderName;
    private String content;
    private Long timestamp;
}
