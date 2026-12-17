# 情绪AI助手

面向大学生情绪倾诉与日常记录场景的前后端分离项目。后端基于 Spring Boot 3 + Spring AI 接入 DeepSeek，提供多轮流式对话、情绪日记结构化分析与数据统计接口；前端基于 Vue 3 + Vite，实现用户端对话/日记页面和管理端数据看板。

## 目录结构

- `backend/`：Spring Boot 后端（Java 17 / Spring Boot 3.5 / Spring AI / MyBatis-Plus / MySQL / Spring Security + JWT）
- `frontend/`：Vue 3 前端（Vite / Element Plus / Pinia / ECharts / fetch-event-source）
- `database/mental_health_assistant.sql`：MySQL 建表脚本

## 本地运行

1. 创建数据库 `mental_health_assistant`，导入 `database/mental_health_assistant.sql`。
2. 复制 `backend/application-local.yml.example` 为 `backend/application-local.yml`，填入数据库密码、DeepSeek API Key 和 JWT 密钥。该文件已被 `.gitignore` 忽略，不会提交到仓库。
3. 后端：在 `backend/` 下执行 `./mvnw spring-boot:run`（默认端口 1236）。
4. 前端：在 `frontend/` 下执行 `npm install && npm run dev`，Vite 会把 `/api` 代理到后端 `http://localhost:1236`。

## 主要功能

- 多轮共情对话：Spring AI ChatClient + MessageChatMemoryAdvisor，后端 SSE 流式推送，前端 fetchEventSource 增量渲染
- 情绪日记：日维度记录，模型输出结构化 JSON（主要情绪、0-3 风险等级、情绪强度、改善建议）
- 前台用户端：登录注册、对话会话、情绪日记、心理科普文章
- 后台管理端：数据分析看板（ECharts）、知识文章管理、咨询记录、情感日志

## 说明

本仓库仅包含源码与建表脚本，不包含 API Key、数据库密码、JWT 密钥等私有配置。
