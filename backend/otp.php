<?php
/**
 * ورود با شماره‌ی موبایل و کد پیامکی.
 */

const SARVAK_OTP_TTL_MS = 180000;       // اعتبار کد: ۳ دقیقه
const SARVAK_OTP_RESEND_MS = 60000;     // فاصله‌ی دو ارسال
const SARVAK_OTP_HOUR_PHONE = 5;        // سقف ارسال هر شماره در ساعت
const SARVAK_OTP_HOUR_IP = 20;          // سقف ارسال هر IP در ساعت
const SARVAK_OTP_MAX_TRIES = 5;
const SARVAK_PHONE_DOMAIN = '@phone.sarvak';

function sarvak_sms_config(): ?array {
    $path = __DIR__ . '/sms.php';
    if (!file_exists($path)) return null;
    $c = require $path;
    if (!is_array($c) || empty($c['api_key']) || empty($c['sender']) || empty($c['pattern_code'])) return null;
    return $c;
}

function sarvak_otp_schema(PDO $pdo, bool $isSqlite): void {
    $tail = $isSqlite ? '' : ' ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci';
    $id = $isSqlite ? 'INTEGER PRIMARY KEY AUTOINCREMENT' : 'BIGINT UNSIGNED NOT NULL AUTO_INCREMENT PRIMARY KEY';
    $pdo->exec("CREATE TABLE IF NOT EXISTS sarvak_otps (
        id {$id},
        phone VARCHAR(20) NOT NULL,
        ip VARCHAR(64) NOT NULL,
        code_hash VARCHAR(255) NOT NULL,
        tries INT NOT NULL DEFAULT 0,
        used INT NOT NULL DEFAULT 0,
        created_at BIGINT NOT NULL
    ){$tail}");
    $cols = $isSqlite
        ? array_column($pdo->query('PRAGMA table_info(sarvak_users)')->fetchAll(), 'name')
        : array_column($pdo->query('SHOW COLUMNS FROM `sarvak_users`')->fetchAll(), 'Field');
    if (!in_array('phone', $cols, true)) {
        $pdo->exec('ALTER TABLE sarvak_users ADD COLUMN phone VARCHAR(20) NULL');
        $pdo->exec('CREATE UNIQUE INDEX uniq_sarvak_users_phone ON sarvak_users (phone)');
    }
}

/** در صورت موفقیت null و در غیر این صورت علت خطا را (بدون کلید و کد) برمی‌گرداند. */
function sarvak_send_sms_code(array $cfg, string $phone, string $code): ?string {
    // وب‌سرویس ایران‌پیامک (فراز): POST /ws/v1/sms/pattern
    $base = (string)($cfg['base_url'] ?? '');
    // فایل sms.php قدیمی آدرس سرویس اشتباه داشت
    if ($base === '' || str_contains($base, 'ippanel.com')) $base = 'https://api.iranpayamak.com';
    $url = rtrim($base, '/') . '/ws/v1/sms/pattern';
    $body = json_encode([
        'code'          => (string)$cfg['pattern_code'],
        'recipient'     => $phone,
        'attributes'    => [(string)($cfg['param'] ?? 'code') => $code],
        'line_number'   => preg_replace('/\D/', '', (string)$cfg['sender']),
        'number_format' => 'english',
    ]);
    $headers = ['Api-Key: ' . trim((string)$cfg['api_key']), 'Content-Type: application/json', 'Accept: application/json'];
    if (function_exists('curl_init')) {
        $ch = curl_init($url);
        curl_setopt_array($ch, [
            CURLOPT_POST => true,
            CURLOPT_POSTFIELDS => $body,
            CURLOPT_HTTPHEADER => $headers,
            CURLOPT_RETURNTRANSFER => true,
            CURLOPT_TIMEOUT => 15,
        ]);
        $res = curl_exec($ch);
        $status = (int)curl_getinfo($ch, CURLINFO_HTTP_CODE);
        $net = curl_error($ch);
        curl_close($ch);
    } else {
        $res = @file_get_contents($url, false, stream_context_create(['http' => [
            'method' => 'POST', 'header' => implode("\r\n", $headers), 'content' => $body,
            'timeout' => 15, 'ignore_errors' => true,
        ]]));
        $status = preg_match('/\s(\d{3})\s/', (string)($http_response_header[0] ?? ''), $m) ? (int)$m[1] : 0;
    }
    $json = json_decode((string)$res, true);
    $ok = $status >= 200 && $status < 300 && is_array($json) && ($json['status'] ?? '') !== 'error';
    if ($ok) return null;
    error_log("sarvak sms failed: http {$status} " . substr((string)$res, 0, 300));
    if ($status === 0) return 'هاست به پنل پیامک وصل نشد ' . ($net ?? '');
    $msg = $json['messages'] ?? $json['message'] ?? $json['errors'] ?? '';
    $msg = is_string($msg) ? $msg : (string)json_encode($msg, JSON_UNESCAPED_UNICODE);
    $msg = str_replace([(string)$cfg['api_key'], $code], '***', $msg);
    return "پنل کد {$status} داد: " . mb_substr($msg, 0, 200);
}

function sarvak_otp_phone(array $in): string {
    $phone = sarvak_normalize_phone((string)($in['phone'] ?? ''));
    if (!preg_match('/^09\d{9}$/', $phone)) {
        sarvak_json(['ok' => false, 'error' => 'شماره‌ی موبایل معتبر نیست. مثال: 09123456789'], 422);
    }
    return $phone;
}

