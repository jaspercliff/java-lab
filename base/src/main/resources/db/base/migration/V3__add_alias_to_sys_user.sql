-- =============================================================================
-- base 模块：sys_user 新增用户别名列（PostgreSQL）
--
-- schema  : public
-- 说明：
--   alias 允许为空；PATCH 局部更新忽略 null，PUT 全量更新可将其置为 NULL。
-- =============================================================================

ALTER TABLE public.sys_user ADD COLUMN IF NOT EXISTS alias VARCHAR(64);

COMMENT ON COLUMN public.sys_user.alias IS '用户别名';
