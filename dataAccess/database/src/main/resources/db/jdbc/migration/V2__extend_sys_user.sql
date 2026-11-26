ALTER TABLE public.sys_user ADD COLUMN IF NOT EXISTS dept_id BIGINT;
ALTER TABLE public.sys_user ADD COLUMN IF NOT EXISTS avatar VARCHAR(255);
ALTER TABLE public.sys_user ADD COLUMN IF NOT EXISTS phone VARCHAR(32);
ALTER TABLE public.sys_user ADD COLUMN IF NOT EXISTS is_deleted SMALLINT NOT NULL DEFAULT 0;
ALTER TABLE public.sys_user ADD COLUMN IF NOT EXISTS updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP;

CREATE UNIQUE INDEX IF NOT EXISTS uk_sys_user_phone ON public.sys_user (phone);
CREATE INDEX IF NOT EXISTS idx_sys_user_dept_id ON public.sys_user (dept_id);

COMMENT ON COLUMN public.sys_user.dept_id IS '部门ID';
COMMENT ON COLUMN public.sys_user.avatar IS '头像';
COMMENT ON COLUMN public.sys_user.phone IS '手机号';
COMMENT ON COLUMN public.sys_user.is_deleted IS '是否删除：0-未删除，1-已删除';
COMMENT ON COLUMN public.sys_user.updated_at IS '更新时间';
