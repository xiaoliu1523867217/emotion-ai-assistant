-- 已有数据的库执行一次：隐私同意留痕 + 管理员审计日志
-- 注意：MySQL 5.7 不支持 ADD COLUMN IF NOT EXISTS，本脚本只能执行一次。
USE mental_health_assistant;

ALTER TABLE `user`
  ADD COLUMN `privacy_consent_version` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '同意的隐私说明版本' AFTER `status`,
  ADD COLUMN `privacy_consent_at` datetime DEFAULT NULL COMMENT '同意隐私说明的时间' AFTER `privacy_consent_version`;

CREATE TABLE IF NOT EXISTS `admin_audit_log` (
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
