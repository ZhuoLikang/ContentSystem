package com.zhuolikang.exercise.dto;

import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode
@Data
public class SearchRequestDTO {
    private String keyword;
    private int size;

    private int articlesPage;
    private int columnsPage;

    private int articlesNumber;
    private int columnsNumber;

}
