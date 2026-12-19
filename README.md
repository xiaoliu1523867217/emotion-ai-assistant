# 情绪AI助手

面向大学生情绪倾诉与日常记录场景的前后端分离项目。后端基于 Spring Boot 3 + Spring AI 接入 DeepSeek，提供多轮流式对话、情绪日记结构化分析与数据统计接口；前端基于 Vue 3 + Vite，实现用户端对话/日记页面和管理端数据看板。

## 目录结构

- `backend/`：Spring Boot 后端（Java 17 / Spring Boot 3.5 / Spring AI / MyBatis-Plus / MySQL / Spring Security + JWT）
  - 详细文档见 `backend/README.md`（启动步骤、接口清单、生产部署、改动记录）
  - 37 个自动化测试，运行 `mvnw test`
- `frontend/`：Vue 3 前端（Vite / Element Plus / Pinia / ECharts / fetch-event-source）
  - 详细文档见 `frontend/README.md`
- `database/`：MySQL 建表与迁移脚本
  - `init.sql`：新库初始化（11 张表，含索引/外键/注释）
  - `seed_categories.sql`：可选，插入 5 个初始知识分类
  - `migrations/`：已有库的增量升级脚本（token 黑名单、隐私同意与审计）

## 本地运行

1. 创建数据库：`mysql -uroot -p < database/init.sql`，可选再执行 `database/seed_categories.sql`。
   - 已有数据的库不要执行 init.sql（含 DROP TABLE），改执行 `database/migrations/` 下未执行过的脚本。
2. 复制 `backend/application-local.yml.example` 为 `backend/application-local.yml`，填入数据库密码、DeepSeek API Key 和 JWT 密钥。该文件已被 `.gitignore` 忽略，不会提交到仓库。
3. 后端：在 `backend/` 下执行 `./mvnw spring-boot:run`（默认端口 1236）。
4. 前端：在 `frontend/` 下执行 `npm install && npm run dev`，Vite 会把 `/api` 和 `/uploads` 代理到后端 `http://localhost:1236`。

## 主要功能

- 多轮共情对话：Spring AI ChatClient，后端 SSE 流式推送，前端 fetchEventSource 增量渲染；对话上下文按会话从数据库重建，重启不丢失。
- 情绪日记：日维度记录，模型输出结构化 JSON（主要情绪、0-3 风险等级、情绪强度、专业建议、改善建议），前台展示 AI 分析卡片，高风险显示求助提示。
- 用户端：注册登录（须同意隐私说明）、对话会话、情绪日记、心理科普、个人数据导出、账号注销。
- 管理端：数据分析看板（ECharts）、知识文章管理、咨询记录、情感日志、管理员操作审计日志。
- 安全：JWT 黑名单落库（退出登录全局生效）、BCrypt 密码、CORS 来源可配置。

## 部署

- 生产环境：见 `backend/README.md` 第 10 节——生产 profile、Nginx 示例、启动脚本、备份脚本。
- 容器化：仓库含 `backend/Dockerfile`、`docker-compose.yml`、`.env.example` 与 `frontend/Dockerfile`、`frontend/nginx.conf`，执行 `docker compose up -d --build` 一键启动 MySQL + 后端 + 前端。需先复制 `.env.example` 为 `.env` 并填写真实密钥。

## 说明

本仓库仅包含源码、文档与建表脚本，不包含 API Key、数据库密码、JWT 密钥等私有配置。
