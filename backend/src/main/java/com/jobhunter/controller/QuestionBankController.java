package com.jobhunter.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jobhunter.common.Result;
import com.jobhunter.dto.AnswerSubmitRequest;
import com.jobhunter.entity.User;
import com.jobhunter.service.QuestionBankService;
import com.jobhunter.service.UserService;
import com.jobhunter.vo.QuestionVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;

/**
 * 题库控制器
 */
@RestController
@RequestMapping("/api/question")
public class QuestionBankController {

    @Autowired
    private QuestionBankService questionService;

    @Autowired
    private UserService userService;

    /**
     * 分页查询题目
     */
    @GetMapping("/list")
    public Result<Page<QuestionVO>> getQuestions(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) Integer difficulty,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size) {
        Long userId = getCurrentUserId();
        return Result.success(questionService.getQuestions(userId, category, difficulty, page, size));
    }

    /**
     * 获取题目详情
     */
    @GetMapping("/{id}")
    public Result<QuestionVO> getDetail(@PathVariable Long id) {
        Long userId = getCurrentUserId();
        return Result.success(questionService.getQuestionDetail(userId, id));
    }

    /**
     * 提交答案
     */
    @PostMapping("/answer")
    public Result<Void> submitAnswer(@Valid @RequestBody AnswerSubmitRequest request) {
        Long userId = getCurrentUserId();
        questionService.submitAnswer(userId, request);
        return Result.success("答案提交成功", null);
    }

    /**
     * 收藏/取消收藏题目
     */
    @PostMapping("/{id}/collect")
    public Result<Void> toggleCollect(@PathVariable Long id) {
        Long userId = getCurrentUserId();
        questionService.toggleCollect(userId, id);
        return Result.success("操作成功", null);
    }

    /**
     * 获取收藏列表
     */
    @GetMapping("/collected")
    public Result<List<QuestionVO>> getCollected() {
        Long userId = getCurrentUserId();
        return Result.success(questionService.getCollectedQuestions(userId));
    }

    /**
     * 获取错题列表
     */
    @GetMapping("/wrong")
    public Result<List<QuestionVO>> getWrong() {
        Long userId = getCurrentUserId();
        return Result.success(questionService.getWrongQuestions(userId));
    }

    /**
     * 获取分类列表
     */
    @GetMapping("/categories")
    public Result<List<Map<String, Object>>> getCategories() {
        return Result.success(questionService.getCategories());
    }

    /**
     * 获取推荐题目
     */
    @GetMapping("/recommended")
    public Result<List<QuestionVO>> getRecommended(
            @RequestParam(defaultValue = "10") Integer limit) {
        Long userId = getCurrentUserId();
        return Result.success(questionService.getRecommendedQuestions(userId, limit));
    }

    private Long getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        User user = userService.getByUsername(username);
        return user.getId();
    }
}
