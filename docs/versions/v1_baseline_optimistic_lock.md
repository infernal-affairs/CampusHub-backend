# CampusHub 并发控制 · v1 基线版本（乐观锁 + 版本号 CAS）

> **版本**：v1 · 乐观锁单层防御
> **存档时间**：2026-04-17
> **存档目的**：作为 v1→v2 技术演进的起点，为后续 Redisson 分布式锁升级提供对照基线
> **对应 git commit**：（见存档后的 commit 记录）

---

## 一、业务场景

### 1.1 为什么活动审核场景需要并发控制

CampusHub 的活动报名流程采用 **两段式审核机制**：

```
用户报名 → status = PENDING_REVIEW（不占名额）
        ↓
组织者审核 → status = REGISTERED（占名额，current_participants + 1）
```

**超卖风险点在"组织者审核通过"这一步**：

- 组织者在后台可能**快速连点审核按钮**（每秒多次）
- 多个管理员/协办者可能**并发操作同一个活动**
- 若无并发控制，两个线程同时读到 `current_participants = 9, max = 10`，都判断"还有名额"，各自 +1 后变成 11 → **超卖**

### 1.2 v1 阶段的技术选型考量

**没有一开始就上分布式锁的原因**：

1. 审核是**组织者手动操作**，并发压力本身不高
2. 分布式锁引入了 **Redis 依赖 + 锁续约 + 锁释放失败** 等复杂度
3. 项目数据库单节点部署，**基于数据库本身的乐观锁已经够用**
4. **YAGNI 原则**：能用简单方案解决的不上重型工具

所以 v1 选择了 **乐观锁 + 版本号 CAS + 失败重试** 方案。

---

## 二、核心代码实现

### 2.1 approveRegistration 方法（`RegistrationServiceImpl.java`）

```java
@Override
@Transactional
public Result<Void> approveRegistration(Long registrationId, Long organizerId) {
    ActivityRegistration reg = registrationMapper.findById(registrationId);
    if (reg == null) {
        return Result.error("报名记录不存在");
    }
    if (!"PENDING_REVIEW".equals(reg.getStatus())) {
        return Result.error("该报名不在待审核状态");
    }
    Activity activity = activityMapper.findById(reg.getActivityId());
    if (activity == null || !activity.getCreatorId().equals(organizerId)) {
        return Result.error("无权操作");
    }

    // ========== 核心：乐观锁 + 版本号 CAS + 失败重试 ==========
    if (activity.getMaxParticipants() > 0) {
        boolean incremented = false;
        for (int retry = 0; retry < 3; retry++) {
            Activity fresh = activityMapper.findById(reg.getActivityId());
            if (fresh.getCurrentParticipants() >= fresh.getMaxParticipants()) {
                return Result.error("报名名额已满，无法通过更多报名");
            }
            // CAS 更新：只有 version 匹配才更新成功
            int rows = activityMapper.incrementParticipantsWithVersion(
                fresh.getId(), fresh.getVersion());
            if (rows > 0) {
                incremented = true;
                break;
            }
            // rows == 0 表示 version 已被其他线程修改，重试
        }
        if (!incremented) {
            return Result.error("操作冲突，请稍后重试");
        }
    } else {
        activityMapper.incrementParticipants(reg.getActivityId());
    }
    // ========================================================

    registrationMapper.updateStatus(registrationId, "REGISTERED");
    redisService.delete(BADGE_CACHE_PREFIX + organizerId);

    notificationService.send(reg.getUserId(), "报名审核通过",
            "恭喜！您报名的活动【" + activity.getTitle() + "】已通过审核，请按时参加。",
            "REGISTRATION_APPROVED", reg.getActivityId());

    return Result.success();
}
```

### 2.2 对应的 SQL（`ActivityMapper`）

```xml
<update id="incrementParticipantsWithVersion">
    UPDATE activity
    SET current_participants = current_participants + 1,
        version = version + 1
    WHERE id = #{id}
      AND version = #{version}
      AND current_participants &lt; max_participants
</update>
```

**关键点**：
- `WHERE version = #{version}`：CAS 原子比较，只有读到的 version 还没变才能更新
- `current_participants < max_participants`：SQL 层面兜底检查，防止任何漏网之鱼
- 返回的 `affected rows` 为 0 时，说明有并发冲突，外层会重试

---

## 三、v1 版本的已知缺陷（升级 v2 的动机）

### 3.1 高并发下的"活锁"问题

3 次重试都失败 → 返回"操作冲突，请稍后重试"。极端并发场景下：

