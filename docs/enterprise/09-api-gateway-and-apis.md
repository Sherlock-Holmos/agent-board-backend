# API 网关与接口说明（Dev）

## 网关职责

- 作为前端与后端之间的统一入口
- 根据服务注册信息进行路由转发
- 统一处理跨域、鉴权、限流（若配置）

## 基础路径

- 前端 Dev 代理：/api -> http://localhost:8080
- 前端 Docker 代理：/api -> http://api-gateway:8080/

## 公共请求头约定

- 认证类接口：Authorization: Bearer <token>
- 业务类接口：X-User-Id: <用户ID>

## API 端点清单（基于 Controller 代码）

### 网关（api-gateway）

- GET /lb/instances/{serviceId}：查询服务实例列表

### 用户与认证（provider-8201/8202/8203）

说明：三个 Provider 服务的接口一致，路径为 /auth。

- GET /auth/test：端口测试
- GET /auth/health：健康检查
- GET /auth/discovery：服务发现信息
- POST /auth/register：用户注册
- POST /auth/login：用户登录
- GET /auth/id/{id}：根据 ID 获取用户信息
- GET /auth/me：获取当前用户信息（需 Authorization）
- PUT /auth/update：更新用户信息（需 Authorization）
- DELETE /auth/delete/{id}：删除用户（需 Authorization，且只能删除自己）

### 待办（todo-service）

说明：路径前缀 /todos，请求头需带 X-User-Id。

- POST /todos：创建待办
- GET /todos/{id}：获取待办详情
- PUT /todos/{id}：更新待办（全量）
- PATCH /todos/{id}：更新待办（部分字段）
- DELETE /todos/{id}：软删除待办
- POST /todos/{id}/restore：恢复待办
- DELETE /todos/{id}/hard-delete：彻底删除待办
- GET /todos：获取所有待办
- GET /todos/today：获取今日待办
- GET /todos/next-7-days：获取未来 7 天游办
- GET /todos/inbox：获取收集箱待办
- GET /todos/completed：获取已完成待办
- GET /todos/deleted：获取已删除待办
- GET /todos/no-date：获取无日期待办
- GET /todos/list/{listName}：按清单获取待办
- GET /todos/tag/{tag}：按标签获取待办
- GET /todos/search?keyword=xxx：搜索待办
- GET /todos/lists：获取用户所有清单
- GET /todos/tags：获取用户所有标签
- POST /todos/{id}/complete：标记完成
- POST /todos/{id}/uncomplete：取消完成
- POST /todos/{id}/no-date：设置无日期
- POST /todos/{id}/move/{listName}：移动任务到清单
- GET /todos/date/{date}：按日期获取待办（YYYY-MM-DD）
- GET /todos/statistics：获取统计信息
- GET /todos/view：获取视图数据（按日期分组）

### Agent（ai-service）

说明：路径前缀 /agent，请求头需带 X-User-Id。

- POST /agent/execute：执行 Agent 指令
	- 请求体字段：query 或 message，profile（可选）
	- 可选字段：updateProfile（true 时更新画像，默认 false）

## OpenAPI 建议

建议补充 OpenAPI 规范文件，放置于 /docs/api 目录中，并与网关路由保持一致。
