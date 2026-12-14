-- ============================================================
-- JobSprout 功能增强迁移：AI / Offer / 面经社区 / 信誉度记录 / 消息增强
-- 可重复执行（MySQL 8.0 不支持 ADD COLUMN IF NOT EXISTS，用存储过程实现幂等）
-- ============================================================

-- ---------- 1. Offer 全流程 ----------
CREATE TABLE IF NOT EXISTS offer (
    id             BIGINT       NOT NULL AUTO_INCREMENT,
    apply_id       BIGINT                DEFAULT NULL COMMENT '关联 job_apply.id',
    job_id         BIGINT       NOT NULL,
    company_id     BIGINT       NOT NULL,
    student_user_id BIGINT      NOT NULL,
    position       VARCHAR(100) NOT NULL COMMENT '职位名称',
    salary         VARCHAR(100)          DEFAULT NULL,
    onboard_date   DATE                  DEFAULT NULL,
    deadline       DATE                  DEFAULT NULL COMMENT '接受截止日期',
    status         TINYINT      NOT NULL DEFAULT 0 COMMENT '0=待接受 1=已接受 2=已拒绝 3=已过期',
    remark         TEXT                  DEFAULT NULL,
    create_time    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted        TINYINT      NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    KEY idx_offer_student (student_user_id),
    KEY idx_offer_company (company_id),
    KEY idx_offer_apply (apply_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Offer 发放与接受记录';

-- ---------- 2. 面经社区互动 ----------
CREATE TABLE IF NOT EXISTS experience_like (
    id            BIGINT   NOT NULL AUTO_INCREMENT,
    experience_id BIGINT   NOT NULL,
    user_id       BIGINT   NOT NULL,
    create_time   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_exp_like (experience_id, user_id),
    KEY idx_exp_like_exp (experience_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='面经点赞';

CREATE TABLE IF NOT EXISTS experience_comment (
    id            BIGINT       NOT NULL AUTO_INCREMENT,
    experience_id BIGINT       NOT NULL,
    user_id       BIGINT       NOT NULL,
    content       VARCHAR(500) NOT NULL,
    create_time   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted       TINYINT      NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    KEY idx_exp_comment_exp (experience_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='面经评论';

-- ---------- 3. 信誉度变更记录与申诉 ----------
CREATE TABLE IF NOT EXISTS credit_record (
    id            BIGINT       NOT NULL AUTO_INCREMENT,
    user_id       BIGINT       NOT NULL COMMENT '被扣分的用户',
    target_type   VARCHAR(20)  NOT NULL COMMENT 'user=个人信誉 company=企业信誉',
    target_id     BIGINT       NOT NULL,
    change_value  INT          NOT NULL COMMENT '正数加分/负数扣分',
    balance_after INT          NOT NULL,
    reason        VARCHAR(200) NOT NULL,
    source        VARCHAR(50)           DEFAULT NULL COMMENT '来源模块如 chat-timeout',
    appeal_status TINYINT      NOT NULL DEFAULT 0 COMMENT '0=无申诉 1=待审核 2=通过 3=驳回',
    appeal_reason VARCHAR(500)          DEFAULT NULL,
    handle_remark VARCHAR(500)          DEFAULT NULL,
    create_time   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    handle_time   DATETIME              DEFAULT NULL,
    PRIMARY KEY (id),
    KEY idx_credit_user (user_id),
    KEY idx_credit_target (target_type, target_id),
    KEY idx_credit_appeal (appeal_status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='信誉度变更记录与申诉';

-- ---------- 4. AI 模拟面试 ----------
CREATE TABLE IF NOT EXISTS ai_interview (
    id           BIGINT       NOT NULL AUTO_INCREMENT,
    user_id      BIGINT       NOT NULL,
    job_title    VARCHAR(100) NOT NULL,
    company_name VARCHAR(100)          DEFAULT NULL,
    direction    VARCHAR(50)           DEFAULT NULL COMMENT '技术面/项目面/HR面',
    questions    TEXT         NOT NULL COMMENT '题目 JSON 数组',
    answers      TEXT                  DEFAULT NULL COMMENT '回答 JSON 数组',
    total_score  INT                   DEFAULT NULL,
    report       TEXT                  DEFAULT NULL COMMENT '点评报告 JSON',
    status       TINYINT      NOT NULL DEFAULT 0 COMMENT '0=进行中 1=已完成',
    create_time  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_ai_interview_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='AI 模拟面试会话';

-- ---------- 5. AI 简历诊断 ----------
CREATE TABLE IF NOT EXISTS resume_report (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    user_id     BIGINT       NOT NULL,
    resume_id   BIGINT                DEFAULT NULL,
    target_job  VARCHAR(100)          DEFAULT NULL,
    score       INT          NOT NULL,
    dimensions  TEXT         NOT NULL COMMENT '各维度评分 JSON',
    strengths   TEXT                  DEFAULT NULL,
    weaknesses  TEXT                  DEFAULT NULL,
    suggestions TEXT                  DEFAULT NULL,
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_resume_report_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='AI 简历诊断报告';

-- ---------- 6. 用户技能标签（用于能力雷达与匹配） ----------
CREATE TABLE IF NOT EXISTS user_skill (
    id          BIGINT      NOT NULL AUTO_INCREMENT,
    user_id     BIGINT      NOT NULL,
    skill_name  VARCHAR(50) NOT NULL,
    level       TINYINT     NOT NULL DEFAULT 3 COMMENT '1-5 熟练度',
    category    VARCHAR(50)          DEFAULT NULL COMMENT '技能分类',
    create_time DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_user_skill (user_id, skill_name),
    KEY idx_skill_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户技能标签';

-- ---------- 7. 幂等加列（MySQL 8.0 兼容） ----------
DROP PROCEDURE IF EXISTS jobsprout_add_column;
DELIMITER $$
CREATE PROCEDURE jobsprout_add_column(IN tbl VARCHAR(64), IN col VARCHAR(64), IN ddl TEXT)
BEGIN
    IF NOT EXISTS (SELECT 1 FROM information_schema.COLUMNS
                   WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = tbl AND COLUMN_NAME = col) THEN
        SET @sql = CONCAT('ALTER TABLE `', tbl, '` ADD COLUMN ', ddl);
        PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;
    END IF;
END$$
DELIMITER ;

CALL jobsprout_add_column('interview_experience', 'is_anonymous',  "`is_anonymous` TINYINT NOT NULL DEFAULT 0 COMMENT '是否匿名发布'");
CALL jobsprout_add_column('interview_experience', 'like_count',    "`like_count` INT NOT NULL DEFAULT 0");
CALL jobsprout_add_column('interview_experience', 'comment_count', "`comment_count` INT NOT NULL DEFAULT 0");
CALL jobsprout_add_column('interview_experience', 'view_count',    "`view_count` INT NOT NULL DEFAULT 0");
CALL jobsprout_add_column('chat_message', 'reply_to',  "`reply_to` BIGINT DEFAULT NULL COMMENT '引用的消息ID'");
CALL jobsprout_add_column('chat_message', 'recalled',  "`recalled` TINYINT NOT NULL DEFAULT 0 COMMENT '是否已撤回'");
CALL jobsprout_add_column('chat_message', 'delivered', "`delivered` TINYINT NOT NULL DEFAULT 0 COMMENT '是否已送达'");

DROP PROCEDURE IF EXISTS jobsprout_add_column;
