package com.zhuolikang.exercise.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@TableName("favourites_columns")
@EqualsAndHashCode(callSuper = false)
@Data
public class FavouriteColumn {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("column_id")
    private Long columnId;

    @TableField("user_id")
    private Long userId;

    private int status;
}
