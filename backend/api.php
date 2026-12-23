<?php
/**
 * REST API مرکزی سروک (Sarvak)
 * مسیر پایه: https://yourdomain.ir/api.php?action=...
 */

require_once __DIR__ . '/db.php';
require_once __DIR__ . '/helpers.php';

sarvak_cors();

$action = strtolower(trim((string)($_GET['action'] ?? '')));

try {
    if ($action === 'ping') {
        sarvak_json([
            'ok' => true,
            'app' => 'sarvak',
            'version' => '1.0.0',
            'server_time' => sarvak_now_ms(),
        ]);
    }

    $pdo = sarvak_db();
    $cfg = sarvak_config();

    // -------- احراز هویت --------
    if ($action === 'register') {
        if (isset($cfg['allow_registration']) && !$cfg['allow_registration']) {
            sarvak_json(['ok' => false, 'error' => 'ثبت‌نام کاربر جدید روی این سرور غیرفعال است.'], 403);
        }
        $in = sarvak_input();
        $name = trim((string)($in['name'] ?? ''));
        $email = mb_strtolower(trim((string)($in['email'] ?? '')));
        $password = (string)($in['password'] ?? '');
        $device = (string)($in['device_name'] ?? 'web');

        if ($name === '' || $email === '' || strlen($password) < 6) {
            sarvak_json(['ok' => false, 'error' => 'نام، ایمیل و رمز عبور حداقل ۶ کاراکتری الزامی است.'], 422);
        }
        if (!filter_var($email, FILTER_VALIDATE_EMAIL)) {
            sarvak_json(['ok' => false, 'error' => 'فرمت ایمیل معتبر نیست.'], 422);
        }

        $chk = $pdo->prepare('SELECT id FROM sarvak_users WHERE email = ? LIMIT 1');
        $chk->execute([$email]);
        if ($chk->fetch()) {
            sarvak_json(['ok' => false, 'error' => 'این ایمیل قبلاً ثبت شده است.'], 409);
        }

        $hash = password_hash($password, PASSWORD_DEFAULT);
        $now = sarvak_now_ms();
        $ins = $pdo->prepare('INSERT INTO sarvak_users (name, email, password_hash, created_at) VALUES (?, ?, ?, ?)');
        $ins->execute([mb_substr($name, 0, 120), $email, $hash, $now]);
        $userId = (int)$pdo->lastInsertId();
        $token = sarvak_create_token($pdo, $userId, $device);

        sarvak_json([
            'ok' => true,
            'token' => $token,
            'user' => ['id' => $userId, 'name' => $name, 'email' => $email],
        ], 201);
    }

    if ($action === 'login') {
        $in = sarvak_input();
        $email = mb_strtolower(trim((string)($in['email'] ?? '')));
        $password = (string)($in['password'] ?? '');
        $device = (string)($in['device_name'] ?? 'web');

        if ($email === '' || $password === '') {
            sarvak_json(['ok' => false, 'error' => 'ایمیل و رمز عبور را وارد کنید.'], 422);
        }

        $stmt = $pdo->prepare('SELECT id, name, email, password_hash FROM sarvak_users WHERE email = ? LIMIT 1');
        $stmt->execute([$email]);
        $user = $stmt->fetch();
        if (!$user || !password_verify($password, (string)$user['password_hash'])) {
            sarvak_json(['ok' => false, 'error' => 'ایمیل یا رمز عبور نادرست است.'], 401);
        }

        $token = sarvak_create_token($pdo, (int)$user['id'], $device);
        sarvak_json([
            'ok' => true,
            'token' => $token,
            'user' => [
                'id' => (int)$user['id'],
                'name' => (string)$user['name'],
                'email' => (string)$user['email'],
            ],
        ]);
    }

    // از اینجا به بعد همه‌ی درخواست‌ها نیازمند توکن هستند
    $user = sarvak_require_auth($pdo);
    $userId = (int)$user['id'];

    if ($action === 'logout') {
        $del = $pdo->prepare('DELETE FROM sarvak_tokens WHERE id = ?');
        $del->execute([(int)$user['token_id']]);
        sarvak_json(['ok' => true]);
    }

    if ($action === 'me') {
        sarvak_json([
            'ok' => true,
            'user' => [
                'id' => $userId,
                'name' => (string)$user['name'],
                'email' => (string)$user['email'],
            ],
            'stats' => sarvak_user_stats($pdo, $userId),
            'server_time' => sarvak_now_ms(),
        ]);
    }

    if ($action === 'stats') {
        sarvak_json(['ok' => true, 'stats' => sarvak_user_stats($pdo, $userId)]);
    }

    // -------- همگام‌سازی دوطرفه (مخصوص اپ اندروید) --------
    if ($action === 'sync') {
        $in = sarvak_input();
        $since = isset($in['since']) ? max(0, (int)$in['since']) : 0;
        $contactsIn = is_array($in['contacts'] ?? null) ? $in['contacts'] : [];
        $entriesIn = is_array($in['entries'] ?? null) ? $in['entries'] : [];
        $serverTime = sarvak_now_ms();

        $pushedContacts = 0;
        $pushedEntries = 0;

        $pdo->beginTransaction();
        try {
            foreach ($contactsIn as $c) {
                if (is_array($c) && sarvak_upsert_contact($pdo, $userId, $c, $serverTime)) {
                    $pushedContacts++;
                }
            }
            foreach ($entriesIn as $e) {
                if (is_array($e) && sarvak_upsert_entry($pdo, $userId, $e, $serverTime)) {
                    $pushedEntries++;
                }
            }
            $pdo->commit();
        } catch (Throwable $txErr) {
            $pdo->rollBack();
            throw $txErr;
        }

        $cStmt = $pdo->prepare(
            'SELECT * FROM sarvak_contacts WHERE user_id = ? AND server_updated_at > ? ORDER BY server_updated_at ASC'
        );
        $cStmt->execute([$userId, $since]);
        $contactsOut = array_map('sarvak_format_contact', $cStmt->fetchAll());

        $eStmt = $pdo->prepare(
            'SELECT * FROM sarvak_entries WHERE user_id = ? AND server_updated_at > ? ORDER BY server_updated_at ASC'
        );
        $eStmt->execute([$userId, $since]);
        $entriesOut = array_map('sarvak_format_entry', $eStmt->fetchAll());

        sarvak_json([
            'ok' => true,
            'server_time' => $serverTime,
            'pushed_contacts' => $pushedContacts,
            'pushed_entries' => $pushedEntries,
            'contacts' => $contactsOut,
            'entries' => $entriesOut,
        ]);
    }

    // -------- لیست مخاطبین (برای پنل وب) --------
    if ($action === 'contacts') {
        $stmt = $pdo->prepare(
            'SELECT * FROM sarvak_contacts WHERE user_id = ? AND is_deleted = 0 ORDER BY is_pinned DESC, updated_at DESC'
        );
        $stmt->execute([$userId]);
        $rows = $stmt->fetchAll();

        $lastStmt = $pdo->prepare(
            'SELECT type, content, amount, created_at, sent_via_sms, sms_status
             FROM sarvak_entries
             WHERE user_id = ? AND contact_uuid = ? AND is_deleted = 0
             ORDER BY created_at DESC LIMIT 1'
        );
        $openStmt = $pdo->prepare(
            "SELECT COUNT(*) FROM sarvak_entries
             WHERE user_id = ? AND contact_uuid = ? AND is_deleted = 0 AND type = 'action' AND is_done = 0"
        );
        $dealStmt = $pdo->prepare(
            "SELECT COUNT(*) FROM sarvak_entries
             WHERE user_id = ? AND contact_uuid = ? AND is_deleted = 0 AND type = 'deal'"
        );

        $result = [];
        foreach ($rows as $row) {
            $item = sarvak_format_contact($row);
            $lastStmt->execute([$userId, $item['uuid']]);
            $last = $lastStmt->fetch();
            $item['last_entry'] = $last ? [
                'type' => (string)$last['type'],
                'content' => (string)$last['content'],
                'amount' => $last['amount'] !== null ? (int)$last['amount'] : null,
                'created_at' => (int)$last['created_at'],
                'sent_via_sms' => (bool)((int)$last['sent_via_sms']),
                'sms_status' => (string)$last['sms_status'],
            ] : null;
            $openStmt->execute([$userId, $item['uuid']]);
            $item['open_actions'] = (int)$openStmt->fetchColumn();
            $dealStmt->execute([$userId, $item['uuid']]);
            $item['deals_count'] = (int)$dealStmt->fetchColumn();
            $item['sort_ts'] = $last ? max((int)$last['created_at'], $item['updated_at']) : $item['updated_at'];
            $result[] = $item;
        }

        usort($result, function ($a, $b) {
            if ($a['is_pinned'] !== $b['is_pinned']) {
                return $b['is_pinned'] <=> $a['is_pinned'];
            }
            return $b['sort_ts'] <=> $a['sort_ts'];
        });

        sarvak_json(['ok' => true, 'contacts' => $result]);
    }

    if ($action === 'entries') {
        $contactUuid = trim((string)($_GET['contact_uuid'] ?? ''));
        if ($contactUuid === '') {
            sarvak_json(['ok' => false, 'error' => 'شناسه مخاطب مشخص نیست.'], 422);
        }
        $stmt = $pdo->prepare(
            'SELECT * FROM sarvak_entries
             WHERE user_id = ? AND contact_uuid = ? AND is_deleted = 0
             ORDER BY created_at ASC'
        );
        $stmt->execute([$userId, $contactUuid]);
        sarvak_json(['ok' => true, 'entries' => array_map('sarvak_format_entry', $stmt->fetchAll())]);
    }

    if ($action === 'overview') {
        $tab = strtolower(trim((string)($_GET['tab'] ?? 'actions')));
        $where = "e.user_id = ? AND e.is_deleted = 0 AND c.is_deleted = 0";
        if ($tab === 'actions') {
            $where .= " AND e.type = 'action'";
            $order = "e.is_done ASC, COALESCE(e.due_at, e.created_at) ASC";
        } elseif ($tab === 'deals') {
            $where .= " AND e.type = 'deal'";
            $order = "e.created_at DESC";
        } elseif ($tab === 'sms') {
            $where .= " AND e.sent_via_sms = 1 AND e.sms_status IN ('sent','opened')";
            $order = "COALESCE(e.sms_sent_at, e.created_at) DESC";
        } else {
            $order = "e.created_at DESC";
        }

        $stmt = $pdo->prepare(
            "SELECT e.*, c.name AS contact_name, c.phone AS contact_phone
             FROM sarvak_entries e
             JOIN sarvak_contacts c ON c.user_id = e.user_id AND c.uuid = e.contact_uuid
             WHERE {$where}
             ORDER BY {$order}
             LIMIT 250"
        );
        $stmt->execute([$userId]);
        $items = [];
        foreach ($stmt->fetchAll() as $row) {
            $it = sarvak_format_entry($row);
            $it['contact_name'] = (string)$row['contact_name'];
            $it['contact_phone'] = (string)$row['contact_phone'];
            $items[] = $it;
        }
        sarvak_json(['ok' => true, 'items' => $items, 'stats' => sarvak_user_stats($pdo, $userId)]);
    }

    if ($action === 'contact_save') {
        $in = sarvak_input();
        $now = sarvak_now_ms();
        if (empty($in['uuid'])) {
            $in['uuid'] = sarvak_uuid();
            $in['created_at'] = $now;
        }
        $in['updated_at'] = $now;
        sarvak_upsert_contact($pdo, $userId, $in, $now);
        $stmt = $pdo->prepare('SELECT * FROM sarvak_contacts WHERE user_id = ? AND uuid = ? LIMIT 1');
        $stmt->execute([$userId, $in['uuid']]);
        $row = $stmt->fetch();
        sarvak_json(['ok' => true, 'contact' => $row ? sarvak_format_contact($row) : null]);
    }

    if ($action === 'contact_delete') {
        $in = sarvak_input();
        $uuid = trim((string)($in['uuid'] ?? ''));
        if ($uuid === '') {
            sarvak_json(['ok' => false, 'error' => 'شناسه مخاطب نامعتبر است.'], 422);
        }
        $now = sarvak_now_ms();
        $pdo->prepare('UPDATE sarvak_contacts SET is_deleted = 1, updated_at = ?, server_updated_at = ? WHERE user_id = ? AND uuid = ?')
            ->execute([$now, $now, $userId, $uuid]);
        $pdo->prepare('UPDATE sarvak_entries SET is_deleted = 1, updated_at = ?, server_updated_at = ? WHERE user_id = ? AND contact_uuid = ? AND is_deleted = 0')
            ->execute([$now, $now, $userId, $uuid]);
        sarvak_json(['ok' => true]);
    }

    if ($action === 'entry_save') {
        $in = sarvak_input();
        $now = sarvak_now_ms();
        if (empty($in['uuid'])) {
            $in['uuid'] = sarvak_uuid();
            $in['created_at'] = $now;
        }
        $in['updated_at'] = $now;
        if (!sarvak_upsert_entry($pdo, $userId, $in, $now)) {
            sarvak_json(['ok' => false, 'error' => 'ذخیره یادداشت ناموفق بود.'], 422);
        }
        // به‌روزرسانی زمان آخرین فعالیت مخاطب برای مرتب‌سازی تمیز
        $pdo->prepare('UPDATE sarvak_contacts SET updated_at = ?, server_updated_at = ? WHERE user_id = ? AND uuid = ?')
            ->execute([$now, $now, $userId, (string)$in['contact_uuid']]);
        $stmt = $pdo->prepare('SELECT * FROM sarvak_entries WHERE user_id = ? AND uuid = ? LIMIT 1');
        $stmt->execute([$userId, $in['uuid']]);
        $row = $stmt->fetch();
        sarvak_json(['ok' => true, 'entry' => $row ? sarvak_format_entry($row) : null]);
    }

    if ($action === 'entry_delete') {
        $in = sarvak_input();
        $uuid = trim((string)($in['uuid'] ?? ''));
        if ($uuid === '') {
            sarvak_json(['ok' => false, 'error' => 'شناسه یادداشت نامعتبر است.'], 422);
        }
        $now = sarvak_now_ms();
        $pdo->prepare('UPDATE sarvak_entries SET is_deleted = 1, updated_at = ?, server_updated_at = ? WHERE user_id = ? AND uuid = ?')
            ->execute([$now, $now, $userId, $uuid]);
        sarvak_json(['ok' => true]);
    }

    if ($action === 'entry_sms') {
        $in = sarvak_input();
        $uuid = trim((string)($in['uuid'] ?? ''));
        $status = sarvak_valid_sms_status((string)($in['sms_status'] ?? 'sent'));
        $phone = trim((string)($in['sms_phone'] ?? ''));
        $now = sarvak_now_ms();
        $sentFlag = in_array($status, ['sent', 'opened'], true) ? 1 : 0;
        $sentAt = $sentFlag ? $now : null;
        $pdo->prepare(
            'UPDATE sarvak_entries
             SET sent_via_sms = ?, sms_status = ?, sms_sent_at = ?, sms_phone = ?, updated_at = ?, server_updated_at = ?
             WHERE user_id = ? AND uuid = ?'
        )->execute([$sentFlag, $status, $sentAt, $phone !== '' ? $phone : null, $now, $now, $userId, $uuid]);
        $stmt = $pdo->prepare('SELECT * FROM sarvak_entries WHERE user_id = ? AND uuid = ? LIMIT 1');
        $stmt->execute([$userId, $uuid]);
        $row = $stmt->fetch();
        sarvak_json(['ok' => true, 'entry' => $row ? sarvak_format_entry($row) : null]);
    }

    if ($action === 'export') {
        $cStmt = $pdo->prepare('SELECT * FROM sarvak_contacts WHERE user_id = ? AND is_deleted = 0 ORDER BY name ASC');
        $cStmt->execute([$userId]);
        $eStmt = $pdo->prepare('SELECT * FROM sarvak_entries WHERE user_id = ? AND is_deleted = 0 ORDER BY created_at ASC');
        $eStmt->execute([$userId]);
        sarvak_json([
            'ok' => true,
            'app' => 'sarvak',
            'exported_at' => sarvak_now_ms(),
            'contacts' => array_map('sarvak_format_contact', $cStmt->fetchAll()),
            'entries' => array_map('sarvak_format_entry', $eStmt->fetchAll()),
        ]);
    }

    sarvak_json(['ok' => false, 'error' => 'درخواست ناشناخته است.'], 404);
} catch (Throwable $e) {
    sarvak_json([
        'ok' => false,
        'error' => 'خطای سرور: ' . $e->getMessage(),
    ], 500);
}
