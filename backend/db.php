<?php
/**
 * اتصال PDO و ساخت/ارتقای خودکار جداول (MySQL برای هاست اشتراکی / SQLite برای تست لوکال)
 */

function sarvak_config(): array {
    static $cfg = null;
    if ($cfg !== null) {
        return $cfg;
    }
    $path = __DIR__ . '/config.php';
    if (!file_exists($path)) {
        http_response_code(503);
        header('Content-Type: application/json; charset=utf-8');
        echo json_encode([
            'ok' => false,
            'error' => 'فایل تنظیمات (config.php) یافت نشد. لطفاً ابتدا install.php را باز کنید یا config.example.php را کپی و تنظیم کنید.',
        ], JSON_UNESCAPED_UNICODE);
        exit;
    }
    $cfg = require $path;
    return $cfg;
}

function sarvak_is_sqlite(): bool {
    return (sarvak_config()['driver'] ?? 'mysql') === 'sqlite';
}

function sarvak_db(): PDO {
    static $pdo = null;
    if ($pdo !== null) {
        return $pdo;
    }
    $cfg = sarvak_config();
    $driver = $cfg['driver'] ?? 'mysql';

    if ($driver === 'sqlite') {
        $sqlitePath = $cfg['sqlite_path'] ?? (__DIR__ . '/sarvak_data.sqlite');
        $pdo = new PDO('sqlite:' . $sqlitePath, null, null, [
            PDO::ATTR_ERRMODE => PDO::ERRMODE_EXCEPTION,
            PDO::ATTR_DEFAULT_FETCH_MODE => PDO::FETCH_ASSOC,
        ]);
        $pdo->exec('PRAGMA foreign_keys = ON;');
        $pdo->exec('PRAGMA journal_mode = WAL;');
    } else {
        $m = $cfg['mysql'] ?? [];
        $host = $m['host'] ?? 'localhost';
        $port = (int)($m['port'] ?? 3306);
        $db   = $m['database'] ?? '';
        $user = $m['username'] ?? '';
        $pass = $m['password'] ?? '';
        $charset = $m['charset'] ?? 'utf8mb4';
        $dsn = "mysql:host={$host};port={$port};dbname={$db};charset={$charset}";
        $pdo = new PDO($dsn, $user, $pass, [
            PDO::ATTR_ERRMODE => PDO::ERRMODE_EXCEPTION,
            PDO::ATTR_DEFAULT_FETCH_MODE => PDO::FETCH_ASSOC,
            PDO::ATTR_EMULATE_PREPARES => false,
        ]);
    }
    sarvak_migrate_schema($pdo, $driver === 'sqlite');
    if (sarvak_table_exists($pdo, 'sarvak_entries', $driver === 'sqlite')) {
        sarvak_upgrade_v3($pdo, $driver === 'sqlite');
    }
    return $pdo;
}

function sarvak_table_exists(PDO $pdo, string $table, bool $isSqlite): bool {
    $sql = $isSqlite
        ? "SELECT name FROM sqlite_master WHERE type = 'table' AND name = " . $pdo->quote($table)
        : 'SHOW TABLES LIKE ' . $pdo->quote($table);
    return (bool)$pdo->query($sql)->fetch();
}

