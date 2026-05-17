package com.wjd.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ActivitySummary {
    private Long id;
    private Long activityId;
    private Long creatorId;
    private String content;
    private String images;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
