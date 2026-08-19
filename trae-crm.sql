-- =========================================================
-- TRAE CRM 数据库初始化脚本
-- 数据库：trae-crm（已创建）
-- 环境：MySQL 8.0 / InnoDB / utf8mb4
-- 注意：本脚本会删除并重建以下业务表。
-- =========================================================

USE `trae-crm`;

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- 按依赖关系删除表，保证脚本可以重复执行。
DROP TABLE IF EXISTS opportunities;
DROP TABLE IF EXISTS role_perm;
DROP TABLE IF EXISTS user_role;
DROP TABLE IF EXISTS perms;
DROP TABLE IF EXISTS roles;
DROP TABLE IF EXISTS users;
DROP TABLE IF EXISTS customers;

-- =========================================================
-- 1. 用户表
-- =========================================================

CREATE TABLE users (
    id bigint NOT NULL AUTO_INCREMENT,
    email varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
    password varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
    name varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
    company varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
    phone varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
    created_at datetime NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id) USING BTREE,
    UNIQUE INDEX email (email ASC) USING BTREE,
    INDEX idx_users_email (email ASC) USING BTREE
) ENGINE = InnoDB
  AUTO_INCREMENT = 9
  CHARACTER SET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci
  ROW_FORMAT = Dynamic;

INSERT INTO users (
    id, email, password, name, company, phone, created_at, updated_at
) VALUES
    (1, 'admin@elcrms.com', 'e10adc3949ba59abbe56e057f20f883e', ' 系统管理员 ', 'ELCRMS 科技 ', '13800000001', '2025-09-01 09:00:00', '2026-07-26 22:40:21'),
    (2, 'director@elcrms.com', '$2a$10$6/pWZQiz6z4Zlr04h3ppDOMo33vWq0VSmbpII8l88EcOsB6ty9CfO', ' 陈总监 ', 'ELCRMS 科技 ', '13800000002', '2025-09-01 09:00:00', '2026-07-24 16:27:41'),
    (3, 'manager@elcrms.com', '$2a$10$6/pWZQiz6z4Zlr04h3ppDOMo33vWq0VSmbpII8l88EcOsB6ty9CfO', ' 刘经理 ', 'ELCRMS 科技 ', '13800000003', '2025-09-02 09:00:00', '2026-07-24 16:27:42'),
    (4, 'sales1@elcrms.com', '$2a$10$6/pWZQiz6z4Zlr04h3ppDOMo33vWq0VSmbpII8l88EcOsB6ty9CfO', ' 张销售 ', 'ELCRMS 科技 ', '13800000004', '2025-09-03 09:00:00', '2026-07-24 16:27:49'),
    (5, 'sales2@elcrms.com', '$2a$10$6/pWZQiz6z4Zlr04h3ppDOMo33vWq0VSmbpII8l88EcOsB6ty9CfO', ' 李销售 ', 'ELCRMS 科技 ', '13800000005', '2025-09-03 09:00:00', '2026-07-24 16:27:52'),
    (6, 'customer1@example.com', '$2a$10$6/pWZQiz6z4Zlr04h3ppDOMo33vWq0VSmbpII8l88EcOsB6ty9CfO', ' 王客户 ', ' 星河贸易公司 ', '13800000006', '2025-10-01 09:00:00', '2026-07-24 16:27:57'),
    (7, '11@11.com', 'e10adc3949ba59abbe56e057f20f883e', '11', '11', '13300133000', '2026-07-24 12:18:47', '2026-07-27 11:27:31'),
    (8, '1@1.com', 'e10adc3949ba59abbe56e057f20f883e', '22', '22', '13322222222', '2026-07-24 15:35:38', '2026-07-24 15:35:38');

-- =========================================================
-- 2. 角色表
-- =========================================================

CREATE TABLE roles (
    id bigint NOT NULL AUTO_INCREMENT,
    name varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
    `key` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
    PRIMARY KEY (id) USING BTREE
) ENGINE = InnoDB
  AUTO_INCREMENT = 6
  CHARACTER SET = utf8mb4
  COLLATE = utf8mb4_unicode_ci
  ROW_FORMAT = Dynamic;

INSERT INTO roles (id, name, `key`) VALUES
    (1, ' 系统管理员 ', 'admin'),
    (2, ' 销售人员 ', 'sales'),
    (3, ' 销售经理 ', 'manager'),
    (4, ' 销售总监 ', 'director'),
    (5, ' 客户 ', 'customer');

