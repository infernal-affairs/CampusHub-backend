package com.wjd.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class Activity {

    private Long id;
    private String title;
    private String description;
    private Integer categoryId;
    private String location;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private LocalDateTime registrationStart;
    private LocalDateTime registrationEnd;
    private Integer maxParticipants;
    private Integer currentParticipants;
    private String status;
    private String rejectReason;
    private String posterUrl;
    private Integer version;
    private Long creatorId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Integer deleted;
}
