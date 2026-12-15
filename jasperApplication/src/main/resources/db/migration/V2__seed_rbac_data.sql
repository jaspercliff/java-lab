-- =============================================================================
-- jasperApplication：RBAC 种子数据（PostgreSQL）
--
-- 注意：
--   1) 种子密码明文均为 123456，使用 BCrypt 哈希，仅用于本地学习；
--   2) 所有 INSERT 使用 ON CONFLICT DO NOTHING，重复接入历史库时保持幂等；
--   3) 显式插入 id 后统一 setval 推进 identity 序列，避免后续新增主键冲突。
-- =============================================================================

-- ---------------- 部门 ----------------
INSERT INTO jasper_application.sys_dept (id, parent_id, ancestors, dept_code, dept_name, dept_type, sort_order, leader, status, created_by, updated_by)
VALUES
(1, NULL, '0', 'HQ', '总公司', 1, 1, '管理员', 1, 'seed', 'seed'),
(2, 1, '0,1', 'TECH', '技术部', 3, 1, '技术负责人', 1, 'seed', 'seed'),
(3, 1, '0,1', 'OPS', '运营部', 3, 2, '运营负责人', 1, 'seed', 'seed')
ON CONFLICT DO NOTHING;

-- ---------------- 岗位 ----------------
INSERT INTO jasper_application.sys_post (id, post_code, post_name, sort_order, status, created_by, updated_by)
VALUES
(1, 'CEO', '首席执行官', 1, 1, 'seed', 'seed'),
(2, 'CTO', '技术总监', 2, 1, 'seed', 'seed'),
(3, 'DEV', '开发工程师', 3, 1, 'seed', 'seed'),
(4, 'OPERATOR', '运营专员', 4, 1, 'seed', 'seed')
ON CONFLICT DO NOTHING;

-- ---------------- 角色 ----------------
INSERT INTO jasper_application.sys_role (id, role_name, role_key, sort_order, data_scope, status, remark, created_by, updated_by)
VALUES
(1, '超级管理员', 'super_admin', 1, 1, 1, '拥有全部权限', 'seed', 'seed'),
(2, '系统管理员', 'system_admin', 2, 1, 1, '负责系统与权限管理', 'seed', 'seed'),
(3, '普通用户', 'user', 3, 5, 1, '仅可访问个人中心', 'seed', 'seed'),
(4, '审计员', 'auditor', 4, 5, 1, '只读查看日志与个人中心', 'seed', 'seed')
ON CONFLICT DO NOTHING;

-- ---------------- 菜单 / 权限 ----------------
-- 先插目录
INSERT INTO jasper_application.sys_menu (id, parent_id, menu_name, menu_type, path, icon, sort_order, status, created_by, updated_by)
VALUES
(1, NULL, '系统管理', 1, '/system', 'setting', 1, 1, 'seed', 'seed'),
(14, NULL, '签到中心', 1, '/checkin', 'calendar', 2, 1, 'seed', 'seed')
ON CONFLICT DO NOTHING;

-- 再插菜单
INSERT INTO jasper_application.sys_menu (id, parent_id, menu_name, menu_type, permission_key, route_name, path, component, sort_order, status, created_by, updated_by)
VALUES
(2, 1, '用户管理', 2, 'system:user:list', 'SystemUser', 'user', 'system/user/index', 1, 1, 'seed', 'seed'),
(7, 1, '角色管理', 2, 'system:role:list', 'SystemRole', 'role', 'system/role/index', 2, 1, 'seed', 'seed'),
(11, 1, '菜单管理', 2, 'system:menu:list', 'SystemMenu', 'menu', 'system/menu/index', 3, 1, 'seed', 'seed'),
(12, 1, '部门管理', 2, 'system:dept:list', 'SystemDept', 'dept', 'system/dept/index', 4, 1, 'seed', 'seed'),
(13, 1, '岗位管理', 2, 'system:post:list', 'SystemPost', 'post', 'system/post/index', 5, 1, 'seed', 'seed'),
(19, 1, '操作日志', 2, 'monitor:oper:list', 'MonitorOperLog', 'oper-log', 'monitor/oper-log/index', 6, 1, 'seed', 'seed'),
(20, 1, '登录日志', 2, 'monitor:login:list', 'MonitorLoginLog', 'login-log', 'monitor/login-log/index', 7, 1, 'seed', 'seed'),
(15, 14, '签到规则', 2, 'checkin:rule:list', 'CheckinRule', 'rule', 'checkin/rule/index', 1, 1, 'seed', 'seed'),
(16, 14, '签到记录', 2, 'checkin:record:list', 'CheckinRecord', 'record', 'checkin/record/index', 2, 1, 'seed', 'seed'),
(17, NULL, '个人中心', 2, 'profile:view', 'Profile', '/profile', 'profile/index', 3, 1, 'seed', 'seed')
ON CONFLICT DO NOTHING;

