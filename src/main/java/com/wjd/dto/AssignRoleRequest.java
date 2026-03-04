package com.wjd.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class AssignRoleRequest {

    @NotBlank(message = "角色编码不能为空")
    private String roleCode;

    // 组织者专用字段
    private String staffNo;
    private String department;
}
