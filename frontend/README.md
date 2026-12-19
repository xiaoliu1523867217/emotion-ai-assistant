# 情绪 AI 助手 · 前端（ai-vue）

Vue 3 + Vite 8 + Element Plus 的「心理健康 AI 助手」前端，对接 Spring Boot 后端 `ai-springboot`。

## 本地开发

```bash
npm install
npm run dev
```

打开 <http://localhost:5173>。开发服务器默认把 `/api`、`/uploads` 代理到 `http://localhost:1236`；要指向隔离的测试后端，可临时设置环境变量 `VITE_PROXY_TARGET=http://127.0.0.1:1237`。

## 构建

```bash
npm run build
```

产物在 `dist/`，需要部署到支持 Vue history 回退的 Nginx（仓库内有 `nginx.conf` 容器示例，后端目录的 `deploy/nginx.conf.example` 是宿主机 Nginx 示例）。也可以在后端目录按 README 使用 `docker compose up -d --build`，由前端 `Dockerfile` 和 `nginx.conf` 同源代理 `/api` 和 `/uploads`。

## 环境变量（可选）

| 变量 | 说明 |
| --- | --- |
| `VITE_FILE_BASE_URL` | 图片独立域名（默认留空，与前端同源）；开发环境走 Vite 代理 |
| `VITE_CRISIS_HOTLINE` | 危机支持热线显示号码，默认 `12356` |
| `VITE_PROXY_TARGET` | 仅开发用：Vite `/api`、`/uploads` 代理目标，默认 `http://localhost:1236` |

## 路由概览

- 用户端：`/` 首页、`/consultation` AI 咨询、`/emotion-diary` 情绪日记、`/frontend-knowledge` 知识库（需登录）、`/privacy` 隐私说明与数据权利（导出/注销）
- 登录注册：`/auth/login`、`/auth/register`（注册须勾选隐私说明）
- 管理端：`/back/dashboard`、`/back/knowledge`、`/back/consultations`、`/back/emotional`、`/back/audit` 审计日志

角色由登录返回的 `userType` 决定（1 普通用户、2 管理员），路由守卫与后端接口权限保持一致。
