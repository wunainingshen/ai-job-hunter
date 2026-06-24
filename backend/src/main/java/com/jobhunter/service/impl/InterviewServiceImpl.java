package com.jobhunter.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.jobhunter.common.BusinessException;
import com.jobhunter.entity.InterviewSession;
import com.jobhunter.entity.JobDescription;
import com.jobhunter.entity.User;
import com.jobhunter.mapper.InterviewSessionMapper;
import com.jobhunter.mapper.JobDescriptionMapper;
import com.jobhunter.mapper.UserMapper;
import com.jobhunter.service.InterviewService;
import com.jobhunter.util.LLMClient;
import com.jobhunter.util.PromptTemplates;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
public class InterviewServiceImpl implements InterviewService {

    @Autowired
    private InterviewSessionMapper sessionMapper;

    @Autowired
    private JobDescriptionMapper jdMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private LLMClient llmClient;

    @Autowired
    private StringRedisTemplate redisTemplate;

    private static final String INTERVIEW_CONTEXT_PREFIX = "interview:context:";

    @Override
    @Transactional
    public Map<String, Object> startInterview(Long userId, Long jdId) {
        // 获取JD信息
        JobDescription jd = jdMapper.selectById(jdId);
        if (jd == null || !jd.getUserId().equals(userId)) {
            throw new BusinessException("JD分析记录不存在");
        }

        // 获取用户信息
        User user = userMapper.selectById(userId);

        // 构建面试上下文
        String systemPrompt = PromptTemplates.INTERVIEW_SYSTEM;
        String userPrompt = PromptTemplates.getInterviewPrompt(
                jd.getPosition(),
                jd.getCompany(),
                user.getSkillsJson() != null ? user.getSkillsJson() : "[]"
        );

        // 调用LLM开始面试
        List<Map<String, String>> messages = new ArrayList<>();
        Map<String, String> systemMsg = new HashMap<>();
        systemMsg.put("role", "system");
        systemMsg.put("content", systemPrompt);
        messages.add(systemMsg);

        Map<String, String> userMsg = new HashMap<>();
        userMsg.put("role", "user");
        userMsg.put("content", userPrompt);
        messages.add(userMsg);

        String llmResponse = llmClient.chatWithMessages(messages);

        // 保存面试记录
        InterviewSession session = new InterviewSession();
        session.setUserId(userId);
        session.setJdId(jdId);
        session.setQuestionsJson(JSON.toJSONString(messages));
        sessionMapper.insert(session);

        // 将对话上下文存入Redis
        Map<String, String> assistantMsg = new HashMap<>();
        assistantMsg.put("role", "assistant");
        assistantMsg.put("content", llmResponse);
        messages.add(assistantMsg);
        String contextKey = INTERVIEW_CONTEXT_PREFIX + session.getId();
        // 同时更新数据库中的上下文（作为Redis的备份）
        session.setQuestionsJson(JSON.toJSONString(messages));
        sessionMapper.updateById(session);
        // 存入Redis（加速读取）
        try {
            redisTemplate.opsForValue().set(contextKey, JSON.toJSONString(messages), 2, TimeUnit.HOURS);
        } catch (Exception e) {
            log.warn("Redis存储面试上下文失败，使用数据库备份: {}", e.getMessage());
        }

        Map<String, Object> result = new HashMap<>();
        result.put("sessionId", session.getId());
        result.put("question", llmResponse);
        return result;
    }

    @Override
    public Map<String, Object> sendAnswer(Long userId, Long sessionId, String answer) {
        // 验证session归属
        InterviewSession session = sessionMapper.selectById(sessionId);
        if (session == null || !session.getUserId().equals(userId)) {
            throw new BusinessException("面试会话不存在");
        }

        // 从Redis获取对话上下文，Redis不可用时回退到数据库
        String contextKey = INTERVIEW_CONTEXT_PREFIX + sessionId;
        String contextJson = null;
        try {
            contextJson = redisTemplate.opsForValue().get(contextKey);
        } catch (Exception e) {
            log.warn("Redis读取面试上下文失败，尝试从数据库恢复: {}", e.getMessage());
        }
        // Redis中没有，从数据库恢复
        if (contextJson == null && session.getQuestionsJson() != null) {
            contextJson = session.getQuestionsJson();
            log.info("从数据库恢复面试上下文: sessionId={}", sessionId);
            // 恢复到Redis
            try {
                redisTemplate.opsForValue().set(contextKey, contextJson, 2, TimeUnit.HOURS);
            } catch (Exception e) {
                log.warn("Redis恢复面试上下文失败: {}", e.getMessage());
            }
        }
        if (contextJson == null) {
            throw new BusinessException("面试会话已过期，请重新开始");
        }

        List<Map<String, String>> messages = JSON.parseObject(contextJson,
                new com.alibaba.fastjson.TypeReference<List<Map<String, String>>>() {});

        // 添加用户回答
        Map<String, String> answerMsg = new HashMap<>();
        answerMsg.put("role", "user");
        answerMsg.put("content", answer);
        messages.add(answerMsg);

        // 调用LLM获取下一个问题
        String llmResponse = llmClient.chatWithMessages(messages);

        // 更新对话上下文
        Map<String, String> assistantMsg = new HashMap<>();
        assistantMsg.put("role", "assistant");
        assistantMsg.put("content", llmResponse);
        messages.add(assistantMsg);
        try {
            redisTemplate.opsForValue().set(contextKey, JSON.toJSONString(messages), 2, TimeUnit.HOURS);
        } catch (Exception e) {
            log.warn("Redis更新面试上下文失败: {}", e.getMessage());
        }

        // 更新面试记录
        session.setQuestionsJson(JSON.toJSONString(messages));
        sessionMapper.updateById(session);

        Map<String, Object> result = new HashMap<>();
        result.put("sessionId", sessionId);
        result.put("question", llmResponse);
        result.put("messageCount", messages.size());
        return result;
    }
}
