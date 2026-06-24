package com.jobhunter.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.jobhunter.common.BusinessException;
import com.jobhunter.dto.JDAnalyzeRequest;
import com.jobhunter.entity.JobDescription;
import com.jobhunter.entity.User;
import com.jobhunter.mapper.JobDescriptionMapper;
import com.jobhunter.mapper.UserMapper;
import com.jobhunter.service.JDAnalysisService;
import com.jobhunter.util.LLMClient;
import com.jobhunter.util.PromptTemplates;
import com.jobhunter.vo.JDAnalysisVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Slf4j
@Service
public class JDAnalysisServiceImpl implements JDAnalysisService {

    @Autowired
    private JobDescriptionMapper jdMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private LLMClient llmClient;

    @Autowired
    private StringRedisTemplate redisTemplate;

    private static final String CACHE_PREFIX = "jd:analysis:";

    @Override
    @Transactional
    public JDAnalysisVO analyzeJD(Long userId, JDAnalyzeRequest request) {
        log.info("开始分析JD: userId={}, company={}, position={}", userId, request.getCompany(), request.getPosition());

        // 调用LLM分析JD
        String userPrompt = String.format(PromptTemplates.JD_ANALYSIS_USER, request.getJdText());
        String llmResponse = llmClient.chat(PromptTemplates.JD_ANALYSIS_SYSTEM, userPrompt);

        // 解析LLM返回的JSON
        JSONObject analysisResult = llmClient.parseJsonResponse(llmResponse);

        // 提取技能要求
        JSONArray requiredSkills = analysisResult.getJSONArray("required_skills");
        JSONArray preferredSkills = analysisResult.getJSONArray("preferred_skills");

        // 获取用户技能进行匹配
        User user = userMapper.selectById(userId);
        List<String> userSkills = new ArrayList<>();
        if (user != null && user.getSkillsJson() != null) {
            userSkills = JSONArray.parseArray(user.getSkillsJson(), String.class);
        }

        // 计算匹配度
        BigDecimal matchScore = calculateMatchScore(userSkills, requiredSkills, preferredSkills);

        // 构建差距分析
        JSONObject gapAnalysis = buildGapAnalysis(userSkills, requiredSkills, preferredSkills);

        // 保存JD分析结果
        JobDescription jd = new JobDescription();
        jd.setUserId(userId);
        jd.setCompany(request.getCompany() != null ? request.getCompany() :
                analysisResult.getString("company"));
        jd.setPosition(request.getPosition() != null ? request.getPosition() :
                analysisResult.getString("position"));
        jd.setLocation(analysisResult.getString("location"));
        jd.setRawText(request.getJdText());
        jd.setExtractedSkillsJson(JSON.toJSONString(analysisResult));
        jd.setMatchScore(matchScore);
        jd.setGapAnalysisJson(gapAnalysis.toJSONString());
        jd.setAiAnalysis(analysisResult.getString("analysis_summary"));

        jdMapper.insert(jd);
        log.info("JD分析完成: id={}, matchScore={}", jd.getId(), matchScore);

        return convertToVO(jd, analysisResult, gapAnalysis);
    }

    @Override
    public List<JDAnalysisVO> getUserJDHistory(Long userId) {
        List<JobDescription> jds = jdMapper.selectList(
                new LambdaQueryWrapper<JobDescription>()
                        .eq(JobDescription::getUserId, userId)
                        .orderByDesc(JobDescription::getCreatedAt));

        return jds.stream().map(jd -> {
            JSONObject analysis = JSON.parseObject(jd.getExtractedSkillsJson());
            JSONObject gap = jd.getGapAnalysisJson() != null ? JSON.parseObject(jd.getGapAnalysisJson()) : new JSONObject();
            return convertToVO(jd, analysis, gap);
        }).collect(Collectors.toList());
    }

    @Override
    public JDAnalysisVO getJDAnalysis(Long userId, Long jdId) {
        JobDescription jd = jdMapper.selectById(jdId);
        if (jd == null || !jd.getUserId().equals(userId)) {
            throw new BusinessException("JD分析记录不存在");
        }

        JSONObject analysis = JSON.parseObject(jd.getExtractedSkillsJson());
        JSONObject gap = jd.getGapAnalysisJson() != null ? JSON.parseObject(jd.getGapAnalysisJson()) : new JSONObject();
        return convertToVO(jd, analysis, gap);
    }

    @Override
    @Transactional
    public void deleteJDAnalysis(Long userId, Long jdId) {
        JobDescription jd = jdMapper.selectById(jdId);
        if (jd == null || !jd.getUserId().equals(userId)) {
            throw new BusinessException("JD分析记录不存在");
        }
        jdMapper.deleteById(jdId);
    }

