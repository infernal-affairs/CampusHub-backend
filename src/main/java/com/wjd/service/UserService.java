package com.wjd.service;

import com.wjd.common.Result;
import com.wjd.dto.ChangePasswordRequest;
import com.wjd.dto.UpdateProfileRequest;
import com.wjd.dto.UserProfileResponse;

public interface UserService {

    Result<UserProfileResponse> getProfile(Long userId);

    Result<Void> updateProfile(Long userId, UpdateProfileRequest request);

    Result<Void> changePassword(Long userId, ChangePasswordRequest request);
}
