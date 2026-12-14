-- ============================================================
-- JobSprout 完整数据库初始化脚本（含种子数据）
-- 数据库: job_sprout
-- 字符集: utf8mb4
-- 用法: mysql -u root -p < init.sql
-- ============================================================

DROP DATABASE IF EXISTS job_sprout;
CREATE DATABASE job_sprout DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE job_sprout;

-- ==================== 1. 用户表 ====================
CREATE TABLE sys_user (
    id            BIGINT       NOT NULL AUTO_INCREMENT,
    username      VARCHAR(20)  NOT NULL COMMENT '用户名',
    password      VARCHAR(100) NOT NULL COMMENT 'BCrypt 加密密码',
    nickname      VARCHAR(50)  NOT NULL COMMENT '昵称',
    role          VARCHAR(10)  NOT NULL DEFAULT 'STUDENT' COMMENT 'STUDENT / COMPANY / ADMIN',
    email         VARCHAR(100)          DEFAULT NULL,
    phone         VARCHAR(20)           DEFAULT NULL,
    avatar        VARCHAR(500)          DEFAULT NULL,
    status        TINYINT      NOT NULL DEFAULT 1 COMMENT '1=正常 0=禁用',
    credit_score  INT          NOT NULL DEFAULT 100 COMMENT '信誉度(满分100，违规违约扣分)',
    create_time   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted       TINYINT      NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    UNIQUE KEY uk_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统用户表';

-- ==================== 1.1 角色表 ====================
CREATE TABLE role (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '角色ID',
    role_code   VARCHAR(20)  NOT NULL COMMENT '角色标识：STUDENT 普通用户 / COMPANY 企业 / ADMIN 管理员',
    role_name   VARCHAR(50)  NOT NULL COMMENT '角色名称',
    description VARCHAR(200)          DEFAULT NULL COMMENT '角色描述',
    sort_order  INT          NOT NULL DEFAULT 0 COMMENT '排序',
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_role_code (role_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

-- ==================== 1.2 用户角色关联表 ====================
CREATE TABLE user_role (
    id          BIGINT   NOT NULL AUTO_INCREMENT COMMENT '主键',
    user_id     BIGINT   NOT NULL COMMENT '用户ID（sys_user.id）',
    role_id     BIGINT   NOT NULL COMMENT '角色ID（role.id）',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_user_role (user_id, role_id),
    KEY idx_role_id (role_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户角色关联表';

-- ==================== 2. 企业信息表 ====================
CREATE TABLE company_info (
    license_url VARCHAR(500) DEFAULT NULL COMMENT '营业执照图片',
    id            BIGINT       NOT NULL AUTO_INCREMENT,
    user_id       BIGINT       NOT NULL COMMENT '关联 sys_user.id（企业账号）',
    company_name  VARCHAR(100) NOT NULL COMMENT '公司名称',
    logo          VARCHAR(500)          DEFAULT NULL,
    industry      VARCHAR(50)           DEFAULT NULL COMMENT '所属行业',
    size          VARCHAR(30)           DEFAULT NULL COMMENT '公司规模',
    description   TEXT                  DEFAULT NULL,
    address       VARCHAR(200)          DEFAULT NULL,
    city          VARCHAR(50)           DEFAULT NULL COMMENT '所在城市',
    intro         VARCHAR(200)          DEFAULT NULL COMMENT '一句话简介',
    website       VARCHAR(200)          DEFAULT NULL,
    contact_name  VARCHAR(50)           DEFAULT NULL,
    contact_phone VARCHAR(20)           DEFAULT NULL,
    contact_email VARCHAR(100)          DEFAULT NULL,
    status        TINYINT      NOT NULL DEFAULT 1 COMMENT '1=正常 0=禁用',
    audit_status  TINYINT      NOT NULL DEFAULT 0 COMMENT '0=待审核 1=通过 2=拒绝',
    audit_remark  VARCHAR(500)          DEFAULT NULL,
    credit_score  INT          NOT NULL DEFAULT 100 COMMENT '信誉度(满分100，违规违约扣分)',
    create_time   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted       TINYINT      NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    KEY idx_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='企业信息表';

-- ==================== 3. 职位表 ====================
CREATE TABLE job (
    id               BIGINT       NOT NULL AUTO_INCREMENT,
    company_id       BIGINT       NOT NULL COMMENT '关联 company_info.id',
    title            VARCHAR(100) NOT NULL COMMENT '职位名称',
    description      TEXT                  DEFAULT NULL COMMENT '职位描述',
    responsibilities TEXT                  DEFAULT NULL COMMENT '岗位职责（JSON 数组）',
    requirements     TEXT                  DEFAULT NULL COMMENT '任职要求（JSON 数组）',
    bonus            TEXT                  DEFAULT NULL COMMENT '加分项（JSON 数组）',
    salary           VARCHAR(30)           DEFAULT NULL COMMENT '薪资展示文本，如 20-35K',
    salary_min       INT                   DEFAULT NULL COMMENT '薪资下限（K）',
    salary_max       INT                   DEFAULT NULL COMMENT '薪资上限（K）',
    location         VARCHAR(100)          DEFAULT NULL COMMENT '工作地点',
    city             VARCHAR(30)           DEFAULT NULL COMMENT '城市',
    education        VARCHAR(30)           DEFAULT NULL COMMENT '学历要求',
    experience       VARCHAR(30)           DEFAULT NULL COMMENT '经验要求',
    type             VARCHAR(20)           DEFAULT '全职' COMMENT '全职/兼职/实习',
    nature           VARCHAR(20)           DEFAULT '全职' COMMENT '工作性质（前端展示用）',
    tags             VARCHAR(500)         DEFAULT NULL COMMENT '标签，逗号分隔',
    hiring_count     INT                   DEFAULT 1 COMMENT '招聘人数',
    status           TINYINT      NOT NULL DEFAULT 1 COMMENT '1=招聘中 0=已下架',
    audit_status     TINYINT      NOT NULL DEFAULT 0 COMMENT '0=待审核 1=通过 2=拒绝',
    audit_remark     VARCHAR(500)         DEFAULT NULL,
    hot              TINYINT      NOT NULL DEFAULT 0 COMMENT '是否热门',
    color            VARCHAR(20)          DEFAULT NULL COMMENT '前端 logo 背景色',
    publish_time     DATETIME             DEFAULT NULL COMMENT '发布时间',
    create_time      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted          TINYINT      NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    KEY idx_company_id (company_id),
    KEY idx_status (status, audit_status),
    KEY idx_city (city)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='职位表';

-- ==================== 4. 简历表 ====================
CREATE TABLE resume (
    id                   BIGINT       NOT NULL AUTO_INCREMENT,
    user_id              BIGINT       NOT NULL COMMENT '关联 sys_user.id',
    real_name            VARCHAR(50)  NOT NULL,
    gender               TINYINT               DEFAULT NULL COMMENT '0=男 1=女',
    birthday             DATE                  DEFAULT NULL,
    phone                VARCHAR(20)           DEFAULT NULL,
    email                VARCHAR(100)         DEFAULT NULL,
    education            VARCHAR(50)          DEFAULT NULL,
    school               VARCHAR(100)         DEFAULT NULL,
    major                VARCHAR(100)         DEFAULT NULL,
    graduation_year      VARCHAR(10)          DEFAULT NULL,
    skills               TEXT                  DEFAULT NULL,
    self_intro           TEXT                  DEFAULT NULL,
    project_experience   TEXT                  DEFAULT NULL,
    internship_experience TEXT                 DEFAULT NULL,
    avatar               VARCHAR(500)         DEFAULT NULL,
    is_default           TINYINT      NOT NULL DEFAULT 0,
    create_time          DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time          DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted              TINYINT      NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    KEY idx_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='简历表';

-- ==================== 5. 投递记录表 ====================
CREATE TABLE job_apply (
    id          BIGINT   NOT NULL AUTO_INCREMENT,
    job_id      BIGINT   NOT NULL,
    user_id     BIGINT   NOT NULL COMMENT '投递学生 sys_user.id',
    resume_id   BIGINT   NOT NULL,
    company_id  BIGINT   NOT NULL,
    status      TINYINT  NOT NULL DEFAULT 0 COMMENT '0=待处理 1=已查看 2=面试邀请 3=已拒绝 4=已录用',
    remark      VARCHAR(500)      DEFAULT NULL,
    apply_time  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted     TINYINT  NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    KEY idx_job_id (job_id),
    KEY idx_user_id (user_id),
    KEY idx_company_id (company_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='投递记录表';

-- ==================== 6. 职位收藏表 ====================
CREATE TABLE job_favorite (
    id          BIGINT   NOT NULL AUTO_INCREMENT,
    user_id     BIGINT   NOT NULL,
    job_id      BIGINT   NOT NULL,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted     TINYINT  NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    UNIQUE KEY uk_user_job (user_id, job_id),
    KEY idx_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='职位收藏表';

-- ==================== 7. 聊天会话表 ====================
CREATE TABLE chat_session (
    id               BIGINT   NOT NULL AUTO_INCREMENT,
    user1_id         BIGINT   NOT NULL COMMENT '学生 sys_user.id',
    user2_id         BIGINT   NOT NULL COMMENT '企业 sys_user.id',
    company_id       BIGINT            DEFAULT NULL COMMENT '关联 company_info.id',
    status           TINYINT  NOT NULL DEFAULT 0 COMMENT '会话状态 0=进行中 1=已结束',
    last_message     VARCHAR(500)      DEFAULT NULL,
    last_message_time DATETIME        DEFAULT NULL,
    pending_reply_user_id BIGINT       DEFAULT NULL COMMENT '当前等待回复的用户ID',
    reply_warned     TINYINT  NOT NULL DEFAULT 0 COMMENT '当前未回复是否已提醒(3小时)',
    reply_penalized  TINYINT  NOT NULL DEFAULT 0 COMMENT '当前未回复是否已扣分(4小时)',
    unread_count_1   INT      NOT NULL DEFAULT 0 COMMENT 'user1 未读数',
    unread_count_2   INT      NOT NULL DEFAULT 0 COMMENT 'user2 未读数',
    create_time      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted          TINYINT  NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    KEY idx_user1 (user1_id),
    KEY idx_user2 (user2_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='聊天会话表';

-- ==================== 8. 聊天消息表 ====================
CREATE TABLE chat_message (
    id          BIGINT   NOT NULL AUTO_INCREMENT,
    session_id  BIGINT   NOT NULL,
    sender_id   BIGINT   NOT NULL,
    receiver_id BIGINT   NOT NULL,
    content     TEXT     NOT NULL,
    type        VARCHAR(20) NOT NULL DEFAULT 'text' COMMENT 'text/image/file',
    is_read     TINYINT  NOT NULL DEFAULT 0,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted     TINYINT  NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    KEY idx_session_id (session_id),
    KEY idx_receiver_read (receiver_id, is_read)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='聊天消息表';

-- ==================== 9. 系统通知表 ====================
CREATE TABLE notification (
    id          BIGINT   NOT NULL AUTO_INCREMENT,
    user_id       BIGINT   NOT NULL COMMENT '接收人 sys_user.id',
    broadcast_id  BIGINT            DEFAULT NULL COMMENT '所属公告批次 notification_broadcast.id（单用户业务通知为空）',
    title         VARCHAR(200) NOT NULL,
    content     TEXT              DEFAULT NULL,
    type        VARCHAR(20) NOT NULL DEFAULT 'system' COMMENT 'system/interview/job/application',
    link        VARCHAR(500)      DEFAULT NULL COMMENT '点击跳转路径',
    is_read     TINYINT  NOT NULL DEFAULT 0,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted     TINYINT  NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    KEY idx_user_read (user_id, is_read),
    KEY idx_broadcast (broadcast_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统通知表';

-- ==================== 9.1 公告群发记录表 ====================
CREATE TABLE notification_broadcast (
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

-- ==================== 10. 面试表 ====================
CREATE TABLE interview (
    id              BIGINT   NOT NULL AUTO_INCREMENT,
    job_id          BIGINT   NOT NULL,
    company_id      BIGINT   NOT NULL,
    student_user_id BIGINT   NOT NULL COMMENT '学生 sys_user.id',
    apply_id        BIGINT            DEFAULT NULL COMMENT '关联 job_apply.id',
    interview_time  DATETIME NOT NULL COMMENT '面试时间',
    location        VARCHAR(200)      DEFAULT NULL COMMENT '面试地点/会议链接',
    type            VARCHAR(20) NOT NULL DEFAULT 'onsite' COMMENT 'online/onsite/phone',
    status          TINYINT  NOT NULL DEFAULT 0 COMMENT '0=待面试 2=已完成(已评价) 3=已取消',
    remark          VARCHAR(500)      DEFAULT NULL,
    rating          TINYINT           DEFAULT NULL COMMENT '面试评分 1-5',
    eval_result     VARCHAR(20)       DEFAULT NULL COMMENT '评价结论 pass/fail/pending',
    strengths       TEXT              DEFAULT NULL COMMENT '候选人优势',
    weaknesses      TEXT              DEFAULT NULL COMMENT '候选人不足',
    suggestion      TEXT              DEFAULT NULL COMMENT '改进建议',
    eval_time       DATETIME          DEFAULT NULL COMMENT '评价时间',
    create_time     DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time     DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted         TINYINT  NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    KEY idx_job_id (job_id),
    KEY idx_student (student_user_id),
    KEY idx_company (company_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='面试表';

-- ==================== 11. 面经表 ====================
CREATE TABLE interview_experience (
    id                BIGINT   NOT NULL AUTO_INCREMENT,
    user_id           BIGINT   NOT NULL,
    company_name      VARCHAR(100) NOT NULL,
    job_title         VARCHAR(100) NOT NULL,
    experience_content TEXT    NOT NULL COMMENT '面经内容',
    rating            TINYINT          DEFAULT NULL COMMENT '难度评分 1-5',
    tags              VARCHAR(500)     DEFAULT NULL,
    audit_status      TINYINT      NOT NULL DEFAULT 0 COMMENT '0=待审核 1=通过 2=拒绝',
    create_time       DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time       DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted           TINYINT  NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    KEY idx_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='面经表';

-- ==================== 12. 系统设置表 ====================
CREATE TABLE system_settings (
    id          BIGINT   NOT NULL AUTO_INCREMENT,
    setting_key VARCHAR(100) NOT NULL,
    setting_value TEXT             DEFAULT NULL,
    description VARCHAR(500)      DEFAULT NULL,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE KEY uk_key (setting_key)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统设置表';

-- ==================== 13. 操作日志表 ====================
CREATE TABLE operation_log (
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


-- ============================================================
-- 种子数据
-- ============================================================

-- ==================== 用户 ====================
-- 密码均为 123456（BCrypt 加密）
INSERT INTO sys_user (id, username, password, nickname, role, email, phone, avatar, status) VALUES
(1, 'admin',    '$2a$10$m.A5miFVlSV/eExA9nVuueZNNBpL.8QR/i.QjQ4L7I0eNod6zqTNS', '系统管理员', 'ADMIN',   'admin@jobsprout.com',    '13800000000', NULL, 1),
(2, 'student',  '$2a$10$m.A5miFVlSV/eExA9nVuueZNNBpL.8QR/i.QjQ4L7I0eNod6zqTNS', '张同学',     'STUDENT', 'student@jobsprout.com',  '13900000001', NULL, 1),
(3, 'student2', '$2a$10$m.A5miFVlSV/eExA9nVuueZNNBpL.8QR/i.QjQ4L7I0eNod6zqTNS', '李同学',     'STUDENT', 'student2@jobsprout.com', '13900000002', NULL, 1),
(4, 'company',  '$2a$10$m.A5miFVlSV/eExA9nVuueZNNBpL.8QR/i.QjQ4L7I0eNod6zqTNS', '字节跳动',   'COMPANY', 'hr@bytedance.com',       '13700000001', NULL, 1),
(5, 'company2', '$2a$10$m.A5miFVlSV/eExA9nVuueZNNBpL.8QR/i.QjQ4L7I0eNod6zqTNS', '腾讯科技',   'COMPANY', 'hr@tencent.com',         '13700000002', NULL, 1),
(6, 'company3', '$2a$10$m.A5miFVlSV/eExA9nVuueZNNBpL.8QR/i.QjQ4L7I0eNod6zqTNS', '阿里巴巴',   'COMPANY', 'hr@alibaba.com',         '13700000003', NULL, 1);

-- ==================== 角色 ====================
INSERT INTO role (id, role_code, role_name, description, sort_order) VALUES
    (1, 'STUDENT', '普通用户', '学生 / 求职者，可浏览职位、投递简历、管理简历', 1),
    (2, 'COMPANY', '企业',     '企业账号，可发布职位、查看投递、管理招聘', 2),
    (3, 'ADMIN',   '管理员',   '平台管理员，负责审核与系统管理', 3);

-- ==================== 用户角色关联 ====================
INSERT INTO user_role (user_id, role_id)
SELECT id, CASE role WHEN 'STUDENT' THEN 1 WHEN 'COMPANY' THEN 2 WHEN 'ADMIN' THEN 3 END
FROM sys_user
WHERE deleted = 0 AND role IN ('STUDENT', 'COMPANY', 'ADMIN');

-- ==================== 企业信息 ====================
INSERT INTO company_info (id, user_id, company_name, logo, industry, size, description, address, website, contact_name, contact_phone, contact_email, status, audit_status) VALUES
(1, 4, '字节跳动', NULL, '互联网', '10000人以上', '字节跳动是一家以技术驱动的互联网公司，致力于通过技术创新为用户创造价值。', '北京市海淀区中关村', 'https://bytedance.com', '王HR', '13700000001', 'hr@bytedance.com', 1, 1),
(2, 5, '腾讯科技', NULL, '互联网', '10000人以上', '腾讯是中国领先的互联网增值服务提供商，为亿万用户提供优质服务。', '深圳市南山区科技园', 'https://tencent.com', '刘HR', '13700000002', 'hr@tencent.com', 1, 1),
(3, 6, '阿里巴巴', NULL, '电商/互联网', '10000人以上', '阿里巴巴集团经营多项业务，以便捷、安全、高效的方式赋能全球零售贸易。', '杭州市余杭区', 'https://alibaba.com', '陈HR', '13700000003', 'hr@alibaba.com', 1, 1);

-- ==================== 职位 ====================
INSERT INTO job (id, company_id, title, description, responsibilities, requirements, bonus, salary, salary_min, salary_max, location, city, education, experience, type, nature, tags, hiring_count, status, audit_status, hot, color, publish_time) VALUES
(1, 1, 'Java后端开发工程师', '负责公司核心业务系统的后端开发，参与高并发、高可用架构设计。',
    '["负责核心业务系统后端开发", "参与系统架构设计和技术选型", "编写高质量代码，保证系统稳定性"]',
    '["本科及以上学历，计算机相关专业", "3年以上Java开发经验", "熟悉Spring Boot/Cloud微服务框架", "熟悉MySQL、Redis等中间件"]',
    '["有大厂经验优先", "有开源项目贡献优先"]',
    '25-45K', 25, 45, '北京·海淀区', '北京', '本科', '3-5年', '全职', '全职', 'Java,Spring Boot,微服务,高并发', 5, 1, 1, 1, '#4CAF50', '2026-10-01 10:00:00'),
(2, 1, '前端开发工程师', '负责公司产品Web前端开发，打造极致用户体验。',
    '["负责Web前端开发", "与产品经理、设计师协作实现产品功能", "优化前端性能和用户体验"]',
    '["本科及以上学历", "2年以上前端开发经验", "熟练掌握Vue3/React", "熟悉TypeScript、Webpack"]',
    '["有跨端开发经验优先"]',
    '20-35K', 20, 35, '北京·海淀区', '北京', '本科', '3-5年', '全职', '全职', 'Vue,React,TypeScript', 3, 1, 1, 1, '#2196F3', '2026-10-02 10:00:00'),
(3, 2, 'iOS开发工程师', '负责腾讯系产品iOS客户端开发。',
    '["负责iOS客户端开发", "参与产品技术方案设计", "持续优化客户端性能"]',
    '["本科及以上学历", "3年以上iOS开发经验", "熟练Swift/Objective-C", "了解音视频处理优先"]',
    '[]',
    '25-50K', 25, 50, '深圳·南山区', '深圳', '本科', '3-5年', '全职', '全职', 'iOS,Swift,音视频', 2, 1, 1, 0, '#FF9800', '2026-10-03 10:00:00'),
(4, 2, '数据分析师', '负责产品数据分析，驱动业务增长。',
    '["搭建数据分析指标体系", "进行用户行为分析", "输出数据报告支持业务决策"]',
    '["本科及以上学历", "2年以上数据分析经验", "熟练SQL、Python", "了解机器学习优先"]',
    '["有互联网行业经验优先"]',
    '18-30K', 18, 30, '深圳·南山区', '深圳', '本科', '1-3年', '全职', '全职', '数据分析,SQL,Python', 3, 1, 1, 0, '#9C27B0', '2026-10-04 10:00:00'),
(5, 3, 'Java技术专家', '负责阿里云核心中间件研发，参与万亿级流量系统设计。',
    '["负责核心中间件研发", "解决高并发、高可用技术难题", "参与技术架构演进"]',
    '["本科及以上学历", "5年以上Java开发经验", "深入理解JVM、并发编程", "有分布式系统设计经验"]',
    '["有中间件开发经验优先", "有论文/专利优先"]',
    '40-80K', 40, 80, '杭州·余杭区', '杭州', '本科', '5-10年', '全职', '全职', 'Java,中间件,分布式,高并发', 2, 1, 1, 1, '#F44336', '2026-10-05 10:00:00'),
(6, 1, '产品经理（社招）', '负责字节系产品规划与设计，驱动产品迭代。',
    '["负责产品规划与设计", "协调资源推动产品落地", "通过数据驱动产品迭代"]',
    '["本科及以上学历", "3年以上产品经验", "有社交/内容产品经验优先", "数据驱动思维"]',
    '[]',
    '25-40K', 25, 40, '北京·海淀区', '北京', '本科', '3-5年', '全职', '全职', '产品经理,数据驱动', 2, 1, 1, 0, '#607D8B', '2026-10-06 10:00:00'),
(7, 2, '测试开发工程师', '负责腾讯系产品质量保障体系搭建。',
    '["搭建自动化测试框架", "设计测试方案并执行", "推动质量流程优化"]',
    '["本科及以上学历", "2年以上测试开发经验", "熟练Python/Java", "熟悉自动化测试工具"]',
    '[]',
    '18-30K', 18, 30, '深圳·南山区', '深圳', '本科', '1-3年', '全职', '全职', '测试,自动化,Python', 3, 1, 1, 0, '#795548', '2026-10-07 10:00:00'),
(8, 3, '算法工程师', '负责推荐系统、搜索排序等核心算法研发。',
    '["负责推荐/搜索算法研发", "优化模型效果", "参与算法架构设计"]',
    '["硕士及以上学历", "2年以上算法经验", "熟练Python/C++", "熟悉深度学习框架"]',
    '["有顶会论文优先"]',
    '35-70K', 35, 70, '杭州·余杭区', '杭州', '硕士', '3-5年', '全职', '全职', '算法,推荐系统,深度学习', 2, 1, 1, 1, '#3F51B5', '2026-10-08 10:00:00'),
(9, 1, '运维开发工程师（实习）', '字节跳动基础架构部实习，参与容器化平台开发。',
    '["参与K8s平台开发", "维护CI/CD流水线", "编写运维自动化脚本"]',
    '["本科在读或以上", "了解Linux/Docker/K8s", "熟悉Python或Go", "每周实习4天以上"]',
    '[]',
    '300-400/天', 3, 4, '北京·海淀区', '北京', '本科', '不限', '实习', '实习', '运维,Docker,K8s,实习', 2, 1, 1, 0, '#009688', '2026-10-10 10:00:00'),
(10, 3, '大数据开发工程师', '负责阿里数据平台建设，处理PB级数据。',
    '["负责大数据平台开发", "优化数据处理性能", "参与数据仓库建设"]',
    '["本科及以上学历", "3年以上大数据经验", "熟练Spark/Flink/Hive", "熟悉Hadoop生态"]',
    '[]',
    '30-55K', 30, 55, '杭州·余杭区', '杭州', '本科', '3-5年', '全职', '全职', '大数据,Spark,Flink,Hive', 3, 1, 1, 0, '#FF5722', '2026-10-12 10:00:00');

-- ==================== 简历 ====================
INSERT INTO resume (id, user_id, real_name, gender, birthday, phone, email, education, school, major, graduation_year, skills, self_intro, project_experience, internship_experience, avatar, is_default) VALUES
(1, 2, '张三', 0, '2000-05-15', '13900000001', 'student@jobsprout.com', '本科', '华中科技大学', '计算机科学与技术', '2024', 'Java,Spring Boot,Vue,MySQL,Redis', '热爱编程，有较强的学习能力和团队合作精神，在校期间多次获得奖学金。', '校园二手交易平台：基于Spring Boot + Vue开发，实现商品发布、搜索、交易功能，支持微信支付。', '字节跳动后端开发实习3个月，参与推荐系统数据处理模块。', NULL, 1),
(2, 3, '李四', 1, '2001-08-20', '13900000002', 'student2@jobsprout.com', '硕士', '武汉大学', '软件工程', '2025', 'Python,数据分析,SQL,机器学习', '对数据驱动有热情，擅长从数据中挖掘价值，有丰富的数据分析项目经验。', '电商用户行为分析项目：基于Python + Pandas分析用户购买路径，输出可视化报告。', '腾讯数据分析实习，负责核心产品指标监控。', NULL, 1);

-- ==================== 投递记录 ====================
INSERT INTO job_apply (id, job_id, user_id, resume_id, company_id, status, remark, apply_time) VALUES
(1, 1, 2, 1, 1, 1, NULL, '2026-10-10 14:00:00'),
(2, 2, 2, 1, 1, 0, NULL, '2026-10-11 09:00:00'),
(3, 5, 2, 1, 3, 2, '简历匹配度高，安排面试', '2026-10-09 16:00:00'),
(4, 4, 3, 2, 2, 0, NULL, '2026-10-12 10:00:00'),
(5, 7, 3, 2, 2, 3, '岗位经验不匹配', '2026-10-08 11:00:00');

-- ==================== 职位收藏 ====================
INSERT INTO job_favorite (user_id, job_id) VALUES
(2, 3),
(2, 8),
(3, 1),
(3, 5);

-- ==================== 聊天会话 ====================
INSERT INTO chat_session (id, user1_id, user2_id, company_id, last_message, last_message_time, unread_count_1, unread_count_2) VALUES
(1, 2, 4, 1, '你好，我们对你很感兴趣，方便聊聊吗？', '2026-10-12 15:00:00', 1, 0),
(2, 3, 5, 2, '已收到你的简历，后续会安排面试。', '2026-10-11 10:00:00', 0, 0),
(3, 2, 6, 3, '面试时间初步定为周五下午，可以吗？', '2026-10-10 14:00:00', 2, 0);

-- ==================== 聊天消息 ====================
INSERT INTO chat_message (id, session_id, sender_id, receiver_id, content, type, is_read, create_time) VALUES
(1, 1, 4, 2, '你好，我是字节跳动的HR，看到你的简历很匹配我们的Java岗位。', 'text', 1, '2026-10-12 14:00:00'),
(2, 1, 2, 4, '您好！非常感谢，我对这个岗位很感兴趣。', 'text', 1, '2026-10-12 14:05:00'),
(3, 1, 4, 2, '方便聊聊你的项目经验吗？', 'text', 1, '2026-10-12 14:10:00'),
(4, 1, 2, 4, '可以的，我在校期间做过一个二手交易平台，用Spring Boot + Vue实现的。', 'text', 1, '2026-10-12 14:15:00'),
(5, 1, 4, 2, '听起来不错，我们对你很感兴趣，方便聊聊吗？', 'text', 0, '2026-10-12 15:00:00'),
(6, 2, 5, 3, '你好，已收到你的简历，后续会安排面试。', 'text', 1, '2026-10-11 10:00:00'),
(7, 3, 6, 2, '你好，面试时间初步定为周五下午，可以吗？', 'text', 0, '2026-10-10 14:00:00'),
(8, 3, 6, 2, '另外，面试方式是视频面试，届时会发会议链接给你。', 'text', 0, '2026-10-10 14:01:00');

-- ==================== 系统通知 ====================
INSERT INTO notification (id, user_id, title, content, type, link, is_read) VALUES
(1, 2, '投递进度更新', '你投递的「Java后端开发工程师」已被查看', 'application', '/applications/1', 0),
(2, 2, '面试邀请', '恭喜！你已收到字节跳动的面试邀请，请及时确认。', 'interview', '/interviews', 0),
(3, 2, '系统公告', '欢迎加入职芽平台！完善简历可获得更多推荐。', 'system', NULL, 1),
(4, 3, '投递结果', '很遗憾，你投递的「测试开发工程师」未通过筛选', 'application', '/applications/5', 0),
(5, 3, '系统公告', '欢迎加入职芽平台！完善简历可获得更多推荐。', 'system', NULL, 1),
(6, 4, '新投递提醒', '收到新的投递：张三投递了「前端开发工程师」', 'application', '/company/resumes', 0),
(7, 5, '新投递提醒', '收到新的投递：李四投递了「数据分析师」', 'application', '/company/resumes', 1);

-- ==================== 面试 ====================
INSERT INTO interview (id, job_id, company_id, student_user_id, apply_id, interview_time, location, type, status, remark) VALUES
(1, 5, 3, 2, 3, '2026-10-18 14:00:00', '腾讯会议：123-456-789', 'online', 0, '第一轮技术面试，请准备Java基础和项目经验'),
(2, 1, 1, 2, 1, '2026-10-20 10:00:00', '北京市海淀区中关村软件楼3层', 'onsite', 0, '现场面试，请携带身份证');

-- ==================== 面经 ====================
INSERT INTO interview_experience (id, user_id, company_name, job_title, experience_content, rating, tags) VALUES
(1, 2, '字节跳动', 'Java后端开发', '面试分为三轮：一轮技术基础，主要问Java集合、多线程、JVM；二轮项目经验，深入问了我在二手交易平台中的架构设计；三轮HR面，主要聊职业规划。整体体验很好，面试官很专业。', 4, 'Java,字节跳动,后端'),
(2, 3, '腾讯', '数据分析', '面试流程：笔试+两轮面试。笔试考SQL和统计学基础；一面问了AB测试和指标体系设计；二面是主管面，给了实际业务场景让分析。建议提前准备SQL和业务理解。', 3, '数据分析,腾讯,SQL'),
(3, 2, '阿里巴巴', 'Java技术专家', '面试非常硬核，一共四轮。一轮 coding+系统设计；二轮深挖中间件原理，问了RocketMQ和Sentinel源码；三轮架构设计，要求画系统架构图；HR面聊薪资和motivation。建议深入理解分布式。', 5, 'Java,阿里,中间件,分布式');

-- ==================== 系统设置 ====================
INSERT INTO system_settings (setting_key, setting_value, description) VALUES
('site_name',             'JobSprout 职芽',           '站点名称'),
('icp',                   '',                          'ICP 备案号'),
('contact_email',         'support@jobsprout.com',     '联系邮箱'),
('job_audit_enabled',     '1',                         '职位发布是否需要审核 1=是 0=否'),
('company_audit_enabled', '1',                         '企业注册是否需要审核 1=是 0=否'),
('max_resume_count',      '5',                         '每人最多简历数量'),
('default_page_size',     '10',                        '默认分页大小');

-- ==================== 重置自增 ID ====================
ALTER TABLE sys_user             AUTO_INCREMENT = 100;
ALTER TABLE company_info         AUTO_INCREMENT = 100;
ALTER TABLE job                  AUTO_INCREMENT = 100;
ALTER TABLE resume               AUTO_INCREMENT = 100;
ALTER TABLE job_apply            AUTO_INCREMENT = 100;
ALTER TABLE job_favorite         AUTO_INCREMENT = 100;
ALTER TABLE chat_session         AUTO_INCREMENT = 100;
ALTER TABLE chat_message         AUTO_INCREMENT = 100;
ALTER TABLE notification         AUTO_INCREMENT = 100;
ALTER TABLE notification_broadcast AUTO_INCREMENT = 100;
ALTER TABLE operation_log         AUTO_INCREMENT = 100;
ALTER TABLE interview            AUTO_INCREMENT = 100;
-- 种子面经默认审核通过
UPDATE interview_experience SET audit_status = 1;

ALTER TABLE interview_experience AUTO_INCREMENT = 100;

-- ==================== 功能增强补充表（Offer / 面经社区 / 信誉度 / AI / 技能 / 消息增强） ====================
CREATE TABLE IF NOT EXISTS offer (
    id BIGINT NOT NULL AUTO_INCREMENT,
    apply_id BIGINT DEFAULT NULL,
    job_id BIGINT NOT NULL,
    company_id BIGINT NOT NULL,
    student_user_id BIGINT NOT NULL,
    position VARCHAR(100) NOT NULL,
    salary VARCHAR(100) DEFAULT NULL,
    onboard_date DATE DEFAULT NULL,
    deadline DATE DEFAULT NULL,
    status TINYINT NOT NULL DEFAULT 0 COMMENT '0=待接受 1=已接受 2=已拒绝 3=已过期',
    remark TEXT DEFAULT NULL,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT NOT NULL DEFAULT 0,
    PRIMARY KEY (id), KEY idx_offer_student (student_user_id), KEY idx_offer_company (company_id), KEY idx_offer_apply (apply_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Offer 发放与接受记录';

CREATE TABLE IF NOT EXISTS experience_like (
    id BIGINT NOT NULL AUTO_INCREMENT, experience_id BIGINT NOT NULL, user_id BIGINT NOT NULL,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id), UNIQUE KEY uk_exp_like (experience_id, user_id), KEY idx_exp_like_exp (experience_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='面经点赞';

CREATE TABLE IF NOT EXISTS experience_comment (
    id BIGINT NOT NULL AUTO_INCREMENT, experience_id BIGINT NOT NULL, user_id BIGINT NOT NULL,
    content VARCHAR(500) NOT NULL, create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP, deleted TINYINT NOT NULL DEFAULT 0,
    PRIMARY KEY (id), KEY idx_exp_comment_exp (experience_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='面经评论';

CREATE TABLE IF NOT EXISTS credit_record (
    id BIGINT NOT NULL AUTO_INCREMENT, user_id BIGINT NOT NULL,
    target_type VARCHAR(20) NOT NULL COMMENT 'user/company', target_id BIGINT NOT NULL,
    change_value INT NOT NULL, balance_after INT NOT NULL, reason VARCHAR(200) NOT NULL, source VARCHAR(50) DEFAULT NULL,
    appeal_status TINYINT NOT NULL DEFAULT 0 COMMENT '0=无申诉 1=待审核 2=通过 3=驳回',
    appeal_reason VARCHAR(500) DEFAULT NULL, handle_remark VARCHAR(500) DEFAULT NULL,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP, handle_time DATETIME DEFAULT NULL,
    PRIMARY KEY (id), KEY idx_credit_user (user_id), KEY idx_credit_target (target_type, target_id), KEY idx_credit_appeal (appeal_status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='信誉度变更记录与申诉';

CREATE TABLE IF NOT EXISTS ai_interview (
    id BIGINT NOT NULL AUTO_INCREMENT, user_id BIGINT NOT NULL, job_title VARCHAR(100) NOT NULL,
    company_name VARCHAR(100) DEFAULT NULL, direction VARCHAR(50) DEFAULT NULL,
    questions TEXT NOT NULL, answers TEXT DEFAULT NULL, total_score INT DEFAULT NULL, report TEXT DEFAULT NULL,
    status TINYINT NOT NULL DEFAULT 0 COMMENT '0=进行中 1=已完成',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP, update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id), KEY idx_ai_interview_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='AI 模拟面试会话';

CREATE TABLE IF NOT EXISTS resume_report (
    id BIGINT NOT NULL AUTO_INCREMENT, user_id BIGINT NOT NULL, resume_id BIGINT DEFAULT NULL, target_job VARCHAR(100) DEFAULT NULL,
    score INT NOT NULL, dimensions TEXT NOT NULL, strengths TEXT DEFAULT NULL, weaknesses TEXT DEFAULT NULL, suggestions TEXT DEFAULT NULL,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id), KEY idx_resume_report_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='AI 简历诊断报告';

CREATE TABLE IF NOT EXISTS user_skill (
    id BIGINT NOT NULL AUTO_INCREMENT, user_id BIGINT NOT NULL, skill_name VARCHAR(50) NOT NULL,
    level TINYINT NOT NULL DEFAULT 3 COMMENT '1-5 熟练度', category VARCHAR(50) DEFAULT NULL,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id), UNIQUE KEY uk_user_skill (user_id, skill_name), KEY idx_skill_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户技能标签';

ALTER TABLE interview_experience
    ADD COLUMN is_anonymous TINYINT NOT NULL DEFAULT 0 COMMENT '是否匿名发布',
    ADD COLUMN like_count INT NOT NULL DEFAULT 0, ADD COLUMN comment_count INT NOT NULL DEFAULT 0,
    ADD COLUMN view_count INT NOT NULL DEFAULT 0;

ALTER TABLE chat_message
    ADD COLUMN reply_to BIGINT DEFAULT NULL COMMENT '引用的消息ID',
    ADD COLUMN recalled TINYINT NOT NULL DEFAULT 0 COMMENT '是否已撤回',
    ADD COLUMN delivered TINYINT NOT NULL DEFAULT 0 COMMENT '是否已送达';
