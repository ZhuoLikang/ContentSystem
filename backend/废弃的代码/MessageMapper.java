package com.zhuolikang.exercise.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zhuolikang.exercise.dto.MessageDTO;
import com.zhuolikang.exercise.entity.Message;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface MessageMapper extends BaseMapper<Message> {

    @Select("SELECT * FROM message WHERE room_id = #{chatroomId} ORDER BY create_time ASC")
    public List<MessageDTO> selectByChatroomId(Long chatroomId);
}
