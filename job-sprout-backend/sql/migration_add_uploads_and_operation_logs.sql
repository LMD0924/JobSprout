-- 增量升级，不删除现有数据；旧单用户通知保留原样，不推测群发对象。
USE job_sprout;
CREATE TABLE IF NOT EXISTS operation_log (
    id             BIGINT       NOT NULL AUTO_INCREMENT,
    operator_id    BIGINT                DEFAULT NULL COMMENT '操作人 sys_user.id',
    operator_name  VARCHAR(50)           DEFAULT NULL COMMENT '操作人用户名',
    role           VARCHAR(10)           DEFAULT NULL COMMENT '操作人角色',
    module         VARCHAR(50)           DEFAULT NULL COMMENT '功能模块',
    operation      VARCHAR(200)          DEFAULT NULL COMMENT '操作描述',
    request_method VARCHAR(10)           DEFAULT NULL COMMENT 'HTTP 方法',
    request_url    VARCHAR(500)          DEFAULT NULL COMMENT '请求地址',
    request_param  TEXT                  DEFAULT NULL COMMENT '请求参数（摘要）',
    ip             VARCHAR(50)           DEFAULT NULL COMMENT 'IP 地址',
    status         TINYINT      NOT NULL DEFAULT 1 COMMENT '1=成功 0=失败',
    error_msg      VARCHAR(1000)         DEFAULT NULL COMMENT '失败原因',
    cost_time      BIGINT       NOT NULL DEFAULT 0 COMMENT '耗时(ms)',
    create_time    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    KEY idx_operator (operator_id),
    KEY idx_module (module),
    KEY idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作日志表';

CREATE TABLE IF NOT EXISTS notification_broadcast (
    id           BIGINT       NOT NULL AUTO_INCREMENT,
    title        VARCHAR(200) NOT NULL COMMENT '公告标题',
    content      TEXT                  DEFAULT NULL COMMENT '公告内容',
    type         VARCHAR(20)  NOT NULL DEFAULT 'system' COMMENT 'announce/activity/system',
    audience     VARCHAR(10)  NOT NULL DEFAULT 'all' COMMENT '接收对象 all=全部用户 student=仅学生 company=仅企业',
    target_count INT          NOT NULL DEFAULT 0 COMMENT '实际覆盖人数',
    sender_id    BIGINT               DEFAULT NULL COMMENT '发布管理员 sys_user.id',
    status       TINYINT      NOT NULL DEFAULT 1 COMMENT '1=已发送 0=已撤回',
    create_time  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted      TINYINT      NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    KEY idx_audience (audience),
    KEY idx_sender (sender_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='公告群发记录表';
SET @has_column = (SELECT COUNT(*) FROM information_schema.columns
    WHERE table_schema = DATABASE() AND table_name = 'notification' AND column_name = 'broadcast_id');
SET @ddl = IF(@has_column = 0,
    'ALTER TABLE notification ADD COLUMN broadcast_id BIGINT NULL COMMENT "公告批次 ID", ADD INDEX idx_broadcast (broadcast_id)',
    'SELECT 1');
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @has_license = (SELECT COUNT(*) FROM information_schema.columns
    WHERE table_schema = DATABASE() AND table_name = 'company_info' AND column_name = 'license_url');
SET @ddl = IF(@has_license = 0,
    'ALTER TABLE company_info ADD COLUMN license_url VARCHAR(500) NULL COMMENT "营业执照图片"',
    'SELECT 1');
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;
