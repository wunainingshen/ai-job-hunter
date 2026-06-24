package com.jobhunter.vo;

import lombok.Data;
import java.util.List;

@Data
public class QuestionVO {

    private Long id;
    private String category;
    private String subCategory;
    private String question;
    private String answer;
    private List<String> keyPoints;
    private List<String> followUps;
    private Integer difficulty;
    private List<String> tags;
    private Boolean isCollected;
    private Boolean isMastered;
}
