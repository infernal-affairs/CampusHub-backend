package com.wjd.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class AdminInfo {

    private Long id;
    private Long userId;
    private String staffNo;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
