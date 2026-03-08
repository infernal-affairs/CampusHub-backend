package com.wjd.service;

import com.wjd.common.Result;
import com.wjd.dto.*;

public interface AdminUserService {

    Result<PageResponse<UserProfileResponse>> listUsers(AdminUserQuery query);

    Result<UserProfileResponse> getUserDetail(Long userId);

    Result<Void> updateUserStatus(Long userId, Integer status);

    Result<Void> assignRole(Long userId, AssignRoleRequest request);

    Result<Void> revokeRole(Long userId, String roleCode);

    Result<Void> resetPassword(Long userId);
}
