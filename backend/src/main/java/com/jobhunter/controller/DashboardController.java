package com.jobhunter.controller;

import com.jobhunter.common.Result;
import com.jobhunter.entity.User;
import com.jobhunter.service.DashboardService;
import com.jobhunter.service.UserService;
import com.jobhunter.vo.DashboardVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 仪表盘控制器
 */
@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    @Autowired
    private DashboardService dashboardService;

    @Autowired
    private UserService userService;

    /**
     * 获取仪表盘数据
     */
    @GetMapping
    public Result<DashboardVO> getDashboard() {
        Long userId = getCurrentUserId();
        return Result.success(dashboardService.getDashboardData(userId));
    }

    private Long getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        User user = userService.getByUsername(username);
        return user.getId();
    }
}
