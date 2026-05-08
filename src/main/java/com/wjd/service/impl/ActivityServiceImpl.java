package com.wjd.service.impl;

import com.wjd.common.Result;
import com.wjd.dto.*;
import com.wjd.entity.Activity;
import com.wjd.entity.ActivityCategory;
import com.wjd.entity.UserAccount;
import com.wjd.mapper.ActivityCategoryMapper;
import com.wjd.mapper.ActivityMapper;
import com.wjd.mapper.ActivityQuestionMapper;
import com.wjd.mapper.ActivityRegistrationMapper;
import com.wjd.mapper.OrganizerInfoMapper;
import com.wjd.mapper.UserAccountMapper;
import com.wjd.mapper.UserRoleMapper;
import com.wjd.entity.OrganizerInfo;
import com.wjd.service.ActivityService;
import com.wjd.service.NotificationService;
import com.wjd.service.RedisService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ActivityServiceImpl implements ActivityService {

    @Autowired
    private ActivityMapper activityMapper;

    @Autowired
    private ActivityCategoryMapper categoryMapper;

    @Autowired
    private UserAccountMapper userAccountMapper;

    @Autowired
    private OrganizerInfoMapper organizerInfoMapper;

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private UserRoleMapper userRoleMapper;

    @Autowired
    private ActivityQuestionMapper questionMapper;

    @Autowired
    private ActivityRegistrationMapper registrationMapper;

    @Autowired
    private RedisService redisService;

    private static final String ACTIVITY_CACHE_PREFIX = "activity:detail:";
    private static final long ACTIVITY_CACHE_TTL = 30;

    @Override
    public Result<ActivityResponse> create(ActivityRequest request, Long creatorId) {
        if (request.getEndTime().isBefore(request.getStartTime())) {
            return Result.error("活动结束时间不能早于开始时间");
        }
        if (request.getCategoryId() != null) {
            ActivityCategory cat = categoryMapper.findById(request.getCategoryId());
            if (cat == null || cat.getEnabled() != 1) {
                return Result.error("活动分类不存在或已停用");
            }
        }

        Activity activity = new Activity();
        activity.setTitle(request.getTitle());
        activity.setDescription(request.getDescription());
        activity.setCategoryId(request.getCategoryId());
        activity.setLocation(request.getLocation());
        activity.setStartTime(request.getStartTime());
        activity.setEndTime(request.getEndTime());
        activity.setRegistrationStart(request.getRegistrationStart());
        activity.setRegistrationEnd(request.getRegistrationEnd());
        activity.setMaxParticipants(request.getMaxParticipants() != null ? request.getMaxParticipants() : 0);
        activity.setPosterUrl(request.getPosterUrl());
        activity.setStatus("DRAFT");
        activity.setCreatorId(creatorId);

        activityMapper.insert(activity);

        // Save questions if provided
        saveQuestions(activity.getId(), request.getQuestions());

        return Result.success(buildResponse(activity));
    }

    private void saveQuestions(Long activityId, java.util.List<String> questions) {
        questionMapper.deleteByActivityId(activityId);
        if (questions != null && !questions.isEmpty()) {
            for (int i = 0; i < questions.size(); i++) {
                String q = questions.get(i);
                if (q != null && !q.isBlank()) {
                    com.wjd.entity.ActivityQuestion aq = new com.wjd.entity.ActivityQuestion();
                    aq.setActivityId(activityId);
                    aq.setQuestionText(q.trim());
                    aq.setSortOrder(i);
                    aq.setRequired(1);
                    questionMapper.insert(aq);
                }
            }
        }
    }

    @Override
    public Result<Void> delete(Long id, Long currentUserId) {
        Activity activity = activityMapper.findById(id);
        if (activity == null) {
            return Result.error("活动不存在");
        }
        if (!activity.getCreatorId().equals(currentUserId)) {
            return Result.error("只能删除自己创建的活动");
        }
        String st = activity.getStatus();
        if (!"DRAFT".equals(st) && !"REJECTED".equals(st) && !"CANCELLED".equals(st) && !"FINISHED".equals(st)) {
            return Result.error("当前状态不允许删除（仅草稿、已驳回、已取消、已结束可删除）");
        }
        // 已结束的活动允许删除（软删除，不影响历史数据）；其他状态下有人报名则不可删除
        if (!"FINISHED".equals(st)) {
            int regCount = registrationMapper.countByActivityId(id);
            if (regCount > 0) {
                return Result.error("已有用户报名，无法删除该活动");
            }
        }
        activityMapper.softDelete(id);
        redisService.delete(ACTIVITY_CACHE_PREFIX + id);
        return Result.success();
    }

    @Override
    public Result<Void> submit(Long id, Long currentUserId) {
        Activity activity = activityMapper.findById(id);
        if (activity == null) {
            return Result.error("活动不存在");
        }
        if (!activity.getCreatorId().equals(currentUserId)) {
            return Result.error("只能提交自己创建的活动");
        }
        if (!"DRAFT".equals(activity.getStatus()) && !"REJECTED".equals(activity.getStatus())) {
            return Result.error("只有草稿或被驳回的活动才能提交审核");
        }
        activityMapper.updateStatus(id, "PENDING_AUDIT");
        redisService.delete(ACTIVITY_CACHE_PREFIX + id);

        // Notify all admins
        List<Long> adminIds = userRoleMapper.findUserIdsByRoleCode("ADMIN");
        for (Long adminId : adminIds) {
            notificationService.send(adminId, "新活动待审核",
                    "组织者提交了活动【" + activity.getTitle() + "】，请及时审核。",
                    "ACTIVITY_AUDIT", activity.getId());
        }

        return Result.success();
    }

    @Override
    public Result<Void> withdraw(Long id, Long currentUserId) {
        Activity activity = activityMapper.findById(id);
        if (activity == null) {
            return Result.error("活动不存在");
        }
        if (!activity.getCreatorId().equals(currentUserId)) {
            return Result.error("只能下架自己创建的活动");
        }
        String st = activity.getStatus();
        if (!"APPROVED".equals(st) && !"IN_PROGRESS".equals(st) && !"REGISTRATION_CLOSED".equals(st) && !"PENDING_AUDIT".equals(st)) {
            return Result.error("当前状态不允许下架");
        }
        activityMapper.updateStatus(id, "CANCELLED");
        redisService.delete(ACTIVITY_CACHE_PREFIX + id);

        // 通知已报名用户：活动已取消
        List<Long> regUserIds = registrationMapper.findRegisteredUserIds(id);
        for (Long uid : regUserIds) {
            notificationService.send(uid, "活动已取消",
                    "您报名的活动【" + activity.getTitle() + "】已被组织者取消。",
                    "ACTIVITY_CANCELLED", id);
        }

        return Result.success();
    }

    @Override
    public Result<ActivityResponse> getDetail(Long id) {
        String cacheKey = ACTIVITY_CACHE_PREFIX + id;
        Object cached = redisService.get(cacheKey);
        if (cached instanceof ActivityResponse) {
            return Result.success((ActivityResponse) cached);
        }
        Activity activity = activityMapper.findById(id);
        if (activity == null) {
            return Result.error("活动不存在");
        }
        ActivityResponse resp = buildResponse(activity);
        redisService.set(cacheKey, resp, ACTIVITY_CACHE_TTL);
        return Result.success(resp);
    }

    @Override
    public Result<List<ActivityResponse>> listByCreator(Long creatorId) {
        List<Activity> activities = activityMapper.findByCreatorId(creatorId);
        List<ActivityResponse> list = activities.stream()
                .map(this::buildResponse)
                .collect(Collectors.toList());
        return Result.success(list);
    }

    @Override
    public Result<PageResponse<ActivityResponse>> listPublic(ActivityQuery query) {
        int offset = (query.getPageNum() - 1) * query.getPageSize();
        int limit = query.getPageSize();

        Long total = activityMapper.countPublic(query.getCategoryId(), query.getKeyword());
        List<Activity> activities = activityMapper.listPublic(
                query.getCategoryId(), query.getKeyword(), offset, limit);

        List<ActivityResponse> records = activities.stream()
                .map(this::buildResponse)
                .collect(Collectors.toList());

        return Result.success(PageResponse.of(records, total, query.getPageNum(), query.getPageSize()));
    }

    @Override
    public Result<PageResponse<ActivityResponse>> listPendingAudit(int pageNum, int pageSize) {
        List<Activity> all = activityMapper.findPendingAudit();
        int total = all.size();
        int from = Math.min((pageNum - 1) * pageSize, total);
        int to = Math.min(from + pageSize, total);
        List<ActivityResponse> records = all.subList(from, to).stream()
                .map(this::buildResponse)
                .collect(Collectors.toList());
        return Result.success(PageResponse.of(records, (long) total, pageNum, pageSize));
    }

    @Override
    public Result<Void> approve(Long id) {
        Activity activity = activityMapper.findById(id);
        if (activity == null) {
            return Result.error("活动不存在");
        }
        if (!"PENDING_AUDIT".equals(activity.getStatus())) {
            return Result.error("只有待审核的活动才能通过");
        }
        activityMapper.updateStatus(id, "APPROVED");
        redisService.delete(ACTIVITY_CACHE_PREFIX + id);

        // Notify organizer
        notificationService.send(activity.getCreatorId(), "活动审核通过",
                "您的活动【" + activity.getTitle() + "】已通过审核，即将上线。",
                "ACTIVITY_APPROVED", activity.getId());

        return Result.success();
    }

    @Override
    public Result<Void> reject(Long id, String reason) {
        Activity activity = activityMapper.findById(id);
        if (activity == null) {
            return Result.error("活动不存在");
        }
        if (!"PENDING_AUDIT".equals(activity.getStatus())) {
            return Result.error("只有待审核的活动才能驳回");
        }
        if (reason == null || reason.isBlank()) {
            return Result.error("驳回理由不能为空");
        }
        activityMapper.updateStatusWithReason(id, "REJECTED", reason);

        // Notify organizer
        notificationService.send(activity.getCreatorId(), "活动审核未通过",
                "您的活动【" + activity.getTitle() + "】未通过审核，原因：" + reason,
                "ACTIVITY_REJECTED", activity.getId());

        return Result.success();
    }

    @Override
    public Result<Void> forceWithdraw(Long id) {
        Activity activity = activityMapper.findById(id);
        if (activity == null) {
            return Result.error("活动不存在");
        }
        if ("DRAFT".equals(activity.getStatus()) || "REJECTED".equals(activity.getStatus())) {
            return Result.error("该活动无需下架");
        }
        activityMapper.updateStatus(id, "CANCELLED");
        redisService.delete(ACTIVITY_CACHE_PREFIX + id);

        // 通知已报名用户：活动被管理员强制下架
        List<Long> regUserIds = registrationMapper.findRegisteredUserIds(id);
        for (Long uid : regUserIds) {
            notificationService.send(uid, "活动已下架",
                    "您报名的活动【" + activity.getTitle() + "】已被管理员强制下架。",
                    "ACTIVITY_CANCELLED", id);
        }
        // 通知组织者
        notificationService.send(activity.getCreatorId(), "活动被强制下架",
                "您的活动【" + activity.getTitle() + "】已被管理员强制下架。",
                "ACTIVITY_FORCE_WITHDRAWN", id);

        return Result.success();
    }

    private ActivityResponse buildResponse(Activity activity) {
        ActivityResponse resp = new ActivityResponse();
        resp.setId(activity.getId());
        resp.setTitle(activity.getTitle());
        resp.setDescription(activity.getDescription());
        resp.setCategoryId(activity.getCategoryId());
        resp.setLocation(activity.getLocation());
        resp.setStartTime(activity.getStartTime());
        resp.setEndTime(activity.getEndTime());
        resp.setRegistrationStart(activity.getRegistrationStart());
        resp.setRegistrationEnd(activity.getRegistrationEnd());
        resp.setMaxParticipants(activity.getMaxParticipants());
        resp.setCurrentParticipants(activity.getCurrentParticipants());
        resp.setStatus(activity.getStatus());
        resp.setRejectReason(activity.getRejectReason());
        resp.setPosterUrl(activity.getPosterUrl());
        resp.setCreatorId(activity.getCreatorId());
        resp.setCreatedAt(activity.getCreatedAt());
        resp.setUpdatedAt(activity.getUpdatedAt());

        // Enrich category name
        if (activity.getCategoryId() != null) {
            ActivityCategory cat = categoryMapper.findById(activity.getCategoryId());
            if (cat != null) {
                resp.setCategoryName(cat.getName());
            }
        }

        // Enrich creator name & department
        UserAccount creator = userAccountMapper.findById(activity.getCreatorId());
        if (creator != null) {
            resp.setCreatorName(creator.getNickname() != null ? creator.getNickname() : creator.getUsername());
        }
        // Enrich questions
        resp.setQuestions(questionMapper.findByActivityId(activity.getId()));

        OrganizerInfo orgInfo = organizerInfoMapper.findByUserId(activity.getCreatorId());
        if (orgInfo != null && orgInfo.getDepartment() != null) {
            resp.setDepartment(orgInfo.getDepartment());
        }

        return resp;
    }

    @Override
    public Result<Void> adminDelete(Long id) {
        Activity activity = activityMapper.findById(id);
        if (activity == null) {
            return Result.error("活动不存在");
        }
        activityMapper.softDelete(id);
        return Result.success();
    }

    @Override
    public Result<Void> organizerEdit(Long id, ActivityRequest request, Long currentUserId) {
        Activity activity = activityMapper.findById(id);
        if (activity == null) {
            return Result.error("活动不存在");
        }
        if (!activity.getCreatorId().equals(currentUserId)) {
            return Result.error("只能修改自己创建的活动");
        }

        String st = activity.getStatus();
        boolean isOnline = "APPROVED".equals(st) || "REGISTRATION_CLOSED".equals(st) || "IN_PROGRESS".equals(st);
        boolean isDraft = "DRAFT".equals(st) || "REJECTED".equals(st);

        if (!isOnline && !isDraft) {
            return Result.error("当前状态不允许修改");
        }

        if (request.getEndTime() != null && request.getStartTime() != null
                && request.getEndTime().isBefore(request.getStartTime())) {
            return Result.error("活动结束时间不能早于开始时间");
        }

        if (isOnline) {
            // 已上线活动：仅允许修改时间、地点、人数
            if (request.getStartTime() != null) activity.setStartTime(request.getStartTime());
            if (request.getEndTime() != null) activity.setEndTime(request.getEndTime());
            if (request.getRegistrationStart() != null) activity.setRegistrationStart(request.getRegistrationStart());
            if (request.getRegistrationEnd() != null) activity.setRegistrationEnd(request.getRegistrationEnd());
            if (request.getLocation() != null) activity.setLocation(request.getLocation());
            if (request.getMaxParticipants() != null) activity.setMaxParticipants(request.getMaxParticipants());
            // 状态回退到 PENDING_AUDIT，暂停报名
            activity.setStatus("PENDING_AUDIT");
            activityMapper.update(activity);
        } else {
            // 草稿/已驳回：允许完整编辑
            activity.setTitle(request.getTitle());
            activity.setDescription(request.getDescription());
            activity.setCategoryId(request.getCategoryId());
            activity.setLocation(request.getLocation());
            activity.setStartTime(request.getStartTime());
            activity.setEndTime(request.getEndTime());
            activity.setRegistrationStart(request.getRegistrationStart());
            activity.setRegistrationEnd(request.getRegistrationEnd());
            activity.setMaxParticipants(request.getMaxParticipants() != null ? request.getMaxParticipants() : 0);
            activity.setPosterUrl(request.getPosterUrl());
            activityMapper.update(activity);
            saveQuestions(activity.getId(), request.getQuestions());
        }
        redisService.delete(ACTIVITY_CACHE_PREFIX + id);

        if (isOnline) {
            // 通知已报名用户：活动正在修改审核中
            List<Long> regUserIds = registrationMapper.findRegisteredUserIds(id);
            for (Long uid : regUserIds) {
                notificationService.send(uid, "活动变更审核中",
                        "您报名的活动【" + activity.getTitle() + "】信息已被组织者修改，正在等待管理员重新审核，审核通过前暂停报名。",
                        "ACTIVITY_UPDATED", id);
            }
            // 通知所有管理员：有活动变更需要重新审核
            List<Long> adminIds = userRoleMapper.findUserIdsByRoleCode("ADMIN");
            for (Long adminId : adminIds) {
                notificationService.send(adminId, "活动变更待审核",
                        "组织者修改了已上线活动【" + activity.getTitle() + "】，请重新审核。",
                        "ACTIVITY_AUDIT", activity.getId());
            }
        }

        return Result.success();
    }

    @Override
    public Result<List<ActivityResponse>> listAllForAdmin() {
        List<Activity> activities = activityMapper.findAll();
        List<ActivityResponse> list = activities.stream()
                .map(this::buildResponse)
                .collect(Collectors.toList());
        return Result.success(list);
    }
}
