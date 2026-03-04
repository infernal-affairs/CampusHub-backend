package com.wjd.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class OrganizerInfo {

    private Long id;
    private Long userId;
    private String staffNo;
    private String department;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
