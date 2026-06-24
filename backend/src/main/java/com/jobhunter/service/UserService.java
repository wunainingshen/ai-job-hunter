package com.jobhunter.service;

import com.jobhunter.dto.LoginRequest;
import com.jobhunter.dto.PasswordUpdateRequest;
import com.jobhunter.dto.RegisterRequest;
import com.jobhunter.entity.User;
import com.jobhunter.vo.LoginVO;
import com.jobhunter.vo.UserVO;

/**
 * 用户服务接口
 */
public interface UserService {

    /**
     * 用户注册
     */
    UserVO register(RegisterRequest request);

    /**
     * 用户登录
     */
    LoginVO login(LoginRequest request);

    /**
     * 用户登出
     */
    void logout(String token);

    /**
     * 获取用户信息
     */
    UserVO getUserInfo(Long userId);

    /**
     * 更新用户信息
     */
    UserVO updateUser(Long userId, UserVO userVO);

    /**
     * 更新密码
     */
    void updatePassword(Long userId, PasswordUpdateRequest request);

    /**
     * 更新技能栈
     */
    void updateSkills(Long userId, String skillsJson);

    /**
     * 根据用户名获取用户
     */
    User getByUsername(String username);
}
