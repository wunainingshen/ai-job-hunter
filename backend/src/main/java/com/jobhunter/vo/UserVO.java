package com.jobhunter.vo;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class UserVO {

    private Long id;
    private String username;
    private String email;
    private String phone;
    private String education;
    private String school;
    private String major;
    private List<String> skills;
    private String avatarUrl;
    private LocalDateTime createdAt;
}
