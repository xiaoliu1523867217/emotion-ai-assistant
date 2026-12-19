# 心理健康助手 · 后端服务（ai-springboot）

面向大学生的「情绪 AI 助手」后端：情绪日记 + AI 结构化分析、流式心理疏导对话、知识科普、后台数据统计。

配套前端是 Vue 3 项目 `ai-vue`，本机路径：`D:\workspace\心理健康助手\资料\code\ai-vue`（下面第 5 节说明如何启动）。

---

## 1. 功能一览

- **用户端**：注册/登录（须同意隐私说明）、今日情绪日记（1-10 评分 + 主要情绪 + 触发因素 + 睡眠/压力）、AI 生成结构化情绪分析、历史日记、AI 心理疏导流式对话、知识文章浏览、个人数据导出与账号注销。
- **管理端**：数据概览、知识文章管理、咨询记录、情感日志（含 AI 分析结果）、管理员操作审计日志。
- **AI 能力**：通过 DeepSeek 开放平台（OpenAI 兼容接口）实现。日记分析在提交时同步生成；对话用 SSE 流式输出。高风险分析结果会在前端显示醒目的求助提示与危机支持资源。

## 2. 技术栈

| 层次 | 技术 |
| --- | --- |
| 框架 | Spring Boot 3.5.15，Java 17 |
| AI | Spring AI 1.0.9（`spring-ai-starter-model-openai`），模型 `deepseek-chat` |
| 数据 | MySQL 5.7+，MyBatis-Plus 3.5.7 |
| 安全 | Spring Security + Auth0 java-jwt 4.4.0 |
| 工具 | Hutool 5.8.25、Lombok |
| 前端 | Vue 3 + Vite 8 + Element Plus + Pinia + axios + `@microsoft/fetch-event-source` |

## 3. 环境要求

- JDK 17+（项目自带 Maven 包装器 `mvnw`，无需单独安装 Maven；本机 JDK 27 实测可运行）
- MySQL 5.7+（用到 JSON 字段类型）
- DeepSeek API Key：<https://platform.deepseek.com>
- Node.js 20.19+ 或 22.12+（仅前端需要，Vite 8 要求）

## 4. 后端启动（按顺序做）

### 4.1 初始化数据库

在项目根目录执行：

```bash
mysql -uroot -p < sql/init.sql
```

脚本会创建 `mental_health_assistant` 库，并建好 11 张表（含索引、外键、字段注释）。

为了让新库一开始就有知识分类（否则后台无法新建文章），再执行一次种子数据：

```bash
mysql -uroot -p < sql/seed_categories.sql
```

**已有数据的库不要执行 init.sql**（里面有 `DROP TABLE`）。升级时按顺序执行 `sql/migrations/` 下尚未执行过的脚本（每个脚本只执行一次）：

```bash
mysql -uroot -p < sql/migrations/20261219_01_revoked_token.sql
mysql -uroot -p < sql/migrations/20261219_02_privacy_and_audit.sql
```

> **注意**：脚本会先 `DROP TABLE` 再 `CREATE`，**不要对有数据的库直接执行**。
> 脚本末尾还有被注释的可选语句，按需要取消注释：
> - 把已注册用户提升为管理员

### 4.2 配置密钥

把 `application-local.yml.example` 复制为 `application-local.yml`（与 `pom.xml` 同级）并填写真实值：

```yaml
spring:
  datasource:
    password: 你的数据库密码
  ai:
    openai:
      api-key: sk-你的DeepSeek密钥
jwt:
  secret: 一个足够长的随机字符串
```

`application.yml` 通过 `spring.config.import: optional:file:./application-local.yml` 加载这个文件；该文件已在 `.gitignore` 中，不会提交。

也可以改用环境变量注入，二选一：

| 环境变量 | 对应配置 | 默认值 |
| --- | --- | --- |
| `DB_USERNAME` | 数据库账号 | `root` |
| `DB_PASSWORD` | 数据库密码 | 空 |
| `DEEPSEEK_API_KEY` | AI 密钥 | 空 |
| `JWT_SECRET` | JWT 签名密钥 | 空 |

数据库地址固定为 `localhost:3306/mental_health_assistant`，服务端口固定为 `1236`（见 `application.yml`）。

### 4.3 启动服务

```bash
# Windows
mvnw.cmd spring-boot:run

# macOS / Linux
./mvnw spring-boot:run
```

