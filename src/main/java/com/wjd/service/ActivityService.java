package com.wjd.service;

import com.wjd.common.Result;
import com.wjd.dto.*;

public interface ActivityService {

    Result<ActivityResponse> create(ActivityRequest request, Long creatorId);

    Result<ActivityResponse> update(Long id, ActivityRequest request, Long currentUserId);

    Result<Void> delete(Long id, Long currentUserId);

    Result<Void> submit(Long id, Long currentUserId);

    Result<Void> withdraw(Long id, Long currentUserId);

    Result<ActivityResponse> getDetail(Long id);

    Result<java.util.List<ActivityResponse>> listByCreator(Long creatorId);

    Result<PageResponse<ActivityResponse>> listPublic(ActivityQuery query);

    Result<PageResponse<ActivityResponse>> listPendingAudit(int pageNum, int pageSize);

    Result<Void> approve(Long id);

    Result<Void> reject(Long id, String reason);

    Result<Void> forceWithdraw(Long id);

    Result<java.util.List<ActivityResponse>> listAllForAdmin();

    Result<Void> adminDelete(Long id);
}
