package com.zhuolikang.exercise.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("chat_room")
public class ChatRoom {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private String name;

    private String description;

    @TableField("avatar_color")
    private String avatarColor;

    @TableField("creator_id")
    private Long creatorId;

    @TableField("is_private")
    private Integer isPrivate;

    @TableField("max_members")
    private Integer maxMembers;

    @TableField("current_members")
    private Integer currentMembers;

    @TableField("last_message_time")
    private LocalDateTime lastMessageTime;

    private Integer status;

    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableField(exist = false)
    private Integer unreadCount;

    @TableField(exist = false)
    private String lastMessage;
}
