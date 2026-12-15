-- =============================================================================
-- Flyway SQL 回调 afterMigrate：每次 migrate() 之后自动执行（不记录在 history 表里）
--
-- 为什么用回调而不是 V2 版本迁移 / R__ 可重复迁移：
--   * V 版本迁移只跑一次，R__ 只在 checksum 变化时重跑，都无法实现
--     「每个测试 @BeforeEach 都把数据恢复到确定状态」；
--   * afterMigrate 每次调用 flyway.migrate() 都会执行，正好对应
--     Bootstrap.resetDb() 的语义；
--   * 这样 DDL（V1）与基准数据（回调）全部由 Flyway 托管，代码里不再
--     手写 SQL / 自己按分号切分脚本。
--
-- 重要：本模块独占 schema mybatis_demo（连接串 currentSchema=mybatis_demo），
-- 下面的 DELETE 只会命中本 schema 内的表，碰不到 public 的 sys_user 或
-- mybatis_plus_demo 的 mp_*；也绝不调用 flyway.clean()。
-- 生产环境不要照搬「每次重置数据」的做法，回调更适合放索引重建、统计刷新等
-- 幂等运维动作；基准数据应改成 V2 一次性迁移。
--
-- 注意：secret / 加密字段故意留 NULL，TypeHandler 往返测试由 Mapper 自己插入密文
-- 再读回；tags / profile 直接放合法 JSON 文本供 JSON handler 解析。
-- 显式插了 id 1..6 之后必须把 IDENTITY 计数器 RESTART 到 1000，
-- 否则后续 useGeneratedKeys 自动生成的主键会与预置数据冲突（真实高频坑）。
-- =============================================================================

DELETE FROM mb_user_role
;
DELETE FROM mb_order
;
DELETE FROM mb_user
;
DELETE FROM mb_role
;
DELETE FROM mb_dept
;

INSERT INTO mb_dept (id, dept_name, location, created_at) VALUES
(1, '研发中心', 'Shenzhen', CURRENT_TIMESTAMP),
(2, '测试中心', 'Beijing',  CURRENT_TIMESTAMP),
(3, '运维中心', 'Shanghai', CURRENT_TIMESTAMP)
;

INSERT INTO mb_role (id, role_name, role_key, remark) VALUES
(1, '系统管理员', 'ROLE_ADMIN', '最高权限'),
(2, '普通用户',   'ROLE_USER',  '基础权限'),
(3, '审计员',     'ROLE_AUDIT', '只读审计')
;

INSERT INTO mb_user
(id, dept_id, user_name, pwd, nick_name, avatar, email, phone, secret,
 state_cd, gender_cd, gender_no, tags, profile, salary, opt_version, del_flag, kind,
 created_at, updated_at)
VALUES
(1, 1, 'alice', 'p-1', '  Alice  ', 'a1.png', 'alice@lab.com', '13800138001', NULL,
 'A', 'FEMALE', 1, '["vip","early"]', '{"city":"SZ","level":3}', 12000.50, 1, 0, 'VIP',
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(2, 1, 'bob', 'p-2', 'Bob', 'a2.png', 'bob@lab.com', '13800138002', NULL,
 'A', 'MALE', 0, '["dev"]', '{"city":"SZ","level":2}', 9800.00, 2, 0, 'NORMAL',
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(3, 1, 'carol', 'p-3', 'Carol', 'a3.png', 'carol@lab.com', '13800138003', NULL,
 'D', 'FEMALE', 1, '["qa"]', '{"city":"BJ","level":1}', 7600.25, 3, 0, 'NORMAL',
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(4, 2, 'dave', 'p-4', 'Dave', 'a4.png', 'dave@lab.com', '13800138004', NULL,
 'A', 'MALE', 0, '[]', '{"city":"BJ","level":2}', 8800.00, 1, 0, 'VIP',
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(5, 2, 'erin', 'p-5', 'Erin', 'a5.png', 'erin@lab.com', '13800138005', NULL,
 'L', 'FEMALE', 1, '["ops"]', '{"city":"SH","level":4}', 15600.75, 5, 0, 'NORMAL',
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(6, NULL, 'frank', 'p-6', 'Frank', 'a6.png', 'frank@lab.com', '13800138006', NULL,
 'A', 'MALE', 0, NULL, NULL, 0.00, 0, 1, 'NORMAL',
 CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
;

INSERT INTO mb_user_role (user_id, role_id) VALUES
(1, 1),
(1, 2),
(2, 2),
(3, 3),
(4, 1),
(4, 3),
(5, 2)
;

INSERT INTO mb_order (id, user_id, order_no, amount, state_cd, created_at) VALUES
(1, 1, 'NO-0001', 199.90, 'PAID',    CURRENT_TIMESTAMP),
(2, 1, 'NO-0002', 899.00, 'PAID',    CURRENT_TIMESTAMP),
(3, 2, 'NO-0003', 59.50,  'CREATED', CURRENT_TIMESTAMP),
(4, 4, 'NO-0004', 1299.00,'PAID',    CURRENT_TIMESTAMP),
(5, 5, 'NO-0005', 25.00,  'CLOSED',  CURRENT_TIMESTAMP)
;

-- 让后续自增主键从 1000 开始，避开上面预置的 1..6
ALTER TABLE mb_user ALTER COLUMN id RESTART WITH 1000
;
ALTER TABLE mb_dept ALTER COLUMN id RESTART WITH 1000
;
ALTER TABLE mb_role ALTER COLUMN id RESTART WITH 1000
;
ALTER TABLE mb_order ALTER COLUMN id RESTART WITH 1000
;
