# 阶段 1：用户注册接口测试用例

接口：`POST /api/user/register`  
请求类型：`application/json`

## 测试前置条件

1. 使用项目 `.trae/rules.md` 提供的 `users` 建表 SQL 初始化 MySQL 8.0 数据库。
2. 启动后端，默认地址为 `http://localhost:8080`。
3. 成功用例中的邮箱每次执行前必须不存在于 `users` 表。

## 用例清单

| 编号 | 场景 | 关键入参 | 预期结果 |
| --- | --- | --- | --- |
| REG-001 | 正常注册 | 所有字段合法，邮箱未注册，两次密码一致 | `code=200`、`msg=注册成功`，返回 `userId/name/email` |
| REG-002 | 缺少姓名 | `name` 为空 | `code=400`、`msg=姓名不能为空`，数据库无新增记录 |
| REG-003 | 邮箱格式错误 | `email=wrong-email` | `code=400`、`msg=邮箱格式不正确` |
| REG-004 | 手机号格式错误 | `phone=123` | `code=400`、`msg=手机号格式不正确` |
| REG-005 | 密码过短 | `password/confirmPassword=12345` | `code=400`、密码长度提示 |
| REG-006 | 两次密码不一致 | `password=123456`、`confirmPassword=654321` | `code=400`、`msg=两次输入的密码不一致` |
| REG-007 | 邮箱已经注册 | 使用 `admin@elcrms.com` | `code=500`、`msg=该邮箱已注册` |
| REG-008 | 邮箱大小写唯一 | 使用 `ADMIN@ELCRMS.COM` | `code=500`、`msg=该邮箱已注册` |
| REG-009 | 同一邮箱并发注册 | 两个请求同时提交同一新邮箱 | 仅一条成功；另一条由唯一索引拦截并返回邮箱已注册 |
| REG-010 | 密码持久化检查 | 注册密码为 `123456` | 数据库 `password=e10adc3949ba59abbe56e057f20f883e`，不保存明文 |

## 成功请求示例

```bash
curl -X POST "http://localhost:8080/api/user/register" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "测试用户",
    "email": "new.user@example.com",
    "company": "测试科技有限公司",
    "phone": "13800138000",
    "password": "123456",
    "confirmPassword": "123456"
  }'
```

预期响应：

```json
{
  "code": "200",
  "msg": "注册成功",
  "data": {
    "userId": 9,
    "name": "测试用户",
    "email": "new.user@example.com"
  }
}
```

可直接在 JetBrains HTTP Client 中执行 `crm-backend/src/test/resources/registration-api.http` 的请求集合；JUnit 自动化测试覆盖了参数校验、MD5、邮箱预校验和唯一索引并发兜底。
