package com.wjd.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class EmailVerification {

    private Long id;
    private String email;
    private String code;
    private Integer type;
    private LocalDateTime expiredAt;
    private Integer used;
    private LocalDateTime createdAt;
}
