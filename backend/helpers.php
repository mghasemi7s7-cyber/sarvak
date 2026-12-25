<?php
/**
 * توابع کمکی API سروک نسخه ۲.۰ (شامل رسانه، ویس، عکس و ایمپورت یادداشت‌های اپل)
 */

function sarvak_now_ms(): int {
    return (int)round(microtime(true) * 1000);
}

function sarvak_cors(): void {
    $origin = '*';
    if (file_exists(__DIR__ . '/config.php')) {
        $cfg = sarvak_config();
        $origin = $cfg['cors_origin'] ?? '*';
    }
    header("Access-Control-Allow-Origin: {$origin}");
    header('Access-Control-Allow-Methods: GET, POST, PUT, DELETE, OPTIONS');
    header('Access-Control-Allow-Headers: Content-Type, Authorization, X-Sarvak-Token');
    if (($_SERVER['REQUEST_METHOD'] ?? 'GET') === 'OPTIONS') {
        http_response_code(204);
        exit;
    }
}

function sarvak_json(array $data, int $status = 200): void {
    http_response_code($status);
    header('Content-Type: application/json; charset=utf-8');
    echo json_encode($data, JSON_UNESCAPED_UNICODE | JSON_UNESCAPED_SLASHES);
    exit;
}

function sarvak_input(): array {
    $raw = file_get_contents('php://input');
    if (!$raw) {
        return $_POST ?: [];
    }
    $decoded = json_decode($raw, true);
    if (is_array($decoded)) {
        return $decoded;
    }
    return $_POST ?: [];
}

function sarvak_get_bearer_token(): ?string {
    $header = $_SERVER['HTTP_AUTHORIZATION'] ?? $_SERVER['REDIRECT_HTTP_AUTHORIZATION'] ?? '';
    if ($header === '' && function_exists('apache_request_headers')) {
        $headers = apache_request_headers();
        foreach ($headers as $k => $v) {
            if (strtolower($k) === 'authorization') {
                $header = $v;
                break;
            }
        }
    }
    if (preg_match('/Bearer\s+(\S+)/i', $header, $m)) {
        return trim($m[1]);
    }
    $alt = $_SERVER['HTTP_X_SARVAK_TOKEN'] ?? '';
    if ($alt !== '') {
        return trim($alt);
    }
    // فقط برای نمایش امن عکس و پخش صدا داخل تگ‌های <img> و <audio>
    $qToken = $_GET['token'] ?? '';
    if (($_GET['action'] ?? '') === 'media' && is_string($qToken) && $qToken !== '') {
        return trim($qToken);
    }
    return null;
}

function sarvak_create_token(PDO $pdo, int $userId, string $deviceName = ''): string {
    $raw = bin2hex(random_bytes(32));
    $hash = hash('sha256', $raw);
    $now = sarvak_now_ms();
    $stmt = $pdo->prepare('INSERT INTO sarvak_tokens (user_id, token_hash, device_name, created_at, last_used_at) VALUES (?, ?, ?, ?, ?)');
    $stmt->execute([$userId, $hash, mb_substr(trim($deviceName), 0, 120), $now, $now]);
    return $raw;
}

function sarvak_require_auth(PDO $pdo): array {
    $raw = sarvak_get_bearer_token();
    if (!$raw) {
        sarvak_json(['ok' => false, 'error' => 'ابتدا وارد حساب کاربری شوید.'], 401);
    }
    $hash = hash('sha256', $raw);
    $stmt = $pdo->prepare(
        'SELECT u.id, u.name, u.email, t.id AS token_id
         FROM sarvak_tokens t
         JOIN sarvak_users u ON u.id = t.user_id
         WHERE t.token_hash = ?
         LIMIT 1'
    );
    $stmt->execute([$hash]);
    $user = $stmt->fetch();
    if (!$user) {
        sarvak_json(['ok' => false, 'error' => 'نشست کاربری نامعتبر است. دوباره وارد شوید.'], 401);
    }
    $upd = $pdo->prepare('UPDATE sarvak_tokens SET last_used_at = ? WHERE id = ?');
    $upd->execute([sarvak_now_ms(), (int)$user['token_id']]);
    return $user;
}

