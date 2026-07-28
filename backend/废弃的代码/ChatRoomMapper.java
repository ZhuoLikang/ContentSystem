package com.zhuolikang.exercise.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zhuolikang.exercise.entity.ChatRoom;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface ChatRoomMapper extends BaseMapper<ChatRoom> {

    @Insert("insert into chat_room (name) values (#{name})")
    public void addNewChatroom(@Param("name") String name);

    @Select("select id from chat_room where name = #{name} and status = 1")
    public Long getChatRoomIdByName(@Param("name") String name);


}
