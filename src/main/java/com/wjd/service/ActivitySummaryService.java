package com.wjd.service;

import com.wjd.common.Result;
import com.wjd.dto.ActivitySummaryRequest;
import com.wjd.entity.ActivitySummary;

public interface ActivitySummaryService {

    Result<ActivitySummary> submit(Long activityId, Long creatorId, ActivitySummaryRequest request);

    Result<ActivitySummary> getByActivity(Long activityId);
}
