package com.wjd.service.impl;

import com.wjd.common.Result;
import com.wjd.dto.AnnouncementRequest;
import com.wjd.entity.Announcement;
import com.wjd.mapper.AnnouncementMapper;
import com.wjd.service.AnnouncementService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AnnouncementServiceImpl implements AnnouncementService {

    @Autowired
    private AnnouncementMapper announcementMapper;

    @Override
    public Result<List<Announcement>> listActive() {
        return Result.success(announcementMapper.findActive());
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
        return Result.success();
    }

    @Override
    public Result<Void> delete(Long id) {
        Announcement existing = announcementMapper.findById(id);
        if (existing == null) {
            return Result.error("公告不存在");
        }
        announcementMapper.delete(id);
        return Result.success();
    }
}