function sarvak_persian_to_latin_digits(string $str): string {
    $fa = ['۰','۱','۲','۳','۴','۵','۶','۷','۸','۹','٠','١','٢','٣','٤','٥','٦','٧','٨','٩'];
    $en = ['0','1','2','3','4','5','6','7','8','9','0','1','2','3','4','5','6','7','8','9'];
    return str_replace($fa, $en, $str);
}

function sarvak_normalize_phone(string $phone): string {
    $p = sarvak_persian_to_latin_digits(trim($phone));
    $p = preg_replace('/[^0-9+]/', '', $p) ?? '';
    if (str_starts_with($p, '+98')) {
        $p = '0' . substr($p, 3);
    } elseif (str_starts_with($p, '0098')) {
        $p = '0' . substr($p, 4);
    } elseif (strlen($p) === 10 && str_starts_with($p, '9')) {
        $p = '0' . $p;
    }
    return $p;
}

function sarvak_valid_entry_type(string $type): string {
    $allowed = ['note', 'action', 'feedback', 'deal', 'okr'];
    return in_array($type, $allowed, true) ? $type : 'note';
}

function sarvak_valid_sms_status(string $status): string {
    $allowed = ['none', 'opened', 'sent', 'cancelled'];
    return in_array($status, $allowed, true) ? $status : 'none';
}

function sarvak_valid_media_type(?string $type): ?string {
    if ($type === null || $type === '') return null;
    $t = strtolower(trim($type));
    return in_array($t, ['image', 'audio'], true) ? $t : null;
}

function sarvak_uuid(): string {
    $data = random_bytes(16);
    $data[6] = chr((ord($data[6]) & 0x0f) | 0x40);
    $data[8] = chr((ord($data[8]) & 0x3f) | 0x80);
    return vsprintf('%s%s-%s-%s-%s-%s%s%s', str_split(bin2hex($data), 4));
}

function sarvak_ensure_uploads_dir(int $userId): string {
    $base = __DIR__ . '/uploads';
    if (!is_dir($base)) {
        @mkdir($base, 0750, true);
    }
    $ht = $base . '/.htaccess';
    if (!file_exists($ht)) {
        @file_put_contents($ht, "Options -Indexes\n<IfModule mod_authz_core.c>\nRequire all denied\n</IfModule>\n<IfModule !mod_authz_core.c>\nOrder allow,deny\nDeny from all\n</IfModule>\n");
    }
    $userDir = $base . '/' . $userId;
    if (!is_dir($userDir)) {
        @mkdir($userDir, 0750, true);
    }
    return $userDir;
}

function sarvak_html_to_text(string $html): string {
    $text = preg_replace('/<(script|style)[^>]*>.*?<\/\1>/is', '', $html) ?? $html;
    $text = preg_replace('/<input[^>]*checked[^>]*>/i', '☑ ', $text) ?? $text;
    $text = preg_replace('/<input[^>]*type=["\']?checkbox["\']?[^>]*>/i', '☐ ', $text) ?? $text;
    $text = preg_replace('/<li[^>]*>/i', '• ', $text) ?? $text;
    $text = preg_replace('/<\/(p|div|h[1-6]|li|tr|blockquote)>/i', "\n", $text) ?? $text;
    $text = preg_replace('/<br\s*\/?>/i', "\n", $text) ?? $text;
    $text = strip_tags($text);
    $text = html_entity_decode($text, ENT_QUOTES | ENT_HTML5, 'UTF-8');
    $text = preg_replace("/[ \t]+\n/", "\n", $text) ?? $text;
    $text = preg_replace("/\n{3,}/", "\n\n", $text) ?? $text;
    return trim($text);
}

function sarvak_format_contact(array $row): array {
    return [
        'uuid' => (string)$row['uuid'],
        'name' => (string)$row['name'],
        'phone' => (string)($row['phone'] ?? ''),
        'company' => (string)($row['company'] ?? ''),
        'tags' => (string)($row['tags'] ?? ''),
        'category' => (string)($row['category'] ?? ''),
        'summary_note' => (string)($row['summary_note'] ?? ''),
        'is_pinned' => (bool)((int)($row['is_pinned'] ?? 0)),
        'avatar_color' => (int)($row['avatar_color'] ?? 0),
        'is_deleted' => (bool)((int)($row['is_deleted'] ?? 0)),
        'created_at' => (int)($row['created_at'] ?? 0),
        'updated_at' => (int)($row['updated_at'] ?? 0),
        'server_updated_at' => (int)($row['server_updated_at'] ?? 0),
    ];
}

