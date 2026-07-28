package com.zhuolikang.exercise.controller;

import com.zhuolikang.exercise.dto.ArticleDTO;
import com.zhuolikang.exercise.dto.Result;
import com.zhuolikang.exercise.dto.SearchRequestDTO;
import com.zhuolikang.exercise.dto.SearchResultDTO;
import com.zhuolikang.exercise.service.ArticleService;
import com.zhuolikang.exercise.service.SearchService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RequestMapping("/api")
@RestController
public class SearchController {

    @Autowired
    private ArticleService articleService;

    @Autowired
    SearchService searchService;

    @PostMapping("/search")
    public Result<SearchResultDTO> search(@RequestBody SearchRequestDTO request) {
        try{
            System.out.println("执行到这里了");
            SearchResultDTO result = searchService.search(request);
            return Result.success(result);
        }catch (Exception e){
            return Result.error(500, e.getMessage());
        }

    }
}
