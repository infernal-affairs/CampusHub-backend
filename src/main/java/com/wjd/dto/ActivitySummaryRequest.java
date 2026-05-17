package com.wjd.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ActivitySummaryRequest {

    @NotBlank(message = "总结内容不能为空")
    private String content;

    private String images;
}
