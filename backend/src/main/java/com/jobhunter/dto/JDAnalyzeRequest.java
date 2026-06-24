package com.jobhunter.dto;

import lombok.Data;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Data
public class JDAnalyzeRequest {

    @NotBlank(message = "JD内容不能为空")
    @Size(min = 10, max = 10000, message = "JD内容长度10-10000个字符")
    private String jdText;

    private String company;

    private String position;
}
