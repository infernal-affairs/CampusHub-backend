package com.wjd.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ActivityQuestion {

    private Long id;
    private Long activityId;
    private String questionText;
    private Integer sortOrder;
    private Integer required;
    private LocalDateTime createdAt;
}
