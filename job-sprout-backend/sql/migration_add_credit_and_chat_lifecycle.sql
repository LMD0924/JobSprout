-- ============================================================
-- 信誉度体系 + 聊天生命周期（结束会话 / 超时提醒 / 超时扣分）
-- 用户与企业信誉度满分 100，违规违约扣分；聊天 3 小时未回复提醒，4 小时未回复扣分。
-- 可重复执行（利用 information_schema 判断列是否存在）。
-- ============================================================

-- 1) 用户信誉度
SET @col := (SELECT COUNT(*) FROM information_schema.COLUMNS
             WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'sys_user' AND COLUMN_NAME = 'credit_score');
SET @sql := IF(@col = 0,
    'ALTER TABLE sys_user ADD COLUMN credit_score INT NOT NULL DEFAULT 100 COMMENT ''信誉度(满分100)'' AFTER status',
    'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- 2) 企业信誉度
SET @col := (SELECT COUNT(*) FROM information_schema.COLUMNS
             WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'company_info' AND COLUMN_NAME = 'credit_score');
SET @sql := IF(@col = 0,
    'ALTER TABLE company_info ADD COLUMN credit_score INT NOT NULL DEFAULT 100 COMMENT ''信誉度(满分100)'' AFTER audit_remark',
    'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- 3) 会话生命周期字段
SET @col := (SELECT COUNT(*) FROM information_schema.COLUMNS
             WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'chat_session' AND COLUMN_NAME = 'status');
SET @sql := IF(@col = 0,
    'ALTER TABLE chat_session ADD COLUMN status TINYINT NOT NULL DEFAULT 0 COMMENT ''会话状态 0进行中 1已结束'' AFTER company_id',
    'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @col := (SELECT COUNT(*) FROM information_schema.COLUMNS
             WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'chat_session' AND COLUMN_NAME = 'pending_reply_user_id');
SET @sql := IF(@col = 0,
    'ALTER TABLE chat_session ADD COLUMN pending_reply_user_id BIGINT DEFAULT NULL COMMENT ''当前等待回复的用户ID'' AFTER last_message_time',
    'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @col := (SELECT COUNT(*) FROM information_schema.COLUMNS
             WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'chat_session' AND COLUMN_NAME = 'reply_warned');
SET @sql := IF(@col = 0,
    'ALTER TABLE chat_session ADD COLUMN reply_warned TINYINT NOT NULL DEFAULT 0 COMMENT ''当前未回复是否已提醒(3小时)'' AFTER pending_reply_user_id',
    'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @col := (SELECT COUNT(*) FROM information_schema.COLUMNS
             WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'chat_session' AND COLUMN_NAME = 'reply_penalized');
SET @sql := IF(@col = 0,
    'ALTER TABLE chat_session ADD COLUMN reply_penalized TINYINT NOT NULL DEFAULT 0 COMMENT ''当前未回复是否已扣分(4小时)'' AFTER reply_warned',
    'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- 4) 存量会话初始化：
--    等待回复方 = 最后一条消息的接收方；但存量会话直接标记为"已提醒+已扣分"，
--    避免定时任务首次运行时对历史消息批量提醒/扣分。只有此后发送的新消息（会重置标记）才纳入计时。
UPDATE chat_session cs
SET cs.pending_reply_user_id = (
        SELECT m.receiver_id FROM chat_message m
        WHERE m.session_id = cs.id AND m.deleted = 0
        ORDER BY m.create_time DESC, m.id DESC LIMIT 1
    ),
    cs.reply_warned = 1,
    cs.reply_penalized = 1
WHERE cs.pending_reply_user_id IS NULL;
