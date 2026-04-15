package com.wjd.service.impl;

import com.wjd.common.Result;
import com.wjd.entity.SystemConfig;
import com.wjd.mapper.SystemConfigMapper;
import com.wjd.service.RedisService;
import com.wjd.service.SystemConfigService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SystemConfigServiceImpl implements SystemConfigService {

    private static final String CACHE_PREFIX = "sys:config:";
    private static final long CACHE_TTL = 300; // 5分钟缓存

    @Autowired
    private SystemConfigMapper configMapper;

    @Autowired
    private RedisService redisService;

    @Override
    public Result<List<SystemConfig>> listAll() {
        return Result.success(configMapper.findAll());
    }

    @Override
    public Result<String> getValue(String key) {
        SystemConfig config = configMapper.findByKey(key);
        if (config == null) return Result.error("配置项不存在: " + key);
        return Result.success(config.getConfigValue());
    }

    @Override
    public Result<Void> upsert(String key, String value, String description) {
        if (key == null || key.trim().isEmpty()) return Result.error("配置键不能为空");
        SystemConfig existing = configMapper.findByKey(key);
        if (existing != null) {
            existing.setConfigValue(value);
            existing.setDescription(description);
            configMapper.updateByKey(existing);
        } else {
            SystemConfig config = new SystemConfig();
            config.setConfigKey(key.trim());
            config.setConfigValue(value);
            config.setDescription(description);
            configMapper.insert(config);
        }
        redisService.delete(CACHE_PREFIX + key);
        return Result.success();
    }

    @Override
    public Result<Void> delete(String key) {
        configMapper.deleteByKey(key);
        redisService.delete(CACHE_PREFIX + key);
        return Result.success();
    }

    @Override
    public String getOrDefault(String key, String defaultValue) {
        String cacheKey = CACHE_PREFIX + key;
        Object cached = redisService.get(cacheKey);
        if (cached instanceof String) return (String) cached;

        SystemConfig config = configMapper.findByKey(key);
        if (config != null && config.getConfigValue() != null) {
            redisService.set(cacheKey, config.getConfigValue(), CACHE_TTL);
            return config.getConfigValue();
        }
        return defaultValue;
    }

    @Override
    public int getIntOrDefault(String key, int defaultValue) {
        String val = getOrDefault(key, null);
        if (val == null) return defaultValue;
        try {
            return Integer.parseInt(val);
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }
}
