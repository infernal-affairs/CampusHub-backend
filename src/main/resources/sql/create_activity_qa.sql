-- ==================== 活动问答表 ====================
CREATE TABLE IF NOT EXISTS activity_qa (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    activity_id BIGINT NOT NULL COMMENT '活动ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    parent_id BIGINT COMMENT '父级ID(null=问题, 非null=回答)',
    content TEXT NOT NULL COMMENT '内容',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    KEY idx_activity (activity_id),
    KEY idx_parent (parent_id),
    KEY idx_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='活动问答表';
