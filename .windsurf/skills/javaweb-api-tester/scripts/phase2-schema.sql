-- Phase 2: Activity Category + Activity tables

-- Activity Category
CREATE TABLE IF NOT EXISTS activity_category (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL UNIQUE,
    icon VARCHAR(50) DEFAULT NULL,
    color VARCHAR(20) DEFAULT NULL,
    sort_order INT DEFAULT 0,
    enabled TINYINT DEFAULT 1,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Pre-seed categories
INSERT IGNORE INTO activity_category (name, icon, color, sort_order, enabled) VALUES
('Academic Lecture', 'book-open', '#3B82F6', 1, 1),
('Competition', 'trophy', '#F59E0B', 2, 1),
('Volunteer', 'heart', '#EF4444', 3, 1),
('Sports', 'dumbbell', '#10B981', 4, 1),
('Club', 'users', '#8B5CF6', 5, 1),
('Career', 'briefcase', '#6366F1', 6, 1),
('Culture', 'palette', '#EC4899', 7, 1),
('Other', 'grid', '#6B7280', 8, 1);

-- Activity
CREATE TABLE IF NOT EXISTS activity (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(100) NOT NULL,
    description TEXT,
    category_id INT,
    location VARCHAR(200),
    start_time DATETIME NOT NULL,
    end_time DATETIME NOT NULL,
    registration_start DATETIME,
    registration_end DATETIME,
    max_participants INT DEFAULT 0,
    current_participants INT DEFAULT 0,
    status VARCHAR(20) NOT NULL DEFAULT 'DRAFT',
    reject_reason VARCHAR(500),
    poster_url VARCHAR(255),
    version INT DEFAULT 0,
    creator_id BIGINT NOT NULL,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0,
    FOREIGN KEY (category_id) REFERENCES activity_category(id),
    FOREIGN KEY (creator_id) REFERENCES user_account(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
