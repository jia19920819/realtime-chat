# 即时聊天平台

前后端分离的即时聊天 MVP，用户端与运营后台是两个独立应用。

## 模块

- `frontend-user`：React 18、TypeScript、Ant Design；会话列表、聊天窗口、登录注册和 STOMP 实时消息。
- `frontend-admin`：独立的 React 18、TypeScript、Ant Design；运营概览、用户管理和账号状态操作。
- `backend`：Spring Boot 3、Spring Security、JWT、JPA、WebSocket/STOMP。
- `database`：MySQL 8 表结构。

## 本地启动

1. `docker compose up -d mysql`
2. `cd backend && mvn spring-boot:run`（Java 17+、Maven 3.9+）
3. `cd frontend-user && npm install && npm run dev`（5173）
4. `cd frontend-admin && npm install && npm run dev`（5174）

API 默认监听 8080。开发数据库账号为 `chat/chat_dev_only`；生产环境必须替换数据库和 JWT 密钥。

## API

- `POST /api/auth/register`、`POST /api/auth/login`
- `GET /api/chats`、`GET /api/chats/{id}/messages`
- `GET /api/admin/overview`、`GET /api/admin/users`
- STOMP: `/ws`，发送 `/app/chat.send`，订阅 `/topic/chats/{chatId}`

后台 API 使用 JWT 和 ADMIN 角色保护。首次管理员可先注册普通用户，再由数据库管理员执行 `UPDATE users SET role='ADMIN' WHERE username='你的用户名';` 授予后台权限。开发版 WebSocket 使用内存消息代理；上线前需增加 STOMP 身份校验、成员访问控制、消息持久化、限流及生产密钥管理。
