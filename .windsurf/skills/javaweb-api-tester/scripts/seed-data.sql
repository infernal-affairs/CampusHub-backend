-- CampusHub Test Seed Data (auto-executed by run-tests.ps1)
-- Admin: username=admin, password=Admin123
-- Student: username=test_student_auto, password=TestPass123

-- Admin account (BCrypt hash of "Admin123")
INSERT INTO user_account (username, password, email, real_name, nickname, status)
VALUES ('admin', '$2a$10$0FZq/HjBFqP8wtDcsmm0TecDvtag8VYCIzWyZnO8Nj6UAlgoBdHGy', 'admin@campushub.test', 'Admin', 'Admin', 1)
ON DUPLICATE KEY UPDATE password=VALUES(password), status=1;

SET @admin_id = (SELECT id FROM user_account WHERE username='admin');
INSERT INTO user_role (user_id, role_id) VALUES (@admin_id, 3)
ON DUPLICATE KEY UPDATE user_id=user_id;
INSERT INTO admin_info (user_id, staff_no) VALUES (@admin_id, 'ADMIN001')
ON DUPLICATE KEY UPDATE user_id=user_id;

-- Student account (BCrypt hash of "TestPass123")
-- Email uses _auto suffix to avoid collision with existing student01/organizer01 accounts
INSERT INTO user_account (username, password, email, real_name, nickname, status)
VALUES ('test_student_auto', '$2a$10$j.JjZeE111rdE.9TlQ/gnehHGELX4W4eujRMGkDf.EyIqkQc.u7qW', 'student_auto@campushub.test', 'TestStudent', 'TestStudent', 1)
ON DUPLICATE KEY UPDATE password=VALUES(password), status=1;

SET @stu_id = (SELECT id FROM user_account WHERE username='test_student_auto');
INSERT INTO user_role (user_id, role_id) VALUES (@stu_id, 1)
ON DUPLICATE KEY UPDATE user_id=user_id;
INSERT INTO student_info (user_id, student_no, class_name, enrollment_year) VALUES (@stu_id, '2024019999', 'CS2401', 2024)
ON DUPLICATE KEY UPDATE user_id=user_id;

-- Organizer account (BCrypt hash of "TestPass123")
INSERT INTO user_account (username, password, email, real_name, nickname, status)
VALUES ('test_organizer_auto', '$2a$10$j.JjZeE111rdE.9TlQ/gnehHGELX4W4eujRMGkDf.EyIqkQc.u7qW', 'organizer_auto@campushub.test', 'TestOrganizer', 'TestOrganizer', 1)
ON DUPLICATE KEY UPDATE password=VALUES(password), status=1;

SET @org_id = (SELECT id FROM user_account WHERE username='test_organizer_auto');
INSERT INTO user_role (user_id, role_id) VALUES (@org_id, 2)
ON DUPLICATE KEY UPDATE user_id=user_id;
INSERT INTO organizer_info (user_id, staff_no, department) VALUES (@org_id, 'ORG_AUTO_001', 'TestDept')
ON DUPLICATE KEY UPDATE user_id=user_id;
