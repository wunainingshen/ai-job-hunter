package com.jobhunter.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.jobhunter.entity.*;
import com.jobhunter.mapper.*;
import com.jobhunter.service.DashboardService;
import com.jobhunter.vo.DashboardVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class DashboardServiceImpl implements DashboardService {

    @Autowired
    private QuestionBankMapper questionMapper;

    @Autowired
    private UserQuestionRecordMapper recordMapper;

    @Autowired
    private JobDescriptionMapper jdMapper;

    @Autowired
    private StudyPlanMapper planMapper;

    @Override
    public DashboardVO getDashboardData(Long userId) {
        DashboardVO dashboard = new DashboardVO();

        // 总题目数
        int totalQuestions = Math.toIntExact(questionMapper.selectCount(null));
        dashboard.setTotalQuestions(totalQuestions);

        // 用户做题记录
        List<UserQuestionRecord> records = recordMapper.selectList(
                new LambdaQueryWrapper<UserQuestionRecord>()
                        .eq(UserQuestionRecord::getUserId, userId));

        // 已掌握题目数（答对的题目）
        long masteredQuestions = records.stream()
                .filter(r -> Boolean.TRUE.equals(r.getIsCorrect()))
                .count();
        dashboard.setMasteredQuestions((int) masteredQuestions);

        // 收藏题目数
        long collectedQuestions = records.stream()
                .filter(r -> Boolean.TRUE.equals(r.getIsCollected()))
                .count();
        dashboard.setCollectedQuestions((int) collectedQuestions);

        // JD分析数
        long analyzedJDs = jdMapper.selectCount(
                new LambdaQueryWrapper<JobDescription>()
                        .eq(JobDescription::getUserId, userId));
        dashboard.setAnalyzedJDs((int) analyzedJDs);

        // 学习计划数
        long studyPlans = planMapper.selectCount(
                new LambdaQueryWrapper<StudyPlan>()
                        .eq(StudyPlan::getUserId, userId));
        dashboard.setStudyPlans((int) studyPlans);

        // 整体进度
        double overallProgress = totalQuestions > 0 ?
                (double) masteredQuestions / totalQuestions * 100 : 0;
        dashboard.setOverallProgress(Math.round(overallProgress * 100.0) / 100.0);

        // 分类进度
        List<DashboardVO.CategoryProgress> categoryProgressList = calculateCategoryProgress(userId, records);
        dashboard.setCategoryProgress(categoryProgressList);

        // 最近活动
        List<Map<String, Object>> recentActivities = getRecentActivities(userId);
        dashboard.setRecentActivities(recentActivities);

        return dashboard;
    }

    private List<DashboardVO.CategoryProgress> calculateCategoryProgress(Long userId,
                                                                          List<UserQuestionRecord> records) {
        // 获取所有题目的分类
        List<QuestionBank> allQuestions = questionMapper.selectList(null);
        Map<String, Long> totalByCategory = allQuestions.stream()
                .collect(Collectors.groupingBy(QuestionBank::getCategory, Collectors.counting()));

        // 获取用户答对的题目ID
        Set<Long> masteredQuestionIds = records.stream()
                .filter(r -> Boolean.TRUE.equals(r.getIsCorrect()))
                .map(UserQuestionRecord::getQuestionId)
                .collect(Collectors.toSet());

        // 按分类统计已掌握数量
        Map<String, Long> masteredByCategory = allQuestions.stream()
                .filter(q -> masteredQuestionIds.contains(q.getId()))
                .collect(Collectors.groupingBy(QuestionBank::getCategory, Collectors.counting()));

        // 构建进度列表
        List<DashboardVO.CategoryProgress> progressList = new ArrayList<>();
        totalByCategory.forEach((category, total) -> {
            DashboardVO.CategoryProgress progress = new DashboardVO.CategoryProgress();
            progress.setCategory(category);
            progress.setTotal(total.intValue());
            progress.setMastered(masteredByCategory.getOrDefault(category, 0L).intValue());
            progress.setPercentage(total > 0 ?
                    Math.round((double) progress.getMastered() / total * 10000) / 100.0 : 0);
            progressList.add(progress);
        });

        // 按进度排序
        progressList.sort((a, b) -> Double.compare(b.getPercentage(), a.getPercentage()));
        return progressList;
    }

    private List<Map<String, Object>> getRecentActivities(Long userId) {
        List<Map<String, Object>> activities = new ArrayList<>();

        // 最近做题记录
        List<UserQuestionRecord> recentRecords = recordMapper.selectList(
                new LambdaQueryWrapper<UserQuestionRecord>()
                        .eq(UserQuestionRecord::getUserId, userId)
                        .orderByDesc(UserQuestionRecord::getUpdatedAt)
                        .last("LIMIT 5"));

        for (UserQuestionRecord record : recentRecords) {
            QuestionBank question = questionMapper.selectById(record.getQuestionId());
            if (question != null) {
                Map<String, Object> activity = new LinkedHashMap<>();
                activity.put("type", "question");
                activity.put("category", question.getCategory());
                activity.put("question", question.getQuestion().length() > 50 ?
                        question.getQuestion().substring(0, 50) + "..." : question.getQuestion());
                activity.put("isCorrect", record.getIsCorrect());
                activity.put("time", record.getUpdatedAt());
                activities.add(activity);
            }
        }

        return activities;
    }
}
