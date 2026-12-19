-- ============================================================
-- 心理健康助手（ai-springboot）数据库初始化脚本
-- 适用：MySQL 5.7+（consultation_session.last_emotion_analysis 使用 JSON 类型）
-- 用法：mysql -uroot -p < sql/init.sql
-- 说明：从本机 mental_health_assistant 库导出整理，保留索引、外键与注释。
--       重复执行会先 DROP 再 CREATE，请勿对有数据的库直接运行。
--       ai_analysis_task / sys_file_info / user_favorite 为预留表，
--       当前后端代码未使用，但保留结构以便后续扩展。
-- ============================================================

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

CREATE DATABASE IF NOT EXISTS mental_health_assistant
  DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE mental_health_assistant;

-- 按外键依赖逆序删除
DROP TABLE IF EXISTS `user_favorite`;
DROP TABLE IF EXISTS `ai_analysis_task`;
DROP TABLE IF EXISTS `consultation_message`;
DROP TABLE IF EXISTS `consultation_session`;
DROP TABLE IF EXISTS `emotion_diary`;
DROP TABLE IF EXISTS `knowledge_article`;
DROP TABLE IF EXISTS `knowledge_category`;
DROP TABLE IF EXISTS `sys_file_info`;
DROP TABLE IF EXISTS `admin_audit_log`;
DROP TABLE IF EXISTS `revoked_token`;
DROP TABLE IF EXISTS `user`;

-- 按外键依赖顺序创建：user -> knowledge_category -> consultation_session -> emotion_diary
-- -> knowledge_article -> consultation_message -> ai_analysis_task -> sys_file_info -> user_favorite

