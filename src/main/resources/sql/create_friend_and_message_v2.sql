-- ==================== 好友申请表 ====================
CREATE TABLE IF NOT EXISTS friend_request (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    from_user_id BIGINT NOT NULL,
    to_user_id BIGINT NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING' COMMENT 'PENDING/ACCEPTED/REJECTED',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (from_user_id) REFERENCES user_account(id),
    FOREIGN KEY (to_user_id) REFERENCES user_account(id),
    INDEX idx_fr_to_status (to_user_id, status),
    INDEX idx_fr_from (from_user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='好友申请表';

-- ==================== 好友关系表（双向存储） ====================
CREATE TABLE IF NOT EXISTS friendship (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    friend_id BIGINT NOT NULL,
    remark VARCHAR(50) DEFAULT NULL COMMENT '好友备注（仅user_id可见）',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES user_account(id),
    FOREIGN KEY (friend_id) REFERENCES user_account(id),
    UNIQUE KEY uk_user_friend (user_id, friend_id),
    INDEX idx_fs_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='好友关系表';

-- ==================== 改造 message 表 ====================
ALTER TABLE message ADD COLUMN content_type VARCHAR(20) NOT NULL DEFAULT 'TEXT' COMMENT 'TEXT/IMAGE/VIDEO/SYSTEM_UNFRIEND' AFTER content;
ALTER TABLE message ADD COLUMN conversation_type VARCHAR(10) NOT NULL DEFAULT 'FRIEND' COMMENT 'FRIEND/TEMP' AFTER content_type;
ALTER TABLE message ADD COLUMN related_activity_id BIGINT DEFAULT NULL COMMENT '临时对话关联活动ID' AFTER conversation_type;
ALTER TABLE message ADD COLUMN deleted_by_sender TINYINT DEFAULT 0 COMMENT '发送方逻辑删除' AFTER is_read;
ALTER TABLE message ADD COLUMN deleted_by_receiver TINYINT DEFAULT 0 COMMENT '接收方逻辑删除' AFTER deleted_by_sender;

CREATE INDEX idx_msg_conv_type ON message(conversation_type, related_activity_id);