function sarvak_format_entry(array $row): array {
    return [
        'uuid' => (string)$row['uuid'],
        'contact_uuid' => (string)$row['contact_uuid'],
        'type' => (string)($row['type'] ?? 'note'),
        'content' => (string)($row['content'] ?? ''),
        'title' => (string)($row['title'] ?? ''),
        'rich_json' => $row['rich_json'] ?? null,
        'folder_uuid' => $row['folder_uuid'] ?? null,
        'tags_csv' => (string)($row['tags_csv'] ?? ''),
        'is_pinned' => (bool)((int)($row['is_pinned'] ?? 0)),
        'is_locked' => (bool)((int)($row['is_locked'] ?? 0)),
        'bg_color' => (int)($row['bg_color'] ?? 0),
        'reminder_at' => isset($row['reminder_at']) ? (int)$row['reminder_at'] : null,
        'priority' => (int)($row['priority'] ?? 0),
        'repeat_rule' => (string)($row['repeat_rule'] ?? ''),
        'subtasks_json' => $row['subtasks_json'] ?? null,
        'deleted_at' => isset($row['deleted_at']) ? (int)$row['deleted_at'] : null,
        'amount' => $row['amount'] !== null ? (int)$row['amount'] : null,
        'due_at' => $row['due_at'] !== null ? (int)$row['due_at'] : null,
        'is_done' => (bool)((int)($row['is_done'] ?? 0)),
        'sent_via_sms' => (bool)((int)($row['sent_via_sms'] ?? 0)),
        'sms_status' => (string)($row['sms_status'] ?? 'none'),
        'sms_sent_at' => $row['sms_sent_at'] !== null ? (int)$row['sms_sent_at'] : null,
        'sms_phone' => $row['sms_phone'] !== null ? (string)$row['sms_phone'] : null,
        'media_type' => isset($row['media_type']) && $row['media_type'] !== null ? (string)$row['media_type'] : null,
        'media_uuid' => isset($row['media_uuid']) && $row['media_uuid'] !== null ? (string)$row['media_uuid'] : null,
        'media_name' => isset($row['media_name']) && $row['media_name'] !== null ? (string)$row['media_name'] : null,
        'media_duration_ms' => isset($row['media_duration_ms']) && $row['media_duration_ms'] !== null ? (int)$row['media_duration_ms'] : null,
        'is_deleted' => (bool)((int)($row['is_deleted'] ?? 0)),
        'created_at' => (int)($row['created_at'] ?? 0),
        'updated_at' => (int)($row['updated_at'] ?? 0),
        'server_updated_at' => (int)($row['server_updated_at'] ?? 0),
    ];
}

/**
 * فقط فیلدهایی را می‌نویسد که در درخواست آمده‌اند؛ پنل وب و کلاینت‌های قدیمی
 * که این فیلدها را نمی‌فرستند، مقدار قبلی را پاک نمی‌کنند.
 */
function sarvak_save_optional(PDO $pdo, string $table, int $userId, string $uuid, array $in, array $fields): void {
    $set = [];
    $values = [];
    foreach ($fields as $name => $kind) {
        if (!array_key_exists($name, $in)) continue;
        $v = $in[$name];
        $set[] = "{$name} = ?";
        if ($kind === 'bool') $values[] = !empty($v) ? 1 : 0;
        elseif ($kind === 'int') $values[] = (int)$v;
        elseif ($kind === 'nint') $values[] = ($v === null || $v === '') ? null : (int)$v;
        elseif ($kind === 'nstr') $values[] = ($v === null || $v === '') ? null : (string)$v;
        else $values[] = (string)$v;
    }
    if (!$set) return;
    $values[] = $userId;
    $values[] = mb_substr($uuid, 0, 64);
    $pdo->prepare("UPDATE {$table} SET " . implode(', ', $set) . ' WHERE user_id = ? AND uuid = ?')
        ->execute($values);
}

