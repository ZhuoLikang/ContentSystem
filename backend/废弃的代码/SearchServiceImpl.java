package com.zhuolikang.exercise.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.zhuolikang.exercise.dto.*;
import com.zhuolikang.exercise.service.ArticleService;
import com.zhuolikang.exercise.service.ColumnService;
import com.zhuolikang.exercise.service.SearchService;
import com.zhuolikang.exercise.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;

@Slf4j
@Service
public class SearchServiceImpl implements SearchService {

    @Autowired
    ArticleService articleService;

    @Autowired
    ColumnService columnService;

    @Autowired
    UserService userService;
    @Override
    public SearchResultDTO search(SearchRequestDTO request) {
        String keyword = request.getKeyword();
        SearchResultDTO result = new SearchResultDTO();
        try {
            CompletableFuture<IPage<ArticleDTO>> articlesFuture = CompletableFuture.supplyAsync(() -> articleService.searchArticles(keyword, request.getArticlesPage(), request.getSize()));
            CompletableFuture<IPage<ColumnDTO>> columnsFuture = CompletableFuture.supplyAsync(() -> columnService.searchColumns(keyword, request.getColumnsPage(), request.getSize()));
            CompletableFuture.allOf(articlesFuture, columnsFuture).join();
            IPage<ArticleDTO> articles = articlesFuture.get();
            IPage<ColumnDTO> columns = columnsFuture.get();

            result.setArticles(articles.getRecords());
            result.setColumns(columns.getRecords());

            result.setArticlesTotal((int) articles.getTotal());
            result.setColumnsTotal((int) columns.getTotal());

            return result;
        }catch (Exception e){
            log.error("综合搜索失败: {}", e.getMessage(), e);
            return result;
        }
    }
}
