package com.jobhunter.controller;

import com.jobhunter.common.Result;
import com.jobhunter.dto.JDAnalyzeRequest;
import com.jobhunter.entity.User;
import com.jobhunter.service.JDAnalysisService;
import com.jobhunter.service.UserService;
import com.jobhunter.vo.JDAnalysisVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

/**
 * JD分析控制器
 */
@RestController
@RequestMapping("/api/jd")
public class JDAnalysisController {

    @Autowired
    private JDAnalysisService jdAnalysisService;

    @Autowired
    private UserService userService;

    /**
     * 分析JD
     */
    @PostMapping("/analyze")
    public Result<JDAnalysisVO> analyzeJD(@Valid @RequestBody JDAnalyzeRequest request) {
        Long userId = getCurrentUserId();
        JDAnalysisVO result = jdAnalysisService.analyzeJD(userId, request);
        return Result.success("分析完成", result);
    }

    /**
     * 获取JD分析历史
     */
    @GetMapping("/history")
    public Result<List<JDAnalysisVO>> getHistory() {
        Long userId = getCurrentUserId();
        return Result.success(jdAnalysisService.getUserJDHistory(userId));
    }

    /**
     * 获取JD分析详情
     */
    @GetMapping("/{id}")
    public Result<JDAnalysisVO> getDetail(@PathVariable Long id) {
        Long userId = getCurrentUserId();
        return Result.success(jdAnalysisService.getJDAnalysis(userId, id));
    }

    /**
     * 删除JD分析记录
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        Long userId = getCurrentUserId();
        jdAnalysisService.deleteJDAnalysis(userId, id);
        return Result.success("删除成功", null);
    }

    private Long getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        User user = userService.getByUsername(username);
        return user.getId();
    }
}
