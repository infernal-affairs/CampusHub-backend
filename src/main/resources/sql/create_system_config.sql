-- ==================== 系统配置表 ====================
CREATE TABLE IF NOT EXISTS system_config (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    config_key VARCHAR(100) NOT NULL COMMENT '配置键',
    config_value VARCHAR(500) COMMENT '配置值',
    description VARCHAR(200) COMMENT '配置说明',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_config_key (config_key)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统配置表';

-- 初始化默认配置
INSERT INTO system_config (config_key, config_value, description) VALUES
('checkin_code_valid_minutes', '20', '签到码有效时长（活动开始后N分钟内有效）'),
('email_code_expire_seconds', '300', '邮箱验证码过期时间（秒）'),
('max_login_fail_count', '5', '最大连续登录失败次数（超过后锁定）'),
('login_lock_minutes', '30', '登录锁定时长（分钟）'),
('max_image_size_mb', '10', '图片上传最大大小（MB）'),
('max_video_size_mb', '50', '视频上传最大大小（MB）')
ON DUPLICATE KEY UPDATE config_value = VALUES(config_value);
