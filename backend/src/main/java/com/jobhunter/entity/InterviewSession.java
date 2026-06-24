package com.jobhunter.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("interview_session")
public class InterviewSession {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private Long jdId;

    private String questionsJson;

    private BigDecimal score;

    private String feedback;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
}
