package com.wjd.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class RegistrationResponse {

    private Long id;
    private Long activityId;
    private String activityTitle;
    private Long userId;
    private String username;
    private String realName;
    private String studentNo;
    private String status;
    private String checkinCode;
    private LocalDateTime registeredAt;
}