或者打包后运行（注意：用 `java -jar` 启动时，要把 `application-local.yml` 放在**运行目录**下）：

```bash
mvnw.cmd package
java -jar target/ai-springboot-0.0.1-SNAPSHOT.jar
```

启动后验证：

```bash
curl http://localhost:1236/api/test
```

返回 `{"code":"200",...}` 即正常。

### 4.4 管理员账号

先用前台注册一个普通用户，再执行：

```sql
UPDATE `user` SET `user_type` = 2 WHERE `username` = '你的用户名';
```

重新登录后，前端会跳转到后台 `/back/dashboard`。

## 5. 启动前端

```bash
cd "D:\workspace\心理健康助手\资料\code\ai-vue"
npm install
npm run dev
```

打开 <http://localhost:5173>。

- `vite.config.js` 把 `/api` 和 `/uploads` 代理到 `http://localhost:1236`，前端代码里只写相对路径。
- `src/config/index.js` 的 `filebaseUrl` 默认同源相对路径，可在构建时用 `VITE_FILE_BASE_URL` 覆盖为独立图片域名。
- 主要页面：`/` 首页、`/consultation` AI 咨询、`/emotion-diary` 情绪日记、`/frontend-knowledge` 知识科普、`/privacy` 隐私说明与数据权利、`/auth/login`、`/auth/register`、`/back/dashboard`、`/back/audit` 等。知识库、情绪日记、AI 咨询均需登录后访问。

## 6. 接口清单

**统一约定**

- 基础地址：`http://localhost:1236`，前端通过 `/api` 代理访问。
- 认证：除标注「公开」外，请求头必须带 `token: <登录返回的 token>`。注意是**裸 JWT 字符串，不加 `Bearer` 前缀**，也不是 `Authorization` 头。
- 权限：标注「管理员」的接口需要 `user_type = 2`（`ROLE_2`）。
- 响应格式：`{"code":"200","msg":"操作成功","data":...}`；`code` 不为 `"200"` 即失败，前端拦截器会自动取出 `data`。

### 用户 `/api/user`

| 方法 | 路径 | 说明 | 权限 |
| --- | --- | --- | --- |
| POST | `/api/user/add` | 注册 | 公开 |
| POST | `/api/user/login` | 登录 | 公开 |
| GET | `/api/user/current` | 当前用户信息 | 登录 |
| POST | `/api/user/logout` | 退出登录（token 加入黑名单） | 登录 |
| GET | `/api/user/me/export` | 导出当前用户账号资料、全部日记、会话与消息（不含密码哈希） | 登录 |
| DELETE | `/api/user/me` | 注销账号，body：`password`、`confirmText`（必须为 `注销账号`） | 登录 |

注册必填字段：`username`（3-50 位，字母/数字/下划线）、`email`、`password`（6-20 位）、`confirmPassword`、`privacyAgreed: true`（须明确同意隐私说明）；`nickname`、`phone` 选填（空手机号会存为 `NULL`，不占用唯一索引）。登录用 `username`（用户名或邮箱）+ `password`。退出登录的黑名单以 SHA-256 摘要存入 `revoked_token` 表，重启后仍有效。

### 情绪日记 `/api/emotion-diary`

| 方法 | 路径 | 说明 | 权限 |
| --- | --- | --- | --- |
| GET | `/api/emotion-diary/today` | 今日日记（没有则 `data: null`） | 登录 |
| POST | `/api/emotion-diary` | 提交/覆盖今日日记，并触发 AI 分析 | 登录 |
| GET | `/api/emotion-diary/page` | 我的历史分页：`currentPage`、`pageSize` | 登录 |
| GET | `/api/emotion-diary/admin/page` | 后台分页：`currentPage`、`pageSize`、`userId`、`moodScoreRange`（如 `1-3`） | 管理员 |
| DELETE | `/api/emotion-diary/admin/{id}` | 后台删除日记 | 管理员 |

提交示例：

```bash
curl -X POST http://localhost:1236/api/emotion-diary \
  -H 'Content-Type: application/json' \
  -H 'token: <你的token>' \
  -d '{"moodScore":6,"dominantEmotion":"焦虑","emotionTriggers":"工作压力","diaryContent":"今天项目截止，有点紧张但完成了","sleepQuality":3,"stressLevel":4}'
```

