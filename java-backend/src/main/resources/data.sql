-- 情侣网站初始数据脚本
-- 插入默认用户和示例数据

-- 插入默认用户（密码为123456的BCrypt哈希值）
INSERT OR IGNORE INTO users (username, password_hash, display_name, role, created_at, updated_at) VALUES
('him', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iKXIGfMxJEjDsI4TJ8Q2ug9WEZti', '他', 'Him', datetime('now'), datetime('now')),
('her', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iKXIGfMxJEjDsI4TJ8Q2ug9WEZti', '她', 'Her', datetime('now'), datetime('now'));

-- 插入核心纪念日
INSERT OR IGNORE INTO anniversaries (title, description, anniversary_date, is_core, reminder_days, created_at) VALUES
('相识纪念日', '我们第一次相遇的美好日子', '2023-01-14', TRUE, 7, datetime('now')),
('恋爱纪念日', '正式确定关系的重要时刻', '2023-02-14', TRUE, 7, datetime('now')),
('第一次约会', '难忘的第一次正式约会', '2023-01-20', FALSE, 3, datetime('now'));

-- 插入示例日记
INSERT OR IGNORE INTO diaries (user_id, title, content, mood, created_at, updated_at) VALUES
(1, '今天的美好时光', '和她一起度过了愉快的一天，感觉很幸福。', '开心', datetime('now'), datetime('now')),
(2, '想念的心情', '虽然今天没有见面，但是一直在想念他。', '思念', datetime('now'), datetime('now'));

-- 插入示例待办事项
INSERT OR IGNORE INTO todos (user_id, title, description, type, priority, status, created_at, updated_at) VALUES
(1, '准备生日惊喜', '为她准备一个特别的生日惊喜', 'TODO', 'HIGH', 'PENDING', datetime('now'), datetime('now')),
(2, '学会做他喜欢的菜', '想要亲手为他做一顿美味的晚餐', 'WISH', 'MEDIUM', 'PENDING', datetime('now'), datetime('now')),
(1, '一起去旅行', '计划一次浪漫的双人旅行', 'WISH', 'HIGH', 'PENDING', datetime('now'), datetime('now'));

-- 插入示例互动记录
INSERT OR IGNORE INTO interactions (user_id, type, content, points, created_at) VALUES
(1, 'DAILY_CHECKIN', '今日签到', 10, datetime('now')),
(2, 'DAILY_CHECKIN', '今日签到', 10, datetime('now')),
(1, 'RANDOM_QUESTION', '如果可以重新选择，你还会选择和我在一起吗？', 5, datetime('now')),
(2, 'LOVE_LETTER', '亲爱的，感谢你一直以来的陪伴和支持...', 15, datetime('now'));