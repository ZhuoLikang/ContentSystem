package com.zhuolikang.exercise.dto;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

@EqualsAndHashCode
@Data
public class SearchResultDTO {
    private List<ArticleDTO> articlesList;
    private List<ColumnDTO> columnsList;

    private int articlesTotal;
    private int columnsTotal;


    public void setArticles(List<ArticleDTO> records) {
        this.articlesList = records;
    }

    public void setColumns(List<ColumnDTO> records) {
        this.columnsList = records;
    }


}
