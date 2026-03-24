package com.wjd.controller;

import com.wjd.common.Result;
import com.wjd.dto.RegistrationRequest;
import com.wjd.dto.RegistrationResponse;
import com.wjd.service.RegistrationService;
import com.wjd.utils.CurrentUserHolder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/activities")
public class RegistrationController {

    @Autowired
    private RegistrationService registrationService;

    @PostMapping("/{activityId}/register")
    public Result<RegistrationResponse> register(@PathVariable Long activityId,
                                                  @RequestBody(required = false) RegistrationRequest request) {
        Long userId = CurrentUserHolder.getUserId();
        return registrationService.register(activityId, userId, request);
    }

    @DeleteMapping("/{activityId}/register")
    public Result<Void> cancel(@PathVariable Long activityId) {
        Long userId = CurrentUserHolder.getUserId();
        return registrationService.cancel(activityId, userId);
    }

    @GetMapping("/{activityId}/registrations")
    public Result<List<RegistrationResponse>> getRegistrationList(@PathVariable Long activityId) {
        List<String> roles = CurrentUserHolder.getRoles();
        Long currentUserId = CurrentUserHolder.getUserId();
        // 管理员也可查看
        if (roles != null && roles.contains("ADMIN")) {
            return registrationService.getRegistrationList(activityId, null);
        }
        return registrationService.getRegistrationList(activityId, currentUserId);
    }

    @GetMapping("/{activityId}/checkin-code")
    public Result<String> getCheckinCode(@PathVariable Long activityId) {
        Long userId = CurrentUserHolder.getUserId();
        return registrationService.getCheckinCode(activityId, userId);
    }

    @PostMapping("/{activityId}/checkin/code")
    public Result<Void> checkinByCode(@PathVariable Long activityId, @RequestBody Map<String, String> body) {
        List<String> roles = CurrentUserHolder.getRoles();
        if (roles == null || !roles.contains("ORGANIZER")) {
            return Result.error(403, "仅组织者可进行签到核销");
        }
        String code = body != null ? body.get("code") : null;
        if (code == null || code.isBlank()) {
            return Result.error("签到码不能为空");
        }
        Long organizerId = CurrentUserHolder.getUserId();
        return registrationService.checkinByCode(activityId, code, organizerId);
    }

    @PostMapping("/{activityId}/checkin/student-no")
    public Result<Void> checkinByStudentNo(@PathVariable Long activityId, @RequestBody Map<String, String> body) {
        List<String> roles = CurrentUserHolder.getRoles();
        if (roles == null || !roles.contains("ORGANIZER")) {
            return Result.error(403, "仅组织者可进行签到核销");
        }
        String studentNo = body != null ? body.get("studentNo") : null;
        if (studentNo == null || studentNo.isBlank()) {
            return Result.error("学号不能为空");
        }
        Long organizerId = CurrentUserHolder.getUserId();
        return registrationService.checkinByStudentNo(activityId, studentNo, organizerId);
    }

    @GetMapping("/my-registrations")
    public Result<List<RegistrationResponse>> getMyRegistrations() {
        Long userId = CurrentUserHolder.getUserId();
        return registrationService.getMyRegistrations(userId);
    }

    @PutMapping("/registrations/{registrationId}/approve")
    public Result<Void> approveRegistration(@PathVariable Long registrationId) {
        List<String> roles = CurrentUserHolder.getRoles();
        if (roles == null || !roles.contains("ORGANIZER")) {
            return Result.error(403, "仅组织者可审核报名");
        }
        Long organizerId = CurrentUserHolder.getUserId();
        return registrationService.approveRegistration(registrationId, organizerId);
    }

    @PutMapping("/registrations/{registrationId}/reject")
    public Result<Void> rejectRegistration(@PathVariable Long registrationId) {
        List<String> roles = CurrentUserHolder.getRoles();
        if (roles == null || !roles.contains("ORGANIZER")) {
            return Result.error(403, "仅组织者可审核报名");
        }
        Long organizerId = CurrentUserHolder.getUserId();
        return registrationService.rejectRegistration(registrationId, organizerId);
    }
}
