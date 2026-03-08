package com.wjd.service;

import com.wjd.common.Result;
import com.wjd.dto.FeedbackRequest;
import com.wjd.entity.ActivityFeedback;

import java.util.List;
import java.util.Map;

public interface FeedbackService {

    Result<ActivityFeedback> submit(Long activityId, Long userId, FeedbackRequest request);

    Result<List<ActivityFeedback>> listByActivity(Long activityId);

    Result<Map<String, Object>> getStats(Long activityId);
}
