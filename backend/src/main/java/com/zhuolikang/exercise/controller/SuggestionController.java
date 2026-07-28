package com.zhuolikang.exercise.controller;

import com.zhuolikang.exercise.dto.Result;
import com.zhuolikang.exercise.entity.Suggestion;
import com.zhuolikang.exercise.service.SuggestionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/suggestions")
public class SuggestionController {

    @Autowired
    private SuggestionService suggestionService;

    @GetMapping("/list")
    public Result<List<Suggestion>> getAllSuggestions() {
        return Result.success(suggestionService.getAllSuggestions());
    }

    @PostMapping("/create")
    public Result<Boolean> createSuggestion(@RequestBody Suggestion suggestion) {
        return Result.success(suggestionService.createSuggestion(suggestion));
    }
}
