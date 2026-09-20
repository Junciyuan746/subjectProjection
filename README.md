# 图书馆研讨间预约系统（前后端分离）

一个最小可运行的 Reader/Admin 双角色预约系统示例。为我的高三课程设计而制作

## 技术实现
- 后端：Spring Boot 3 + Spring Security + Spring Data JPA
- 前端：Vue 3 + Vite（工程化）
- 数据库：MySQL 8.0

## 角色与默认账号
- Reader: `reader1 / reader123`
- Admin: `admin1 / admin123`

## 功能覆盖
- Reader：查看房间、提交预约、查看/取消个人预约
- Admin：房间增删改、状态切换（可用/维修中）、统一预约、审核通过/拒绝
- 规则：维修中不可预约、冲突校验、删除房间前校验未完成预约、管理员操作日志

## 启动
1. 安装依赖：`npm install`
2. 复制环境变量模板：将 `.env.example` 复制为 `.env` 并填写 MySQL 连接信息
3. 确保 MySQL 8.0 已启动，且 `MYSQL_DATABASE` 对应数据库已创建
4. 启动后端：`npm run start:backend`（默认 `3000`，Spring Boot 首次启动自动建表并写入种子账号）
5. 启动前端：`npm run start:frontend`（默认 `5173`，读者预约与管理员后台）
6. 启动签到终端：`npm run start:attendance`（默认 `5174`，线下签到签退）
7. 打开：`http://localhost:5173`（预约系统）或 `http://localhost:5174`（签到终端）

## 数据库说明（MySQL 8.0）
- JPA 自动建表（`spring.jpa.hibernate.ddl-auto=update`）
- 自动维护表：`users`、`rooms`、`bookings`、`audit_logs`
- 默认账号（自动写入）：
  - Reader：`reader1 / reader123`
  - Admin：`admin1 / admin123`

## 测试
- 后端构建：`mvn -f backend/pom.xml -DskipTests package`
- 前端构建：`npm run build:frontend`

## API 概览
- 完整接口文档见：`backend/API.md`
