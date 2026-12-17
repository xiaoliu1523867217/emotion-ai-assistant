/*
 Navicat Premium Dump SQL

 Source Server         : mysql8.0
 Source Server Type    : MySQL
 Source Server Version : 80042 (8.0.42)
 Source Host           : localhost:3306
 Source Schema         : mental_health_assistant

 Target Server Type    : MySQL
 Target Server Version : 50726 (5.7.26)
 File Encoding         : 65001

 Date: 12/12/2026 16:40:00
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- 建库（原 dump 未包含，这里补上，直接整文件运行即可）
-- ----------------------------
CREATE DATABASE IF NOT EXISTS `mental_health_assistant`
  DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE `mental_health_assistant`;

-- ----------------------------
-- Table structure for ai_analysis_task
-- ----------------------------
DROP TABLE IF EXISTS `ai_analysis_task`;
CREATE TABLE `ai_analysis_task`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '任务ID',
  `diary_id` bigint NOT NULL COMMENT '日记ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '任务状态: PENDING/PROCESSING/COMPLETED/FAILED',
  `task_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '任务类型: AUTO/MANUAL/RETRY',
  `priority` int NOT NULL DEFAULT 2 COMMENT '优先级: 1-低, 2-正常, 3-高, 4-紧急',
  `retry_count` int NOT NULL DEFAULT 0 COMMENT '重试次数',
  `max_retry_count` int NOT NULL DEFAULT 3 COMMENT '最大重试次数',
  `error_message` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL COMMENT '错误信息',
  `started_at` datetime NULL DEFAULT NULL COMMENT '处理开始时间',
  `completed_at` datetime NULL DEFAULT NULL COMMENT '处理完成时间',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_diary_id`(`diary_id` ASC) USING BTREE,
  INDEX `idx_user_id`(`user_id` ASC) USING BTREE,
  INDEX `idx_status`(`status` ASC) USING BTREE,
  INDEX `idx_task_type`(`task_type` ASC) USING BTREE,
  INDEX `idx_priority`(`priority` ASC) USING BTREE,
  INDEX `idx_created_at`(`created_at` ASC) USING BTREE,
  INDEX `idx_status_priority`(`status` ASC, `priority` ASC) USING BTREE,
  INDEX `idx_status_created_at`(`status` ASC, `created_at` ASC) USING BTREE,
  INDEX `idx_task_type_created_at`(`task_type` ASC, `created_at` ASC) USING BTREE,
  INDEX `idx_retry_status`(`status` ASC, `retry_count` ASC, `max_retry_count` ASC) USING BTREE,
  CONSTRAINT `fk_ai_task_diary` FOREIGN KEY (`diary_id`) REFERENCES `emotion_diary` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `fk_ai_task_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 46 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = 'AI分析任务表';

-- ----------------------------
-- Records of ai_analysis_task
-- ----------------------------
INSERT INTO `ai_analysis_task` VALUES (32, 8, 2, 'COMPLETED', 'AUTO', 2, 0, 3, NULL, '2025-09-14 09:10:12', '2025-09-14 09:10:38', '2025-09-14 09:10:12', '2025-09-14 09:10:38');
INSERT INTO `ai_analysis_task` VALUES (33, 8, 2, 'COMPLETED', 'AUTO', 2, 0, 3, NULL, '2025-09-14 21:02:05', '2025-09-14 21:02:31', '2025-09-14 21:02:05', '2025-09-14 21:02:31');

-- ----------------------------
-- Table structure for consultation_message
-- ----------------------------
DROP TABLE IF EXISTS `consultation_message`;
CREATE TABLE `consultation_message`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '消息ID',
  `session_id` bigint NOT NULL COMMENT '会话ID',
  `sender_type` tinyint NOT NULL COMMENT '发送者类型 1:用户 2:AI助手',
  `message_type` tinyint NOT NULL DEFAULT 1 COMMENT '消息类型 1:文本',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '消息内容',
  `emotion_tag` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '情绪标签',
  `ai_model` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT 'AI模型',
  `created_at` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_session_message`(`session_id` ASC, `created_at` ASC) USING BTREE,
  CONSTRAINT `consultation_message_ibfk_1` FOREIGN KEY (`session_id`) REFERENCES `consultation_session` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 111 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '咨询消息表';

-- ----------------------------
-- Records of consultation_message
-- ----------------------------
INSERT INTO `consultation_message` VALUES (98, 17, 1, 1, '最近工作压力好大，晚上总是睡不着。', NULL, NULL, '2025-09-14 14:11:58');
INSERT INTO `consultation_message` VALUES (99, 17, 2, 1, '听起来你最近承受了不少压力。能具体说说是什么让你最焦虑吗？', '焦虑', 'qwen-plus', '2025-09-14 14:12:06');
INSERT INTO `consultation_message` VALUES (100, 17, 1, 1, '项目要上线，天天加班，感觉喘不过气。', NULL, NULL, '2025-09-14 14:12:40');
INSERT INTO `consultation_message` VALUES (101, 17, 2, 1, '长期加班确实会消耗很多能量。我们可以先试试每天留十分钟做一次深呼吸练习。', '疲惫', 'qwen-plus', '2025-09-14 14:12:52');
INSERT INTO `consultation_message` VALUES (102, 18, 1, 1, '我和室友最近总是吵架，很难受。', NULL, NULL, '2025-11-10 12:57:46');
INSERT INTO `consultation_message` VALUES (103, 18, 2, 1, '和亲近的人起冲突确实会让人难过。你觉得矛盾主要来自哪里呢？', '难过', 'qwen-plus', '2025-11-10 12:57:58');

-- ----------------------------
-- Table structure for consultation_session
-- ----------------------------
DROP TABLE IF EXISTS `consultation_session`;
CREATE TABLE `consultation_session`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '会话ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `session_title` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '会话标题',
  `started_at` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  `last_emotion_analysis` json NULL COMMENT '最后一次情绪分析结果(JSON格式)',
  `last_emotion_updated_at` datetime NULL DEFAULT NULL COMMENT '最后一次情绪分析更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user_session`(`user_id` ASC, `started_at` ASC) USING BTREE,
  INDEX `idx_last_emotion_updated_at`(`last_emotion_updated_at` ASC) USING BTREE,
  CONSTRAINT `consultation_session_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 22 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '咨询会话表';

-- ----------------------------
-- Records of consultation_session
-- ----------------------------
INSERT INTO `consultation_session` VALUES (17, 2, '小暖助手 - 9/14/2025, 2:11:52 PM', '2025-09-14 14:11:52', '{"emotion": "焦虑", "score": 4, "suggestion": "尝试规律作息与深呼吸练习"}', '2025-09-14 14:13:10');
INSERT INTO `consultation_session` VALUES (18, 2, '小暖助手 - 2025/11/10 12:57:39', '2025-11-10 12:57:39', '{"emotion": "难过", "score": 5, "suggestion": "与对方做一次平静的沟通"}', '2025-11-10 12:58:20');
INSERT INTO `consultation_session` VALUES (19, 2, '小暖助手 - 2025/11/10 13:07:18', '2025-11-10 13:07:18', NULL, NULL);
INSERT INTO `consultation_session` VALUES (20, 2, '小暖助手 - 2025/11/10 19:05:16', '2025-11-10 19:05:16', NULL, NULL);

-- ----------------------------
-- Table structure for emotion_diary
-- ----------------------------
DROP TABLE IF EXISTS `emotion_diary`;
CREATE TABLE `emotion_diary`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '日记ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `diary_date` date NOT NULL COMMENT '日记日期',
  `mood_score` tinyint NOT NULL COMMENT '情绪评分(1-10)',
  `dominant_emotion` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '主要情绪',
  `emotion_triggers` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL COMMENT '情绪触发因素',
  `diary_content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '日记内容',
  `sleep_quality` tinyint NULL DEFAULT NULL COMMENT '睡眠质量(1-5)',
  `stress_level` tinyint NULL DEFAULT NULL COMMENT '压力水平(1-5)',
  `ai_emotion_analysis` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL COMMENT 'AI情绪分析',
  `ai_analysis_updated_at` datetime NULL DEFAULT NULL COMMENT 'AI分析更新时间',
  `created_at` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `user_date_unique`(`user_id` ASC, `diary_date` ASC) USING BTREE,
  INDEX `idx_user_diary`(`user_id` ASC, `diary_date` ASC) USING BTREE,
  INDEX `idx_ai_analysis_time`(`ai_analysis_updated_at` ASC) USING BTREE,
  CONSTRAINT `emotion_diary_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 29 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '情绪日记表';

-- ----------------------------
-- Records of emotion_diary
-- ----------------------------
INSERT INTO `emotion_diary` VALUES (2, 2, '2025-09-08', 7, '平静', '和同事一起吃了午饭', '今天整体状态不错，工作推进顺利，晚上还去散了步。', 4, 2, '情绪偏正向，建议保持规律作息。', '2025-09-08 21:30:11', '2025-09-08 21:20:03', '2025-09-08 21:30:11');
INSERT INTO `emotion_diary` VALUES (3, 2, '2025-09-09', 6, '疲惫', '项目需求反复变更', '加班到九点，需求又改了一版，有点心累。', 3, 4, '压力水平偏高，注意给自己留出休息时间。', '2025-09-09 22:10:05', '2025-09-09 22:01:44', '2025-09-09 22:10:05');
INSERT INTO `emotion_diary` VALUES (4, 2, '2025-09-10', 8, '愉悦', '收到了朋友的礼物', '意外收到朋友寄来的礼物，心情一下子变好了。', 5, 1, '情绪积极，人际关系是重要的支持来源。', '2025-09-10 20:15:22', '2025-09-10 20:05:10', '2025-09-10 20:15:22');
INSERT INTO `emotion_diary` VALUES (5, 2, '2025-09-11', 4, '焦虑', '担心项目上线延期', '一整天都在担心上线时间，晚上翻来覆去睡不着。', 2, 5, '焦虑情绪明显，建议尝试呼吸放松练习。', '2025-09-11 23:05:31', '2025-09-11 22:58:02', '2025-09-11 23:05:31');
INSERT INTO `emotion_diary` VALUES (6, 2, '2025-09-12', 6, '平静', '完成了阶段目标', '虽然累，但阶段目标按时完成，还算踏实。', 3, 3, '情绪平稳，可适当增加放松活动。', '2025-09-12 21:40:18', '2025-09-12 21:31:26', '2025-09-12 21:40:18');
INSERT INTO `emotion_diary` VALUES (14, 4, '2025-09-08', 5, '低落', '和室友发生争执', '因为打扫卫生的事吵了一架，心里挺堵的。', 3, 4, '人际关系冲突引发低落，建议冷静后再沟通。', '2025-09-08 22:30:00', '2025-09-08 22:20:41', '2025-09-08 22:30:00');
INSERT INTO `emotion_diary` VALUES (15, 4, '2025-09-09', 6, '平静', '独自去图书馆看书', '一个人待了一下午，反而觉得轻松。', 4, 2, '独处有助于情绪恢复。', '2025-09-09 21:05:12', '2025-09-09 20:58:33', '2025-09-09 21:05:12');

-- ----------------------------
-- Table structure for knowledge_article
-- ----------------------------
DROP TABLE IF EXISTS `knowledge_article`;
CREATE TABLE `knowledge_article`  (
  `id` varchar(36) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '文章ID(UUID)',
  `category_id` bigint NOT NULL COMMENT '分类ID',
  `title` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '文章标题',
  `summary` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL COMMENT '文章摘要',
  `content` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '文章内容',
  `cover_image` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '封面图片',
  `tags` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '标签',
  `author_id` bigint NULL DEFAULT NULL COMMENT '作者ID',
  `read_count` int NULL DEFAULT 0 COMMENT '阅读次数',
  `status` tinyint NULL DEFAULT 1 COMMENT '状态: 1-已发布',
  `published_at` datetime NULL DEFAULT NULL COMMENT '发布时间',
  `created_at` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `author_id`(`author_id` ASC) USING BTREE,
  INDEX `idx_category_article`(`category_id` ASC, `published_at` ASC) USING BTREE,
  INDEX `idx_title`(`title` ASC) USING BTREE,
  CONSTRAINT `knowledge_article_ibfk_1` FOREIGN KEY (`category_id`) REFERENCES `knowledge_category` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `knowledge_article_ibfk_2` FOREIGN KEY (`author_id`) REFERENCES `user` (`id`) ON DELETE SET NULL ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '知识文章表';

-- ----------------------------
-- Records of knowledge_article
-- ----------------------------
INSERT INTO `knowledge_article` VALUES ('a1000000-0000-4000-8000-000000000001', 1, '认识你的情绪：从命名开始', '给情绪起个名字，是管理情绪的第一步。', '<p>当我们能够准确地说出"我现在感到焦虑"，大脑的应激反应就会开始下降。本文介绍情绪命名的原理与练习方法。</p>', NULL, '情绪,自我觉察', 1, 128, 1, '2025-09-01 10:00:00', '2025-09-01 10:00:00', '2025-09-01 10:00:00');
INSERT INTO `knowledge_article` VALUES ('a1000000-0000-4000-8000-000000000002', 2, '三分钟呼吸空间练习', '一个随时可用的减压小练习。', '<p>找一个安静的地方坐下，用三分钟时间把注意力放在呼吸上，感受气息的进出，不做任何评判。</p>', NULL, '减压,正念', 1, 96, 1, '2025-09-05 09:30:00', '2025-09-05 09:30:00', '2025-09-05 09:30:00');
INSERT INTO `knowledge_article` VALUES ('a1000000-0000-4000-8000-000000000003', 3, '如何进行一次不伤人的沟通', '非暴力沟通的四个步骤。', '<p>观察、感受、需要、请求——用这四个步骤表达自己，可以大幅降低对话的火药味。</p>', NULL, '沟通,人际关系', 1, 74, 1, '2025-09-10 14:20:00', '2025-09-10 14:20:00', '2025-09-10 14:20:00');

-- ----------------------------
-- Table structure for knowledge_category
-- ----------------------------
DROP TABLE IF EXISTS `knowledge_category`;
CREATE TABLE `knowledge_category`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '分类ID',
  `parent_id` bigint NULL DEFAULT 0 COMMENT '父分类ID(0为顶级)',
  `name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '分类名称',
  `description` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '分类描述',
  `icon` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '分类图标',
  `sort_order` int NULL DEFAULT 0 COMMENT '排序',
  `status` tinyint NULL DEFAULT 1 COMMENT '状态:0-隐藏 1-显示',
  `created_at` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_parent_id`(`parent_id` ASC) USING BTREE,
  INDEX `idx_sort_order`(`sort_order` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 6 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '知识分类表';

-- ----------------------------
-- Records of knowledge_category
-- ----------------------------
INSERT INTO `knowledge_category` VALUES (1, 0, '情绪管理', '认识与调节情绪', NULL, 1, 1, '2025-08-20 10:00:00', '2025-08-20 10:00:00');
INSERT INTO `knowledge_category` VALUES (2, 0, '压力应对', '缓解压力与焦虑', NULL, 2, 1, '2025-08-20 10:00:00', '2025-08-20 10:00:00');
INSERT INTO `knowledge_category` VALUES (3, 0, '人际关系', '沟通与相处之道', NULL, 3, 1, '2025-08-20 10:00:00', '2025-08-20 10:00:00');
INSERT INTO `knowledge_category` VALUES (4, 0, '睡眠健康', '改善睡眠质量', NULL, 4, 1, '2025-08-20 10:00:00', '2025-08-20 10:00:00');
INSERT INTO `knowledge_category` VALUES (5, 0, '自我成长', '认识自我与成长', NULL, 5, 1, '2025-08-20 10:00:00', '2025-08-20 10:00:00');

-- ----------------------------
-- Table structure for sys_file_info
-- ----------------------------
DROP TABLE IF EXISTS `sys_file_info`;
CREATE TABLE `sys_file_info`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '文件ID',
  `file_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '原始文件名',
  `file_path` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '存储路径',
  `file_url` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '访问URL',
  `file_size` bigint NULL DEFAULT 0 COMMENT '文件大小(字节)',
  `file_type` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT 'MIME类型',
  `file_ext` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '扩展名',
  `uploader_id` bigint NULL DEFAULT NULL COMMENT '上传者ID',
  `biz_type` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '业务类型',
  `created_at` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_uploader`(`uploader_id` ASC) USING BTREE,
  INDEX `idx_biz_type`(`biz_type` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '系统文件信息表';

-- ----------------------------
-- Table structure for user
-- ----------------------------
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `username` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '用户名',
  `email` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '邮箱',
  `phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '手机号',
  `password` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '密码',
  `nickname` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '昵称',
  `avatar` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '头像URL',
  `gender` tinyint NULL DEFAULT NULL COMMENT '性别:0-未知 1-男 2-女',
  `birthday` date NULL DEFAULT NULL COMMENT '生日',
  `user_type` tinyint NULL DEFAULT 1 COMMENT '用户类型:1-普通用户 2-管理员',
  `status` tinyint NULL DEFAULT 1 COMMENT '状态:0-禁用 1-正常',
  `created_at` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `username`(`username` ASC) USING BTREE,
  UNIQUE INDEX `email`(`email` ASC) USING BTREE,
  UNIQUE INDEX `phone`(`phone` ASC) USING BTREE,
  INDEX `idx_username`(`username` ASC) USING BTREE,
  INDEX `idx_user_type`(`user_type` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 5 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '用户表';

-- ----------------------------
-- Records of user  （密码统一为 123456，bcrypt 加密）
-- ----------------------------
INSERT INTO `user` VALUES (1, 'admin', 'admin@example.com', '13123456789', '$2y$10$k.Zt39JC.ZtRhtzqPsccguQy52abIWPWTSJLezBrtlwtRoSa/YV.e', '系统管理员', NULL, 1, '2019-09-02', 2, 1, '2025-08-01 09:00:00', '2025-08-01 09:00:00');
INSERT INTO `user` VALUES (2, 'test', '15165@qq.com', '13132584165', '$2y$10$k.Zt39JC.ZtRhtzqPsccguQy52abIWPWTSJLezBrtlwtRoSa/YV.e', '小暖用户', NULL, 1, '2002-08-01', 1, 1, '2025-08-01 09:05:00', '2025-08-01 09:05:00');
INSERT INTO `user` VALUES (4, 'ces', '1111111111@13123456654', '13123456654', '$2y$10$k.Zt39JC.ZtRhtzqPsccguQy52abIWPWTSJLezBrtlwtRoSa/YV.e', '测试账号', NULL, NULL, '2025-10-09', 1, 1, '2025-10-09 10:00:00', '2025-10-09 10:00:00');

-- ----------------------------
-- Table structure for user_favorite
-- ----------------------------
DROP TABLE IF EXISTS `user_favorite`;
CREATE TABLE `user_favorite`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '收藏ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `article_id` varchar(36) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '文章ID',
  `created_at` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_user_article`(`user_id` ASC, `article_id` ASC) USING BTREE,
  INDEX `idx_user_favorite`(`user_id` ASC, `created_at` ASC) USING BTREE,
  INDEX `idx_article_id`(`article_id` ASC) USING BTREE,
  CONSTRAINT `user_favorite_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `user_favorite_ibfk_2` FOREIGN KEY (`article_id`) REFERENCES `knowledge_article` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 4 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '用户收藏表';

-- ----------------------------
-- Records of user_favorite
-- ----------------------------
INSERT INTO `user_favorite` VALUES (1, 2, 'a1000000-0000-4000-8000-000000000001', '2025-09-02 10:12:00');
INSERT INTO `user_favorite` VALUES (2, 2, 'a1000000-0000-4000-8000-000000000002', '2025-09-06 08:45:00');
INSERT INTO `user_favorite` VALUES (3, 4, 'a1000000-0000-4000-8000-000000000003', '2025-09-11 19:30:00');

SET FOREIGN_KEY_CHECKS = 1;
