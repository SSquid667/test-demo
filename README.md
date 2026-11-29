# 用户中心系统

一个基于 Spring Boot 和 React 的前后端分离用户管理系统，支持用户注册、登录、Session 鉴权、管理员用户管理以及个人资料维护。

## 技术栈

### 后端

- Java 17
- Spring Boot 4
- MyBatis-Plus
- MySQL
- BCrypt 密码加密

### 前端

- React
- Umi Max
- Ant Design Pro
- TypeScript
- pnpm

## 项目结构

```text
.
├── frontend/       # React + Umi 前端项目
└── the end/demo/   # Spring Boot 后端项目
```

## 已实现功能

- 用户注册
- 用户登录与会话保持
- 用户退出登录
- Session 登录鉴权
- 管理员权限校验
- 用户分页查询
- 用户账号、昵称、角色和状态筛选
- 用户逻辑删除
- 当前登录用户查询
- 用户资料更新
- 用户密码修改
- 用户头像上传

## 环境要求

- JDK 17
- Node.js 20
- pnpm
- MySQL 8

安装 pnpm：

```bash
npm install -g pnpm
```

## 本地启动

### 1. 初始化数据库

创建数据库：

```sql
CREATE DATABASE yupi DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

执行建表脚本：

```text
the end/demo/create_tables.sql
```

### 2. 启动后端

进入后端目录：

```bash
cd "the end/demo"
```

默认开发环境使用以下数据库配置：

```text
数据库：yupi
用户名：root
密码：123456
端口：3306
```

如果本机配置不同，可以先设置环境变量：

```powershell
$env:MYSQL_HOST="localhost"
$env:MYSQL_PORT="3306"
$env:MYSQL_DATABASE="yupi"
$env:MYSQL_USERNAME="root"
$env:MYSQL_PASSWORD="你的数据库密码"
```

启动后端：

```powershell
.\mvnw.cmd spring-boot:run
```

后端默认地址：

```text
http://localhost:8080/api
```

### 3. 启动前端

进入前端目录：

```bash
cd frontend
```

安装依赖：

```bash
pnpm install
```

启动前端：

```bash
pnpm dev
```

前端默认地址：

```text
http://localhost:8000
```

开发环境下，前端会将 `/api` 请求代理到：

```text
http://localhost:8080
```

## 主要接口

| 方法 | 地址 | 功能 | 权限 |
| --- | --- | --- | --- |
| POST | `/api/user/register` | 用户注册 | 公开 |
| POST | `/api/user/login` | 用户登录 | 公开 |
| POST | `/api/user/logout` | 退出登录 | 登录用户 |
| GET | `/api/user/current` | 获取当前用户 | 登录用户 |
| POST | `/api/user/update` | 修改个人资料 | 登录用户 |
| POST | `/api/user/update/password` | 修改密码 | 登录用户 |
| POST | `/api/user/update/avatar` | 上传头像 | 登录用户 |
| GET | `/api/user/list` | 分页查询用户 | 管理员 |
| POST | `/api/user/delete` | 删除用户 | 管理员 |
| GET | `/api/user/find` | 查询用户 | 登录用户 |

## 统一响应格式

```json
{
  "code": 0,
  "data": {},
  "msg": "ok"
}
```

常见状态码：

- `0`：请求成功
- `40000`：请求参数错误
- `40100`：用户未登录
- `40300`：无权限
- `50000`：系统异常

## 登录流程

```text
用户提交账号和密码
→ 前端请求 POST /api/user/login
→ 后端校验 BCrypt 密码
→ 后端写入 Session
→ 浏览器保存 JSESSIONID
→ 前端请求 GET /api/user/current
→ 获取当前用户并进入系统
```

前端请求配置启用了：

```ts
withCredentials: true
```

因此后续请求会自动携带 Session Cookie。

## 数据库安全说明

- 提交代码时不要包含真实数据库密码。
- 生产环境通过环境变量提供数据库配置。
- 密码仅保存 BCrypt 密文，不保存明文。
- 模型 API Key、服务器密码等敏感信息不得提交到仓库。

## 当前进度

- 用户注册与登录
- Session 鉴权与退出登录
- 管理员用户管理
- 前端路由和权限控制
- 前后端本地联调
- 后端无 Session 空指针处理

## 后续计划

- 增加知识库管理
- 实现文档上传、解析和分块
- 接入 Embedding 与向量检索
- 实现带引用来源的 RAG 问答
- 增加用户问答配额和调用记录
- 完成 Docker/Nginx 部署
- 补充自动化测试和问答效果评测
