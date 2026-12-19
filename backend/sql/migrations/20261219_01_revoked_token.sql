-- 已上线/已有数据的库执行一次：把退出登录黑名单从内存迁移到数据库
USE mental_health_assistant;

CREATE TABLE IF NOT EXISTS `revoked_token` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `token_hash` char(64) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'token 的 SHA-256 摘要',
  `expires_at` datetime NOT NULL COMMENT 'token 过期时间，过期后可清理',
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '退出登录时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_token_hash` (`token_hash`),
  KEY `idx_revoked_expires_at` (`expires_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='已退出登录的token黑名单';
