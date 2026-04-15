package com.wjd.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class Friendship {

    private Long id;
    private Long userId;
    private Long friendId;
    private String remark;
    private LocalDateTime createdAt;
}
