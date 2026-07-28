package com.zhuolikang.exercise.controller;

import com.zhuolikang.exercise.dto.ChatRoomDTO;
import com.zhuolikang.exercise.dto.MessageDTO;
import com.zhuolikang.exercise.dto.Result;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    @GetMapping("/load-message")
    public Result<List<MessageDTO>> loadMessage() {
        return Result.success(null);
    }

    @GetMapping("/load-chatrooms")
    public Result<List<ChatRoomDTO>> loadChatrooms() {
        return Result.success(null);
    }

    @PostMapping("/save-message")
    public void saveMessage(@RequestBody MessageDTO messageDTO) {

    }
}
