package com.wjd.service;

import com.wjd.common.Result;

import java.util.Map;

public interface StatsService {

    Result<Map<String, Object>> adminDashboard();

    Result<Map<String, Object>> organizerDashboard(Long creatorId);

    Result<Map<String, Object>> activityStats(Long activityId);
}
