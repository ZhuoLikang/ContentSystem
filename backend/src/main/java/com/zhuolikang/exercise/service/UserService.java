package com.zhuolikang.exercise.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.zhuolikang.exercise.entity.User;
import com.zhuolikang.exercise.dto.LoginDTO;
import com.zhuolikang.exercise.dto.RegisterDTO;
import com.zhuolikang.exercise.dto.UserDTO;

public interface UserService extends IService<User> {

    /**
     * 用户注册
     */
    UserDTO register(RegisterDTO registerDTO);

    /**
     * 用户登录
     */
    String login(LoginDTO loginDTO);

    /**
     * 根据用户名获取用户信息
     */
    UserDTO getUserInfo(String username);

    /**
     * 根据用户ID获取用户信息
     */
    UserDTO getUserById(Long userId);

    IPage<UserDTO> searchUsers(String keyword,int page,int size);

    boolean becomeManager(Long userId);

    boolean rejectBecomeManager(Long userId);

    void updateUsername(Long userId, String username);

    IPage<User> searchUser(String username, int page);
}