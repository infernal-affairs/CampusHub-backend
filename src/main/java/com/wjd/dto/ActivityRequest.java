package com.wjd.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class ActivityRequest {

    @NotBlank(message = "活动标题不能为空")
    private String title;
    private String description;
    private Integer categoryId;
    private String location;

    @NotNull(message = "活动开始时间不能为空")
    private LocalDateTime startTime;

    @NotNull(message = "活动结束时间不能为空")
    private LocalDateTime endTime;

    private LocalDateTime registrationStart;
    private LocalDateTime registrationEnd;
    private Integer maxParticipants;
    private String posterUrl;
    private List<String> questions;
}
