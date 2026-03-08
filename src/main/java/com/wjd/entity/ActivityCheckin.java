package com.wjd.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ActivityCheckin {

    private Long id;
    private Long activityId;
    private Long userId;
    private LocalDateTime checkinTime;
    private String checkinType;
}
