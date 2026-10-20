-- 为面经表增加审核状态字段（存量数据库迁移）
-- 用法: mysql -u root -p job_sprout < migration_add_experience_audit.sql
ALTER TABLE interview_experience
  ADD COLUMN audit_status TINYINT NOT NULL DEFAULT 0 COMMENT '0=待审核 1=通过 2=拒绝' AFTER tags;

-- 历史面经默认视为审核通过，保证公开列表可见
UPDATE interview_experience SET audit_status = 1 WHERE deleted = 0;
