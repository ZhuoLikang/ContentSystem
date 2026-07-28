package com.zhuolikang.exercise.service;


import com.zhuolikang.exercise.dto.SearchRequestDTO;
import com.zhuolikang.exercise.dto.SearchResultDTO;

public interface SearchService {
    public SearchResultDTO search(SearchRequestDTO request);
}
