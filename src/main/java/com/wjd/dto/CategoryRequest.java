package com.wjd.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CategoryRequest {

    @NotBlank(message = "分类名称不能为空")
    private String name;
    private String description;
    private String icon;
    private String color;
    private Integer sortOrder;
}
