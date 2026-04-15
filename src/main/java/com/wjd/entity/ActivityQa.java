package com.wjd.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ActivityQa {
    private Long id;
    private Long activityId;
    private Long userId;
    private Long parentId;       // null=问题, 非null=回答(指向问题id)
    private String content;
    private LocalDateTime createdAt;

    // 非DB字段，查询时填充
    private String nickname;
    private String avatar;
    private Integer replyCount;  // 仅问题有
}
