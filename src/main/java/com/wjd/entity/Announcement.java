package com.wjd.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class Announcement {

    private Long id;
    private String title;
    private String content;
    private String type;
    private Integer pinned;
    private Integer status;
    private LocalDateTime expireTime;
    private Integer sortOrder;
    private Long creatorId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