function sarvak_save_contact_extra(PDO $pdo, int $userId, string $uuid, array $c): void {
    sarvak_save_optional($pdo, 'sarvak_contacts', $userId, $uuid, $c, ['category' => 'str']);
}

function sarvak_save_entry_extra(PDO $pdo, int $userId, string $uuid, array $e): void {
    sarvak_save_optional($pdo, 'sarvak_entries', $userId, $uuid, $e, [
        'title' => 'str', 'rich_json' => 'nstr', 'folder_uuid' => 'nstr', 'tags_csv' => 'str',
        'is_pinned' => 'bool', 'is_locked' => 'bool', 'bg_color' => 'int',
        'reminder_at' => 'nint', 'priority' => 'int', 'repeat_rule' => 'str',
        'subtasks_json' => 'nstr', 'deleted_at' => 'nint',
    ]);
}

function sarvak_upsert_folder(PDO $pdo, int $userId, array $f, int $serverTime): bool {
    $uuid = mb_substr(trim((string)($f['uuid'] ?? '')), 0, 64);
    if ($uuid === '') return false;
    $name = mb_substr(trim((string)($f['name'] ?? '')), 0, 180);
    if ($name === '') $name = 'پوشه';
    $updatedAt = max(0, (int)($f['updated_at'] ?? 0));
    $values = [$name, (int)($f['color_index'] ?? 0), (int)($f['sort_order'] ?? 0), !empty($f['is_deleted']) ? 1 : 0, $updatedAt, $serverTime];

    $stmt = $pdo->prepare('SELECT updated_at FROM sarvak_folders WHERE user_id = ? AND uuid = ?');
    $stmt->execute([$userId, $uuid]);
    $existing = $stmt->fetch();
    if ($existing) {
        if ($updatedAt < (int)$existing['updated_at']) return false;
        $pdo->prepare('UPDATE sarvak_folders SET name = ?, color_index = ?, sort_order = ?, is_deleted = ?, updated_at = ?, server_updated_at = ? WHERE user_id = ? AND uuid = ?')
            ->execute(array_merge($values, [$userId, $uuid]));
    } else {
        $pdo->prepare('INSERT INTO sarvak_folders (name, color_index, sort_order, is_deleted, updated_at, server_updated_at, user_id, uuid, created_at) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)')
            ->execute(array_merge($values, [$userId, $uuid, (int)($f['created_at'] ?? 0)]));
    }
    return true;
}

function sarvak_format_folder(array $row): array {
    return [
        'uuid' => (string)$row['uuid'],
        'name' => (string)$row['name'],
        'color_index' => (int)$row['color_index'],
        'sort_order' => (int)$row['sort_order'],
        'is_deleted' => (bool)((int)$row['is_deleted']),
        'created_at' => (int)$row['created_at'],
        'updated_at' => (int)$row['updated_at'],
    ];
}

