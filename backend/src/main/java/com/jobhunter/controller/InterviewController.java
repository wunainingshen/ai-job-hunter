package com.jobhunter.controller;

import com.jobhunter.common.Result;
import com.jobhunter.entity.User;
import com.jobhunter.service.InterviewService;
import com.jobhunter.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 模拟面试控制器
 */
@RestController
@RequestMapping("/api/interview")
public class InterviewController {

    @Autowired
    private InterviewService interviewService;

    @Autowired
    private UserService userService;

    /**
     * 开始模拟面试
     */
    @PostMapping("/start/{jdId}")
    public Result<Map<String, Object>> startInterview(@PathVariable Long jdId) {
        Long userId = getCurrentUserId();
        Map<String, Object> result = interviewService.startInterview(userId, jdId);
        return Result.success("面试开始", result);
    }

    /**
     * 发送面试回答
     */
    @PostMapping("/{sessionId}/answer")
    public Result<Map<String, Object>> sendAnswer(
            @PathVariable Long sessionId,
            @RequestBody Map<String, String> request) {
        Long userId = getCurrentUserId();
        String answer = request.get("answer");
        Map<String, Object> result = interviewService.sendAnswer(userId, sessionId, answer);
        return Result.success(result);
    }

    private Long getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        User user = userService.getByUsername(username);
        return user.getId();
    }
}
