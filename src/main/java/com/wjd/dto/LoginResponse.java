package com.wjd.dto;

import lombok.Data;

import java.util.List;

@Data
public class LoginResponse {

    private String accessToken;
    private String refreshToken;
    private Long userId;
    private String username;
    private String nickname;
    private List<String> roles;
}