function sarvak_ensure_schema(PDO $pdo, bool $isSqlite): void {
    if ($isSqlite) {
        $pdo->exec("CREATE TABLE IF NOT EXISTS sarvak_users (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            name TEXT NOT NULL,
            email TEXT NOT NULL UNIQUE,
            password_hash TEXT NOT NULL,
            created_at INTEGER NOT NULL
        )");
        $pdo->exec("CREATE TABLE IF NOT EXISTS sarvak_tokens (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            user_id INTEGER NOT NULL,
            token_hash TEXT NOT NULL UNIQUE,
            device_name TEXT NOT NULL DEFAULT '',
            created_at INTEGER NOT NULL,
            last_used_at INTEGER NOT NULL,
            FOREIGN KEY (user_id) REFERENCES sarvak_users(id) ON DELETE CASCADE
        )");
        $pdo->exec("CREATE TABLE IF NOT EXISTS sarvak_contacts (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            user_id INTEGER NOT NULL,
            uuid TEXT NOT NULL,
            name TEXT NOT NULL,
            phone TEXT NOT NULL DEFAULT '',
            phone_normalized TEXT NOT NULL DEFAULT '',
            company TEXT NOT NULL DEFAULT '',
            tags TEXT NOT NULL DEFAULT '',
            summary_note TEXT,
            is_pinned INTEGER NOT NULL DEFAULT 0,
            avatar_color INTEGER NOT NULL DEFAULT 0,
            is_deleted INTEGER NOT NULL DEFAULT 0,
            created_at INTEGER NOT NULL,
            updated_at INTEGER NOT NULL,
            server_updated_at INTEGER NOT NULL,
            UNIQUE (user_id, uuid),
            FOREIGN KEY (user_id) REFERENCES sarvak_users(id) ON DELETE CASCADE
        )");
        $pdo->exec("CREATE INDEX IF NOT EXISTS idx_sarvak_contacts_sync ON sarvak_contacts (user_id, server_updated_at)");
        $pdo->exec("CREATE TABLE IF NOT EXISTS sarvak_entries (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            user_id INTEGER NOT NULL,
            uuid TEXT NOT NULL,
            contact_uuid TEXT NOT NULL,
            type TEXT NOT NULL DEFAULT 'note',
            content TEXT NOT NULL,
            amount INTEGER,
            due_at INTEGER,
            is_done INTEGER NOT NULL DEFAULT 0,
            sent_via_sms INTEGER NOT NULL DEFAULT 0,
            sms_status TEXT NOT NULL DEFAULT 'none',
            sms_sent_at INTEGER,
            sms_phone TEXT,
            media_type TEXT,
            media_uuid TEXT,
            media_name TEXT,
            media_duration_ms INTEGER,
            is_deleted INTEGER NOT NULL DEFAULT 0,
            created_at INTEGER NOT NULL,
            updated_at INTEGER NOT NULL,
            server_updated_at INTEGER NOT NULL,
            UNIQUE (user_id, uuid),
            FOREIGN KEY (user_id) REFERENCES sarvak_users(id) ON DELETE CASCADE
        )");
        $pdo->exec("CREATE INDEX IF NOT EXISTS idx_sarvak_entries_sync ON sarvak_entries (user_id, server_updated_at)");
        $pdo->exec("CREATE INDEX IF NOT EXISTS idx_sarvak_entries_contact ON sarvak_entries (user_id, contact_uuid, created_at)");
        $pdo->exec("CREATE TABLE IF NOT EXISTS sarvak_media (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            user_id INTEGER NOT NULL,
            uuid TEXT NOT NULL,
            entry_uuid TEXT,
            kind TEXT NOT NULL,
            mime_type TEXT NOT NULL,
            file_name TEXT NOT NULL,
            storage_path TEXT NOT NULL,
            size_bytes INTEGER NOT NULL DEFAULT 0,
            created_at INTEGER NOT NULL,
            UNIQUE (user_id, uuid),
            FOREIGN KEY (user_id) REFERENCES sarvak_users(id) ON DELETE CASCADE
        )");
    } else {
        $sql = file_get_contents(__DIR__ . '/schema.sql');
        if ($sql === false) {
            throw new RuntimeException('schema.sql not found');
        }
        foreach (explode(';', $sql) as $stmt) {
            $trimmed = trim(preg_replace('/--.*$/m', '', $stmt));
            if ($trimmed !== '') {
                $pdo->exec($trimmed);
            }
        }
    }
    sarvak_upgrade_v3($pdo, $isSqlite);
}

/**
 * ستون‌ها و جدول‌هایی که برای همگام‌سازی کامل اپ (نسخه ۳) لازم‌اند.
 * تکرارپذیر است و داده‌ی موجود را تغییر نمی‌دهد. خطاها عمداً پنهان نمی‌شوند.
 */
function sarvak_upgrade_v3(PDO $pdo, bool $isSqlite): void {
    $columns = [
        'sarvak_contacts' => [
            'category' => ["TEXT NOT NULL DEFAULT ''", "VARCHAR(64) NOT NULL DEFAULT ''"],
        ],
        'sarvak_entries' => [
            'title'         => ['TEXT', 'TEXT NULL'],
            'rich_json'     => ['TEXT', 'MEDIUMTEXT NULL'],
            'folder_uuid'   => ['TEXT', 'VARCHAR(64) NULL'],
            'tags_csv'      => ['TEXT', 'TEXT NULL'],
            'is_pinned'     => ['INTEGER NOT NULL DEFAULT 0', 'TINYINT(1) NOT NULL DEFAULT 0'],
            'is_locked'     => ['INTEGER NOT NULL DEFAULT 0', 'TINYINT(1) NOT NULL DEFAULT 0'],
            'bg_color'      => ['INTEGER NOT NULL DEFAULT 0', 'INT NOT NULL DEFAULT 0'],
            'reminder_at'   => ['INTEGER', 'BIGINT NULL'],
            'priority'      => ['INTEGER NOT NULL DEFAULT 0', 'INT NOT NULL DEFAULT 0'],
            'repeat_rule'   => ['TEXT', 'VARCHAR(16) NULL'],
            'subtasks_json' => ['TEXT', 'MEDIUMTEXT NULL'],
            'deleted_at'    => ['INTEGER', 'BIGINT NULL'],
        ],
    ];
    foreach ($columns as $table => $defs) {
        $existing = $isSqlite
            ? array_column($pdo->query("PRAGMA table_info({$table})")->fetchAll(), 'name')
            : array_column($pdo->query("SHOW COLUMNS FROM `{$table}`")->fetchAll(), 'Field');
        foreach ($defs as $name => [$sqliteType, $mysqlType]) {
            if (in_array($name, $existing, true)) continue;
            $type = $isSqlite ? $sqliteType : $mysqlType;
            $pdo->exec("ALTER TABLE {$table} ADD COLUMN {$name} {$type}");
            // متن‌های بلند فارسی در TEXT جا نمی‌شوند
            if (!$isSqlite && $name === 'rich_json') {
                $pdo->exec('ALTER TABLE sarvak_entries MODIFY content MEDIUMTEXT NOT NULL');
            }
        }
    }
    $pdo->exec('CREATE TABLE IF NOT EXISTS sarvak_folders (
        user_id BIGINT NOT NULL,
        uuid VARCHAR(64) NOT NULL,
        name VARCHAR(180) NOT NULL,
        color_index INT NOT NULL DEFAULT 0,
        sort_order INT NOT NULL DEFAULT 0,
        is_deleted INT NOT NULL DEFAULT 0,
        created_at BIGINT NOT NULL,
        updated_at BIGINT NOT NULL,
        server_updated_at BIGINT NOT NULL,
        PRIMARY KEY (user_id, uuid)
    )' . ($isSqlite ? '' : ' ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci'));
}