`moodScore` 必须 1-10，`dominantEmotion` 必填，`sleepQuality` / `stressLevel` 为 1-5。同一天重复提交会覆盖原记录。

### AI 心理疏导 `/api/psychological-chat`

| 方法 | 路径 | 说明 | 权限 |
| --- | --- | --- | --- |
| POST | `/api/psychological-chat/session/start` | 创建会话：`initialMessage`、`sessionTitle` | 登录 |
| POST | `/api/psychological-chat/stream` | SSE 流式对话：`sessionId`、`userMessage`（≤2000 字） | 登录 |
| GET | `/api/psychological-chat/sessions/page` | 我的会话分页：`pageNum`、`pageSize` | 登录 |
| GET | `/api/psychological-chat/session/{id}` | 会话消息详情（仅本人） | 登录 |
| DELETE | `/api/psychological-chat/session/{id}` | 删除会话（仅本人） | 登录 |
| GET | `/api/psychological-chat/session` | 后台会话分页：`currentPage`、`pageSize` | 管理员 |
| GET | `/api/psychological-chat/session/{id}/messages` | 后台会话消息详情 | 管理员 |

SSE 事件格式：

- `event: message` → `data` 是 `Result` JSON，文本片段在 `data.data.content`
- `event: done` → `data: {}`，表示回复结束
- `event: error` → `data` 是 `Result.error` JSON，错误信息在 `msg`

### 知识科普 `/api/knowledge`

| 方法 | 路径 | 说明 | 权限 |
| --- | --- | --- | --- |
| GET | `/api/knowledge/category/tree` | 分类树 | 登录 |
| GET | `/api/knowledge/article/page` | 文章分页：`currentPage`、`pageSize`、`title`、`status`、`categoryId`、`sort` | 登录 |
| GET | `/api/knowledge/article/{id}?countView=true` | 文章详情（`countView=true` 时阅读量 +1） | 登录 |
| POST | `/api/knowledge/article` | 新建文章 | 管理员 |
| PUT | `/api/knowledge/article/{id}` | 更新文章 | 管理员 |
| PUT | `/api/knowledge/article/{id}/status` | 发布/下线，body 如 `{"status":1}` | 管理员 |
| DELETE | `/api/knowledge/article/{id}` | 删除文章 | 管理员 |

### 文件与统计

| 方法 | 路径 | 说明 | 权限 |
| --- | --- | --- | --- |
| POST | `/api/file/upload` | 图片上传（multipart，字段名 `file`），≤5MB，支持 jpg/jpeg/png/gif/webp，返回 `data.filePath` | 管理员 |
| GET | `/api/data-analytics/overview` | 后台统计概览 | 管理员 |
| GET | `/api/admin/audit-logs` | 管理员敏感操作审计日志，`currentPage`、`pageSize` | 管理员 |
| GET | `/api/test` | 连通性测试 | 公开 |

上传的图片通过 `http://localhost:1236/uploads/{文件名}` 访问（见 `WebMvcConfig` 的静态资源映射）。

管理员查看情感日志、查看咨询会话及消息、上传图片、新建/编辑/发布/下线/删除文章等操作会写入 `admin_audit_log`；后台 `/back/audit` 可查看。审计日志只追加，不提供修改或删除接口。

## 7. AI 分析链路

- `EmotionAnalysisService.analyze()` 把日记字段拼成 user prompt，`SYSTEM_PROMPT` 要求模型只输出 JSON。
- 输出字段：`primaryEmotion`、`riskLevel`（`0` 正常 / `1` 关注 / `2` 预警 / `3` 危机）、`emotionScore`（0-100）、`emotionType`、`professionalAdvice`、`riskDescription`、`suggestions`、`analyzeTime`。
- 分析失败返回 `null`，**不阻塞日记保存**；结果以 JSON 字符串存入 `emotion_diary.ai_emotion_analysis`。
- 前台展示位置：`emotionDiary.vue` 的「AI 情绪分析」卡片；`consultation.vue` 的「给你的小建议」优先使用 `professionalAdvice`；后台 `emotional.vue` 查看详情。
- 对话侧用 `PromptManage.PSYCHOLOGICAL_SUPPORT_SYSTEM_PROMPT`，每次请求从数据库取当前会话最近 30 条消息，组成这次请求独有的 Prompt 消息列表（不使用共享单例 ChatMemory），服务重启不丢上下文，同一会话并发请求也不会互相清空记忆。用户在生成中途切换会话时，已生成的部分回复也会落库一次。
- 心理健康安全：分析提示词和对话提示词都明确不做医疗诊断、不提供用药建议，并对自伤/自杀等高风险表达要求优先关注当下安全、联系可信任的人与专业援助。日记 `riskLevel` 为 `2` 或 `3` 时，前端显示醒目的求助提示（中国大陆可拨打 12356，紧急危险 110/120）。AI 输出不能替代专业判断。

