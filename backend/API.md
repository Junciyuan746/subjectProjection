# Library Discussion Room API (Spring Boot)

Base URL: `http://localhost:3000/api`

## Auth
- `POST /auth/login` -> 登录并返回 JWT
- `GET /me` -> 当前用户信息
- `GET /health` -> 健康检查

## Reader
- `GET /rooms`
- `POST /bookings`
- `GET /bookings/my`
- `DELETE /bookings/{id}`

## Admin - Rooms
- `POST /admin/rooms`
- `PUT /admin/rooms/{id}`
- `PATCH /admin/rooms/{id}/status`
- `DELETE /admin/rooms/{id}`

## Admin - Bookings
- `GET /admin/bookings`
- `POST /admin/bookings`
- `PATCH /admin/bookings/{id}/review`
- `DELETE /admin/bookings/{id}`

## Admin - Other
- `GET /admin/users/readers`
- `GET /admin/logs`

## Reader - Attendance (offline check-in terminal)
- `GET /attendance/sessions` -> 当前读者的已通过预约及到场记录
- `POST /attendance/check-in` -> 签到（迟到签到信用不变；开始后 30 分钟内须签到，否则 -10）
- `POST /attendance/check-out` -> 签退（不扣信用分）
- `POST /attendance/simulate-missed` -> 模拟超时未签到（开始后超过 30 分钟，-10 信用）

## Rules
- 房间 `maintenance` 状态不可预约
- 同房间时间段冲突禁止创建/通过
- 房间存在 `pending/approved` 预约时不能删除
- 管理员关键操作写入审计日志