CREATE TABLE `user` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `username` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '用户名',
  `email` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '邮箱',
  `phone` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '手机号',
  `password` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '密码(BCrypt)',
  `nickname` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '昵称',
  `avatar` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '头像URL',
  `gender` tinyint(4) DEFAULT NULL COMMENT '性别:0-未知 1-男 2-女',
  `birthday` date DEFAULT NULL COMMENT '生日',
  `user_type` tinyint(4) DEFAULT '1' COMMENT '用户类型:1-普通用户 2-管理员',
  `status` tinyint(4) DEFAULT '1' COMMENT '状态:0-禁用 1-正常',
  `privacy_consent_version` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '同意的隐私说明版本',
  `privacy_consent_at` datetime DEFAULT NULL COMMENT '同意隐私说明的时间',
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `username` (`username`),
  UNIQUE KEY `email` (`email`),
  UNIQUE KEY `phone` (`phone`),
  KEY `idx_username` (`username`),
  KEY `idx_user_type` (`user_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

CREATE TABLE `knowledge_category` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '分类ID',
  `parent_id` bigint(20) DEFAULT '0' COMMENT '父分类ID(0为顶级)',
  `name` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '分类名称',
  `description` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '分类描述',
  `icon` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '分类图标',
  `sort_order` int(11) DEFAULT '0' COMMENT '排序',
  `status` tinyint(4) DEFAULT '1' COMMENT '状态:0-隐藏 1-显示',
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_parent_id` (`parent_id`),
  KEY `idx_sort_order` (`sort_order`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='知识分类表';

-- 退出登录后的 token 黑名单（只存 SHA-256 摘要，重启/多实例仍然有效）
CREATE TABLE `revoked_token` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `token_hash` char(64) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'token 的 SHA-256 摘要',
  `expires_at` datetime NOT NULL COMMENT 'token 过期时间，过期后可清理',
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '退出登录时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_token_hash` (`token_hash`),
  KEY `idx_revoked_expires_at` (`expires_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='已退出登录的token黑名单';

-- 管理员敏感操作审计（只追加）
CREATE TABLE `admin_audit_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `operator_username` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '操作人用户名快照',
  `action` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '操作类型',
  `target_type` varchar(40) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '对象类型',
  `target_id` varchar(64) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '对象ID',
  `detail` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '操作摘要/筛选条件',
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_audit_created_at` (`created_at`),
  KEY `idx_audit_operator` (`operator_username`),
  KEY `idx_audit_action` (`action`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='管理员操作审计日志';

CREATE TABLE `consultation_session` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '会话ID',
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `session_title` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '会话标题',
  `started_at` datetime DEFAULT CURRENT_TIMESTAMP,
  `last_emotion_analysis` json DEFAULT NULL COMMENT '最后一次情绪分析结果(JSON格式)',
  `last_emotion_updated_at` datetime DEFAULT NULL COMMENT '最后一次情绪分析更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_session` (`user_id`,`started_at`),
  KEY `idx_last_emotion_updated_at` (`last_emotion_updated_at`),
  CONSTRAINT `consultation_session_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='咨询会话表';

CREATE TABLE `emotion_diary` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '日记ID',
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `diary_date` date NOT NULL COMMENT '日记日期',
  `mood_score` tinyint(4) NOT NULL COMMENT '情绪评分(1-10)',
  `dominant_emotion` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '主要情绪',
  `emotion_triggers` text COLLATE utf8mb4_unicode_ci COMMENT '情绪触发因素',
  `diary_content` text COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '日记内容',
  `sleep_quality` tinyint(4) DEFAULT NULL COMMENT '睡眠质量(1-5)',
  `stress_level` tinyint(4) DEFAULT NULL COMMENT '压力水平(1-5)',
  `ai_emotion_analysis` text COLLATE utf8mb4_unicode_ci COMMENT 'AI情绪分析(JSON字符串)',
  `ai_analysis_updated_at` datetime DEFAULT NULL COMMENT 'AI分析更新时间',
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `user_date_unique` (`user_id`,`diary_date`),
  KEY `idx_user_diary` (`user_id`,`diary_date`),
  KEY `idx_ai_analysis_time` (`ai_analysis_updated_at`),
  CONSTRAINT `emotion_diary_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='情绪日记表';

CREATE TABLE `knowledge_article` (
  `id` varchar(36) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '文章ID(UUID)',
  `category_id` bigint(20) NOT NULL COMMENT '分类ID',
  `title` varchar(200) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '文章标题',
  `summary` text COLLATE utf8mb4_unicode_ci COMMENT '文章摘要',
  `content` longtext COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '文章内容',
  `cover_image` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '封面图片',
  `tags` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '标签',
  `author_id` bigint(20) DEFAULT NULL COMMENT '作者ID',
  `read_count` int(11) DEFAULT '0' COMMENT '阅读次数',
  `status` tinyint(4) DEFAULT '1' COMMENT '状态: 1-已发布',
  `published_at` datetime DEFAULT NULL COMMENT '发布时间',
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `author_id` (`author_id`),
  KEY `idx_category_article` (`category_id`,`published_at`),
  KEY `idx_title` (`title`),
  CONSTRAINT `knowledge_article_ibfk_1` FOREIGN KEY (`category_id`) REFERENCES `knowledge_category` (`id`),
  CONSTRAINT `knowledge_article_ibfk_2` FOREIGN KEY (`author_id`) REFERENCES `user` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='知识文章表';

CREATE TABLE `consultation_message` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '消息ID',
  `session_id` bigint(20) NOT NULL COMMENT '会话ID',
  `sender_type` tinyint(4) NOT NULL COMMENT '发送者类型 1:用户 2:AI助手',
  `message_type` tinyint(4) NOT NULL DEFAULT '1' COMMENT '消息类型 1:文本',
  `content` text COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '消息内容',
  `emotion_tag` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '情绪标签',
  `ai_model` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT 'AI模型',
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_session_message` (`session_id`,`created_at`),
  CONSTRAINT `consultation_message_ibfk_1` FOREIGN KEY (`session_id`) REFERENCES `consultation_session` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='咨询消息表';

CREATE TABLE `ai_analysis_task` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '任务ID',
  `diary_id` bigint(20) NOT NULL COMMENT '日记ID',
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `status` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '任务状态: PENDING/PROCESSING/COMPLETED/FAILED',
  `task_type` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '任务类型: AUTO/MANUAL/RETRY',
  `priority` int(11) NOT NULL DEFAULT '2' COMMENT '优先级: 1-低, 2-正常, 3-高, 4-紧急',
  `retry_count` int(11) NOT NULL DEFAULT '0' COMMENT '重试次数',
  `max_retry_count` int(11) NOT NULL DEFAULT '3' COMMENT '最大重试次数',
  `error_message` text COLLATE utf8mb4_unicode_ci COMMENT '错误信息',
  `started_at` datetime DEFAULT NULL COMMENT '处理开始时间',
  `completed_at` datetime DEFAULT NULL COMMENT '处理完成时间',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_diary_id` (`diary_id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_status` (`status`),
  KEY `idx_task_type` (`task_type`),
  KEY `idx_priority` (`priority`),
  KEY `idx_created_at` (`created_at`),
  KEY `idx_status_priority` (`status`,`priority`),
  KEY `idx_status_created_at` (`status`,`created_at`),
  KEY `idx_task_type_created_at` (`task_type`,`created_at`),
  KEY `idx_retry_status` (`status`,`retry_count`,`max_retry_count`),
  CONSTRAINT `fk_ai_task_diary` FOREIGN KEY (`diary_id`) REFERENCES `emotion_diary` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_ai_task_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='AI分析任务表(预留)';

CREATE TABLE `sys_file_info` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '文件ID',
  `file_name` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '原始文件名',
  `file_path` varchar(500) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '存储路径',
  `file_url` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '访问URL',
  `file_size` bigint(20) DEFAULT '0' COMMENT '文件大小(字节)',
  `file_type` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT 'MIME类型',
  `file_ext` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '扩展名',
  `uploader_id` bigint(20) DEFAULT NULL COMMENT '上传者ID',
  `biz_type` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '业务类型',
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_uploader` (`uploader_id`),
  KEY `idx_biz_type` (`biz_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统文件信息表(预留)';

CREATE TABLE `user_favorite` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '收藏ID',
  `user_id` bigint(20) NOT NULL COMMENT '用户ID',
  `article_id` varchar(36) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '文章ID',
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_article` (`user_id`,`article_id`),
  KEY `idx_user_favorite` (`user_id`,`created_at`),
  KEY `idx_article_id` (`article_id`),
  CONSTRAINT `user_favorite_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE,
  CONSTRAINT `user_favorite_ibfk_2` FOREIGN KEY (`article_id`) REFERENCES `knowledge_article` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户收藏表(预留)';

SET FOREIGN_KEY_CHECKS = 1;

-- 可选：初始知识分类（前台“知识科普”页面需要，不插入则页面为空）
-- INSERT INTO `knowledge_category` (`id`,`parent_id`,`name`,`sort_order`,`status`) VALUES
--   (1,0,'情绪管理',1,1),(2,0,'压力应对',2,1),(3,0,'人际关系',3,1),
--   (4,0,'睡眠健康',4,1),(5,0,'自我成长',5,1);

-- 可选：把已注册用户提升为管理员（注册后执行，重新登录生效）
-- UPDATE `user` SET `user_type` = 2 WHERE `username` = 'your-admin-username';
