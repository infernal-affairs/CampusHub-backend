package com.wjd.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class UserRole {

    private Long id;
    private Long userId;
    private Integer roleId;
    private LocalDateTime createdAt;
}
