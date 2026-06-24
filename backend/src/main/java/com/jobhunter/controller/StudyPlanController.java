package com.jobhunter.controller;

import com.jobhunter.common.Result;
import com.jobhunter.entity.StudyPlan;
import com.jobhunter.entity.User;
import com.jobhunter.service.StudyPlanService;
import com.jobhunter.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 学习计划控制器
 */
@RestController
@RequestMapping("/api/plan")
public class StudyPlanController {

    @Autowired
    private StudyPlanService planService;

    @Autowired
    private UserService userService;

    /**
     * 基于JD分析生成学习计划
     */
    @PostMapping("/generate/{jdId}")
    public Result<StudyPlan> generatePlan(@PathVariable Long jdId) {
        Long userId = getCurrentUserId();
        StudyPlan plan = planService.generatePlan(userId, jdId);
        return Result.success("学习计划生成成功", plan);
    }

    /**
     * 获取用户学习计划列表
     */
    @GetMapping("/list")
    public Result<List<StudyPlan>> getPlans() {
        Long userId = getCurrentUserId();
        return Result.success(planService.getUserPlans(userId));
    }

    /**
     * 更新学习计划状态
     */
    @PutMapping("/{id}/status")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestParam String status) {
        Long userId = getCurrentUserId();
        planService.updatePlanStatus(userId, id, status);
        return Result.success("状态更新成功", null);
    }

    /**
     * 删除学习计划
     */
    @DeleteMapping("/{id}")
    public Result<Void> deletePlan(@PathVariable Long id) {
        Long userId = getCurrentUserId();
        planService.deletePlan(userId, id);
        return Result.success("删除成功", null);
    }

    private Long getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        User user = userService.getByUsername(username);
        return user.getId();
    }
}
