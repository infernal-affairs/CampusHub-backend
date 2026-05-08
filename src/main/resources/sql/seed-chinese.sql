-- 清理旧的英文测试数据
DELETE FROM activity_feedback;
DELETE FROM activity_checkin;
DELETE FROM activity_registration;
DELETE FROM activity;
DELETE FROM notification;

-- 重置自增ID
ALTER TABLE activity AUTO_INCREMENT = 1;
ALTER TABLE activity_registration AUTO_INCREMENT = 1;
ALTER TABLE activity_checkin AUTO_INCREMENT = 1;
ALTER TABLE activity_feedback AUTO_INCREMENT = 1;
ALTER TABLE notification AUTO_INCREMENT = 1;

-- ==================== 插入中文示例活动 ====================
-- 使用 creator_id=2 (john/强尼, 组织者) 和 creator_id=7 (organizer01/王老师)

INSERT INTO activity (title, description, category_id, location, start_time, end_time, registration_start, registration_end, max_participants, current_participants, status, creator_id) VALUES
('人工智能前沿技术讲座', '本次讲座将邀请知名AI专家，深入讲解大语言模型的最新发展、多模态技术的突破以及AI在校园中的实际应用。适合所有对人工智能感兴趣的同学参加。', 1, '图书馆学术报告厅', '2026-04-10 14:00:00', '2026-04-10 16:30:00', '2026-03-20 00:00:00', '2026-04-09 23:59:59', 200, 3, 'APPROVED', 2),

('校园马拉松挑战赛', '一年一度的校园迷你马拉松活动，设置5公里和10公里两个赛程。完赛即可获得精美奖牌和纪念T恤，前三名另有丰厚奖品。', 4, '校园环形跑道（起点：体育馆前广场）', '2026-04-15 07:30:00', '2026-04-15 11:00:00', '2026-03-25 00:00:00', '2026-04-13 23:59:59', 500, 0, 'APPROVED', 2),

('ACM程序设计校内选拔赛', '面向全校学生的ACM-ICPC校内选拔赛，优胜者将代表学校参加省级竞赛。比赛采用个人赛制，共5道算法题，时长3小时。', 2, '计算机学院机房301-305', '2026-04-20 09:00:00', '2026-04-20 12:00:00', '2026-03-28 00:00:00', '2026-04-18 23:59:59', 100, 0, 'PENDING_AUDIT', 2),

('社区义教志愿服务', '前往阳光社区开展中小学生课业辅导志愿服务，主要辅导数学、英语等科目。请自备教学材料，统一从校门口乘坐大巴前往。', 3, '阳光社区服务中心', '2026-04-12 08:30:00', '2026-04-12 17:00:00', '2026-03-22 00:00:00', '2026-04-10 23:59:59', 30, 0, 'APPROVED', 7),

('动漫社春季新成员招募', '动漫社2026年春季纳新活动！无论你是二次元爱好者、cosplay达人还是绘画高手，都欢迎加入我们。现场有精彩表演和互动游戏。', 5, '学生活动中心二楼大厅', '2026-04-08 18:30:00', '2026-04-08 21:00:00', '2026-03-20 00:00:00', '2026-04-07 23:59:59', 80, 0, 'APPROVED', 7),

('春季校园招聘会', '本次招聘会汇集50余家知名企业，涵盖互联网、金融、制造等多个行业。请携带简历参加，着装建议商务休闲。', 6, '体育馆一楼', '2026-04-22 09:00:00', '2026-04-22 17:00:00', '2026-04-01 00:00:00', '2026-04-21 23:59:59', 0, 0, 'PENDING_AUDIT', 7),

('校园摄影展：镜头下的青春', '征集全校师生摄影作品，主题为"校园生活"。获奖作品将在校园文化长廊展出一个月。投稿截止后由专业评委评审。', 7, '艺术楼展览厅', '2026-05-01 10:00:00', '2026-05-15 18:00:00', '2026-03-30 00:00:00', '2026-04-25 23:59:59', 0, 0, 'DRAFT', 2),

('数据结构课程答疑', '期中考试前的数据结构集中答疑，由助教团队解答同学们在链表、树、图等章节的疑难问题。', 1, '教学楼A201', '2026-04-05 19:00:00', '2026-04-05 21:00:00', '2026-03-28 00:00:00', '2026-04-04 23:59:59', 60, 0, 'APPROVED', 2);

