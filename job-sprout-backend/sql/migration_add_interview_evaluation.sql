-- 面试评价功能：interview 表新增评价相关列（存量库迁移）
-- 新建库直接使用 init.sql 即可，无需执行本脚本。
-- 执行方式：mysql -u root -p jobsprout < migration_add_interview_evaluation.sql

ALTER TABLE interview
    ADD COLUMN rating      TINYINT     DEFAULT NULL COMMENT '面试评分 1-5' AFTER remark,
    ADD COLUMN eval_result VARCHAR(20) DEFAULT NULL COMMENT '评价结论 pass/fail/pending' AFTER rating,
    ADD COLUMN strengths   TEXT        DEFAULT NULL COMMENT '候选人优势' AFTER eval_result,
    ADD COLUMN weaknesses  TEXT        DEFAULT NULL COMMENT '候选人不足' AFTER strengths,
    ADD COLUMN suggestion  TEXT        DEFAULT NULL COMMENT '改进建议' AFTER weaknesses,
    ADD COLUMN eval_time   DATETIME    DEFAULT NULL COMMENT '评价时间' AFTER suggestion;
