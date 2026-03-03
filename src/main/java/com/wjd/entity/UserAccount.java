package com.wjd.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class UserAccount {

    private Long id;
    private String username;
    private String password;
    private String phone;
    private String email;
    private String realName;
    private Integer gender;
    private String nickname;
    private String avatar;
    private Integer status;
    private Integer loginFailCount;
    private LocalDateTime lockTime;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
