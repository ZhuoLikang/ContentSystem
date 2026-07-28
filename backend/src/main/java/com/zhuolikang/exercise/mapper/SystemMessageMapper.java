package com.zhuolikang.exercise.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zhuolikang.exercise.entity.SystemMessage;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface SystemMessageMapper extends BaseMapper<SystemMessage> {
    @Select("select * from system_message where user_id = #{userId} order by time desc")
    IPage<SystemMessage> getSystemMessageList(Page<?> page, @Param("userId") Long userId);

    @Insert("insert into system_message(user_id, content) values(#{userId}, #{content})")
    void saveSystemMessage(Long userId,String content);
}
