# CRM项目全局开发规则
> 重要：去除用户管理模块，**不要生成用户管理页面、用户管理业务接口**，只保留注册登录鉴权。
> 智能客服架构：SpringBoot主后端HTTP调用独立Python‑FastAPI RAG服务，Redis‑Stack作为向量知识库；前端只访问SpringBoot接口，不直连Python。

## Java后端(crm‑backend)硬性约束
1. 技术栈 SpringBoot4.0.7 + mybatis-spring-boot-starter4.0.1+ MySQL8.0 + JWT hutool,Lombok，禁止MyBatis‑Plus；手写MyBatis XML。
2. 严格分层 Controller → Service接口&Impl → Mapper接口+XML；使用DTO接收入参，Entity数据库实体，禁止直接把Entity返回前端,禁止跨层调用。
3. 统一返回对象Result<T>
```json
{"code":字符串状态码,"msg":"提示信息","data":业务泛型数据}
```
状态码约定：200 成功，401 未登录，400 参数错误，500 业务异常。
密码MD5加密。
4. 登录拦截器LoginInterceptor，JWT token放请求头key=token；配置拦截器注册类；配置白名单。
5. Mapper使用XML写SQL，PageHelper分页；乐观锁version字段；逻辑软删除。
6. 注释完整，类、关键方法写注释。
7. 命名规范：类名 UpperCamelCase 大驼峰；变量 / DTO 字段 lowerCamelCase 小驼峰；数据库表下划线命名。
8. 事务注解统一：@Transactional(rollbackFor = Exception.class)。
9. Controller 层使用@Validated参数校验；禁止 Entity 直接接收前端入参；DTO 入参、VO 返回给前端。
10. MySQL8.0 InnoDB utf8mb4；直接使用已提供 SQL 脚本：users、roles、user_role、perms、role_perm、customers、opportunities。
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
UNIQUE INDEX email(email ASC) USING BTREE,
INDEX idx_customers_email(email ASC) USING BTREE,
INDEX idx_customers_status(status ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 10 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;
-- Records of customers
INSERT INTO customers VALUES (1, ' 李明 ', ' 华为技术有限公司 ', 'liming@huawei.com', '13911110001', 'active', 580000.00, 5300, 0, '2026-05-20', '2025-10-10 10:00:00', '2026-07-23 15:02:30');
INSERT INTO customers VALUES (2, ' 赵芳 ', ' 腾讯科技 ', 'zhaofang@tencent.com', '13911110002', 'active', 320000.00, 3200, 0, '2026-05-18', '2025-10-15 10:00:00', '2026-05-18 11:00:00');
INSERT INTO customers VALUES (3, ' 孙强 ', ' 阿里巴巴 ', 'sunqiang@alibaba.com', '13911110003', 'potential', 0.00, 0, 0, '2026-04-10', '2026-01-05 10:00:00', '2026-04-10 09:00:00');
INSERT INTO customers VALUES (4, ' 周敏 ', ' 字节跳动 ', 'zhoumin@bytedance.com', '13911110004', 'active', 210000.00, 2100, 0, '2026-05-15', '2025-11-01 10:00:00', '2026-05-15 14:00:00');
INSERT INTO customers VALUES (5, ' 王客户 ', ' 星河贸易公司 ', 'customer1@example.com', '13800000006', 'active', 86000.00, 860, 0, '2026-05-22', '2025-10-01 10:00:00', '2026-05-22 10:00:00');
INSERT INTO customers VALUES (6, ' 陈静 ', ' 京东集团 ', 'chenjing@jd.com', '13911110005', 'inactive', 45000.00, 350, 0, '2025-12-20', '2025-08-01 10:00:00', '2026-07-23 15:02:30');
INSERT INTO customers VALUES (7, '112', '112', '112@1.com', '13311111112', 'active', 2.00, 2, 0, '2026-08-02', '2026-08-06 23:03:20', '2026-08-06 23:07:53');
INSERT INTO customers VALUES (8, '22', '22', '11@11.cn', '13311111111', 'potential', 2.00, 2, 0, '2026-08-02', '2026-08-07 09:44:18', '2026-08-07 09:44:49');
INSERT INTO customers VALUES (9, '331', '331', '331@3.com', '13311111113', 'inactive', 33.00, 33, 0, '2026-08-02', '2026-08-07 17:03:07', '2026-08-07 17:20:50');
-- Table structure for opportunities
DROP TABLE IF EXISTS opportunities;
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
INDEX idx_opportunities_customer_id(customer_id ASC) USING BTREE,
INDEX idx_opportunities_status(status ASC) USING BTREE,
CONSTRAINT fk_opportunities_customer FOREIGN KEY (customer_id) REFERENCES customers (id) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 11 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;
-- Records of opportunities
INSERT INTO opportunities VALUES (1, ' 华为企业软件升级项目 ', 1, 280000.00, 'won', 100, '2026-03-15', '2025-11-01', ' 张销售 ', '2025-11-01 10:00:00', '2026-03-15 18:00:00');
INSERT INTO opportunities VALUES (2, ' 华为云服务年度采购 ', 1, 300000.00, 'negotiation', 75, '2026-06-30', '2026-02-01', ' 张销售 ', '2026-02-01 10:00:00', '2026-05-20 10:00:00');
INSERT INTO opportunities VALUES (3, ' 腾讯 CRM 系统定制开发 ', 2, 180000.00, 'won', 100, '2026-02-20', '2025-12-01', ' 李销售 ', '2025-12-01 10:00:00', '2026-02-20 16:00:00');
INSERT INTO opportunities VALUES (4, ' 腾讯数据分析平台 ', 2, 140000.00, 'proposal', 55, '2026-07-15', '2026-03-10', ' 李销售 ', '2026-03-10 10:00:00', '2026-05-10 10:00:00');
INSERT INTO opportunities VALUES (5, ' 阿里巴巴潜在新客户线索 ', 3, 95000.00, 'lead', 15, '2026-08-30', '2026-04-10', ' 张销售 ', '2026-04-10 10:00:00', '2026-04-10 10:00:00');
INSERT INTO opportunities VALUES (6, ' 字节跳动技术支持服务 ', 4, 120000.00, 'won', 100, '2026-04-25', '2026-01-15', ' 张销售 ', '2026-01-15 10:00:00', '2026-04-25 12:00:00');
INSERT INTO opportunities VALUES (7, ' 字节跳动 SaaS 平台合作 ', 4, 90000.00, 'qualified', 35, '2026-09-10', '2026-05-01', ' 李销售 ', '2026-05-01 10:00:00', '2026-05-18 10:00:00');
INSERT INTO opportunities VALUES (8, ' 星河贸易积分商城对接 ', 5, 86000.00, 'won', 100, '2026-01-20', '2025-10-15', ' 李销售 ', '2025-10-15 10:00:00', '2026-01-20 14:00:00');
INSERT INTO opportunities VALUES (9, ' 京东集团历史维护项目 ', 6, 45000.00, 'lost', 0, '2025-11-30', '2025-09-01', ' 张销售 ', '2025-09-01 10:00:00', '2025-11-30 10:00:00');
INSERT INTO opportunities VALUES (10, ' 华为二次扩容咨询 ', 1, 150000.00, 'proposal', 55, '2026-08-01', '2026-04-01', ' 李销售 ', '2026-04-01 10:00:00', '2026-05-01 10:00:00');
-- Table structure for perms
DROP TABLE IF EXISTS perms;
CREATE TABLE perms (
id bigint NOT NULL AUTO_INCREMENT,
name varchar(25) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
url varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
PRIMARY KEY (id) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 3 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci ROW_FORMAT = Dynamic;
-- Table structure for role_perm
DROP TABLE IF EXISTS role_perm;
CREATE TABLE role_perm (
id bigint NOT NULL AUTO_INCREMENT,
role_id bigint NULL DEFAULT NULL,
perm_id bigint NULL DEFAULT NULL,
PRIMARY KEY (id) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 3 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci ROW_FORMAT = Dynamic;
-- Records of role_perm
INSERT INTO role_perm VALUES (1, 2, 1);
-- Table structure for roles
DROP TABLE IF EXISTS roles;
CREATE TABLE roles (
id bigint NOT NULL AUTO_INCREMENT,
name varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
key varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
PRIMARY KEY (id) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 6 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci ROW_FORMAT = Dynamic;
-- Records of roles
INSERT INTO roles VALUES (1, ' 系统管理员 ', 'admin');
INSERT INTO roles VALUES (2, ' 销售人员 ', 'sales');
INSERT INTO roles VALUES (3, ' 销售经理 ', 'manager');
INSERT INTO roles VALUES (4, ' 销售总监 ', 'director');
INSERT INTO roles VALUES (5, ' 客户 ', 'customer');
-- Table structure for user_role
DROP TABLE IF EXISTS user_role;
CREATE TABLE user_role (
id bigint NOT NULL AUTO_INCREMENT,
user_id bigint NULL DEFAULT NULL,
role_id bigint NULL DEFAULT NULL,
PRIMARY KEY (id) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 3 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci ROW_FORMAT = Dynamic;
-- Records of user_role
INSERT INTO user_role VALUES (1, 7, 4);
INSERT INTO user_role VALUES (2, 8, 2);
-- Table structure for users
DROP TABLE IF EXISTS users;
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
UNIQUE INDEX email(email ASC) USING BTREE,
INDEX idx_users_email(email ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 9 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;
-- Records of users
INSERT INTO users VALUES (1, 'admin@elcrms.com', 'e10adc3949ba59abbe56e057f20f883e', ' 系统管理员 ', 'ELCRMS 科技 ', '13800000001', '2025-09-01 09:00:00', '2026-07-26 22:40:21');
INSERT INTO users VALUES (2, 'director@elcrms.com', '$2a$10$6/pWZQiz6z4Zlr04h3ppDOMo33vWq0VSmbpII8l88EcOsB6ty9CfO', ' 陈总监 ', 'ELCRMS 科技 ', '13800000002', '2025-09-01 09:00:00', '2026-07-24 16:27:41');
INSERT INTO users VALUES (3, 'manager@elcrms.com', '$2a$10$6/pWZQiz6z4Zlr04h3ppDOMo33vWq0VSmbpII8l88EcOsB6ty9CfO', ' 刘经理 ', 'ELCRMS 科技 ', '13800000003', '2025-09-02 09:00:00', '2026-07-24 16:27:42');
INSERT INTO users VALUES (4, 'sales1@elcrms.com', '$2a$10$6/pWZQiz6z4Zlr04h3ppDOMo33vWq0VSmbpII8l88EcOsB6ty9CfO', ' 张销售 ', 'ELCRMS 科技 ', '13800000004', '2025-09-03 09:00:00', '2026-07-24 16:27:49');
INSERT INTO users VALUES (5, 'sales2@elcrms.com', '$2a$10$6/pWZQiz6z4Zlr04h3ppDOMo33vWq0VSmbpII8l88EcOsB6ty9CfO', ' 李销售 ', 'ELCRMS 科技 ', '13800000005', '2025-09-03 09:00:00', '2026-07-24 16:27:52');
INSERT INTO users VALUES (6, 'customer1@example.com', '$2a$10$6/pWZQiz6z4Zlr04h3ppDOMo33vWq0VSmbpII8l88EcOsB6ty9CfO', ' 王客户 ', ' 星河贸易公司 ', '13800000006', '2025-10-01 09:00:00', '2026-07-24 16:27:57');
INSERT INTO users VALUES (7, '11@11.com', 'e10adc3949ba59abbe56e057f20f883e', '11', '11', '13300133000', '2026-07-24 12:18:47', '2026-07-27 11:27:31');
INSERT INTO users VALUES (8, '1@1.com', 'e10adc3949ba59abbe56e057f20f883e', '22', '22', '13322222222', '2026-07-24 15:35:38', '2026-07-24 15:35:38');
11. 密码 MD5 加密；JWT 鉴权；LoginInterceptor 拦截器；CORS 跨域；GlobalExceptionHandler 全局异常处理器。
12. Mapper XML 禁止select *；多条件查询用<where><if>动态 SQL。
13. AI 客服模块 Java 职责：
对外暴露 SSE 接口 GET /api/chat/stream，该接口需要 token 鉴权，不加入白名单。
Java 后端通过 WebClient 以 HTTP 调用 Python‑FastAPI 的 RAG 流式接口；转发 SSE 流给浏览器前端。
Java 只做鉴权、代理转发，RAG 向量检索、LangChain 逻辑全部放在 Python 服务，不在 Java 内部实现 RAG。
## Python RAG 服务 (crm‑rag‑fastapi) 硬性约束
Python 版本 3.10+；FastAPI 框架；LangChain；Redis‑Stack 向量数据库（向量 + BM25 全文检索）。
提供内部接口，仅允许 SpringBoot 后端访问，禁止前端直接调用。
Python 接口：GET /rag/stream?question=xxx，返回 SSE 流式 chunk 输出；实现 RAG 流程：用户提问 → Redis‑Stack 向量 + 关键词检索知识库 → 组装 prompt → LLM 大模型生成，逐块返回文本。
提供知识库文档入库接口POST /rag/upload_doc，支持文本导入 Redis‑Stack 向量库。
编写 requirements.txt；提供 docker-compose.yml 一键启动 Redis‑Stack+python 服务。
## 前端 (crm‑frontend) 硬性约束
1. Vue3+Vite，全部<script setup>；Element‑Plus；Axios,Axios封装请求/响应拦截器，请求头自动携带token；401跳转登录页；Pinia 存储 token、用户权限；Vue‑Router4 全局路由守卫,使用Pinia管理token、权限；路由守卫做权限校验。。
2. 请求头携带 token；捕获 401 状态码清空 pinia 跳登录；弹窗关闭清空表单校验；搜索防抖 300ms。
3. 页面清单：注册页、登录页、客户管理页、智能客服聊天页；禁止生成用户管理页面。
4. 页面使用el‑table、el‑dialog、el‑pagination，表单校验。
5. 智能客服：SpringBoot使用webClient 访问FastAPI 的/api/chat/streamSSE 接口，实现聊天气泡，逐字渲染回答。前端不直接访问 Python FastAPI。
6. 请使用./images目录下的图片资源生成前端的各个页面。
## 分阶段开发顺序（不可逆）
阶段 1：用户注册（后端接口 + 前端注册页面）
阶段 2：用户登录鉴权体系（JWT、拦截器、登录页面、路由守卫）
阶段 3：客户管理模块（增删改查、分页、多条件搜索；删除客户校验 opportunities 商机关联）
阶段 4：独立 Python FastAPI RAG 服务开发：LangChain+Redis‑Stack 向量知识库，实现 RAG 检索、SSE 流式问答、文档入库接口，输出 requirements.txt、docker-compose 配置。
阶段 5：SpringBoot 后端开发 SSE 代理接口，WebClient 调用 Python RAG 流式接口，做 token 鉴权，转发 SSE 流。
阶段 6：开发前端智能客服聊天页面。
## 输出约束
Java：pom 依赖、Entity、DTO、VO、Controller、Service、Mapper、XML、application.yml 配置。
Python：完整 py 代码、requirements.txt、docker‑compose.yml，注释清晰。
Vue：完整 SFC 单文件组件，api 封装。
每个阶段附带接口测试要点；关键代码增加注释。
禁止生成用户管理业务接口与页面。
## 通用约束
1. 禁止SpringSecurity/Shiro，手写JWT拦截器；前后端分离；代码适配课程毕设，可以直接运行。
2. 生成代码必须给关键注释，不能生成简化Demo。