/**
 * ارتقای خودکار و بی‌خطر دیتابیس‌های نسخه ۱ به نسخه ۲ (افزودن ستون‌های رسانه و جدول sarvak_media)
 */
function sarvak_migrate_schema(PDO $pdo, bool $isSqlite): void {
    static $done = false;
    if ($done) {
        return;
    }
    $done = true;

    try {
        if ($isSqlite) {
            $cols = [];
            $res = $pdo->query("PRAGMA table_info(sarvak_entries)");
            if (!$res) return;
            foreach ($res->fetchAll() as $r) {
                $cols[] = $r['name'];
            }
            if (!$cols) return;
            if (!in_array('media_type', $cols, true)) $pdo->exec("ALTER TABLE sarvak_entries ADD COLUMN media_type TEXT");
            if (!in_array('media_uuid', $cols, true)) $pdo->exec("ALTER TABLE sarvak_entries ADD COLUMN media_uuid TEXT");
            if (!in_array('media_name', $cols, true)) $pdo->exec("ALTER TABLE sarvak_entries ADD COLUMN media_name TEXT");
            if (!in_array('media_duration_ms', $cols, true)) $pdo->exec("ALTER TABLE sarvak_entries ADD COLUMN media_duration_ms INTEGER");
            $pdo->exec("CREATE TABLE IF NOT EXISTS sarvak_media (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                user_id INTEGER NOT NULL,
                uuid TEXT NOT NULL,
                entry_uuid TEXT,
                kind TEXT NOT NULL,
                mime_type TEXT NOT NULL,
                file_name TEXT NOT NULL,
                storage_path TEXT NOT NULL,
                size_bytes INTEGER NOT NULL DEFAULT 0,
                created_at INTEGER NOT NULL,
                UNIQUE (user_id, uuid),
                FOREIGN KEY (user_id) REFERENCES sarvak_users(id) ON DELETE CASCADE
            )");
        } else {
            $stmt = $pdo->query("SHOW COLUMNS FROM `sarvak_entries`");
            if (!$stmt) return;
            $cols = array_column($stmt->fetchAll(), 'Field');
            if (!$cols) return;
            if (!in_array('media_type', $cols, true)) {
                $pdo->exec("ALTER TABLE `sarvak_entries` ADD COLUMN `media_type` VARCHAR(16) NULL AFTER `sms_phone`");
            }
            if (!in_array('media_uuid', $cols, true)) {
                $pdo->exec("ALTER TABLE `sarvak_entries` ADD COLUMN `media_uuid` VARCHAR(64) NULL AFTER `media_type`");
            }
            if (!in_array('media_name', $cols, true)) {
                $pdo->exec("ALTER TABLE `sarvak_entries` ADD COLUMN `media_name` VARCHAR(180) NULL AFTER `media_uuid`");
            }
            if (!in_array('media_duration_ms', $cols, true)) {
                $pdo->exec("ALTER TABLE `sarvak_entries` ADD COLUMN `media_duration_ms` INT NULL AFTER `media_name`");
            }
            $pdo->exec("CREATE TABLE IF NOT EXISTS `sarvak_media` (
                `id` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
                `user_id` BIGINT UNSIGNED NOT NULL,
                `uuid` VARCHAR(64) NOT NULL,
                `entry_uuid` VARCHAR(64) NULL,
                `kind` VARCHAR(16) NOT NULL,
                `mime_type` VARCHAR(80) NOT NULL,
                `file_name` VARCHAR(180) NOT NULL,
                `storage_path` VARCHAR(255) NOT NULL,
                `size_bytes` BIGINT UNSIGNED NOT NULL DEFAULT 0,
                `created_at` BIGINT NOT NULL,
                PRIMARY KEY (`id`),
                UNIQUE KEY `uniq_sarvak_media_user_uuid` (`user_id`, `uuid`),
                KEY `idx_sarvak_media_entry` (`user_id`, `entry_uuid`),
                CONSTRAINT `fk_sarvak_media_user` FOREIGN KEY (`user_id`) REFERENCES `sarvak_users` (`id`) ON DELETE CASCADE
            ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci");
        }
    } catch (Throwable $ignored) {
        // اگر جداول هنوز ساخته نشده‌اند (مثلاً حین نصب اولیه)، بی‌صدا رد می‌شود
    }
}
