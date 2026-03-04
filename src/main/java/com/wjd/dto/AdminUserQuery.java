package com.wjd.dto;

import lombok.Data;

@Data
public class AdminUserQuery {

    private String keyword;
    private Integer status;
    private String roleCode;
    private Integer pageNum = 1;
    private Integer pageSize = 10;
}