function sarvak_upsert_contact(PDO $pdo, int $userId, array $c, int $serverTime): bool {
    $uuid = trim((string)($c['uuid'] ?? ''));
    if ($uuid === '') {
        return false;
    }
    $name = trim((string)($c['name'] ?? ''));
    if ($name === '') {
        $name = 'مخاطب بدون نام';
    }
    $phone = trim((string)($c['phone'] ?? ''));
    $phoneNorm = sarvak_normalize_phone($phone);
    $company = trim((string)($c['company'] ?? ''));
    $tags = trim((string)($c['tags'] ?? ''));
    $summary = (string)($c['summary_note'] ?? '');
    $isPinned = !empty($c['is_pinned']) ? 1 : 0;
    $avatarColor = (int)($c['avatar_color'] ?? 0);
    $isDeleted = !empty($c['is_deleted']) ? 1 : 0;
    $now = sarvak_now_ms();
    $createdAt = isset($c['created_at']) && (int)$c['created_at'] > 0 ? (int)$c['created_at'] : $now;
    $updatedAt = isset($c['updated_at']) && (int)$c['updated_at'] > 0 ? (int)$c['updated_at'] : $now;

    $stmt = $pdo->prepare('SELECT id, updated_at FROM sarvak_contacts WHERE user_id = ? AND uuid = ? LIMIT 1');
    $stmt->execute([$userId, $uuid]);
    $existing = $stmt->fetch();

    if ($existing) {
        if ($updatedAt < (int)$existing['updated_at']) {
            return false;
        }
        $upd = $pdo->prepare(
            'UPDATE sarvak_contacts
             SET name = ?, phone = ?, phone_normalized = ?, company = ?, tags = ?,
                 summary_note = ?, is_pinned = ?, avatar_color = ?, is_deleted = ?,
                 updated_at = ?, server_updated_at = ?
             WHERE id = ?'
        );
        $upd->execute([
            mb_substr($name, 0, 180),
            mb_substr($phone, 0, 60),
            mb_substr($phoneNorm, 0, 32),
            mb_substr($company, 0, 180),
            mb_substr($tags, 0, 255),
            $summary,
            $isPinned,
            $avatarColor,
            $isDeleted,
            $updatedAt,
            $serverTime,
            (int)$existing['id'],
        ]);
        sarvak_save_contact_extra($pdo, $userId, $uuid, $c);
        return true;
    }

    $ins = $pdo->prepare(
        'INSERT INTO sarvak_contacts
         (user_id, uuid, name, phone, phone_normalized, company, tags, summary_note,
          is_pinned, avatar_color, is_deleted, created_at, updated_at, server_updated_at)
         VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)'
    );
    $ins->execute([
        $userId,
        mb_substr($uuid, 0, 64),
        mb_substr($name, 0, 180),
        mb_substr($phone, 0, 60),
        mb_substr($phoneNorm, 0, 32),
        mb_substr($company, 0, 180),
        mb_substr($tags, 0, 255),
        $summary,
        $isPinned,
        $avatarColor,
        $isDeleted,
        $createdAt,
        $updatedAt,
        $serverTime,
    ]);
    sarvak_save_contact_extra($pdo, $userId, $uuid, $c);
    return true;
}

function sarvak_upsert_entry(PDO $pdo, int $userId, array $e, int $serverTime): bool {
    $uuid = trim((string)($e['uuid'] ?? ''));
    $contactUuid = trim((string)($e['contact_uuid'] ?? ''));
    if ($uuid === '' || $contactUuid === '') {
        return false;
    }
    $type = sarvak_valid_entry_type((string)($e['type'] ?? 'note'));
    $content = (string)($e['content'] ?? '');
    $amount = isset($e['amount']) && $e['amount'] !== '' && $e['amount'] !== null ? (int)$e['amount'] : null;
    $dueAt = isset($e['due_at']) && $e['due_at'] !== '' && $e['due_at'] !== null ? (int)$e['due_at'] : null;
    $isDone = !empty($e['is_done']) ? 1 : 0;
    $sentViaSms = !empty($e['sent_via_sms']) ? 1 : 0;
    $smsStatus = sarvak_valid_sms_status((string)($e['sms_status'] ?? ($sentViaSms ? 'sent' : 'none')));
    $smsSentAt = isset($e['sms_sent_at']) && $e['sms_sent_at'] !== '' && $e['sms_sent_at'] !== null ? (int)$e['sms_sent_at'] : null;
    $smsPhone = isset($e['sms_phone']) && $e['sms_phone'] !== '' && $e['sms_phone'] !== null ? mb_substr(trim((string)$e['sms_phone']), 0, 60) : null;
    $mediaType = sarvak_valid_media_type(isset($e['media_type']) ? (string)$e['media_type'] : null);
    $mediaUuid = isset($e['media_uuid']) && $e['media_uuid'] !== '' && $e['media_uuid'] !== null ? mb_substr(trim((string)$e['media_uuid']), 0, 64) : null;
    $mediaName = isset($e['media_name']) && $e['media_name'] !== '' && $e['media_name'] !== null ? mb_substr(trim((string)$e['media_name']), 0, 180) : null;
    $mediaDuration = isset($e['media_duration_ms']) && $e['media_duration_ms'] !== '' && $e['media_duration_ms'] !== null ? (int)$e['media_duration_ms'] : null;
    $isDeleted = !empty($e['is_deleted']) ? 1 : 0;
    $now = sarvak_now_ms();
    $createdAt = isset($e['created_at']) && (int)$e['created_at'] > 0 ? (int)$e['created_at'] : $now;
    $updatedAt = isset($e['updated_at']) && (int)$e['updated_at'] > 0 ? (int)$e['updated_at'] : $now;

    $stmt = $pdo->prepare('SELECT id, updated_at FROM sarvak_entries WHERE user_id = ? AND uuid = ? LIMIT 1');
    $stmt->execute([$userId, $uuid]);
    $existing = $stmt->fetch();

    if ($existing) {
        if ($updatedAt < (int)$existing['updated_at']) {
            return false;
        }
        $upd = $pdo->prepare(
            'UPDATE sarvak_entries
             SET contact_uuid = ?, type = ?, content = ?, amount = ?, due_at = ?,
                 is_done = ?, sent_via_sms = ?, sms_status = ?, sms_sent_at = ?, sms_phone = ?,
                 media_type = ?, media_uuid = ?, media_name = ?, media_duration_ms = ?,
                 is_deleted = ?, updated_at = ?, server_updated_at = ?
             WHERE id = ?'
        );
        $upd->execute([
            mb_substr($contactUuid, 0, 64),
            $type,
            $content,
            $amount,
            $dueAt,
            $isDone,
            $sentViaSms,
            $smsStatus,
            $smsSentAt,
            $smsPhone,
            $mediaType,
            $mediaUuid,
            $mediaName,
            $mediaDuration,
            $isDeleted,
            $updatedAt,
            $serverTime,
            (int)$existing['id'],
        ]);
        sarvak_save_entry_extra($pdo, $userId, $uuid, $e);
        return true;
    }

    $ins = $pdo->prepare(
        'INSERT INTO sarvak_entries
         (user_id, uuid, contact_uuid, type, content, amount, due_at, is_done,
          sent_via_sms, sms_status, sms_sent_at, sms_phone,
          media_type, media_uuid, media_name, media_duration_ms,
          is_deleted, created_at, updated_at, server_updated_at)
         VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)'
    );
    $ins->execute([
        $userId,
        mb_substr($uuid, 0, 64),
        mb_substr($contactUuid, 0, 64),
        $type,
        $content,
        $amount,
        $dueAt,
        $isDone,
        $sentViaSms,
        $smsStatus,
        $smsSentAt,
        $smsPhone,
        $mediaType,
        $mediaUuid,
        $mediaName,
        $mediaDuration,
        $isDeleted,
        $createdAt,
        $updatedAt,
        $serverTime,
    ]);
    sarvak_save_entry_extra($pdo, $userId, $uuid, $e);
    return true;
}

