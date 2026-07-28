package com.zhuolikang.exercise.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zhuolikang.exercise.dto.MessageDTO;
import com.zhuolikang.exercise.entity.ChatRoom;
import com.zhuolikang.exercise.entity.Message;

import java.util.List;

public interface MessageService extends IService<Message> {

    public void saveMessage(Message message);

    public List<MessageDTO> getMessages(Long chatroomId);

}
