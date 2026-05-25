SET FOREIGN_KEY_CHECKS = 0;

DELETE FROM activity_question WHERE activity_id BETWEEN 20001 AND 20012;
DELETE FROM activity WHERE id BETWEEN 20001 AND 20012;

INSERT INTO activity
(id, title, description, category_id, location, start_time, end_time, registration_start, registration_end, max_participants, current_participants, status, reject_reason, poster_url, version, creator_id, created_at, updated_at, deleted)
VALUES
(20001, '答辩演示-校园读书分享会草稿', '用于演示组织者创建活动后保存草稿的状态，活动信息尚未提交管理员审核。', 7, '图书馆二楼阅读区', DATE_ADD(NOW(), INTERVAL 9 DAY), DATE_ADD(NOW(), INTERVAL 9 DAY) + INTERVAL 2 HOUR, DATE_ADD(NOW(), INTERVAL 1 DAY), DATE_ADD(NOW(), INTERVAL 8 DAY), 80, 0, 'DRAFT', NULL, '/api/files/demo-activity-20001.svg', 0, 2, NOW(), NOW(), 0),
(20002, '答辩演示-创新创业讲座待审核', '用于演示组织者提交活动后等待管理员审核的状态，管理员可在审核台进行通过或驳回。', 1, '大学生活动中心报告厅', DATE_ADD(NOW(), INTERVAL 8 DAY), DATE_ADD(NOW(), INTERVAL 8 DAY) + INTERVAL 2 HOUR, DATE_ADD(NOW(), INTERVAL 1 DAY), DATE_ADD(NOW(), INTERVAL 7 DAY), 150, 0, 'PENDING_AUDIT', NULL, '/api/files/demo-activity-20002.svg', 0, 2, NOW(), NOW(), 0),
(20003, '答辩演示-人工智能实践工作坊', '用于演示审核通过且正在报名的活动，学生可在活动广场查看详情并完成报名。', 1, '计算机学院实验室A301', DATE_ADD(NOW(), INTERVAL 6 DAY), DATE_ADD(NOW(), INTERVAL 6 DAY) + INTERVAL 3 HOUR, DATE_SUB(NOW(), INTERVAL 1 DAY), DATE_ADD(NOW(), INTERVAL 5 DAY), 60, 18, 'APPROVED', NULL, '/api/files/demo-activity-20003.svg', 0, 2, NOW(), NOW(), 0),
(20004, '答辩演示-校园摄影体验课', '用于演示另一个正在报名的活动，便于展示分类筛选、活动详情和剩余名额。', 7, '艺术楼摄影教室', DATE_ADD(NOW(), INTERVAL 5 DAY), DATE_ADD(NOW(), INTERVAL 5 DAY) + INTERVAL 2 HOUR, DATE_SUB(NOW(), INTERVAL 2 DAY), DATE_ADD(NOW(), INTERVAL 4 DAY), 40, 12, 'APPROVED', NULL, '/api/files/demo-activity-20004.svg', 0, 7, NOW(), NOW(), 0),
(20005, '答辩演示-志愿服务报名已截止', '用于演示报名截止但活动尚未开始的状态，学生不能继续报名但可查看活动信息。', 3, '青年志愿者服务站', DATE_ADD(NOW(), INTERVAL 1 DAY), DATE_ADD(NOW(), INTERVAL 1 DAY) + INTERVAL 6 HOUR, DATE_SUB(NOW(), INTERVAL 5 DAY), DATE_SUB(NOW(), INTERVAL 2 HOUR), 30, 30, 'REGISTRATION_CLOSED', NULL, '/api/files/demo-activity-20005.svg', 1, 7, NOW(), NOW(), 0),
(20006, '答辩演示-校园篮球友谊赛进行中', '用于演示活动已经开始后的状态，组织者可进行现场签到核销。', 4, '东区篮球场', DATE_SUB(NOW(), INTERVAL 1 HOUR), DATE_ADD(NOW(), INTERVAL 3 HOUR), DATE_SUB(NOW(), INTERVAL 7 DAY), DATE_SUB(NOW(), INTERVAL 1 DAY), 100, 76, 'IN_PROGRESS', NULL, '/api/files/demo-activity-20006.svg', 2, 2, NOW(), NOW(), 0),
(20007, '答辩演示-就业经验交流会进行中', '用于演示第二个进行中活动，便于展示组织者端的签到管理和活动状态筛选。', 6, '就业指导中心会议室', DATE_SUB(NOW(), INTERVAL 30 MINUTE), DATE_ADD(NOW(), INTERVAL 2 HOUR), DATE_SUB(NOW(), INTERVAL 6 DAY), DATE_SUB(NOW(), INTERVAL 8 HOUR), 90, 54, 'IN_PROGRESS', NULL, '/api/files/demo-activity-20007.svg', 1, 7, NOW(), NOW(), 0),
(20008, '答辩演示-学科竞赛宣讲会已结束', '用于演示活动结束后的状态，已签到学生可提交评价，组织者可查看参与情况。', 2, '综合楼B201', DATE_SUB(NOW(), INTERVAL 2 DAY), DATE_SUB(NOW(), INTERVAL 2 DAY) + INTERVAL 2 HOUR, DATE_SUB(NOW(), INTERVAL 10 DAY), DATE_SUB(NOW(), INTERVAL 3 DAY), 120, 88, 'FINISHED', NULL, '/api/files/demo-activity-20008.svg', 3, 2, NOW(), NOW(), 0),
(20009, '答辩演示-社团开放日已结束', '用于演示另一个已结束活动，便于展示活动评价和历史活动列表。', 5, '社团活动广场', DATE_SUB(NOW(), INTERVAL 3 DAY), DATE_SUB(NOW(), INTERVAL 3 DAY) + INTERVAL 4 HOUR, DATE_SUB(NOW(), INTERVAL 12 DAY), DATE_SUB(NOW(), INTERVAL 4 DAY), 200, 156, 'FINISHED', NULL, '/api/files/demo-activity-20009.svg', 2, 7, NOW(), NOW(), 0),
(20010, '答辩演示-校园文化节已归档', '用于演示活动归档状态，体现活动生命周期从创建到归档的完整闭环。', 7, '中心广场', DATE_SUB(NOW(), INTERVAL 20 DAY), DATE_SUB(NOW(), INTERVAL 20 DAY) + INTERVAL 5 HOUR, DATE_SUB(NOW(), INTERVAL 30 DAY), DATE_SUB(NOW(), INTERVAL 22 DAY), 300, 268, 'ARCHIVED', NULL, '/api/files/demo-activity-20010.svg', 4, 2, NOW(), NOW(), 0),
(20011, '答辩演示-校外实践活动已驳回', '用于演示管理员审核驳回后的状态，组织者可查看驳回原因并修改后重新提交。', 3, '校外实践基地', DATE_ADD(NOW(), INTERVAL 10 DAY), DATE_ADD(NOW(), INTERVAL 10 DAY) + INTERVAL 8 HOUR, DATE_ADD(NOW(), INTERVAL 1 DAY), DATE_ADD(NOW(), INTERVAL 9 DAY), 45, 0, 'REJECTED', '活动安全预案不够完整，请补充出行安排、带队教师和应急联系人信息。', '/api/files/demo-activity-20011.svg', 0, 7, NOW(), NOW(), 0),
(20012, '答辩演示-心理健康主题沙龙', '用于演示已通过审核、名额较少的热门活动，适合展示报名人数和容量限制。', 8, '心理健康教育中心', DATE_ADD(NOW(), INTERVAL 7 DAY), DATE_ADD(NOW(), INTERVAL 7 DAY) + INTERVAL 2 HOUR, DATE_SUB(NOW(), INTERVAL 1 DAY), DATE_ADD(NOW(), INTERVAL 6 DAY), 35, 29, 'APPROVED', NULL, '/api/files/demo-activity-20012.svg', 1, 2, NOW(), NOW(), 0);

INSERT INTO activity_question
(id, activity_id, question_text, sort_order, required, created_at)
VALUES
(30001, 20003, '请简要说明你是否有编程或人工智能相关基础。', 0, 1, NOW()),
(30002, 20003, '你希望在本次工作坊中重点了解哪类实践内容？', 1, 0, NOW()),
(30003, 20004, '请说明你是否会自带相机或手机拍摄设备。', 0, 1, NOW()),
(30004, 20005, '请填写你可参加志愿服务的具体时间段。', 0, 1, NOW()),
(30005, 20006, '请填写你的篮球基础或常打位置。', 0, 0, NOW()),
(30006, 20007, '请填写你关注的就业方向或目标岗位。', 0, 1, NOW()),
(30007, 20008, '请填写你目前感兴趣的竞赛类别。', 0, 0, NOW()),
(30008, 20009, '请填写你感兴趣的社团类型。', 0, 0, NOW()),
(30009, 20012, '请填写你希望沙龙重点讨论的心理健康话题。', 0, 1, NOW());

SET FOREIGN_KEY_CHECKS = 1;