    private BigDecimal calculateMatchScore(List<String> userSkills, JSONArray requiredSkills, JSONArray preferredSkills) {
        if (requiredSkills == null || requiredSkills.isEmpty()) {
            return new BigDecimal("50");
        }

        int matchedRequired = 0;
        int totalRequired = requiredSkills.size();

        for (int i = 0; i < requiredSkills.size(); i++) {
            String skill = requiredSkills.getString(i).toLowerCase();
            for (String userSkill : userSkills) {
                if (userSkill.toLowerCase().contains(skill) || skill.contains(userSkill.toLowerCase())) {
                    matchedRequired++;
                    break;
                }
            }
        }

        // 必须技能占比80%，加分技能占比20%
        double requiredScore = (double) matchedRequired / totalRequired * 80;

        double preferredScore = 0;
        if (preferredSkills != null && !preferredSkills.isEmpty()) {
            int matchedPreferred = 0;
            for (int i = 0; i < preferredSkills.size(); i++) {
                String skill = preferredSkills.getString(i).toLowerCase();
                for (String userSkill : userSkills) {
                    if (userSkill.toLowerCase().contains(skill) || skill.contains(userSkill.toLowerCase())) {
                        matchedPreferred++;
                        break;
                    }
                }
            }
            preferredScore = (double) matchedPreferred / preferredSkills.size() * 20;
        }

        return new BigDecimal(String.valueOf(Math.round(requiredScore + preferredScore)));
    }

    private JSONObject buildGapAnalysis(List<String> userSkills, JSONArray requiredSkills, JSONArray preferredSkills) {
        JSONObject gap = new JSONObject();

        JSONArray matchedRequired = new JSONArray();
        JSONArray missingRequired = new JSONArray();
        JSONArray matchedPreferred = new JSONArray();
        JSONArray missingPreferred = new JSONArray();

        if (requiredSkills != null) {
            for (int i = 0; i < requiredSkills.size(); i++) {
                String skill = requiredSkills.getString(i);
                boolean matched = false;
                for (String userSkill : userSkills) {
                    if (userSkill.toLowerCase().contains(skill.toLowerCase()) ||
                            skill.toLowerCase().contains(userSkill.toLowerCase())) {
                        matchedRequired.add(skill);
                        matched = true;
                        break;
                    }
                }
                if (!matched) {
                    missingRequired.add(skill);
                }
            }
        }

        if (preferredSkills != null) {
            for (int i = 0; i < preferredSkills.size(); i++) {
                String skill = preferredSkills.getString(i);
                boolean matched = false;
                for (String userSkill : userSkills) {
                    if (userSkill.toLowerCase().contains(skill.toLowerCase()) ||
                            skill.toLowerCase().contains(userSkill.toLowerCase())) {
                        matchedPreferred.add(skill);
                        matched = true;
                        break;
                    }
                }
                if (!matched) {
                    missingPreferred.add(skill);
                }
            }
        }

        gap.put("matched_required", matchedRequired);
        gap.put("missing_required", missingRequired);
        gap.put("matched_preferred", matchedPreferred);
        gap.put("missing_preferred", missingPreferred);

        return gap;
    }

    private JDAnalysisVO convertToVO(JobDescription jd, JSONObject analysis, JSONObject gap) {
        JDAnalysisVO vo = new JDAnalysisVO();
        vo.setId(jd.getId());
        vo.setCompany(jd.getCompany());
        vo.setPosition(jd.getPosition());
        vo.setLocation(jd.getLocation());
        vo.setMatchScore(jd.getMatchScore());
        vo.setAiAnalysis(jd.getAiAnalysis());
        vo.setCreatedAt(jd.getCreatedAt());

        if (analysis != null) {
            vo.setRequiredSkills(toList(analysis.getJSONArray("required_skills")));
            vo.setPreferredSkills(toList(analysis.getJSONArray("preferred_skills")));
            vo.setEducationRequirement(analysis.getString("education_requirement"));
        }

        if (gap != null) {
            vo.setMatchedSkills(toList(gap.getJSONArray("matched_required")));
            vo.setMissingSkills(toList(gap.getJSONArray("missing_required")));
        }

        return vo;
    }

    private List<String> toList(JSONArray array) {
        if (array == null) return new ArrayList<>();
        List<String> list = new ArrayList<>();
        for (int i = 0; i < array.size(); i++) {
            list.add(array.getString(i));
        }
        return list;
    }
}
