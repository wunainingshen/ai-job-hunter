package com.jobhunter.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("job_description")
public class JobDescription {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private String company;

    private String position;

    private String location;

    private String rawText;

    private String extractedSkillsJson;

    private BigDecimal matchScore;

    private String gapAnalysisJson;

    private String aiAnalysis;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
}
