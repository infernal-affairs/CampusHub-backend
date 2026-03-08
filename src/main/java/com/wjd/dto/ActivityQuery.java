package com.wjd.dto;

import lombok.Data;

@Data
public class ActivityQuery {

    private Integer categoryId;
    private String keyword;
    private Integer pageNum = 1;
    private Integer pageSize = 10;
}
