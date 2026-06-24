package com.jobhunter.vo;

import lombok.Data;
import java.util.List;
import java.util.Map;

@Data
public class DashboardVO {

    private Integer totalQuestions;
    private Integer masteredQuestions;
    private Integer collectedQuestions;
    private Integer analyzedJDs;
    private Integer studyPlans;
    private Double overallProgress;
    private List<CategoryProgress> categoryProgress;
    private List<Map<String, Object>> recentActivities;

    @Data
    public static class CategoryProgress {
        private String category;
        private Integer mastered;
        private Integer total;
        private Double percentage;
    }
}
