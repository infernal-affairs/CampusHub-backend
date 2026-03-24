package com.wjd.dto;

import com.wjd.entity.ActivityQuestion;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class ActivityResponse {

    private Long id;
    private String title;
    private String description;
    private Integer categoryId;
    private String categoryName;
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
    private Long creatorId;
    private String creatorName;
    private String department;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private List<ActivityQuestion> questions;
}
