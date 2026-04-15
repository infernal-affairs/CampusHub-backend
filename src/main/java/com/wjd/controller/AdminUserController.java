package com.wjd.controller;

import com.wjd.annotation.OpLog;
import com.wjd.annotation.RequireRole;
import com.wjd.common.Result;
import com.wjd.dto.*;
import com.wjd.service.AdminUserService;
import com.wjd.utils.CurrentUserHolder;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/users")
public class AdminUserController {

    @Autowired
    private AdminUserService adminUserService;

    @GetMapping
    @RequireRole("ADMIN")
    public Result<PageResponse<UserProfileResponse>> listUsers(AdminUserQuery query) {
        return adminUserService.listUsers(query);
    }

    @GetMapping("/{id}")
    @RequireRole("ADMIN")
    public Result<UserProfileResponse> getUserDetail(@PathVariable Long id) {
        return adminUserService.getUserDetail(id);
    }

    @OpLog(type = "UPDATE_USER_STATUS", targetType = "USER")
    @PutMapping("/{id}/status")
    @RequireRole("ADMIN")
    public Result<Void> updateUserStatus(@PathVariable Long id, @RequestParam Integer status) {
        // 不允许管理员禁用自己
        Long currentUserId = CurrentUserHolder.getUserId();
        if (currentUserId.equals(id)) {
            return Result.error("不能修改自己的账号状态");
        }
        return adminUserService.updateUserStatus(id, status);
    }

    @OpLog(type = "ASSIGN_ROLE", targetType = "USER")
    @PostMapping("/{id}/roles")
    @RequireRole("ADMIN")
    public Result<Void> assignRole(@PathVariable Long id, @RequestBody @Valid AssignRoleRequest request) {
        return adminUserService.assignRole(id, request);
    }

    @OpLog(type = "RESET_PASSWORD", targetType = "USER")
    @PutMapping("/{id}/reset-password")
    @RequireRole("ADMIN")
    public Result<Void> resetPassword(@PathVariable Long id) {
        return adminUserService.resetPassword(id);
    }

    @OpLog(type = "REVOKE_ROLE", targetType = "USER")
    @DeleteMapping("/{id}/roles/{roleCode}")
    @RequireRole("ADMIN")
    public Result<Void> revokeRole(@PathVariable Long id, @PathVariable String roleCode) {
        // 不允许管理员移除自己的管理员角色
        Long currentUserId = CurrentUserHolder.getUserId();
        if (currentUserId.equals(id) && "ADMIN".equals(roleCode)) {
            return Result.error("不能移除自己的管理员角色");
        }
        return adminUserService.revokeRole(id, roleCode);
    }
}
