package com.jobhunter.service;

import com.jobhunter.vo.DashboardVO;

/**
 * 仪表盘服务接口
 */
public interface DashboardService {

    /**
     * 获取用户仪表盘数据
     */
    DashboardVO getDashboardData(Long userId);
}
