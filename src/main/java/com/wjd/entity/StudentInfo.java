package com.wjd.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class StudentInfo {

    private Long id;
    private Long userId;
    private String studentNo;
    private String className;
    private Integer enrollmentYear;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
