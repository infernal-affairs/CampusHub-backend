package com.wjd.service.impl;

import com.wjd.service.ActivitySlotService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

/**
 * Redis 预扣库存实现。
 * <p>
 * 核心机制：
 * <ul>
 *   <li>懒初始化：若 key 不存在，用 {@code SETNX} 以 {@code max - current} 作为初值；
 *       避免 Redis 重启后状态丢失时继续扣减导致负值</li>
 *   <li>原子扣减：使用 {@code DECR}；若结果 &lt; 0 立即 {@code INCR} 补偿</li>
 *   <li>降级策略：Redis 抛异常时返回 {@link AcquireResult#UNAVAILABLE}，
 *       由调用方降级到仅依赖 MySQL 乐观锁（保证可用性优先于性能）</li>
 * </ul>
 */
@Service
public class ActivitySlotServiceImpl implements ActivitySlotService {

    private static final Logger log = LoggerFactory.getLogger(ActivitySlotServiceImpl.class);

    /** Redis key 前缀 */
    private static final String SLOT_KEY_PREFIX = "activity:slots:";

    /** TTL 24 小时；活动一般短于此，过期后若仍需使用会被懒初始化重建 */
    private static final long SLOT_TTL_SECONDS = 24 * 3600L;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Override
    public AcquireResult tryAcquireSlot(Long activityId, int initialRemaining) {
        if (activityId == null) {
            return AcquireResult.NO_SLOT;
        }
        // 若数据库侧已经没有剩余名额，直接拒绝（避免 Redis 侧被误初始化为非正值）
        if (initialRemaining <= 0) {
            return AcquireResult.NO_SLOT;
        }

        String key = SLOT_KEY_PREFIX + activityId;
        try {
            // Step 1. 懒初始化：SETNX 只在 key 不存在时设置，避免覆盖已有状态
            redisTemplate.opsForValue()
                    .setIfAbsent(key, initialRemaining, SLOT_TTL_SECONDS, TimeUnit.SECONDS);

            // Step 2. 原子扣减（单条 DECR 命令保证原子性）
            Long remaining = redisTemplate.opsForValue().decrement(key);
            if (remaining == null) {
                log.warn("Redis DECR returned null for activity {}, fallback to v1", activityId);
                return AcquireResult.UNAVAILABLE;
            }

            // Step 3. 若扣成负数说明已无库存，立即补偿后拒绝
            if (remaining < 0) {
                redisTemplate.opsForValue().increment(key);
                return AcquireResult.NO_SLOT;
            }

            return AcquireResult.SUCCESS;
        } catch (Exception e) {
            log.error("Redis error on tryAcquireSlot(activityId={}): {}", activityId, e.getMessage());
            return AcquireResult.UNAVAILABLE;
        }
    }

    @Override
    public void releaseSlot(Long activityId) {
        if (activityId == null) {
            return;
        }
        String key = SLOT_KEY_PREFIX + activityId;
        try {
            // 仅在 key 存在时 INCR；若不存在则不创建（避免"凭空生出名额"）
            // 若 key 已过期，下一次 tryAcquireSlot 时会通过懒初始化从 DB 读取正确值
            if (Boolean.TRUE.equals(redisTemplate.hasKey(key))) {
                redisTemplate.opsForValue().increment(key);
            }
        } catch (Exception e) {
            log.error("Redis error on releaseSlot(activityId={}): {}", activityId, e.getMessage());
            // 释放失败不抛异常——最坏情况是下次 tryAcquireSlot 可能过早拒绝，
            // 但 MySQL 乐观锁层仍然能保证正确性
        }
    }

    @Override
    public Long getRemainingSlots(Long activityId) {
        if (activityId == null) {
            return null;
        }
        try {
            Object value = redisTemplate.opsForValue().get(SLOT_KEY_PREFIX + activityId);
            if (value == null) {
                return null;
            }
            if (value instanceof Number) {
                return ((Number) value).longValue();
            }
            return Long.valueOf(value.toString());
        } catch (Exception e) {
            log.debug("Redis error on getRemainingSlots(activityId={}): {}", activityId, e.getMessage());
            return null;
        }
    }

    @Override
    public void clearSlot(Long activityId) {
        if (activityId == null) {
            return;
        }
        try {
            redisTemplate.delete(SLOT_KEY_PREFIX + activityId);
        } catch (Exception e) {
            log.error("Redis error on clearSlot(activityId={}): {}", activityId, e.getMessage());
        }
    }
}
