package com.wjd.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ActivityFeedback {

    private Long id;
    private Long activityId;
    private Long userId;
    private Integer rating;
    private String comment;
    private LocalDateTime createdAt;
}
