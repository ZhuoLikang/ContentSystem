package com.zhuolikang.exercise.dto;

import lombok.Data;

@Data
public class SearchDTO {
    private String keyword;
    private String type; // topic, view
    private Integer pageNum = 1;
    private Integer pageSize = 10;
}