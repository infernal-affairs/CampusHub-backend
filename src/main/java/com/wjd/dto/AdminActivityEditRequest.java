package com.wjd.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class AdminActivityEditRequest {
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private LocalDateTime registrationEnd;
    private String location;
    private Integer maxParticipants;
}