-- =========================================================
-- 3. 权限表
-- =========================================================

CREATE TABLE perms (
    id bigint NOT NULL AUTO_INCREMENT,
    name varchar(25) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
    url varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
    PRIMARY KEY (id) USING BTREE
) ENGINE = InnoDB
  AUTO_INCREMENT = 3
  CHARACTER SET = utf8mb4
  COLLATE = utf8mb4_unicode_ci
  ROW_FORMAT = Dynamic;

-- rules.md 中没有提供 perms 表的原始 INSERT 数据，因此这里不虚构权限记录。

-- =========================================================
-- 4. 用户角色关系表
-- =========================================================

CREATE TABLE user_role (
    id bigint NOT NULL AUTO_INCREMENT,
    user_id bigint NULL DEFAULT NULL,
    role_id bigint NULL DEFAULT NULL,
    PRIMARY KEY (id) USING BTREE
) ENGINE = InnoDB
  AUTO_INCREMENT = 3
  CHARACTER SET = utf8mb4
  COLLATE = utf8mb4_unicode_ci
  ROW_FORMAT = Dynamic;

INSERT INTO user_role (id, user_id, role_id) VALUES
    (1, 7, 4),
    (2, 8, 2);

-- =========================================================
-- 5. 角色权限关系表
-- =========================================================

CREATE TABLE role_perm (
    id bigint NOT NULL AUTO_INCREMENT,
    role_id bigint NULL DEFAULT NULL,
    perm_id bigint NULL DEFAULT NULL,
    PRIMARY KEY (id) USING BTREE
) ENGINE = InnoDB
  AUTO_INCREMENT = 3
  CHARACTER SET = utf8mb4
  COLLATE = utf8mb4_unicode_ci
  ROW_FORMAT = Dynamic;

INSERT INTO role_perm (id, role_id, perm_id) VALUES
    (1, 2, 1);

-- =========================================================
-- 6. 客户表
-- =========================================================

CREATE TABLE customers (
    id bigint NOT NULL AUTO_INCREMENT,
    name varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
    company varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
    email varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
    phone varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
    status varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT 'potential',
    total_sales decimal(15, 2) NULL DEFAULT 0.00,
    points int NULL DEFAULT 0,
    version bigint NULL DEFAULT 0,
    last_contact date NULL DEFAULT NULL,
    created_at datetime NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id) USING BTREE,
    UNIQUE INDEX email (email ASC) USING BTREE,
    INDEX idx_customers_email (email ASC) USING BTREE,
    INDEX idx_customers_status (status ASC) USING BTREE
) ENGINE = InnoDB
  AUTO_INCREMENT = 10
  CHARACTER SET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci
  ROW_FORMAT = Dynamic;

INSERT INTO customers (
    id, name, company, email, phone, status, total_sales, points,
    version, last_contact, created_at, updated_at
) VALUES
    (1, ' 李明 ', ' 华为技术有限公司 ', 'liming@huawei.com', '13911110001', 'active', 580000.00, 5300, 0, '2026-05-20', '2025-10-10 10:00:00', '2026-07-23 15:02:30'),
    (2, ' 赵芳 ', ' 腾讯科技 ', 'zhaofang@tencent.com', '13911110002', 'active', 320000.00, 3200, 0, '2026-05-18', '2025-10-15 10:00:00', '2026-05-18 11:00:00'),
    (3, ' 孙强 ', ' 阿里巴巴 ', 'sunqiang@alibaba.com', '13911110003', 'potential', 0.00, 0, 0, '2026-04-10', '2026-01-05 10:00:00', '2026-04-10 09:00:00'),
    (4, ' 周敏 ', ' 字节跳动 ', 'zhoumin@bytedance.com', '13911110004', 'active', 210000.00, 2100, 0, '2026-05-15', '2025-11-01 10:00:00', '2026-05-15 14:00:00'),
    (5, ' 王客户 ', ' 星河贸易公司 ', 'customer1@example.com', '13800000006', 'active', 86000.00, 860, 0, '2026-05-22', '2025-10-01 10:00:00', '2026-05-22 10:00:00'),
    (6, ' 陈静 ', ' 京东集团 ', 'chenjing@jd.com', '13911110005', 'inactive', 45000.00, 350, 0, '2025-12-20', '2025-08-01 10:00:00', '2026-07-23 15:02:30'),
    (7, '112', '112', '112@1.com', '13311111112', 'active', 2.00, 2, 0, '2026-08-02', '2026-08-06 23:03:20', '2026-08-06 23:07:53'),
    (8, '22', '22', '11@11.cn', '13311111111', 'potential', 2.00, 2, 0, '2026-08-02', '2026-08-07 09:44:18', '2026-08-07 09:44:49'),
    (9, '331', '331', '331@3.com', '13311111113', 'inactive', 33.00, 33, 0, '2026-08-02', '2026-08-07 17:03:07', '2026-08-07 17:20:50');