## 8. 数据库表

共 11 张表，见 `sql/init.sql`：

- **在用**：`user`（含隐私同意版本/时间）、`knowledge_category`、`knowledge_article`、`consultation_session`、`consultation_message`、`emotion_diary`、`revoked_token`（退出登录黑名单）、`admin_audit_log`（管理员审计日志）
- **预留**（当前代码无实体类、无引用）：`ai_analysis_task`（异步分析任务）、`sys_file_info`（文件记录）、`user_favorite`（收藏）

## 9. 常见问题

1. **401 / `A0230`-`A0233` / `A0301`**：token 无效、过期或已退出 → 重新登录；确认请求头是 `token` 而不是 `Authorization`。
2. **403 / `A0300`**：用普通用户访问了管理员接口 → 需要把 `user_type` 改为 2 后重新登录。
3. **AI 分析为空**：检查 `DEEPSEEK_API_KEY` 和网络；日记提交是同步调用，前端 axios 超时设为 15 秒，模型较慢时可能触发超时。
4. **接口 404 / 前端代理失败**：确认后端 `1236` 已启动，且 `vite.config.js` 的代理目标一致。
5. **数据库连接失败**：检查 `application-local.yml` 的密码、MySQL 3306 端口、库名是否正确。
6. **上传的图片打不开**：默认存到运行目录下的 `./uploads`，检查该目录是否存在以及 `/uploads/**` 是否可访问。

## 10. 生产部署

生产环境推荐 **Nginx 托管前端静态文件 + 反向代理后端**，前后端同域，避免跨域和硬编码地址。

### 10.1 后端打包与启动

```bash
# 项目根目录打包
mvnw.cmd package

# 设置环境变量后启动（Linux 可用 deploy/start.sh，Windows 用 deploy/start.bat）
set DB_PASSWORD=数据库密码
set DEEPSEEK_API_KEY=sk-你的密钥
set JWT_SECRET=长随机字符串
java -jar target/ai-springboot-0.0.1-SNAPSHOT.jar --spring.profiles.active=prod
```

`application-prod.yml` 说明了全部生产配置项：

| 环境变量 | 说明 | 是否必填 |
| --- | --- | --- |
| `DB_URL` | 生产库 JDBC 地址 | 否（默认本机库） |
| `DB_USERNAME` / `DB_PASSWORD` | 数据库账号密码 | 密码必填 |
| `DEEPSEEK_API_KEY` | AI 密钥 | 必填 |
| `JWT_SECRET` | JWT 签名密钥 | 必填 |
| `FILE_UPLOAD_DIR` | 上传目录 | 否（默认 `./uploads`） |
| `LOG_FILE` | 日志文件路径 | 否（默认 `./logs/ai-springboot.log`） |
| `SERVER_PORT` | 服务端口（脚本中使用） | 否（默认 1236） |
| `APP_CORS_ALLOWED_ORIGINS` | 前后端分离部署时允许的前端来源，多个用逗号分隔 | 否（默认 `http://localhost:5173,http://127.0.0.1:5173`） |

若用 Nginx 同域托管前后端（推荐配置），浏览器不会发跨域请求，CORS 默认值无需修改；若前端单独部署在别的域名，需通过 `APP_CORS_ALLOWED_ORIGINS` 注入该域名。

> **重要**：不要把 `application-local.yml` 拷到生产服务器。它包含明文密钥，主配置会通过 `spring.config.import: optional:file:./application-local.yml` 自动加载它（同名的环境变量仍优先）；生产环境请全部用环境变量注入，本地文件只用于开发。

`deploy/start.sh` / `deploy/start.bat` 会检查必填环境变量、固定项目根目录为工作目录、启动并做健康检查；应用日志写入 `LOG_FILE`，控制台启动输出单独写 `logs/console.log`。`deploy/stop.sh` 用于停止（Linux）。systemd 部署时可直接复用 start.sh 里的 java 命令。

