package com.zhuolikang.exercise.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode
public class ColumnIdNameMapping {
    private Long id;
    private Long parentId;
    private String title;
}
