package com.wjd.service;

import com.wjd.common.Result;

import java.util.Map;

public interface HomeService {

    Result<Map<String, Object>> getHomeData(Long userId, java.util.List<String> roles);
}