### 10.2 前端构建

```bash
cd "D:\workspace\心理健康助手\资料\code\ai-vue"
npm install
npm run build
```

产物在 `ai-vue/dist`。前端图片地址使用同源相对路径（`/uploads/...`），如果图片放在独立域名下，构建时设置 `VITE_FILE_BASE_URL=https://your-backend-domain`。

### 10.3 Nginx 配置

把 `deploy/nginx.conf.example` 复制到 Nginx 的 `conf.d/ai-assistant.conf`，按注释修改 `server_name` 和前端 `root` 路径后 reload。配置里已经处理好三件关键事：

1. `/api/` 反代到 `http://127.0.0.1:1236`，其中 `/api/psychological-chat/stream` 单独配置 `proxy_buffering off` 和 300 秒超时，保证 SSE 逐字输出不被缓冲。
2. `/uploads/` 也反代到后端，让前端相对路径的图片能正常加载。
3. `try_files $uri $uri/ /index.html` 支持 Vue history 路由刷新不 404。

配置完成后访问 `http://your-domain.com`，用 `curl http://your-domain.com/api/test` 验证代理是否通。

### 10.4 Docker Compose 一键部署（可选）

后端目录已提供 `Dockerfile`、`docker-compose.yml`、`.env.example`，前端目录提供 `Dockerfile`、`nginx.conf`、`.dockerignore`。需要已安装 Docker Desktop / Docker Engine（含 Compose v2）。

```bash
cd D:\IDEA-xiangmu\ai-springboot
copy .env.example .env       # Linux: cp .env.example .env
# 编辑 .env：DB_PASSWORD、MYSQL_ROOT_PASSWORD、DEEPSEEK_API_KEY、JWT_SECRET 必须改掉
docker compose up -d --build
docker compose logs -f backend
```

- 首次启动 MySQL 容器时会自动执行 `sql/init.sql` 和 `sql/seed_categories.sql`（只对空的 `mysql_data` 卷生效），并创建业务账号 `DB_USERNAME`（默认 `emotion_ai`）。
- 默认访问 `http://localhost:8080`；前端容器内的 Nginx 同源代理 `/api`、`/uploads`，SSE 单独关闭缓冲，与 10.3 的 Nginx 示例一致。
- `FRONTEND_BUILD_CONTEXT` 指向前端源码目录；默认值按本机目录写成相对路径，换机器时改成绝对路径或实际相对路径。`VITE_FILE_BASE_URL` 仅在使用独立图片域名时设置。
- 上传文件、后端日志、MySQL 数据分别放在 `uploads_data`、`backend_logs`、`mysql_data` 命名卷里；重新 build 不会丢。
- 已在 `.dockerignore` 中排除 `application-local.yml` 和 `.env`，不会打进镜像。
- 说明：本机没有安装 Docker，因此容器配置只做了静态检查，没有在本机实际执行；本地开发/验收使用的是本机 Java + MySQL。

### 10.5 日志、备份与升级

- **日志**：生产 profile 将日志写到 `LOG_FILE`（默认 `logs/ai-springboot.log`），20MB 切分、保留 14 天/最多 500MB；启动脚本的控制台输出在 `logs/console.log`。Nginx 的 `access.log` / `error.log` 由 Nginx 自身轮转，建议一并配置 logrotate。
- **备份**：`deploy/backup.sh` 用 `mysqldump --single-transaction` 生成 `backups/mental_health_assistant_YYYYmmdd_HHMMSS.sql.gz`，默认保留 14 天。Linux 示例 crontab：

  ```bash
  30 3 * * * DB_PASSWORD='数据库密码' BACKUP_DIR=/data/backups bash /opt/ai-springboot/deploy/backup.sh >> /var/log/ai-backup.log 2>&1
  ```

  需在服务器安装 `mysqldump` 和 `gzip`（或在 Docker 中用 `docker compose exec -T mysql mysqldump ... | gzip`）。建议把备份复制到另一块磁盘或对象存储，并定期做恢复演练。恢复示例：

  ```bash
  gunzip -c backups/mental_health_assistant_20261219_033000.sql.gz | MYSQL_PWD='密码' mysql -uroot mental_health_assistant
  ```

