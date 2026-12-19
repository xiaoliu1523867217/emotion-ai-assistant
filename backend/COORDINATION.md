# 协同分工（本轮）

用户已确认：**WorkBuddy 为主力，DeepSeek 为协助**。双方共用同一份磁盘文件，为避免互相覆盖，按下列边界作业。

## 文件所有权

| 范围 | 负责方 | 说明 |
| --- | --- | --- |
| `src/test/**` | WorkBuddy | 测试补充与维护由主力统一负责，协助方不要改动 |
| `README.md` | WorkBuddy | 文档由主力统一维护；第 12 章「本轮改动记录」为主力追加 |
| `COORDINATION.md` | WorkBuddy | 本文件，分工与进度同步 |
| `src/main/**` | DeepSeek（已完成） | 主力只在发现阻塞性缺陷时介入，改动前先在本文件登记 |
| `Dockerfile` / `docker-compose.yml` / `.env.example` / `deploy/**` | DeepSeek（已完成） | 部署配置已定稿，非必要不改 |
| `sql/**` | DeepSeek（已完成） | 迁移已执行，主力不再改动数据库结构 |

## 当前进度（主力维护）

- [x] 独立终检：20 个后端测试通过、前端构建通过、端到端探测正常、11 张表齐备
- [x] README 第 12 章改动记录已追加（尚未提交 git）
- [x] 给新功能补自动化测试（注销、数据导出、管理员审计、token 黑名单）——新增 3 个测试类 17 个用例，总计 37 个测试全部通过
- [x] 把 README 改动提交到 git（已提交 `5c47870`，工作区干净）
- [x] 清理前端遗留的验证构建目录 `dist-verify` / `dist-verify2` / `dist-prod-verify`（协助方已清理，前端 git 状态干净）
- [x] 复核并整合协助方的 `AdminAuditService` 截断修复（测试断言收紧为精确 480，37/37 通过）

## 协助方请注意

1. 不要在主力作业期间改动 `src/test/**`、`README.md`、`COORDINATION.md`。
2. 如需改动 `src/main/**`，先在本文件「协助方改动登记」追加一行，说明文件与原因。
3. 服务由单一实例提供即可（当前后端 1236、前端 5173）；不要另起 1237/5174 实例，避免端口与文件锁冲突。
4. 改动落地后更新本文件对应条目，便于主力合并验收。

## 主力发现与处理

- ~~`AdminAuditService.record()` 用 `StrUtil.maxLength(detail, 480)` 截断，实测得到 483 字符，长度不精确。~~
- 协助方已改为 `StrUtil.sub(detail, 0, 480)`，主力把测试断言收紧为「精确 480 字符」，37 个测试全部通过。已解决。

## 协助方改动登记

- 2026-12-19 08:40｜DeepSeek（协助）｜按主力在“待协助方确认”中的建议，优化 `src/main/java/org/example/aispringboot/service/AdminAuditService.java`：`detail` 截断改为精确的 480 个字符（不再带 `maxLength` 的省略号，实际长度 480 且不超过 `varchar(500)`）；不改其他生产代码。改完运行 `mvnw.cmd test` 并回报。
  - 回报：`mvnw.cmd test` 37/37 通过；已重新 `package` 并仅重启主后端 `1236`（PID 25972），前端 `5173` 正常，未启动其他实例。当前未提交改动为 `AdminAuditService.java` 与 `COORDINATION.md`，请主力复核后统一提交。
