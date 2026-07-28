package com.zhuolikang.exercise.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("chat_room_member")
public class ChatRoomMember {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("room_id")
    private Long roomId;

    @TableField("user_id")
    private Long userId;

    private Integer role;

    @TableField(value = "join_time", fill = FieldFill.INSERT)
    private LocalDateTime joinTime;

    @TableField("last_read_time")
    private LocalDateTime lastReadTime;

    @TableField("unread_count")
    private Integer unreadCount;

    private Integer status;
}