-- ==================== 模拟报名数据 ====================
-- 用户1(testuser/张三)和用户4(student01/李明) 报名了几个活动
INSERT INTO activity_registration (user_id, activity_id, status, checkin_code, registered_at) VALUES
(1, 1, 'REGISTERED', 'AI2026', '2026-03-21 10:30:00'),
(4, 1, 'REGISTERED', 'AI2027', '2026-03-22 14:15:00'),
(1, 4, 'REGISTERED', 'ZY2026', '2026-03-23 09:00:00'),
(4, 5, 'REGISTERED', 'DM2026', '2026-03-21 20:00:00'),
(1, 8, 'REGISTERED', 'DS2026', '2026-03-29 11:00:00');

-- 更新活动的 current_participants
UPDATE activity SET current_participants = 2 WHERE id = 1;
UPDATE activity SET current_participants = 1 WHERE id = 4;
UPDATE activity SET current_participants = 1 WHERE id = 5;
UPDATE activity SET current_participants = 1 WHERE id = 8;

-- ==================== 模拟通知数据 ====================
INSERT INTO notification (user_id, type, title, content, is_read, created_at) VALUES
(1, 'SYSTEM', '报名成功', '您已成功报名"人工智能前沿技术讲座"，请准时参加。', 0, '2026-03-21 10:30:00'),
(1, 'SYSTEM', '报名成功', '您已成功报名"社区义教志愿服务"，请准时参加。', 0, '2026-03-23 09:00:00'),
(4, 'SYSTEM', '报名成功', '您已成功报名"人工智能前沿技术讲座"，请准时参加。', 0, '2026-03-22 14:15:00'),
(4, 'SYSTEM', '报名成功', '您已成功报名"动漫社春季新成员招募"，请准时参加。', 1, '2026-03-21 20:00:00'),
(1, 'SYSTEM', '活动提醒', '您报名的"数据结构课程答疑"将于明天晚上7点开始，地点：教学楼A201。', 0, '2026-04-04 12:00:00');

-- ==================== 模拟公告数据 ====================
INSERT INTO announcement (title, content, type, creator_id, status, pinned, created_at) VALUES
('关于2026年春季学期活动申报的通知', '各社团及组织：\n\n2026年春季学期校园活动申报通道现已开放。请通过CampusHub系统提交活动方案，经审核通过后方可开展。\n\n申报截止时间：2026年4月30日\n\n如有疑问请联系校团委。', 'IMPORTANT', 3, 1, 1, '2026-03-15 09:00:00'),
('CampusHub系统维护通知', '为提升系统稳定性，CampusHub将于本周六（3月22日）凌晨2:00-5:00进行系统维护升级，届时系统将暂停服务。请各位用户提前做好安排。', 'GENERAL', 3, 1, 0, '2026-03-18 16:00:00'),
('校园安全提醒', '近期校外诈骗事件频发，请同学们注意保护个人信息，不要轻信陌生电话和短信。如遇可疑情况，请及时联系保卫处。\n\n保卫处电话：0371-12345678', 'URGENT', 3, 1, 0, '2026-03-20 10:00:00');

-- ==================== 带报名问题的活动示例 ====================
INSERT INTO activity (title, description, category_id, location, start_time, end_time, registration_start, registration_end, max_participants, current_participants, status, creator_id) VALUES
('2026年人工智能与大数据学术论坛', '本次论坛聚焦人工智能与大数据技术的前沿趋势，邀请多位学者分享深度学习、知识图谱、数据治理等方向的最新研究成果，设有主题报告、圆桌讨论和学生海报展示环节。', 1, '图书馆三楼学术报告厅', '2026-05-20 09:00:00', '2026-05-20 17:00:00', '2026-04-20 00:00:00', '2026-05-18 23:59:59', 150, 0, 'APPROVED', 2);

-- 为该活动添加报名问题
INSERT INTO activity_question (activity_id, question_text, sort_order, required, created_at)
SELECT id, '所属专业', 1, 1, NOW() FROM activity WHERE title = '2026年人工智能与大数据学术论坛' LIMIT 1;
