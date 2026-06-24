package com.jobhunter.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("question_bank")
public class QuestionBank {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String category;

    private String subCategory;

    private String question;

    private String answer;

    private String keyPoints;

    private String followUps;

    private Integer difficulty;

    private String tags;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
}