- **已有库升级**：执行 `sql/migrations/` 下尚未执行的 SQL（`20261219_01_revoked_token.sql`、`20261219_02_privacy_and_audit.sql`），再重启后端。升级前先备份。`init.sql` 仅供新库，带 `DROP TABLE`，不能直接用于有数据的库。
- **安全配置**：生产环境务必设置足够长的随机 `JWT_SECRET`，仅通过 HTTPS 暴露；不要把 `.env`、`application-local.yml` 提交到仓库。

## 11. 已知未完成项

- **测试**：已有 20 个后端单元测试（AI 解析、注册校验、SSE 协议），并完成了一轮真实 MySQL + DeepSeek 的 API 级端到端验收（64 项通过）；还没有浏览器自动化 UI 测试、CI/CD 流水线，也没有覆盖所有 Service 与 Mapper 的集成测试。
- **部署**：已提供生产 profile、启动脚本、Nginx 示例、Dockerfile 和 Compose 配置；本机没有 Docker，容器镜像未实际运行验证。
- **预留表**：`ai_analysis_task`、`sys_file_info`、`user_favorite` 尚未接入业务。
- **密钥**：本地以明文存放在 `application-local.yml`；生产环境建议改用环境变量或密钥管理。
- **AI 同步调用**：日记提交时同步等待模型返回，模型变慢时前端可能超时；可改为异步任务（`ai_analysis_task` 表已预留）。
- **静态资源 404**：访问不存在的 `/uploads/xxx` 时后端返回 HTTP 200 + `{"code":"500"}` 而不是标准 404，不影响正常图片访问，后续可优化全局异常处理。
- **隐私说明**：已内置用户可阅读、同意、导出与注销的功能；正式公开上线仍需运营主体补充联系方式并做专业法律/合规审查，"不构成医疗诊断"提示不能替代专业评估与危机干预体系。

## 12. 本轮改动记录

两个 AI 助手（WorkBuddy 与 DeepSeek）协同完善了这个项目，各自负责的部分如下，便于对照查看。

**WorkBuddy 负责**

| 范围 | 改动 |
| --- | --- |
| 前后端联调 | 打通注册登录、日记提交（含 DeepSeek AI 分析）、会话创建、SSE 流式对话、前端代理；核对全部接口契约 |
| 前端 | `emotionDiary.vue` 新增「AI 情绪分析」卡片；`consultation.vue` 的「给你的小建议」优先使用 AI 建议；`config/index.js` 去掉硬编码 `localhost:1236`；`vite.config.js` 增加 `/uploads` 代理 |
| 数据库 | 从真实库导出整理 `sql/init.sql`，保留索引/外键/注释，按依赖顺序建表 |
| 文档 | 编写本 README（启动步骤、接口清单、常见问题、生产部署） |
| 测试 | 新增 `EmotionAnalysisServiceTest`、`UserRegisterCommandDTOTest`、`PsychologicalChatSseTest`（随后由 DeepSeek 扩充至 20 个用例） |
| 部署 | `application-prod.yml`、`deploy/nginx.conf.example`、Linux/Windows 启动脚本 |

**DeepSeek 负责**

| 范围 | 改动 |
| --- | --- |
| Docker | `Dockerfile`、`docker-compose.yml`、`.env.example`、`.dockerignore`，以及前端的 `Dockerfile` / `nginx.conf` |
| 数据库 | `sql/migrations/` 两条迁移（token 黑名单、隐私同意与审计）、`sql/seed_categories.sql`，并同步进 `init.sql`（现为 11 张表） |
| 隐私合规 | 注册须同意隐私说明、`/privacy` 页面、个人数据导出 `/api/user/me/export`、账号注销 `DELETE /api/user/me` |
| 安全 | token 黑名单落库（`revoked_token`）、管理员审计日志（`admin_audit_log`）、CORS 来源可配置 |
| 前端 | 高风险的求助提示与危机支持资源、`/back/audit` 审计页、对话记忆改为按会话从数据库重建 |
| 测试 | 扩充注册校验用例，完成一轮真实 MySQL + DeepSeek 的端到端验收 |

**协同结果**：合并后的最新代码 20 个测试全部通过；数据库迁移已执行，11 张表齐备；当前运行实例为后端 `1237` + 前端 `5174`（由 DeepSeek 侧启动，单一实例无端口冲突）。
