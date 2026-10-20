-- 企业设置：company_info 表新增 city、intro 列（存量库迁移）
-- 新建库直接使用 init.sql 即可，无需执行本脚本。

ALTER TABLE company_info
    ADD COLUMN city VARCHAR(50)  DEFAULT NULL COMMENT '所在城市' AFTER address,
    ADD COLUMN intro VARCHAR(200) DEFAULT NULL COMMENT '一句话简介' AFTER city;