function sarvak_user_stats(PDO $pdo, int $userId): array {
    $contacts = (int)$pdo->query("SELECT COUNT(*) FROM sarvak_contacts WHERE user_id = {$userId} AND is_deleted = 0")->fetchColumn();
    $openActions = (int)$pdo->query("SELECT COUNT(*) FROM sarvak_entries WHERE user_id = {$userId} AND is_deleted = 0 AND type = 'action' AND is_done = 0")->fetchColumn();
    $dealsCount = (int)$pdo->query("SELECT COUNT(*) FROM sarvak_entries WHERE user_id = {$userId} AND is_deleted = 0 AND type = 'deal'")->fetchColumn();
    $dealsTotal = (int)$pdo->query("SELECT COALESCE(SUM(amount), 0) FROM sarvak_entries WHERE user_id = {$userId} AND is_deleted = 0 AND type = 'deal'")->fetchColumn();
    $smsCount = (int)$pdo->query("SELECT COUNT(*) FROM sarvak_entries WHERE user_id = {$userId} AND is_deleted = 0 AND sent_via_sms = 1 AND sms_status IN ('sent','opened')")->fetchColumn();
    $mediaCount = (int)$pdo->query("SELECT COUNT(*) FROM sarvak_entries WHERE user_id = {$userId} AND is_deleted = 0 AND media_type IN ('image','audio')")->fetchColumn();
    $totalEntries = (int)$pdo->query("SELECT COUNT(*) FROM sarvak_entries WHERE user_id = {$userId} AND is_deleted = 0")->fetchColumn();
    return [
        'contacts' => $contacts,
        'open_actions' => $openActions,
        'deals_count' => $dealsCount,
        'deals_total' => $dealsTotal,
        'sms_count' => $smsCount,
        'media_count' => $mediaCount,
        'total_entries' => $totalEntries,
    ];
}
