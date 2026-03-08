package com.wjd.dto;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class UserProfileResponse {

    private Long userId;
    private String username;
    private String email;
    private String phone;
    private String realName;
    private Integer gender;
    private String nickname;
    private String avatar;
    private Integer status;
    private Integer loginFailCount;
    private LocalDateTime lockTime;
    private LocalDateTime unlockTime;
    private List<String> roles;
    private LocalDateTime createdAt;

    // 学生信息（如果有）
    private String studentNo;
    private String className;
    private Integer enrollmentYear;
    private Integer grade;

    // 组织者信息（如果有）
    private String organizerStaffNo;
    private String department;

    // 管理员信息（如果有）
    private String adminStaffNo;
}
