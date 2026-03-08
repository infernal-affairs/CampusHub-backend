package com.wjd.service.impl;

import com.wjd.common.Result;
import com.wjd.dto.RegistrationResponse;
import com.wjd.entity.*;
import com.wjd.mapper.*;
import com.wjd.service.RegistrationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class RegistrationServiceImpl implements RegistrationService {

    @Autowired
    private ActivityRegistrationMapper registrationMapper;

    @Autowired
    private ActivityCheckinMapper checkinMapper;

    @Autowired
    private ActivityMapper activityMapper;

    @Autowired
    private UserAccountMapper userAccountMapper;

    @Autowired
    private StudentInfoMapper studentInfoMapper;

    @Override
    @Transactional
    public Result<RegistrationResponse> register(Long activityId, Long userId) {
        Activity activity = activityMapper.findById(activityId);
        if (activity == null) {
            return Result.error("活动不存在");
        }
        if (!"APPROVED".equals(activity.getStatus())) {
            return Result.error("该活动当前不可报名");
        }

        // 幂等：检查是否已报名
        ActivityRegistration existing = registrationMapper.findByActivityAndUser(activityId, userId);
        if (existing != null && "REGISTERED".equals(existing.getStatus())) {
            return Result.error("您已报名该活动");
        }

        // 人数限制
        if (activity.getMaxParticipants() > 0) {
            int current = registrationMapper.countByActivityId(activityId);
            if (current >= activity.getMaxParticipants()) {
                return Result.error("报名名额已满");
            }
        }

        // 生成签到验证码
        String checkinCode = UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();

        ActivityRegistration reg;
        if (existing != null && "CANCELLED".equals(existing.getStatus())) {
            // 重新报名：更新已取消的记录
            registrationMapper.reRegister(activityId, userId, checkinCode);
            reg = registrationMapper.findByActivityAndUser(activityId, userId);
        } else {
            reg = new ActivityRegistration();
            reg.setActivityId(activityId);
            reg.setUserId(userId);
            reg.setStatus("REGISTERED");
            reg.setCheckinCode(checkinCode);
            try {
                registrationMapper.insert(reg);
            } catch (Exception e) {
                return Result.error("您已报名该活动");
            }
        }

        // 更新活动当前报名人数
        activityMapper.incrementParticipants(activityId);

        return Result.success(buildResponse(reg, activity));
    }

    @Override
    @Transactional
    public Result<Void> cancel(Long activityId, Long userId) {
        ActivityRegistration reg = registrationMapper.findByActivityAndUser(activityId, userId);
        if (reg == null || !"REGISTERED".equals(reg.getStatus())) {
            return Result.error("您未报名该活动");
        }

        registrationMapper.cancel(activityId, userId, "CANCELLED");
        activityMapper.decrementParticipants(activityId);
        return Result.success();
    }

    @Override
    public Result<List<RegistrationResponse>> getRegistrationList(Long activityId, Long currentUserId) {
        Activity activity = activityMapper.findById(activityId);
        if (activity == null) {
            return Result.error("活动不存在");
        }
        // 仅创建者或管理员可查看报名名单（管理员权限由Controller层检查，传null表示管理员）
        if (currentUserId != null && !activity.getCreatorId().equals(currentUserId)) {
            return Result.error("只有活动创建者可以查看报名名单");
        }

        List<ActivityRegistration> regs = registrationMapper.findByActivityId(activityId);
        List<RegistrationResponse> responses = regs.stream()
                .map(r -> buildResponse(r, activity))
                .collect(Collectors.toList());
        return Result.success(responses);
    }

    @Override
    public Result<String> getCheckinCode(Long activityId, Long userId) {
        ActivityRegistration reg = registrationMapper.findByActivityAndUser(activityId, userId);
        if (reg == null || !"REGISTERED".equals(reg.getStatus())) {
            return Result.error("您未报名该活动");
        }
        return Result.success(reg.getCheckinCode());
    }

    @Override
    @Transactional
    public Result<Void> checkinByCode(Long activityId, String code, Long organizerId) {
        Activity activity = activityMapper.findById(activityId);
        if (activity == null) {
            return Result.error("活动不存在");
        }
        if (!activity.getCreatorId().equals(organizerId)) {
            return Result.error("只有活动创建者可以进行签到核销");
        }

        ActivityRegistration reg = registrationMapper.findByCheckinCode(code);
        if (reg == null || !reg.getActivityId().equals(activityId)) {
            return Result.error("签到码无效");
        }

        // 检查是否已签到
        ActivityCheckin existing = checkinMapper.findByActivityAndUser(activityId, reg.getUserId());
        if (existing != null) {
            return Result.error("该学生已签到");
        }

        ActivityCheckin checkin = new ActivityCheckin();
        checkin.setActivityId(activityId);
        checkin.setUserId(reg.getUserId());
        checkin.setCheckinType("CODE");
        checkinMapper.insert(checkin);

        return Result.success();
    }

    @Override
    @Transactional
    public Result<Void> checkinByStudentNo(Long activityId, String studentNo, Long organizerId) {
        Activity activity = activityMapper.findById(activityId);
        if (activity == null) {
            return Result.error("活动不存在");
        }
        if (!activity.getCreatorId().equals(organizerId)) {
            return Result.error("只有活动创建者可以进行签到核销");
        }

        StudentInfo si = studentInfoMapper.findByStudentNo(studentNo);
        if (si == null) {
            return Result.error("学号不存在");
        }

        // 检查该学生是否已报名
        ActivityRegistration reg = registrationMapper.findByActivityAndUser(activityId, si.getUserId());
        if (reg == null || !"REGISTERED".equals(reg.getStatus())) {
            return Result.error("该学生未报名此活动");
        }

        // 检查是否已签到
        ActivityCheckin existing = checkinMapper.findByActivityAndUser(activityId, si.getUserId());
        if (existing != null) {
            return Result.error("该学生已签到");
        }

        ActivityCheckin checkin = new ActivityCheckin();
        checkin.setActivityId(activityId);
        checkin.setUserId(si.getUserId());
        checkin.setCheckinType("STUDENT_NO");
        checkinMapper.insert(checkin);

        return Result.success();
    }

    @Override
    public Result<List<RegistrationResponse>> getMyRegistrations(Long userId) {
        List<ActivityRegistration> regs = registrationMapper.findByUserId(userId);
        List<RegistrationResponse> responses = regs.stream()
                .map(r -> {
                    Activity act = activityMapper.findById(r.getActivityId());
                    return buildResponse(r, act);
                })
                .collect(Collectors.toList());
        return Result.success(responses);
    }

    private RegistrationResponse buildResponse(ActivityRegistration reg, Activity activity) {
        RegistrationResponse resp = new RegistrationResponse();
        resp.setId(reg.getId());
        resp.setActivityId(reg.getActivityId());
        resp.setActivityTitle(activity != null ? activity.getTitle() : null);
        resp.setUserId(reg.getUserId());
        resp.setStatus(reg.getStatus());
        resp.setCheckinCode(reg.getCheckinCode());
        resp.setRegisteredAt(reg.getRegisteredAt());

        UserAccount user = userAccountMapper.findById(reg.getUserId());
        if (user != null) {
            resp.setUsername(user.getUsername());
            resp.setRealName(user.getRealName());
        }
        StudentInfo si = studentInfoMapper.findByUserId(reg.getUserId());
        if (si != null) {
            resp.setStudentNo(si.getStudentNo());
        }
        return resp;
    }
}
