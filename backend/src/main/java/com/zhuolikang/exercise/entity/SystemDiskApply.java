package com.zhuolikang.exercise.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = false)
@TableName("system_disk_apply")
public class SystemDiskApply {
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    private Long userId;
    private String reason;
    private String contactWay;
    private LocalDateTime applyTime;
    private int status;
}
