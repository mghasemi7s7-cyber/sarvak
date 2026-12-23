-- ساختار دیتابیس سروک (Sarvak) برای MySQL / MariaDB (UTF8MB4)
-- می‌توانید این فایل را در phpMyAdmin ایمپورت کنید یا از install.php استفاده نمایید.

CREATE TABLE IF NOT EXISTS `sarvak_users` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `name` VARCHAR(120) NOT NULL,
  `email` VARCHAR(190) NOT NULL,
  `password_hash` VARCHAR(255) NOT NULL,
  `created_at` BIGINT NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uniq_sarvak_users_email` (`email`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `sarvak_tokens` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `user_id` BIGINT UNSIGNED NOT NULL,
  `token_hash` CHAR(64) NOT NULL,
  `device_name` VARCHAR(120) NOT NULL DEFAULT '',
  `created_at` BIGINT NOT NULL,
  `last_used_at` BIGINT NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uniq_sarvak_tokens_hash` (`token_hash`),
  KEY `idx_sarvak_tokens_user` (`user_id`),
  CONSTRAINT `fk_sarvak_tokens_user` FOREIGN KEY (`user_id`) REFERENCES `sarvak_users` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `sarvak_contacts` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `user_id` BIGINT UNSIGNED NOT NULL,
  `uuid` VARCHAR(64) NOT NULL,
  `name` VARCHAR(180) NOT NULL,
  `phone` VARCHAR(60) NOT NULL DEFAULT '',
  `phone_normalized` VARCHAR(32) NOT NULL DEFAULT '',
  `company` VARCHAR(180) NOT NULL DEFAULT '',
  `tags` VARCHAR(255) NOT NULL DEFAULT '',
  `summary_note` TEXT NULL,
  `is_pinned` TINYINT(1) NOT NULL DEFAULT 0,
  `avatar_color` INT NOT NULL DEFAULT 0,
  `is_deleted` TINYINT(1) NOT NULL DEFAULT 0,
  `created_at` BIGINT NOT NULL,
  `updated_at` BIGINT NOT NULL,
  `server_updated_at` BIGINT NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uniq_sarvak_contact_user_uuid` (`user_id`, `uuid`),
  KEY `idx_sarvak_contacts_sync` (`user_id`, `server_updated_at`),
  KEY `idx_sarvak_contacts_phone` (`user_id`, `phone_normalized`),
  CONSTRAINT `fk_sarvak_contacts_user` FOREIGN KEY (`user_id`) REFERENCES `sarvak_users` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `sarvak_entries` (
  `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  `user_id` BIGINT UNSIGNED NOT NULL,
  `uuid` VARCHAR(64) NOT NULL,
  `contact_uuid` VARCHAR(64) NOT NULL,
  `type` VARCHAR(24) NOT NULL DEFAULT 'note',
  `content` TEXT NOT NULL,
  `amount` BIGINT NULL,
  `due_at` BIGINT NULL,
  `is_done` TINYINT(1) NOT NULL DEFAULT 0,
  `sent_via_sms` TINYINT(1) NOT NULL DEFAULT 0,
  `sms_status` VARCHAR(20) NOT NULL DEFAULT 'none',
  `sms_sent_at` BIGINT NULL,
  `sms_phone` VARCHAR(60) NULL,
  `is_deleted` TINYINT(1) NOT NULL DEFAULT 0,
  `created_at` BIGINT NOT NULL,
  `updated_at` BIGINT NOT NULL,
  `server_updated_at` BIGINT NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uniq_sarvak_entry_user_uuid` (`user_id`, `uuid`),
  KEY `idx_sarvak_entries_sync` (`user_id`, `server_updated_at`),
  KEY `idx_sarvak_entries_contact` (`user_id`, `contact_uuid`, `created_at`),
  KEY `idx_sarvak_entries_type` (`user_id`, `type`, `is_deleted`),
  CONSTRAINT `fk_sarvak_entries_user` FOREIGN KEY (`user_id`) REFERENCES `sarvak_users` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
