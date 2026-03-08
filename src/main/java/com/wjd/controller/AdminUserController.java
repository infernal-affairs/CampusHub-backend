package com.wjd.controller;

import com.wjd.common.Result;
import com.wjd.dto.*;
import com.wjd.service.AdminUserService;
import com.wjd.utils.CurrentUserHolder;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/users")
public class AdminUserController {

    @Autowired
    private AdminUserService adminUserService;

    @GetMapping
    public Result<PageResponse<UserProfileResponse>> listUsers(AdminUserQuery query) {
        // 权限检查：仅管理员可访问
        List<String> roles = CurrentUserHolder.getRoles();
        if (roles == null || !roles.contains("ADMIN")) {
            return Result.error(403, "无权限访问");
        }
        return adminUserService.listUsers(query);
    }

    @GetMapping("/{id}")
    public Result<UserProfileResponse> getUserDetail(@PathVariable Long id) {
        List<String> roles = CurrentUserHolder.getRoles();
        if (roles == null || !roles.contains("ADMIN")) {
            return Result.error(403, "无权限访问");
        }
        return adminUserService.getUserDetail(id);
    }

    @PutMapping("/{id}/status")
    public Result<Void> updateUserStatus(@PathVariable Long id, @RequestParam Integer status) {
        List<String> roles = CurrentUserHolder.getRoles();
        if (roles == null || !roles.contains("ADMIN")) {
            return Result.error(403, "无权限访问");
        }
        // 不允许管理员禁用自己
        Long currentUserId = CurrentUserHolder.getUserId();
        if (currentUserId.equals(id)) {
            return Result.error("不能修改自己的账号状态");
        }
        return adminUserService.updateUserStatus(id, status);
    }

    @PostMapping("/{id}/roles")
    public Result<Void> assignRole(@PathVariable Long id, @RequestBody @Valid AssignRoleRequest request) {
        List<String> roles = CurrentUserHolder.getRoles();
        if (roles == null || !roles.contains("ADMIN")) {
            return Result.error(403, "无权限访问");
        }
        return adminUserService.assignRole(id, request);
    }

    @PutMapping("/{id}/reset-password")
    public Result<Void> resetPassword(@PathVariable Long id) {
        List<String> roles = CurrentUserHolder.getRoles();
        if (roles == null || !roles.contains("ADMIN")) {
            return Result.error(403, "无权限访问");
        }
        return adminUserService.resetPassword(id);
    }

    @DeleteMapping("/{id}/roles/{roleCode}")
    public Result<Void> revokeRole(@PathVariable Long id, @PathVariable String roleCode) {
        List<String> roles = CurrentUserHolder.getRoles();
        if (roles == null || !roles.contains("ADMIN")) {
            return Result.error(403, "无权限访问");
        }
        // 不允许管理员移除自己的管理员角色
        Long currentUserId = CurrentUserHolder.getUserId();
        if (currentUserId.equals(id) && "ADMIN".equals(roleCode)) {
            return Result.error("不能移除自己的管理员角色");
        }
        return adminUserService.revokeRole(id, roleCode);
    }
}
