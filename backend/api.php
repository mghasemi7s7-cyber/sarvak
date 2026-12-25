<?php
/**
 * REST API مرکزی سروک نسخه ۲.۰ (Sarvak)
 * مسیر پایه: https://yourdomain.ir/api.php?action=...
 */

require_once __DIR__ . '/db.php';
require_once __DIR__ . '/helpers.php';
require_once __DIR__ . '/otp.php';

sarvak_cors();

$action = strtolower(trim((string)($_GET['action'] ?? '')));

try {
    if ($action === 'ping') {
        sarvak_json([
            'ok' => true,
            'app' => 'sarvak',
            'version' => '2.2.0',
            'schema' => 3,
            'sms_login' => sarvak_sms_config() !== null,
            'server_time' => sarvak_now_ms(),
        ]);
    }

    $pdo = sarvak_db();
    $cfg = sarvak_config();

    // -------- احراز هویت --------
    if ($action === 'request_otp' || $action === 'verify_otp') {
        sarvak_otp_schema($pdo, sarvak_is_sqlite());
        if ($action === 'request_otp') sarvak_handle_request_otp($pdo, sarvak_input());
        sarvak_handle_verify_otp($pdo, $cfg, sarvak_input());
    }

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
        if (!filter_var($email, FILTER_VALIDATE_EMAIL) || str_ends_with($email, SARVAK_PHONE_DOMAIN)) {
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

    // -------- آپلود و دریافت عکس / ویس --------
    if ($action === 'upload_media') {
        if (!isset($_FILES['file']) || $_FILES['file']['error'] !== UPLOAD_ERR_OK) {
            sarvak_json(['ok' => false, 'error' => 'فایلی ارسال نشد یا خطا در آپلود رخ داد.'], 422);
        }
        $file = $_FILES['file'];
        $maxBytes = 20 * 1024 * 1024;
        if ((int)$file['size'] > $maxBytes) {
            sarvak_json(['ok' => false, 'error' => 'حجم فایل بیشتر از ۲۰ مگابایت است.'], 413);
        }
        $origName = basename((string)($file['name'] ?? 'file'));
        $ext = strtolower(pathinfo($origName, PATHINFO_EXTENSION));
        $allowedImg = ['jpg', 'jpeg', 'png', 'webp', 'gif'];
        $allowedAudio = ['m4a', 'mp4', 'aac', 'ogg', 'webm', 'mp3', 'wav'];

        $kind = null;
        if (in_array($ext, $allowedImg, true)) {
            $kind = 'image';
        } elseif (in_array($ext, $allowedAudio, true)) {
            $kind = 'audio';
        } else {
            sarvak_json(['ok' => false, 'error' => 'فرمت فایل مجاز نیست.'], 415);
        }

        $mimeMap = [
            'jpg' => 'image/jpeg', 'jpeg' => 'image/jpeg', 'png' => 'image/png',
            'webp' => 'image/webp', 'gif' => 'image/gif',
            'm4a' => 'audio/mp4', 'mp4' => 'audio/mp4', 'aac' => 'audio/aac',
            'ogg' => 'audio/ogg', 'webm' => 'audio/webm', 'mp3' => 'audio/mpeg', 'wav' => 'audio/wav',
        ];
        $mime = $mimeMap[$ext] ?? 'application/octet-stream';

        $mediaUuid = trim((string)($_POST['media_uuid'] ?? ''));
        if ($mediaUuid === '' || !preg_match('/^[a-zA-Z0-9_-]{6,64}$/', $mediaUuid)) {
            $mediaUuid = sarvak_uuid();
        }
        $entryUuid = trim((string)($_POST['entry_uuid'] ?? ''));

        $userDir = sarvak_ensure_uploads_dir($userId);
        $targetFile = $userDir . '/' . $mediaUuid . '.' . $ext;
        if (!move_uploaded_file($file['tmp_name'], $targetFile)) {
            sarvak_json(['ok' => false, 'error' => 'امکان ذخیره فایل روی هاست وجود ندارد.'], 500);
        }

        $relPath = $userId . '/' . $mediaUuid . '.' . $ext;
        $now = sarvak_now_ms();
        $size = (int)filesize($targetFile);

        $chk = $pdo->prepare('SELECT id FROM sarvak_media WHERE user_id = ? AND uuid = ? LIMIT 1');
        $chk->execute([$userId, $mediaUuid]);
        if ($row = $chk->fetch()) {
            $pdo->prepare('UPDATE sarvak_media SET entry_uuid=?, kind=?, mime_type=?, file_name=?, storage_path=?, size_bytes=? WHERE id=?')
                ->execute([$entryUuid ?: null, $kind, $mime, mb_substr($origName, 0, 180), $relPath, $size, (int)$row['id']]);
        } else {
            $pdo->prepare('INSERT INTO sarvak_media (user_id, uuid, entry_uuid, kind, mime_type, file_name, storage_path, size_bytes, created_at) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)')
                ->execute([$userId, $mediaUuid, $entryUuid ?: null, $kind, $mime, mb_substr($origName, 0, 180), $relPath, $size, $now]);
        }

        sarvak_json([
            'ok' => true,
            'media_uuid' => $mediaUuid,
            'media_type' => $kind,
            'media_name' => $origName,
            'mime_type' => $mime,
            'size_bytes' => $size,
        ]);
    }

    if ($action === 'media') {
        $mediaUuid = trim((string)($_GET['uuid'] ?? ''));
        if ($mediaUuid === '') {
            http_response_code(400);
            exit;
        }
        $stmt = $pdo->prepare('SELECT * FROM sarvak_media WHERE user_id = ? AND uuid = ? LIMIT 1');
        $stmt->execute([$userId, $mediaUuid]);
        $row = $stmt->fetch();
        if (!$row) {
            http_response_code(404);
            exit;
        }
        $fullPath = __DIR__ . '/uploads/' . $row['storage_path'];
        if (!file_exists($fullPath)) {
            http_response_code(404);
            exit;
        }
        header('Content-Type: ' . $row['mime_type']);
        header('Content-Length: ' . filesize($fullPath));
        header('Cache-Control: private, max-age=86400');
        readfile($fullPath);
        exit;
    }

    // -------- ایمپورت یادداشت‌های اپل (privacy.apple.com) و گوگل کیپ (takeout.google.com) --------
    if ($action === 'import_apple' || $action === 'import_google') {
        $isGoogle = ($action === 'import_google') || (($_POST['source'] ?? '') === 'google');
        $now = sarvak_now_ms();
        $contactUuid = trim((string)($_POST['contact_uuid'] ?? ''));
        if ($contactUuid === '') {
            if ($isGoogle) {
                $contactUuid = 'google-keep-import';
                sarvak_upsert_contact($pdo, $userId, [
                    'uuid' => $contactUuid,
                    'name' => 'یادداشت‌های گوگل (Keep)',
                    'phone' => '',
                    'company' => 'ایمپورت‌شده از Google Keep',
                    'tags' => 'گوگل، کیپ، نوت',
                    'summary_note' => 'یادداشت‌های منتقل‌شده از Google Keep / takeout.google.com',
                    'is_pinned' => true,
                    'avatar_color' => 2,
                    'created_at' => $now,
                    'updated_at' => $now,
                ], $now);
            } else {
                $contactUuid = 'apple-notes-import';
                sarvak_upsert_contact($pdo, $userId, [
                    'uuid' => $contactUuid,
                    'name' => 'یادداشت‌های اپل (iCloud)',
                    'phone' => '',
                    'company' => 'ایمپورت‌شده از سایت اپل',
                    'tags' => 'اپل، نوت',
                    'summary_note' => 'یادداشت‌های منتقل‌شده از Apple Notes / privacy.apple.com',
                    'is_pinned' => true,
                    'avatar_color' => 0,
                    'created_at' => $now,
                    'updated_at' => $now,
                ], $now);
            }
        }

        $parseKeepJson = function (string $rawJson): ?array {
            $obj = json_decode($rawJson, true);
            if (!is_array($obj) || !empty($obj['isTrashed'])) return null;
            $parts = [];
            $title = trim((string)($obj['title'] ?? ''));
            $textContent = trim((string)($obj['textContent'] ?? ''));
            if ($title !== '') $parts[] = $title;
            if ($textContent !== '') $parts[] = $textContent;
            if (!empty($obj['listContent']) && is_array($obj['listContent'])) {
                $lines = [];
                foreach ($obj['listContent'] as $it) {
                    if (!is_array($it)) continue;
                    $t = trim((string)($it['text'] ?? ''));
                    if ($t === '') continue;
                    $lines[] = (!empty($it['isChecked']) ? '☑ ' : '☐ ') . $t;
                }
                if ($lines) $parts[] = implode("\n", $lines);
            }
            if (!empty($obj['labels']) && is_array($obj['labels'])) {
                $tags = [];
                foreach ($obj['labels'] as $lbl) {
                    $ln = trim((string)($lbl['name'] ?? ''));
                    if ($ln !== '') $tags[] = '#' . str_replace(' ', '_', $ln);
                }
                if ($tags) $parts[] = "\n" . implode(' ', $tags);
            }
            $body = trim(implode("\n", $parts));
            if ($body === '') return null;
            $ts = null;
            if (!empty($obj['userEditedTimestampUsec'])) $ts = (int)($obj['userEditedTimestampUsec'] / 1000);
            elseif (!empty($obj['createdTimestampUsec'])) $ts = (int)($obj['createdTimestampUsec'] / 1000);
            return ['content' => $body, 'created_at' => $ts];
        };

        $importedNotes = 0;
        $importedMedia = 0;
        $pasted = trim((string)($_POST['pasted_text'] ?? ''));

        if ($pasted !== '') {
            $blocks = preg_split('/\n\s*---+\s*\n|\n{3,}/', $pasted) ?: [$pasted];
            $i = 0;
            foreach ($blocks as $block) {
                $clean = sarvak_html_to_text($block);
                if ($clean === '') continue;
                sarvak_upsert_entry($pdo, $userId, [
                    'uuid' => sarvak_uuid(),
                    'contact_uuid' => $contactUuid,
                    'type' => 'note',
                    'content' => $clean,
                    'created_at' => $now + $i,
                    'updated_at' => $now + $i,
                ], $now + $i);
                $importedNotes++;
                $i++;
            }
        }

        if (isset($_FILES['file']) && $_FILES['file']['error'] === UPLOAD_ERR_OK) {
            $fName = (string)($_FILES['file']['name'] ?? 'import.txt');
            $tmp = (string)$_FILES['file']['tmp_name'];
            $ext = strtolower(pathinfo($fName, PATHINFO_EXTENSION));

            if ($ext === 'zip' && class_exists('ZipArchive')) {
                $zip = new ZipArchive();
                if ($zip->open($tmp) === true) {
                    $userDir = sarvak_ensure_uploads_dir($userId);
                    $idx = 0;
                    $jsonBaseNames = [];
                    $htmlFallbacks = [];
                    for ($i = 0; $i < $zip->numFiles; $i++) {
                        $entryName = $zip->getNameIndex($i);
                        if (!$entryName || str_ends_with($entryName, '/') || str_contains($entryName, '__MACOSX')) {
                            continue;
                        }
                        $innerExt = strtolower(pathinfo($entryName, PATHINFO_EXTENSION));
                        $baseTitle = pathinfo($entryName, PATHINFO_FILENAME);
                        $raw = $zip->getFromIndex($i);
                        if ($raw === false) continue;

                        if ($innerExt === 'json') {
                            $parsed = $parseKeepJson($raw);
                            if ($parsed !== null) {
                                $ts = $parsed['created_at'] ?: ($now + $idx);
                                sarvak_upsert_entry($pdo, $userId, [
                                    'uuid' => sarvak_uuid(),
                                    'contact_uuid' => $contactUuid,
                                    'type' => 'note',
                                    'content' => $parsed['content'],
                                    'created_at' => $ts,
                                    'updated_at' => $now + $idx,
                                ], $now + $idx);
                                $jsonBaseNames[$baseTitle] = true;
                                $importedNotes++;
                                $idx++;
                            }
                        } elseif (in_array($innerExt, ['html', 'htm'], true)) {
                            $htmlFallbacks[] = [$baseTitle, $raw];
                        } elseif (in_array($innerExt, ['txt', 'md'], true)) {
                            $text = trim($raw);
                            if ($text === '') continue;
                            if ($baseTitle !== '' && !str_starts_with($text, $baseTitle)) {
                                $text = $baseTitle . "\n" . $text;
                            }
                            sarvak_upsert_entry($pdo, $userId, [
                                'uuid' => sarvak_uuid(),
                                'contact_uuid' => $contactUuid,
                                'type' => 'note',
                                'content' => $text,
                                'created_at' => $now + $idx,
                                'updated_at' => $now + $idx,
                            ], $now + $idx);
                            $importedNotes++;
                            $idx++;
                        } elseif (in_array($innerExt, ['jpg', 'jpeg', 'png', 'webp', 'm4a', 'mp3', 'aac'], true)) {
                            $isAudio = in_array($innerExt, ['m4a', 'mp3', 'aac'], true);
                            $mUuid = sarvak_uuid();
                            $dest = $userDir . '/' . $mUuid . '.' . $innerExt;
                            file_put_contents($dest, $raw);
                            $relPath = $userId . '/' . $mUuid . '.' . $innerExt;
                            $eUuid = sarvak_uuid();
                            $mime = $isAudio ? 'audio/mp4' : ('image/' . ($innerExt === 'jpg' ? 'jpeg' : $innerExt));
                            $pdo->prepare('INSERT INTO sarvak_media (user_id, uuid, entry_uuid, kind, mime_type, file_name, storage_path, size_bytes, created_at) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)')
                                ->execute([$userId, $mUuid, $eUuid, $isAudio ? 'audio' : 'image', $mime, basename($entryName), $relPath, strlen($raw), $now + $idx]);
                            sarvak_upsert_entry($pdo, $userId, [
                                'uuid' => $eUuid,
                                'contact_uuid' => $contactUuid,
                                'type' => 'note',
                                'content' => basename($entryName),
                                'media_type' => $isAudio ? 'audio' : 'image',
                                'media_uuid' => $mUuid,
                                'media_name' => basename($entryName),
                                'created_at' => $now + $idx,
                                'updated_at' => $now + $idx,
                            ], $now + $idx);
                            $importedMedia++;
                            $idx++;
                        }
                    }
                    foreach ($htmlFallbacks as [$baseTitle, $rawHtml]) {
                        if (isset($jsonBaseNames[$baseTitle])) continue;
                        $text = sarvak_html_to_text($rawHtml);
                        if ($text === '') continue;
                        if ($baseTitle !== '' && !str_starts_with($text, $baseTitle)) {
                            $text = $baseTitle . "\n" . $text;
                        }
                        sarvak_upsert_entry($pdo, $userId, [
                            'uuid' => sarvak_uuid(),
                            'contact_uuid' => $contactUuid,
                            'type' => 'note',
                            'content' => $text,
                            'created_at' => $now + $idx,
                            'updated_at' => $now + $idx,
                        ], $now + $idx);
                        $importedNotes++;
                        $idx++;
                    }
                    $zip->close();
                } else {
                    sarvak_json(['ok' => false, 'error' => 'باز کردن فایل ZIP ناموفق بود.'], 422);
                }
            } elseif ($ext === 'json') {
                $parsed = $parseKeepJson(file_get_contents($tmp) ?: '');
                if ($parsed !== null) {
                    $ts = $parsed['created_at'] ?: $now;
                    sarvak_upsert_entry($pdo, $userId, [
                        'uuid' => sarvak_uuid(),
                        'contact_uuid' => $contactUuid,
                        'type' => 'note',
                        'content' => $parsed['content'],
                        'created_at' => $ts,
                        'updated_at' => $now,
                    ], $now);
                    $importedNotes++;
                }
            } elseif (in_array($ext, ['html', 'htm', 'txt', 'md'], true)) {
                $raw = file_get_contents($tmp) ?: '';
                $text = in_array($ext, ['html', 'htm'], true) ? sarvak_html_to_text($raw) : trim($raw);
                if ($text !== '') {
                    sarvak_upsert_entry($pdo, $userId, [
                        'uuid' => sarvak_uuid(),
                        'contact_uuid' => $contactUuid,
                        'type' => 'note',
                        'content' => $text,
                        'created_at' => $now,
                        'updated_at' => $now,
                    ], $now);
                    $importedNotes++;
                }
            } else {
                sarvak_json(['ok' => false, 'error' => 'فرمت مجاز ایمپورت: ZIP، JSON، HTML، TXT یا MD'], 415);
            }
        }

        $pdo->prepare('UPDATE sarvak_contacts SET updated_at = ?, server_updated_at = ? WHERE user_id = ? AND uuid = ?')
            ->execute([$now + 1000, $now + 1000, $userId, $contactUuid]);

        sarvak_json([
            'ok' => true,
            'contact_uuid' => $contactUuid,
            'imported_notes' => $importedNotes,
            'imported_media' => $importedMedia,
        ]);
    }

    // -------- همگام‌سازی دوطرفه (مخصوص اپ اندروید) --------
    if ($action === 'sync') {
        $in = sarvak_input();
        $since = isset($in['since']) ? max(0, (int)$in['since']) : 0;
        $contactsIn = is_array($in['contacts'] ?? null) ? $in['contacts'] : [];
        $entriesIn = is_array($in['entries'] ?? null) ? $in['entries'] : [];
        $foldersIn = is_array($in['folders'] ?? null) ? $in['folders'] : [];
        $serverTime = sarvak_now_ms();

        $pushedContacts = 0;
        $pushedEntries = 0;

        $pdo->beginTransaction();
        try {
            foreach ($foldersIn as $f) {
                if (is_array($f)) sarvak_upsert_folder($pdo, $userId, $f, $serverTime);
            }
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

        $fStmt = $pdo->prepare('SELECT * FROM sarvak_folders WHERE user_id = ? AND server_updated_at > ?');
        $fStmt->execute([$userId, $since]);
        $foldersOut = array_map('sarvak_format_folder', $fStmt->fetchAll());

        sarvak_json([
            'ok' => true,
            'schema' => 3,
            'folders' => $foldersOut,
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
            'SELECT type, content, amount, created_at, sent_via_sms, sms_status, media_type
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
        $totalStmt = $pdo->prepare(
            "SELECT COUNT(*) FROM sarvak_entries
             WHERE user_id = ? AND contact_uuid = ? AND is_deleted = 0"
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
                'media_type' => $last['media_type'] !== null ? (string)$last['media_type'] : null,
            ] : null;
            $openStmt->execute([$userId, $item['uuid']]);
            $item['open_actions'] = (int)$openStmt->fetchColumn();
            $dealStmt->execute([$userId, $item['uuid']]);
            $item['deals_count'] = (int)$dealStmt->fetchColumn();
            $totalStmt->execute([$userId, $item['uuid']]);
            $item['entries_count'] = (int)$totalStmt->fetchColumn();
            $item['sort_ts'] = $last ? max((int)$last['created_at'], $item['updated_at']) : $item['updated_at'];
            $result[] = $item;
        }

        usort($result, function ($a, $b) {
            if ($a['is_pinned'] !== $b['is_pinned']) {
                return $b['is_pinned'] <=> $a['is_pinned'];
            }
            return $b['sort_ts'] <=> $a['sort_ts'];
        });

        sarvak_json(['ok' => true, 'contacts' => $result, 'stats' => sarvak_user_stats($pdo, $userId)]);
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
        } elseif ($tab === 'media') {
            $where .= " AND e.media_type IN ('image','audio')";
            $order = "e.created_at DESC";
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
            'version' => '2.0.0',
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
