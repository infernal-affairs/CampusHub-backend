package com.wjd.service;

/**
 * v2 活动名额（slot）预扣库存服务 - Redis 层。
 * <p>
 * 职责：在进入 MySQL 之前，用 Redis 的原子 DECR 快速判断名额是否用完。
 * 配合 {@code RegistrationServiceImpl#approveRegistration} 构成三层防御体系中的第二层：
 * <ol>
 *   <li>Redisson 分布式锁（同活动审核串行化）</li>
 *   <li><b>本服务 - Redis 预扣库存（内存层快速失败）</b></li>
 *   <li>MySQL 乐观锁（最终兜底）</li>
 * </ol>
 * 当 Redis 不可用时返回 {@link AcquireResult#UNAVAILABLE}，
 * 调用方应降级到 v1 行为（只依赖 MySQL 乐观锁），保证可用性。
 */
public interface ActivitySlotService {

    enum AcquireResult {
        /** 成功扣减，获取到一个名额 */
        SUCCESS,
        /** 名额已满（Redis 说没库存了） */
        NO_SLOT,
        /** Redis 不可用，调用方应降级到 v1 仅依赖 MySQL 乐观锁 */
        UNAVAILABLE
    }

    /**
     * 尝试扣减一个名额（原子 DECR + 懒初始化）。
     *
     * @param activityId       活动 ID
     * @param initialRemaining 若 Redis key 不存在，用此值初始化；<br>
     *                         通常是 {@code max_participants - current_participants}
     * @return 结果见 {@link AcquireResult}
     */
    AcquireResult tryAcquireSlot(Long activityId, int initialRemaining);

    /**
     * 释放一个名额（INCR）。
     * <p>用于：
     * <ul>
     *   <li>MySQL 侧更新失败时的补偿</li>
     *   <li>用户已通过审核后取消报名</li>
     *   <li>事务回滚补偿</li>
     * </ul>
     */
    void releaseSlot(Long activityId);

    /**
     * 获取当前剩余名额，用于监控 / 调试。
     * @return null 表示 Redis key 不存在或 Redis 不可用
     */
    Long getRemainingSlots(Long activityId);

    /**
     * 清空活动的库存计数器（活动删除 / 结束时调用）。
     */
    void clearSlot(Long activityId);
}
