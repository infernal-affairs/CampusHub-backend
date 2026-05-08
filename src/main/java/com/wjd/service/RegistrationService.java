package com.wjd.service;

import com.wjd.common.Result;
import com.wjd.dto.RegistrationRequest;
import com.wjd.dto.RegistrationResponse;

import java.util.List;

public interface RegistrationService {

    Result<RegistrationResponse> register(Long activityId, Long userId, RegistrationRequest request);

    Result<Void> cancel(Long activityId, Long userId);

    Result<List<RegistrationResponse>> getRegistrationList(Long activityId, Long currentUserId);

    Result<String> getCheckinCode(Long activityId, Long userId);

    Result<Void> checkinByCode(Long activityId, String code, Long organizerId);

    Result<Void> checkinByStudentNo(Long activityId, String studentNo, Long organizerId);

    Result<List<RegistrationResponse>> getMyRegistrations(Long userId);

    Result<Void> dismissRegistration(Long registrationId, Long userId);

    Result<Void> approveRegistration(Long registrationId, Long organizerId);

    Result<Void> rejectRegistration(Long registrationId, Long organizerId);
}
