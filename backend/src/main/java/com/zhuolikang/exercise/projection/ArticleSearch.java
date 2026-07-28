package com.zhuolikang.exercise.projection;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ArticleSearch {
    private Long id;
    private String title;
    private String content;
    private String authorName;
    private String columnName;
}
