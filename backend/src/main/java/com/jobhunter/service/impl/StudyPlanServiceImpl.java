package com.jobhunter.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.jobhunter.common.BusinessException;
import com.jobhunter.entity.JobDescription;
import com.jobhunter.entity.StudyPlan;
import com.jobhunter.entity.User;
import com.jobhunter.mapper.JobDescriptionMapper;
import com.jobhunter.mapper.StudyPlanMapper;
import com.jobhunter.mapper.UserMapper;
import com.jobhunter.service.StudyPlanService;
import com.jobhunter.util.LLMClient;
import com.jobhunter.util.PromptTemplates;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
public class StudyPlanServiceImpl implements StudyPlanService {

    @Autowired
    private StudyPlanMapper planMapper;

    @Autowired
    private JobDescriptionMapper jdMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private LLMClient llmClient;

    @Override
    @Transactional
    public StudyPlan generatePlan(Long userId, Long jdId) {
        // 获取JD分析结果
        JobDescription jd = jdMapper.selectById(jdId);
        if (jd == null || !jd.getUserId().equals(userId)) {
            throw new BusinessException("JD分析记录不存在");
        }

        // 获取用户信息
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        // 解析JD中的技能要求
        JSONObject jdAnalysis = JSON.parseObject(jd.getExtractedSkillsJson());
        JSONArray requiredSkills = jdAnalysis.getJSONArray("required_skills");
        JSONArray preferredSkills = jdAnalysis.getJSONArray("preferred_skills");

        // 获取差距分析
        JSONObject gapAnalysis = jd.getGapAnalysisJson() != null ?
                JSON.parseObject(jd.getGapAnalysisJson()) : new JSONObject();
        JSONArray missingRequired = gapAnalysis.getJSONArray("missing_required");
        JSONArray missingPreferred = gapAnalysis.getJSONArray("missing_preferred");

        // 构建需要学习的技能列表
        StringBuilder skillsToLearn = new StringBuilder();
        if (missingRequired != null && !missingRequired.isEmpty()) {
            skillsToLearn.append("必须学习（高优先级）: ").append(missingRequired.toJSONString());
        }
        if (missingPreferred != null && !missingPreferred.isEmpty()) {
            skillsToLearn.append("\n建议学习（中优先级）: ").append(missingPreferred.toJSONString());
        }

        // 调用LLM生成学习计划
        String userPrompt = String.format(PromptTemplates.STUDY_PLAN_USER,
                jd.getPosition(), jd.getCompany(),
                user.getSkillsJson() != null ? user.getSkillsJson() : "[]",
                skillsToLearn.toString());

        String llmResponse = llmClient.chat(PromptTemplates.STUDY_PLAN_SYSTEM, userPrompt);
        JSONObject planResult = llmClient.parseJsonResponse(llmResponse);

        // 保存学习计划
        StudyPlan plan = new StudyPlan();
        plan.setUserId(userId);
        plan.setJdId(jdId);
        plan.setTitle(planResult.getString("plan_title") != null ?
                planResult.getString("plan_title") :
                jd.getPosition() + " - 学习计划");
        plan.setPlanJson(planResult.toJSONString());
        plan.setPriority(1);
        plan.setStatus("pending");
        plan.setEstimatedHours(planResult.getInteger("total_hours"));

        planMapper.insert(plan);
        log.info("学习计划生成成功: id={}, title={}", plan.getId(), plan.getTitle());

        return plan;
    }

    @Override
    public List<StudyPlan> getUserPlans(Long userId) {
        return planMapper.selectList(
                new LambdaQueryWrapper<StudyPlan>()
                        .eq(StudyPlan::getUserId, userId)
                        .orderByDesc(StudyPlan::getCreatedAt));
    }

    @Override
    @Transactional
    public void updatePlanStatus(Long userId, Long planId, String status) {
        StudyPlan plan = planMapper.selectById(planId);
        if (plan == null || !plan.getUserId().equals(userId)) {
            throw new BusinessException("学习计划不存在");
        }

        if (!List.of("pending", "in_progress", "completed").contains(status)) {
            throw new BusinessException("无效的状态值");
        }

        plan.setStatus(status);
        planMapper.updateById(plan);
    }

    @Override
    @Transactional
    public void deletePlan(Long userId, Long planId) {
        StudyPlan plan = planMapper.selectById(planId);
        if (plan == null || !plan.getUserId().equals(userId)) {
            throw new BusinessException("学习计划不存在");
        }
        planMapper.deleteById(planId);
    }
}
