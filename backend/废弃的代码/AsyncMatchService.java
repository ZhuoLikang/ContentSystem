package com.zhuolikang.exercise.service.impl;

import com.zhuolikang.exercise.dto.MatchRequest;
import com.zhuolikang.exercise.dto.MatchResponse;
import com.zhuolikang.exercise.mapper.ChatRoomMapper;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

@Service
public class AsyncMatchService {
    private final Map<String, MatchWaiting> waitingFutures = new ConcurrentHashMap<>();
    private final Object lock = new Object();
    @Autowired
    ChatRoomMapper chatRoomMapper;
    // 匹配等待包装类
    @Data
    private static class MatchWaiting {
        private final CompletableFuture<MatchResponse> future;
        private final MatchRequest request;
        private final long expireTime;
        private String Tag;
        public int currentMatchedCount = 0;
        public boolean isExpired() {
            return System.currentTimeMillis() > expireTime;
        }
    }

    public CompletableFuture<MatchResponse> matchUserAsync(MatchRequest request) {
        synchronized (lock) {
            cleanupExpired(); // 清理过期请求

            // 1. 尝试立即匹配
            List<MatchWaiting> matchWaitings = findMatch(request);

            if (matchWaitings.get(0).currentMatchedCount == request.getCount()) {
                MatchResponse matchResponse = new MatchResponse();
                matchResponse.setSuccess(true);
                String chatroomName = "chatroom_" + request.getTag() + "_" + request.getCount();
                chatRoomMapper.addNewChatroom(chatroomName);
                Long chatroomId = chatRoomMapper.getChatRoomIdByName(chatroomName);
                matchResponse.setChatroomId(chatroomId);
                matchResponse.setChatroomName(chatroomName);
                for(MatchWaiting waiting: matchWaitings){
                    waiting.getFuture().complete(matchResponse);
                }
                return CompletableFuture.completedFuture(matchResponse);
            } else {
                // 2. 没有匹配：创建异步任务等待匹配
                CompletableFuture<MatchResponse> future = new CompletableFuture<>();
                long expireTime = System.currentTimeMillis() + 60000; // 1分钟超时
                MatchWaiting waiting = new MatchWaiting(future, request, expireTime);
                waiting.setCurrentMatchedCount(matchWaitings.get(0).currentMatchedCount);
                waitingFutures.put(request.getUserName(), waiting);

                // 设置超时处理
                scheduleTimeout(future, request.getUserName(), expireTime);

                return future;
            }
        }
    }

    private List<MatchWaiting> findMatch(MatchRequest request) {
        List<MatchWaiting> matchWaitings = new ArrayList<>();
        for(Map.Entry<String,MatchWaiting> entry: waitingFutures.entrySet()){
            String key = entry.getKey();
            MatchWaiting value = entry.getValue();
            if(Objects.equals(value.getTag(), request.getTag()) && value.getRequest().getCount() == request.getCount()){
                matchWaitings.add(value);
                value.currentMatchedCount++;
            }
        }

        return matchWaitings;
    }

    private void cleanupExpired() {
        for(Map.Entry<String,MatchWaiting> entry: waitingFutures.entrySet()){
            String key = entry.getKey();
            MatchWaiting value = entry.getValue();
            if(value.isExpired()){
                MatchResponse matchResponse = new MatchResponse();
                matchResponse.setSuccess(false);
                matchResponse.setChatroomId(null);
                value.getFuture().complete(matchResponse);
                waitingFutures.remove(key);
            }

        }
    }

    private void scheduleTimeout(CompletableFuture<MatchResponse> future,
                                 String username, long expireTime) {
        CompletableFuture.delayedExecutor(60, TimeUnit.SECONDS)
                .execute(() -> {
                    synchronized (lock) {
                        MatchWaiting waiting = waitingFutures.get(username);
                        if (waiting != null && waiting.isExpired()) {
                            waitingFutures.remove(username);
                            if (!future.isDone()) {
                                MatchResponse matchResponse = new MatchResponse();
                                matchResponse.setSuccess(false);
                                matchResponse.setChatroomId(null);
                                future.complete(matchResponse);
                            }
                        }
                    }
                });
    }
}