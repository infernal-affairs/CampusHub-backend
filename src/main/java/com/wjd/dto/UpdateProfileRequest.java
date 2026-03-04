package com.wjd.dto;

import lombok.Data;

@Data
public class UpdateProfileRequest {

    private String nickname;
    private String phone;
    private String avatar;
    private Integer gender;
    private String realName;
}
