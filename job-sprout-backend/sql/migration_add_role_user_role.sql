-- 角色体系改造：新增 role 角色表 + user_role 用户角色关联表（存量库迁移）
-- 新建库直接使用 init.sql（已含此结构），无需执行本脚本。
-- 说明：sys_user.role 冗余字段保留，业务代码继续读取；注册时双写 role 字段与 user_role 关联。

-- ==================== 1. 角色表 ====================
CREATE TABLE IF NOT EXISTS role (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '角色ID',
    role_code   VARCHAR(20)  NOT NULL COMMENT '角色标识：STUDENT 普通用户 / COMPANY 企业 / ADMIN 管理员',
    role_name   VARCHAR(50)  NOT NULL COMMENT '角色名称',
    description VARCHAR(200)          DEFAULT NULL COMMENT '角色描述',
    sort_order  INT          NOT NULL DEFAULT 0 COMMENT '排序',
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_role_code (role_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

-- ==================== 2. 用户角色关联表 ====================
CREATE TABLE IF NOT EXISTS user_role (
    id          BIGINT   NOT NULL AUTO_INCREMENT COMMENT '主键',
    user_id     BIGINT   NOT NULL COMMENT '用户ID（sys_user.id）',
    role_id     BIGINT   NOT NULL COMMENT '角色ID（role.id）',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_user_role (user_id, role_id),
    KEY idx_role_id (role_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户角色关联表';

-- ==================== 3. 初始化三种角色 ====================
INSERT INTO role (id, role_code, role_name, description, sort_order) VALUES
    (1, 'STUDENT', '普通用户', '学生 / 求职者，可浏览职位、投递简历、管理简历', 1),
    (2, 'COMPANY', '企业',     '企业账号，可发布职位、查看投递、管理招聘', 2),
    (3, 'ADMIN',   '管理员',   '平台管理员，负责审核与系统管理', 3)
ON DUPLICATE KEY UPDATE role_name = VALUES(role_name), description = VALUES(description), sort_order = VALUES(sort_order);

-- ==================== 4. 迁移存量数据：按 sys_user.role 建立关联 ====================
INSERT INTO user_role (user_id, role_id)
SELECT u.id, r.id
FROM sys_user u
JOIN role r ON r.role_code = u.role
WHERE u.deleted = 0
ON DUPLICATE KEY UPDATE user_id = user_id;
