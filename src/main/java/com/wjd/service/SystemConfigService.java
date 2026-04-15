package com.wjd.service;

import com.wjd.common.Result;
import com.wjd.entity.SystemConfig;

import java.util.List;

public interface SystemConfigService {

    Result<List<SystemConfig>> listAll();

    Result<String> getValue(String key);

    Result<Void> upsert(String key, String value, String description);

    Result<Void> delete(String key);

    /** 获取配置值，不存在则返回默认值 */
    String getOrDefault(String key, String defaultValue);

    /** 获取int配置值 */
    int getIntOrDefault(String key, int defaultValue);
}
