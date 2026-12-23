<?php
/**
 * اتصال PDO و ساخت خودکار جداول (MySQL برای هاست اشتراکی / SQLite برای تست لوکال)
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
    return $pdo;
}

function sarvak_is_sqlite(): bool {
    return (sarvak_config()['driver'] ?? 'mysql') === 'sqlite';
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
            is_deleted INTEGER NOT NULL DEFAULT 0,
            created_at INTEGER NOT NULL,
            updated_at INTEGER NOT NULL,
            server_updated_at INTEGER NOT NULL,
            UNIQUE (user_id, uuid),
            FOREIGN KEY (user_id) REFERENCES sarvak_users(id) ON DELETE CASCADE
        )");
        $pdo->exec("CREATE INDEX IF NOT EXISTS idx_sarvak_entries_sync ON sarvak_entries (user_id, server_updated_at)");
        $pdo->exec("CREATE INDEX IF NOT EXISTS idx_sarvak_entries_contact ON sarvak_entries (user_id, contact_uuid, created_at)");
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
}
