package com.zhuolikang.exercise.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zhuolikang.exercise.dto.UserDTO;
import com.zhuolikang.exercise.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface UserMapper extends BaseMapper<User> {

    @Select("SELECT id,username,create_time FROM user WHERE username LIKE CONCAT('%', #{keyword}, '%') AND status = 1 order by create_time DESC")
    IPage<UserDTO> searchUsers(Page<?> page, @Param("keyword")String keyword);

    @Select("SELECT * FROM user WHERE id = #{userId} AND status = 1")
    User getUserById(@Param("userId")Long userId);
}