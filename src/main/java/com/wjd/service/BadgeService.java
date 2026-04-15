package com.wjd.service;

import com.wjd.common.Result;

import java.util.List;
import java.util.Map;

public interface BadgeService {

    Result<Map<String, Object>> getBadges(Long userId, List<String> roles);
}
