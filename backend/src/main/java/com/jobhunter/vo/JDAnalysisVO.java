package com.jobhunter.vo;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class JDAnalysisVO {

    private Long id;
    private String company;
    private String position;
    private String location;
    private List<String> requiredSkills;
    private List<String> preferredSkills;
    private String educationRequirement;
    private BigDecimal matchScore;
    private List<String> matchedSkills;
    private List<String> missingSkills;
    private String aiAnalysis;
    private LocalDateTime createdAt;
}
