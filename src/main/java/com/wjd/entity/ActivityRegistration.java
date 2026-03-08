package com.wjd.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ActivityRegistration {

    private Long id;
    private Long activityId;
    private Long userId;
    private String status;
    private String checkinCode;
    private LocalDateTime registeredAt;
    private LocalDateTime cancelledAt;
}