-- 最后插按钮权限
INSERT INTO jasper_application.sys_menu (id, parent_id, menu_name, menu_type, permission_key, sort_order, status, created_by, updated_by)
VALUES
(3, 2, '用户新增', 3, 'system:user:add', 1, 1, 'seed', 'seed'),
(4, 2, '用户修改', 3, 'system:user:edit', 2, 1, 'seed', 'seed'),
(5, 2, '用户删除', 3, 'system:user:remove', 3, 1, 'seed', 'seed'),
(6, 2, '用户导出', 3, 'system:user:export', 4, 1, 'seed', 'seed'),
(8, 7, '角色新增', 3, 'system:role:add', 1, 1, 'seed', 'seed'),
(9, 7, '角色修改', 3, 'system:role:edit', 2, 1, 'seed', 'seed'),
(10, 7, '角色删除', 3, 'system:role:remove', 3, 1, 'seed', 'seed'),
(18, 17, '我的签到', 3, 'checkin:self:do', 1, 1, 'seed', 'seed')
ON CONFLICT DO NOTHING;

-- ---------------- 用户 ----------------
-- $2y$10$v6KMXqIsaOQy3dBMV9Um0eTpxeKL7yGJiNiEa7iafrFXJk.Fij5SW = BCrypt("123456")
INSERT INTO jasper_application.sys_user
(id, dept_id, username, password, nickname, real_name, email, phone, gender, status, user_type,
 register_source, register_ip, created_by, updated_by)
VALUES
(1, 1, 'admin', '$2y$10$v6KMXqIsaOQy3dBMV9Um0eTpxeKL7yGJiNiEa7iafrFXJk.Fij5SW', '超级管理员', '系统管理员',
 'admin@example.com', NULL, 0, 1, 0, 'ADMIN', '127.0.0.1', 'seed', 'seed'),
(2, 2, 'user', '$2y$10$v6KMXqIsaOQy3dBMV9Um0eTpxeKL7yGJiNiEa7iafrFXJk.Fij5SW', '普通用户', '测试用户',
 'user@example.com', NULL, 0, 1, 1, 'WEB', '127.0.0.1', 'seed', 'seed'),
(3, 3, 'auditor', '$2y$10$v6KMXqIsaOQy3dBMV9Um0eTpxeKL7yGJiNiEa7iafrFXJk.Fij5SW', '审计员', '审计用户',
 'auditor@example.com', NULL, 0, 1, 0, 'ADMIN', '127.0.0.1', 'seed', 'seed')
ON CONFLICT DO NOTHING;

-- ---------------- 用户关联 ----------------
INSERT INTO jasper_application.sys_user_role (user_id, role_id, created_by)
SELECT u.id, r.id, 'seed'
FROM (VALUES ('admin', 'super_admin'), ('user', 'user'), ('auditor', 'auditor')) AS seed(username, role_key)
JOIN jasper_application.sys_user u ON u.username = seed.username
JOIN jasper_application.sys_role r ON r.role_key = seed.role_key
ON CONFLICT (user_id, role_id) DO NOTHING;

INSERT INTO jasper_application.sys_user_post (user_id, post_id, created_by)
SELECT u.id, p.id, 'seed'
FROM (VALUES ('admin', 'CEO'), ('user', 'DEV'), ('auditor', 'OPERATOR')) AS seed(username, post_code)
JOIN jasper_application.sys_user u ON u.username = seed.username
JOIN jasper_application.sys_post p ON p.post_code = seed.post_code
ON CONFLICT (user_id, post_id) DO NOTHING;

-- 超级管理员拥有全部菜单，其余角色按业务分配
INSERT INTO jasper_application.sys_role_menu (role_id, menu_id, created_by)
SELECT 1, m.id, 'seed'
FROM jasper_application.sys_menu m
ON CONFLICT (role_id, menu_id) DO NOTHING;

INSERT INTO jasper_application.sys_role_menu (role_id, menu_id, created_by)
SELECT r.id, m.id, 'seed'
FROM (VALUES
    (2, 1), (2, 2), (2, 3), (2, 4), (2, 5), (2, 6), (2, 7), (2, 8), (2, 9), (2, 10),
    (2, 11), (2, 12), (2, 13), (2, 19), (2, 20),
    (3, 17), (3, 18),
    (4, 17), (4, 19), (4, 20)
) AS seed(role_id, menu_id)
JOIN jasper_application.sys_role r ON r.id = seed.role_id
JOIN jasper_application.sys_menu m ON m.id = seed.menu_id
ON CONFLICT (role_id, menu_id) DO NOTHING;

