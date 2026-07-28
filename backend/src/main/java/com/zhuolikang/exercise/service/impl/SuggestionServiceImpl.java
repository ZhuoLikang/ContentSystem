package com.zhuolikang.exercise.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zhuolikang.exercise.entity.Suggestion;
import com.zhuolikang.exercise.mapper.SuggestionMapper;
import com.zhuolikang.exercise.service.SuggestionService;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class SuggestionServiceImpl extends ServiceImpl<SuggestionMapper, Suggestion> implements SuggestionService {

    @Override
    public List<Suggestion> getAllSuggestions() {
        LambdaQueryWrapper<Suggestion> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(Suggestion::getCreateTime);
        return this.list(wrapper);
    }

    @Override
    public boolean createSuggestion(Suggestion suggestion) {
        suggestion.setStatus(0);
        return this.save(suggestion);
    }
}