-- =========================================================
-- 7. 商机表
-- =========================================================

CREATE TABLE opportunities (
    id bigint NOT NULL AUTO_INCREMENT,
    title varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
    customer_id bigint NOT NULL,
    value decimal(15, 2) NOT NULL,
    status varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT 'lead',
    probability int NOT NULL DEFAULT 0,
    expected_close_date date NOT NULL,
    created_date date NULL DEFAULT NULL,
    assigned_to varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
    created_at datetime NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id) USING BTREE,
    INDEX idx_opportunities_customer_id (customer_id ASC) USING BTREE,
    INDEX idx_opportunities_status (status ASC) USING BTREE,
    CONSTRAINT fk_opportunities_customer
        FOREIGN KEY (customer_id)
        REFERENCES customers (id)
        ON DELETE CASCADE
        ON UPDATE RESTRICT
) ENGINE = InnoDB
  AUTO_INCREMENT = 11
  CHARACTER SET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci
  ROW_FORMAT = Dynamic;

INSERT INTO opportunities (
    id, title, customer_id, value, status, probability,
    expected_close_date, created_date, assigned_to, created_at, updated_at
) VALUES
    (1, ' 华为企业软件升级项目 ', 1, 280000.00, 'won', 100, '2026-03-15', '2025-11-01', ' 张销售 ', '2025-11-01 10:00:00', '2026-03-15 18:00:00'),
    (2, ' 华为云服务年度采购 ', 1, 300000.00, 'negotiation', 75, '2026-06-30', '2026-02-01', ' 张销售 ', '2026-02-01 10:00:00', '2026-05-20 10:00:00'),
    (3, ' 腾讯 CRM 系统定制开发 ', 2, 180000.00, 'won', 100, '2026-02-20', '2025-12-01', ' 李销售 ', '2025-12-01 10:00:00', '2026-02-20 16:00:00'),
    (4, ' 腾讯数据分析平台 ', 2, 140000.00, 'proposal', 55, '2026-07-15', '2026-03-10', ' 李销售 ', '2026-03-10 10:00:00', '2026-05-10 10:00:00'),
    (5, ' 阿里巴巴潜在新客户线索 ', 3, 95000.00, 'lead', 15, '2026-08-30', '2026-04-10', ' 张销售 ', '2026-04-10 10:00:00', '2026-04-10 10:00:00'),
    (6, ' 字节跳动技术支持服务 ', 4, 120000.00, 'won', 100, '2026-04-25', '2026-01-15', ' 张销售 ', '2026-01-15 10:00:00', '2026-04-25 12:00:00'),
    (7, ' 字节跳动 SaaS 平台合作 ', 4, 90000.00, 'qualified', 35, '2026-09-10', '2026-05-01', ' 李销售 ', '2026-05-01 10:00:00', '2026-05-18 10:00:00'),
    (8, ' 星河贸易积分商城对接 ', 5, 86000.00, 'won', 100, '2026-01-20', '2025-10-15', ' 李销售 ', '2025-10-15 10:00:00', '2026-01-20 14:00:00'),
    (9, ' 京东集团历史维护项目 ', 6, 45000.00, 'lost', 0, '2025-11-30', '2025-09-01', ' 张销售 ', '2025-09-01 10:00:00', '2025-11-30 10:00:00'),
    (10, ' 华为二次扩容咨询 ', 1, 150000.00, 'proposal', 55, '2026-08-01', '2026-04-01', ' 李销售 ', '2026-04-01 10:00:00', '2026-05-01 10:00:00');

SET FOREIGN_KEY_CHECKS = 1;

-- 初始化结果：
-- users=8、roles=5、perms=0、user_role=2、role_perm=1、customers=9、opportunities=10。
