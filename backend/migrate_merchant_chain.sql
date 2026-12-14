-- comment 表加商户回复字段
ALTER TABLE comment ADD COLUMN merchant_reply VARCHAR(500) NULL COMMENT '商户回复' AFTER status;

-- 现有 user 表 role 字段确认有 merchant 枚举（已确认存在）
-- 审核通过后由 Service 层把 user.role 改成 merchant
