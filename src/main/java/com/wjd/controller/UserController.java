package com.wjd.controller;

import com.wjd.common.Result;
import com.wjd.dto.ChangePasswordRequest;
import com.wjd.dto.UpdateProfileRequest;
import com.wjd.dto.UserProfileResponse;
import com.wjd.service.UserService;
import com.wjd.utils.CurrentUserHolder;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/user")
public class UserController {

    @Autowired
    private UserService userService;

    @GetMapping("/profile")
    public Result<UserProfileResponse> getProfile() {
        Long userId = CurrentUserHolder.getUserId();
        return userService.getProfile(userId);
    }

    @PutMapping("/profile")
    public Result<Void> updateProfile(@RequestBody UpdateProfileRequest request) {
        Long userId = CurrentUserHolder.getUserId();
        return userService.updateProfile(userId, request);
    }

    @PutMapping("/password")
    public Result<Void> changePassword(@RequestBody @Valid ChangePasswordRequest request) {
        Long userId = CurrentUserHolder.getUserId();
        return userService.changePassword(userId, request);
    }
}
