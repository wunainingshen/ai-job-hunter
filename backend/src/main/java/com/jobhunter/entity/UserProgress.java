package com.jobhunter.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("user_progress")
public class UserProgress {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private String category;

    private Integer masteredCount;

    private Integer totalCount;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}
