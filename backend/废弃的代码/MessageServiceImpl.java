package com.zhuolikang.exercise.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import com.zhuolikang.exercise.dto.MessageDTO;

import com.zhuolikang.exercise.service.MessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MessageServiceImpl extends ServiceImpl<MessageMapper, Message> implements MessageService {

    @Autowired
    private MessageMapper messageMapper;
    @Override
    public void saveMessage(Message message) {
        this.save(message);
    }

    @Override
    public List<MessageDTO> getMessages(Long roomId) {
        return messageMapper.selectByChatroomId(roomId);
    }
}