-- ---------------- 标签 ----------------
INSERT INTO jasper_application.sys_tag (id, tag_code, tag_name, tag_color, sort_order, status, created_by, updated_by)
VALUES
(1, 'NEW_USER', '新用户', '#52c41a', 1, 1, 'seed', 'seed'),
(2, 'VIP', 'VIP会员', '#faad14', 2, 1, 'seed', 'seed'),
(3, 'STAFF', '内部员工', '#1677ff', 3, 1, 'seed', 'seed')
ON CONFLICT DO NOTHING;

INSERT INTO jasper_application.sys_user_tag (user_id, tag_id, created_by)
SELECT u.id, t.id, 'seed'
FROM (VALUES ('admin', 'VIP'), ('admin', 'STAFF'), ('user', 'NEW_USER')) AS seed(username, tag_code)
JOIN jasper_application.sys_user u ON u.username = seed.username
JOIN jasper_application.sys_tag t ON t.tag_code = seed.tag_code
ON CONFLICT (user_id, tag_id) DO NOTHING;

-- ---------------- 签到规则与示例记录 ----------------
INSERT INTO jasper_application.sys_checkin_rule
(id, rule_code, rule_name, checkin_type, daily_reward_points, continuous_reward_points,
 continuous_cycle_days, makeup_enabled, makeup_max_times_per_month, effective_start_date, status,
 remark, created_by, updated_by)
VALUES
(1, 'DAILY_CHECKIN', '每日签到', 1, 10, 50, 7, TRUE, 3, CURRENT_DATE, 1, '每天签到 +10 积分，连续 7 天额外 +50 积分', 'seed', 'seed')
ON CONFLICT DO NOTHING;

INSERT INTO jasper_application.sys_user_checkin
(id, user_id, rule_id, checkin_date, checkin_at, checkin_type, reward_points, continuous_days,
 checkin_source, checkin_ip, remark)
VALUES
(1, 2, 1, CURRENT_DATE, CURRENT_TIMESTAMP, 1, 10, 1, 'WEB', '127.0.0.1', 'seed checkin')
ON CONFLICT DO NOTHING;

UPDATE jasper_application.sys_user
SET points = points + 10,
    total_checkin_days = total_checkin_days + 1,
    continuous_checkin_days = GREATEST(continuous_checkin_days, 1),
    max_continuous_checkin_days = GREATEST(max_continuous_checkin_days, 1),
    last_checkin_date = CURRENT_DATE,
    last_checkin_at = CURRENT_TIMESTAMP
WHERE id = 2
  AND (last_checkin_date IS NULL OR last_checkin_date <> CURRENT_DATE);

INSERT INTO jasper_application.sys_user_points_log
(id, user_id, change_type, change_points, balance_points, biz_type, biz_id, remark)
VALUES
(1, 2, 1, 10, 10, 'CHECKIN', '1', '每日签到奖励')
ON CONFLICT DO NOTHING;

-- ---------------- 推进 identity 序列 ----------------
SELECT setval(pg_get_serial_sequence('jasper_application.sys_dept', 'id'), (SELECT MAX(id) FROM jasper_application.sys_dept));
SELECT setval(pg_get_serial_sequence('jasper_application.sys_post', 'id'), (SELECT MAX(id) FROM jasper_application.sys_post));
SELECT setval(pg_get_serial_sequence('jasper_application.sys_role', 'id'), (SELECT MAX(id) FROM jasper_application.sys_role));
SELECT setval(pg_get_serial_sequence('jasper_application.sys_menu', 'id'), (SELECT MAX(id) FROM jasper_application.sys_menu));
SELECT setval(pg_get_serial_sequence('jasper_application.sys_user', 'id'), (SELECT MAX(id) FROM jasper_application.sys_user));
SELECT setval(pg_get_serial_sequence('jasper_application.sys_tag', 'id'), (SELECT MAX(id) FROM jasper_application.sys_tag));
SELECT setval(pg_get_serial_sequence('jasper_application.sys_checkin_rule', 'id'), (SELECT MAX(id) FROM jasper_application.sys_checkin_rule));
SELECT setval(pg_get_serial_sequence('jasper_application.sys_user_checkin', 'id'), (SELECT MAX(id) FROM jasper_application.sys_user_checkin));
SELECT setval(pg_get_serial_sequence('jasper_application.sys_user_points_log', 'id'), (SELECT MAX(id) FROM jasper_application.sys_user_points_log));