function sarvak_handle_request_otp(PDO $pdo, array $in): void {
    $sms = sarvak_sms_config();
    if ($sms === null) {
        sarvak_json(['ok' => false, 'error' => 'ارسال پیامک روی سرور تنظیم نشده است (فایل sms.php).'], 503);
    }
    $phone = sarvak_otp_phone($in);
    $ip = substr((string)($_SERVER['REMOTE_ADDR'] ?? ''), 0, 64);
    $now = sarvak_now_ms();
    $pdo->prepare('DELETE FROM sarvak_otps WHERE created_at < ?')->execute([$now - 3600000]);

    $q = $pdo->prepare('SELECT COUNT(*) AS n, MAX(created_at) AS last FROM sarvak_otps WHERE phone = ?');
    $q->execute([$phone]);
    $row = $q->fetch();
    if ($row['last'] !== null && $now - (int)$row['last'] < SARVAK_OTP_RESEND_MS) {
        sarvak_json(['ok' => false, 'error' => 'کد تازه فرستاده شده است. یک دقیقه صبر کنید.'], 429);
    }
    $q2 = $pdo->prepare('SELECT COUNT(*) FROM sarvak_otps WHERE ip = ?');
    $q2->execute([$ip]);
    if ((int)$row['n'] >= SARVAK_OTP_HOUR_PHONE || (int)$q2->fetchColumn() >= SARVAK_OTP_HOUR_IP) {
        sarvak_json(['ok' => false, 'error' => 'تعداد درخواست زیاد است. یک ساعت دیگر امتحان کنید.'], 429);
    }

    $code = str_pad((string)random_int(0, 99999), 5, '0', STR_PAD_LEFT);
    // پیش از ارسال ثبت می‌شود تا ارسال ناموفق هم در سقف‌ها حساب شود
    $pdo->prepare('INSERT INTO sarvak_otps (phone, ip, code_hash, created_at) VALUES (?, ?, ?, ?)')
        ->execute([$phone, $ip, password_hash($code, PASSWORD_DEFAULT), $now]);
    $reason = sarvak_send_sms_code($sms, $phone, $code);
    if ($reason !== null) {
        sarvak_json(['ok' => false, 'error' => 'ارسال پیامک ناموفق بود. ' . $reason], 502);
    }
    sarvak_json(['ok' => true, 'resend_after' => 60, 'expires_in' => 180]);
}

function sarvak_handle_verify_otp(PDO $pdo, array $cfg, array $in): void {
    $phone = sarvak_otp_phone($in);
    $code = preg_replace('/\D/', '', sarvak_persian_to_latin_digits((string)($in['code'] ?? ''))) ?? '';
    $device = (string)($in['device_name'] ?? 'web');
    $now = sarvak_now_ms();

    $q = $pdo->prepare('SELECT * FROM sarvak_otps WHERE phone = ? ORDER BY created_at DESC, id DESC LIMIT 1');
    $q->execute([$phone]);
    $otp = $q->fetch();
    if (!$otp || (int)$otp['used'] === 1 || $now - (int)$otp['created_at'] > SARVAK_OTP_TTL_MS) {
        sarvak_json(['ok' => false, 'error' => 'کد منقضی شده است. کد تازه بگیرید.'], 410);
    }
    // شمارش تلاش پیش از بررسی و اتمی، تا درخواست‌های هم‌زمان سقف را دور نزنند
    $try = $pdo->prepare('UPDATE sarvak_otps SET tries = tries + 1 WHERE id = ? AND tries < ?');
    $try->execute([(int)$otp['id'], SARVAK_OTP_MAX_TRIES]);
    if ($try->rowCount() !== 1) {
        sarvak_json(['ok' => false, 'error' => 'تعداد تلاش زیاد شد. کد تازه بگیرید.'], 429);
    }
    if (!password_verify($code, (string)$otp['code_hash'])) {
        sarvak_json(['ok' => false, 'error' => 'کد واردشده درست نیست.'], 401);
    }
    $use = $pdo->prepare('UPDATE sarvak_otps SET used = 1 WHERE id = ? AND used = 0');
    $use->execute([(int)$otp['id']]);
    if ($use->rowCount() !== 1) {
        sarvak_json(['ok' => false, 'error' => 'این کد قبلاً استفاده شده است.'], 410);
    }

    $u = $pdo->prepare('SELECT id, name FROM sarvak_users WHERE phone = ? LIMIT 1');
    $u->execute([$phone]);
    $user = $u->fetch();
    if (!$user) {
        if (isset($cfg['allow_registration']) && !$cfg['allow_registration']) {
            sarvak_json(['ok' => false, 'error' => 'ثبت‌نام کاربر جدید روی این سرور غیرفعال است.'], 403);
        }
        $pdo->prepare('INSERT INTO sarvak_users (name, email, password_hash, created_at, phone) VALUES (?, ?, ?, ?, ?)')
            ->execute([$phone, $phone . SARVAK_PHONE_DOMAIN, password_hash(bin2hex(random_bytes(24)), PASSWORD_DEFAULT), $now, $phone]);
        $user = ['id' => (int)$pdo->lastInsertId(), 'name' => $phone];
    }
    sarvak_json([
        'ok' => true,
        'token' => sarvak_create_token($pdo, (int)$user['id'], $device),
        'user' => ['id' => (int)$user['id'], 'name' => (string)$user['name'], 'email' => $phone],
    ]);
}
