package com.wjd.service.impl;

import com.wjd.common.Result;
import com.wjd.dto.AnnouncementRequest;
import com.wjd.entity.Announcement;
import com.wjd.mapper.AnnouncementMapper;
import com.wjd.mapper.UserAccountMapper;
import com.wjd.service.AnnouncementService;
import com.wjd.service.NotificationService;
import com.wjd.service.RedisService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AnnouncementServiceImpl implements AnnouncementService {

    @Autowired
    private AnnouncementMapper announcementMapper;

    @Autowired
    private RedisService redisService;

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private UserAccountMapper userAccountMapper;

    private static final String ANNOUNCE_CACHE_KEY = "announcements:active";
    private static final long ANNOUNCE_CACHE_TTL = 60;

    @Override
    @SuppressWarnings("unchecked")
    public Result<List<Announcement>> listActive() {
        Object cached = redisService.get(ANNOUNCE_CACHE_KEY);
        if (cached instanceof List) {
            return Result.success((List<Announcement>) cached);
        }
        List<Announcement> list = announcementMapper.findActive();
        if (!list.isEmpty()) {
            redisService.set(ANNOUNCE_CACHE_KEY, list, ANNOUNCE_CACHE_TTL);
        }
        return Result.success(list);
    }

    @Override
    public Result<List<Announcement>> listAll() {
        return Result.success(announcementMapper.findAll());
    }

    @Override
    public Result<Announcement> create(AnnouncementRequest request, Long creatorId) {
        Announcement a = new Announcement();
        a.setTitle(request.getTitle());
        a.setContent(request.getContent());
        a.setType(request.getType() != null ? request.getType() : "NOTICE");
        a.setPinned(request.getPinned() != null ? request.getPinned() : 0);
        a.setStatus(1);
        a.setExpireTime(request.getExpireTime());
        a.setSortOrder(request.getSortOrder() != null ? request.getSortOrder() : 0);
        a.setCreatorId(creatorId);
        announcementMapper.insert(a);
        redisService.delete(ANNOUNCE_CACHE_KEY);

        // 公告→通知联动：向所有活跃用户推送通知
        List<Long> userIds = userAccountMapper.findAllActiveUserIds();
        for (Long uid : userIds) {
            notificationService.send(uid, "新公告：" + a.getTitle(),
                    a.getContent().length() > 100 ? a.getContent().substring(0, 100) + "..." : a.getContent(),
                    "ANNOUNCEMENT", a.getId());
        }

        return Result.success(a);
    }

    @Override
    public Result<Void> update(Long id, AnnouncementRequest request) {
        Announcement existing = announcementMapper.findById(id);
        if (existing == null) {
            return Result.error("公告不存在");
        }
        existing.setTitle(request.getTitle());
        existing.setContent(request.getContent());
        existing.setType(request.getType() != null ? request.getType() : existing.getType());
        existing.setPinned(request.getPinned() != null ? request.getPinned() : existing.getPinned());
        existing.setExpireTime(request.getExpireTime());
        existing.setSortOrder(request.getSortOrder() != null ? request.getSortOrder() : existing.getSortOrder());
        announcementMapper.update(existing);
        redisService.delete(ANNOUNCE_CACHE_KEY);
        return Result.success();
    }

    @Override
    public Result<Void> updateStatus(Long id, Integer status) {
        Announcement existing = announcementMapper.findById(id);
        if (existing == null) {
            return Result.error("公告不存在");
        }
        if (status != 0 && status != 1) {
            return Result.error("无效的状态值");
        }
        announcementMapper.updateStatus(id, status);
        redisService.delete(ANNOUNCE_CACHE_KEY);
        return Result.success();
    }

    @Override
    public Result<Void> delete(Long id) {
        Announcement existing = announcementMapper.findById(id);
        if (existing == null) {
            return Result.error("公告不存在");
        }
        announcementMapper.delete(id);
        redisService.delete(ANNOUNCE_CACHE_KEY);
        return Result.success();
    }
}
