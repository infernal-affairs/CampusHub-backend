package com.wjd.service;

import com.wjd.common.Result;
import com.wjd.dto.*;

public interface AuthService {

    Result<LoginResponse> login(LoginRequest request);

    Result<Void> register(RegisterRequest request);

    Result<Void> sendCode(SendCodeRequest request);

    Result<Void> forgotPassword(ForgotPasswordRequest request);

    Result<Void> logout(String token);

    Result<LoginResponse> refreshToken(String refreshToken);
}
