package com.jobhunter.controller;

import com.jobhunter.common.Result;
import com.jobhunter.dto.PasswordUpdateRequest;
import com.jobhunter.entity.User;
import com.jobhunter.service.UserService;
import com.jobhunter.vo.UserVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

/**
 * 用户控制器
 */
@RestController
@RequestMapping("/api/user")
public class UserController {

    @Autowired
    private UserService userService;

    /**
     * 获取用户信息
     */
    @GetMapping("/profile")
    public Result<UserVO> getProfile() {
        Long userId = getCurrentUserId();
        return Result.success(userService.getUserInfo(userId));
    }

    /**
     * 更新用户信息
     */
    @PutMapping("/profile")
    public Result<UserVO> updateProfile(@RequestBody UserVO userVO) {
        Long userId = getCurrentUserId();
        return Result.success("更新成功", userService.updateUser(userId, userVO));
    }

    /**
     * 更新密码
     */
    @PutMapping("/password")
    public Result<Void> updatePassword(@Valid @RequestBody PasswordUpdateRequest request) {
        Long userId = getCurrentUserId();
        userService.updatePassword(userId, request);
        return Result.success("密码更新成功", null);
    }

    /**
     * 更新技能栈
     */
    @PutMapping("/skills")
    public Result<Void> updateSkills(@RequestBody List<String> skills) {
        Long userId = getCurrentUserId();
        com.alibaba.fastjson.JSONArray skillsArray = new com.alibaba.fastjson.JSONArray();
        skillsArray.addAll(skills);
        userService.updateSkills(userId, skillsArray.toJSONString());
        return Result.success("技能栈更新成功", null);
    }

    private Long getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        User user = userService.getByUsername(username);
        return user.getId();
    }
}
