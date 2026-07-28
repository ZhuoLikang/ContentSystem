package com.zhuolikang.exercise.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zhuolikang.exercise.entity.Suggestion;
import java.util.List;

public interface SuggestionService extends IService<Suggestion> {
    List<Suggestion> getAllSuggestions();
    boolean createSuggestion(Suggestion suggestion);
}
