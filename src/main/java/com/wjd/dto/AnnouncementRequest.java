package com.wjd.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class AnnouncementRequest {

    @NotBlank(message = "公告标题不能为空")
    private String title;
    private String content;
    private String type;
    private Integer pinned;
    private LocalDateTime expireTime;
    private Integer sortOrder;
}
