package com.wjd.service;

import com.wjd.common.Result;
import com.wjd.dto.AnnouncementRequest;
import com.wjd.entity.Announcement;

import java.util.List;

public interface AnnouncementService {

    Result<List<Announcement>> listActive();

    Result<List<Announcement>> listAll();

    Result<Announcement> create(AnnouncementRequest request, Long creatorId);

    Result<Void> update(Long id, AnnouncementRequest request);

    Result<Void> updateStatus(Long id, Integer status);

    Result<Void> delete(Long id);
}
