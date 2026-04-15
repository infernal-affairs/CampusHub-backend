CREATE TABLE IF NOT EXISTS message (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    sender_id BIGINT NOT NULL,
    receiver_id BIGINT NOT NULL,
    content TEXT NOT NULL,
    is_read TINYINT DEFAULT 0,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (sender_id) REFERENCES user_account(id),
    FOREIGN KEY (receiver_id) REFERENCES user_account(id)
);

CREATE INDEX idx_msg_sender_receiver ON message(sender_id, receiver_id, created_at);
CREATE INDEX idx_msg_receiver_read ON message(receiver_id, is_read);
