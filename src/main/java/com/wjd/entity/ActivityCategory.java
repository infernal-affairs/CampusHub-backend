package com.wjd.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ActivityCategory {

    private Integer id;
    private String name;
    private String description;
    private String icon;
    private String color;
    private Integer sortOrder;
    private Integer enabled;
    private LocalDateTime createdAt;
}
