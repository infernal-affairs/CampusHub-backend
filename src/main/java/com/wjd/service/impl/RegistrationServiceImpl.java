package com.wjd.service.impl;

import com.wjd.common.Result;
import com.wjd.dto.RegistrationRequest;
import com.wjd.dto.RegistrationResponse;
import com.wjd.entity.*;
import com.wjd.mapper.*;
import com.wjd.service.NotificationService;
import com.wjd.service.RedisService;
import com.wjd.service.RegistrationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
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

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private RedisService redisService;

    @Autowired
    private com.wjd.service.SystemConfigService systemConfigService;

    private static final String BADGE_CACHE_PREFIX = "badge:";

    @Autowired
    private ActivityQuestionMapper questionMapper;

    @Autowired
    private RegistrationAnswerMapper answerMapper;

    @Override
    @Transactional
    public Result<RegistrationResponse> register(Long activityId, Long userId, RegistrationRequest request) {
        Activity activity = activityMapper.findById(activityId);
        if (activity == null) {
            return Result.error("活动不存在");
        }
        if (!"APPROVED".equals(activity.getStatus())) {
            return Result.error("该活动当前不可报名");
        }

        // 报名时间窗校验
        LocalDateTime now = LocalDateTime.now();
        if (activity.getRegistrationStart() != null && now.isBefore(activity.getRegistrationStart())) {
            return Result.error("报名尚未开始");
        }
        if (activity.getRegistrationEnd() != null && now.isAfter(activity.getRegistrationEnd())) {
            return Result.error("报名已截止");
        }

        // 幂等：检查是否已报名
        ActivityRegistration existing = registrationMapper.findByActivityAndUser(activityId, userId);
        if (existing != null && ("REGISTERED".equals(existing.getStatus()) || "PENDING_REVIEW".equals(existing.getStatus()))) {
            return Result.error("您已报名该活动");
        }

        // 生成签到验证码（审核通过后可用）
        String checkinCode = UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();

        ActivityRegistration reg;
        if (existing != null && ("CANCELLED".equals(existing.getStatus()) || "REJECTED".equals(existing.getStatus()))) {
            // 重新报名：更新已取消/已拒绝的记录
            registrationMapper.reRegister(activityId, userId, checkinCode);
            reg = registrationMapper.findByActivityAndUser(activityId, userId);
        } else {
            reg = new ActivityRegistration();
            reg.setActivityId(activityId);
            reg.setUserId(userId);
            reg.setStatus("PENDING_REVIEW");
            reg.setCheckinCode(checkinCode);
            try {
                registrationMapper.insert(reg);
            } catch (Exception e) {
                return Result.error("您已报名该活动");
            }
        }

        // Save answers if activity has questions
        List<ActivityQuestion> questions = questionMapper.findByActivityId(activityId);
        if (questions != null && !questions.isEmpty()) {
            List<RegistrationRequest.AnswerItem> answers = request != null ? request.getAnswers() : null;
            if (answers == null || answers.isEmpty()) {
                return Result.error("请回答报名问题");
            }
            for (ActivityQuestion q : questions) {
                if (q.getRequired() != null && q.getRequired() == 1) {
                    boolean answered = answers.stream().anyMatch(a ->
                            q.getId().equals(a.getQuestionId()) && a.getAnswerText() != null && !a.getAnswerText().isBlank());
                    if (!answered) {
                        return Result.error("请回答必填问题：" + q.getQuestionText());
                    }
                }
            }
            for (RegistrationRequest.AnswerItem a : answers) {
                RegistrationAnswer ra = new RegistrationAnswer();
                ra.setRegistrationId(reg.getId());
                ra.setQuestionId(a.getQuestionId());
                ra.setAnswerText(a.getAnswerText());
                answerMapper.insert(ra);
            }
        }

        // Notify registrant: pending review
        notificationService.send(userId, "报名已提交",
                "您已提交活动【" + activity.getTitle() + "】的报名申请，请等待组织者审核。",
                "REGISTRATION", activityId);

        return Result.success(buildResponse(reg, activity));
    }

    @Override
    @Transactional
    public Result<Void> cancel(Long activityId, Long userId) {
        ActivityRegistration reg = registrationMapper.findByActivityAndUser(activityId, userId);
        if (reg == null || (!"REGISTERED".equals(reg.getStatus()) && !"PENDING_REVIEW".equals(reg.getStatus()))) {
            return Result.error("您未报名该活动");
        }

        boolean wasApproved = "REGISTERED".equals(reg.getStatus());
        registrationMapper.cancel(activityId, userId, "CANCELLED");
        if (wasApproved) {
            activityMapper.decrementParticipants(activityId);
        }

        // 删除该用户的签到记录（如果已签到）
        checkinMapper.deleteByActivityAndUser(activityId, userId);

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

        // 签到码在活动开始后N分钟内有效（从系统配置读取）
        int checkinMinutes = systemConfigService.getIntOrDefault("checkin_code_valid_minutes", 20);
        if (activity.getStartTime() != null) {
            LocalDateTime codeExpiry = activity.getStartTime().plusMinutes(checkinMinutes);
            if (LocalDateTime.now().isAfter(codeExpiry)) {
                return Result.error("签到码已过期（超过活动开始后" + checkinMinutes + "分钟），请使用学号补签");
            }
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

        // 活动开始后N分钟内只允许签到码签到，不允许学号补签
        int checkinMinutes = systemConfigService.getIntOrDefault("checkin_code_valid_minutes", 20);
        if (activity.getStartTime() != null) {
            LocalDateTime codeExpiry = activity.getStartTime().plusMinutes(checkinMinutes);
            if (LocalDateTime.now().isBefore(codeExpiry)) {
                return Result.error("当前仍在签到码签到时间范围内（" + checkinMinutes + "分钟），请使用签到码签到。");
            }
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
    @Transactional
    public Result<Void> approveRegistration(Long registrationId, Long organizerId) {
        ActivityRegistration reg = registrationMapper.findById(registrationId);
        if (reg == null) {
            return Result.error("报名记录不存在");
        }
        if (!"PENDING_REVIEW".equals(reg.getStatus())) {
            return Result.error("该报名不在待审核状态");
        }
        Activity activity = activityMapper.findById(reg.getActivityId());
        if (activity == null || !activity.getCreatorId().equals(organizerId)) {
            return Result.error("无权操作");
        }

        // 乐观锁：检查容量并递增，最多重试3次
        if (activity.getMaxParticipants() > 0) {
            boolean incremented = false;
            for (int retry = 0; retry < 3; retry++) {
                Activity fresh = activityMapper.findById(reg.getActivityId());
                if (fresh.getCurrentParticipants() >= fresh.getMaxParticipants()) {
                    return Result.error("报名名额已满，无法通过更多报名");
                }
                int rows = activityMapper.incrementParticipantsWithVersion(fresh.getId(), fresh.getVersion());
                if (rows > 0) {
                    incremented = true;
                    break;
                }
            }
            if (!incremented) {
                return Result.error("操作冲突，请稍后重试");
            }
        } else {
            activityMapper.incrementParticipants(reg.getActivityId());
        }

        registrationMapper.updateStatus(registrationId, "REGISTERED");
        // 清除组织者彺章缓存
        redisService.delete(BADGE_CACHE_PREFIX + organizerId);

        // Notify user
        notificationService.send(reg.getUserId(), "报名审核通过",
                "恭喜！您报名的活动【" + activity.getTitle() + "】已通过审核，请按时参加。",
                "REGISTRATION_APPROVED", reg.getActivityId());

        return Result.success();
    }

    @Override
    @Transactional
    public Result<Void> rejectRegistration(Long registrationId, Long organizerId) {
        ActivityRegistration reg = registrationMapper.findById(registrationId);
        if (reg == null) {
            return Result.error("报名记录不存在");
        }
        if (!"PENDING_REVIEW".equals(reg.getStatus())) {
            return Result.error("该报名不在待审核状态");
        }
        Activity activity = activityMapper.findById(reg.getActivityId());
        if (activity == null || !activity.getCreatorId().equals(organizerId)) {
            return Result.error("无权操作");
        }

        registrationMapper.updateStatus(registrationId, "REJECTED");
        // 清除组织者彺章缓存
        redisService.delete(BADGE_CACHE_PREFIX + organizerId);

        // Notify user
        notificationService.send(reg.getUserId(), "报名未通过",
                "很遗憾，您报名的活动【" + activity.getTitle() + "】未通过审核。",
                "REGISTRATION_REJECTED", reg.getActivityId());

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
        resp.setCreatorId(activity != null ? activity.getCreatorId() : null);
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
            resp.setClassName(si.getClassName());
            resp.setEnrollmentYear(si.getEnrollmentYear());
        }

        // Enrich check-in info
        ActivityCheckin checkin = checkinMapper.findByActivityAndUser(reg.getActivityId(), reg.getUserId());
        if (checkin != null) {
            resp.setCheckedIn(true);
            resp.setCheckinTime(checkin.getCheckinTime());
            resp.setCheckinType(checkin.getCheckinType());
        } else {
            resp.setCheckedIn(false);
        }

        // Enrich answers
        if (reg.getId() != null) {
            resp.setAnswers(answerMapper.findByRegistrationId(reg.getId()));
        }

        return resp;
    }
}
