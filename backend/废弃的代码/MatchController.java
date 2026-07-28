package com.zhuolikang.exercise.controller;

import com.zhuolikang.exercise.dto.MatchRequest;
import com.zhuolikang.exercise.dto.MatchResponse;
import com.zhuolikang.exercise.dto.Result;
import com.zhuolikang.exercise.service.impl.AsyncMatchService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.concurrent.CompletableFuture;

@RestController
public class MatchController {

    @Autowired
    private AsyncMatchService matchService;

//    @PostMapping("/api/match")
//    public CompletableFuture<Result<MatchResponse>> requestMatch(
//            @RequestBody MatchRequest request) {
//
//        return matchService.matchUserAsync(request)
//                .thenApply(result -> {
//                    return Result.success(MatchResponse.from(result));
//                })
//                .exceptionally(ex -> {
//                    return Result.error(ex.getMessage());
//                });
//    }

}