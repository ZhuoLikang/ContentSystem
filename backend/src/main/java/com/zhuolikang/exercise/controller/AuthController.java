package com.zhuolikang.exercise.controller;

import com.zhuolikang.exercise.dto.LoginDTO;
import com.zhuolikang.exercise.dto.RegisterDTO;
import com.zhuolikang.exercise.dto.Result;
import com.zhuolikang.exercise.dto.UserDTO;
import com.zhuolikang.exercise.entity.SystemDiskApply;
import com.zhuolikang.exercise.entity.SystemMessage;
import com.zhuolikang.exercise.service.SystemDiskApplyService;
import com.zhuolikang.exercise.service.SystemMessageService;
import com.zhuolikang.exercise.service.UserService;
import com.zhuolikang.exercise.utils.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*", maxAge = 3600)
public class AuthController {

    @Autowired
    private SystemMessageService systemMessageService;
    @Autowired
    private UserService userService;
    @Autowired
    SystemDiskApplyService systemDiskApplyService;

    @Autowired
    private JwtUtil jwtUtil;

    /**
     * 用户注册
     */
    @PostMapping("/register")
    public Result<?> register(@Validated @RequestBody RegisterDTO registerDTO) {
        try {
            UserDTO userDTO = userService.register(registerDTO);
            return Result.success(userDTO);
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 用户登录
     */
    @PostMapping("/login")
    public Result<Map<String, Object>> login(@Validated @RequestBody LoginDTO loginDTO) {
        try {
            System.out.println("执行到这里了");
            String token = userService.login(loginDTO);
            System.out.println("执行到这里了==============");
            UserDTO userDTO = userService.getUserInfo(loginDTO.getUsername());

            Map<String, Object> data = new HashMap<>();
            data.put("token", token);
            data.put("user", userDTO);

            return Result.success(data);
        } catch (RuntimeException e) {

            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取用户信息
     */
    @GetMapping("/info")
    public Result<UserDTO> getUserInfo(HttpServletRequest request) {
        try {
            String token = request.getHeader("Authorization");
            if (token != null && token.startsWith("Bearer ")) {
                token = token.substring(7);
                String username = jwtUtil.getUsernameFromToken(token);
                UserDTO userDTO = userService.getUserInfo(username);
                return Result.success(userDTO);
            }
            return Result.error(401, "未登录");
        } catch (Exception e) {
            return Result.error(401, "获取用户信息失败");
        }
    }

    /**
     * 退出登录
     */
    @PostMapping("/logout")
    public Result<?> logout() {
        return Result.success("退出成功");
    }


    @PutMapping("/becomeManager/{userId}")
    public Result<?> becomeManager(@PathVariable Long userId) {
        SystemMessage systemMessage = new SystemMessage();
        systemMessage.setUserId(userId);
        systemMessage.setContent("you are a manager now");


        return Result.success(userService.becomeManager(userId));
    }

    @PutMapping("/rejectbecomemanager/{userId}")
    public Result<?> rejectBecomeManager(@PathVariable Long userId) {
        return Result.success(userService.rejectBecomeManager(userId));
    }
    @PutMapping("/updateuser")
    public Result<?> updateUsername(@RequestParam Long userId,@RequestParam String username) {
        userService.updateUsername(userId,username);
        return Result.success();
    }

    @GetMapping("/searchuser")
    public Result<?> searchUser(
            @RequestParam String username,
            @RequestParam int page
    ){
        return Result.success(userService.searchUser(username,page));
    }
}