- N 个线程同时来，只有 1 个能成功 CAS
- 其他 N-1 个都要重试
- 第二轮又只有 1 个能成功
- 后面的线程重试 3 次都可能全部失败
- **用户侧表现：频繁出现"操作冲突"错误，体验差**

### 3.2 数据库压力集中

每次重试都是一次数据库 UPDATE：

- 10 个并发 → 可能产生 30 次数据库 UPDATE（每人最多 3 次重试）
- 数据库连接池占用升高
- 高负载下数据库成为瓶颈

### 3.3 无法快速拒绝"注定失败"的请求

即使 `current_participants` 已经等于 `max_participants`，请求仍然要：

1. 访问数据库读取最新值
2. 判断"名额已满"
3. 返回错误

**每次判断都走数据库**，浪费资源。

---

## 四、v2 升级方向（Redisson 分布式锁 + Redis 预扣库存 + 乐观锁三层防御）

### 4.1 架构

```
请求 → [L1] Redisson 分布式锁（粗粒度串行化）
        ↓
      [L2] Redis 预扣库存 DECR（快速拒绝已满请求）
        ↓
      [L3] 数据库乐观锁（保底防止 Redis 失效导致的超卖）
        ↓
      成功返回 / 任何一层失败立即回滚
```

### 4.2 每层的职责

| 层级 | 工具 | 作用 |
|---|---|---|
| L1 | Redisson RLock | **串行化**同活动的审核操作，避免大量冲突 |
| L2 | Redis DECR | **快速失败**，名额已满直接在缓存层拒绝，零数据库压力 |
| L3 | MySQL CAS | **保底防御**，即使 Redis 数据异常也能防超卖 |

### 4.3 预期性能提升

- **QPS 提升**：Redis 扛住大部分流量，数据库压力下降
- **错误率下降**：预扣库存使"必然失败"的请求快速返回
- **响应时间下降**：不再有数据库重试的累加延迟

---

## 五、v1 压测数据（待填充）

### 5.1 测试配置

- **压测工具**：Apifox 性能测试
- **虚拟用户数 (VU)**：50
- **测试活动**：id=9999，max_participants=10
- **待审核报名**：50 条 PENDING_REVIEW 记录
- **测试时长**：30 秒 / 循环 50 次

### 5.2 测试结果

| 指标 | 实测值 |
|---|---|
| 平均响应时间 | `___` ms |
| QPS (Throughput) | `___` req/s |
| 错误率 | `___` % |
| 压测后 `current_participants` | `___`（期望 = 10） |
| 审核通过数（status=REGISTERED） | `___`（期望 = 10） |
| "操作冲突请稍后重试" 出现次数 | `___` |

### 5.3 是否发生超卖

- [ ] 是
- [ ] 否

### 5.4 观察到的现象

> 压测时填写，例如：
> - 响应时间随并发数上升明显
> - 数据库连接池占用率达到 ___%
> - 大量请求返回"操作冲突，请稍后重试"
> - ...

---

## 六、面试叙事素材（v1 部分）

**当面试官问"你的乐观锁方案是怎么实现的"**，你可以这样答：

> "我给 activity 表加了 version 字段，审核接口里先读当前 version 和 current_participants，然后带着这个 version 做 CAS 更新——SQL 是 `UPDATE ... WHERE id = ? AND version = ?`，返回 affected rows 为 0 就说明别人抢先改了，我会重试 3 次。
> 
> **为什么选乐观锁不选悲观锁**——因为活动审核是组织者人工点按钮，并发不算高，悲观锁（SELECT FOR UPDATE）会锁行甚至锁 gap，在并发上来时数据库连接池会被拖住。**乐观锁是无阻塞的，冲突概率低的场景下效率更高**。"

**当面试官问"那为什么后来又升级到 v2 加了分布式锁"**（引出 v2）：

> "v1 上线后我做了压测，发现两个问题：一是**高并发下'操作冲突'错误率偏高**，用户体验不好；二是**每个请求都要打数据库**，即使名额已经满了也要查一次 MySQL 判断，浪费。所以 v2 里我在前面加了 **Redisson 分布式锁 + Redis 预扣库存**，让大部分请求在 Redis 层就决策完，数据库乐观锁作为最后兜底。"

---

## 七、回滚指南

如果 v2 出问题需要回到 v1，只需：

1. `git checkout <v1 commit hash>` 回滚代码
2. 删除 Redis 中的 `activity:slots:*` 预扣库存 key（可选，不删也不影响 v1 运行）
3. 重启应用

**v1 的代码自包含，不依赖 Redisson**——回滚非常干净。
