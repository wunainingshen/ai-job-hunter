package com.jobhunter.service;

import com.jobhunter.entity.StudyPlan;
import java.util.List;

/**
 * 学习计划服务接口
 */
public interface StudyPlanService {

    /**
     * 基于JD分析生成学习计划
     */
    StudyPlan generatePlan(Long userId, Long jdId);

    /**
     * 获取用户学习计划列表
     */
    List<StudyPlan> getUserPlans(Long userId);

    /**
     * 更新学习计划状态
     */
    void updatePlanStatus(Long userId, Long planId, String status);

    /**
     * 删除学习计划
     */
    void deletePlan(Long userId, Long planId);
}
