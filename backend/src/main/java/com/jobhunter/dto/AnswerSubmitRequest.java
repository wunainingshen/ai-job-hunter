package com.jobhunter.dto;

import lombok.Data;
import jakarta.validation.constraints.NotNull;

@Data
public class AnswerSubmitRequest {

    @NotNull(message = "题目ID不能为空")
    private Long questionId;

    private String answerText;

    @NotNull(message = "是否正确不能为空")
    private Boolean isCorrect;
}
