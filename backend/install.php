<?php
/**
 * نصب‌کننده یک‌کلیکی گرافیکی سروک (Sarvak) مخصوص هاست اشتراکی (cPanel / DirectAdmin)
 * پس از اتمام نصب، جهت امنیت حتماً این فایل را از روی هاست حذف کنید!
 */
declare(strict_types=1);
require_once __DIR__ . '/db.php';

$installed = file_exists(__DIR__ . '/config.php');
$message = '';
$error = '';

if ($_SERVER['REQUEST_METHOD'] === 'POST' && !$installed) {
    $host = trim((string)($_POST['db_host'] ?? 'localhost'));
    $port = (int)($_POST['db_port'] ?? 3306);
    $dbName = trim((string)($_POST['db_name'] ?? ''));
    $dbUser = trim((string)($_POST['db_user'] ?? ''));
    $dbPass = (string)($_POST['db_pass'] ?? '');
    $adminName = trim((string)($_POST['admin_name'] ?? 'مدیر سروک'));
    $adminEmail = mb_strtolower(trim((string)($_POST['admin_email'] ?? '')));
    $adminPass = (string)($_POST['admin_pass'] ?? '');
    $allowReg = isset($_POST['allow_registration']);

    if ($dbName === '' || $dbUser === '' || $adminEmail === '' || strlen($adminPass) < 6) {
        $error = 'لطفاً نام دیتابیس، نام کاربری دیتابیس، ایمیل و رمز عبور حداقل ۶ کاراکتری را وارد کنید.';
    } else {
        try {
            $dsn = "mysql:host={$host};port={$port};dbname={$dbName};charset=utf8mb4";
            $pdo = new PDO($dsn, $dbUser, $dbPass, [
                PDO::ATTR_ERRMODE => PDO::ERRMODE_EXCEPTION,
                PDO::ATTR_DEFAULT_FETCH_MODE => PDO::FETCH_ASSOC,
            ]);
            sarvak_ensure_schema($pdo, false);

            // ساخت حساب کاربری اولیه
            $chk = $pdo->prepare('SELECT id FROM sarvak_users WHERE email = ? LIMIT 1');
            $chk->execute([$adminEmail]);
            if (!$chk->fetch()) {
                $hash = password_hash($adminPass, PASSWORD_DEFAULT);
                $now = (int)round(microtime(true) * 1000);
                $pdo->prepare('INSERT INTO sarvak_users (name, email, password_hash, created_at) VALUES (?, ?, ?, ?)')
                    ->execute([$adminName !== '' ? $adminName : 'مدیر سروک', $adminEmail, $hash, $now]);
            }

            $configContent = "<?php\nreturn " . var_export([
                'driver' => 'mysql',
                'mysql' => [
                    'host' => $host,
                    'port' => $port,
                    'database' => $dbName,
                    'username' => $dbUser,
                    'password' => $dbPass,
                    'charset' => 'utf8mb4',
                ],
                'allow_registration' => $allowReg,
                'cors_origin' => '*',
            ], true) . ";\n";

            if (file_put_contents(__DIR__ . '/config.php', $configContent) === false) {
                throw new RuntimeException('امکان ذخیره config.php وجود ندارد. دسترسی پوشه را بررسی کنید.');
            }
            $installed = true;
            $message = 'سروک با موفقیت نصب شد! اکنون می‌توانید وارد پنل وب شوید و در اپ اندروید آدرس این سایت را ثبت کنید. برای امنیت، فایل install.php را از هاست حذف کنید.';
        } catch (Throwable $e) {
            $error = 'خطا در نصب: ' . $e->getMessage();
        }
    }
}
?>
<!DOCTYPE html>
<html lang="fa" dir="rtl">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1.0">
<title>نصب سروک — هاست اشتراکی</title>
<style>
@font-face{font-family:'Vazirmatn';src:url('assets/fonts/Vazirmatn-Regular.woff2') format('woff2');font-weight:400;}
@font-face{font-family:'Vazirmatn';src:url('assets/fonts/Vazirmatn-Bold.woff2') format('woff2');font-weight:700;}
*{box-sizing:border-box;font-family:'Vazirmatn',Tahoma,sans-serif;}
body{margin:0;min-height:100vh;background:#F7F5F0;color:#1F1B16;display:flex;align-items:center;justify-content:center;padding:24px;}
.card{background:#FFFDF9;border:1px solid #E8E1D3;border-radius:24px;max-width:520px;width:100%;padding:28px;box-shadow:0 12px 32px rgba(31,27,22,0.06);}
h1{margin:0 0 6px;font-size:24px;}
p.sub{margin:0 0 22px;color:#6E655A;font-size:14px;line-height:1.7;}
.section{margin:18px 0 8px;font-size:13px;font-weight:700;color:#B98000;}
label{display:block;font-size:13px;margin:10px 0 5px;color:#443C33;}
input[type=text],input[type=password],input[type=email],input[type=number]{width:100%;padding:11px 13px;border:1px solid #DCD4C3;border-radius:12px;background:#fff;font-size:14px;outline:none;}
input:focus{border-color:#D99B00;}
.check{display:flex;align-items:center;gap:8px;margin-top:12px;font-size:13px;color:#443C33;}
.btn{margin-top:20px;width:100%;padding:13px;border:none;border-radius:14px;background:#D99B00;color:#fff;font-size:15px;font-weight:700;cursor:pointer;}
.btn:hover{background:#C08900;}
.alert{padding:12px 14px;border-radius:12px;font-size:13px;line-height:1.7;margin-bottom:16px;}
.ok{background:#E8F6EE;border:1px solid #BCE3CA;color:#1D5C37;}
.err{background:#FDECEC;border:1px solid #F5C2C2;color:#8B2323;}
.row{display:grid;grid-template-columns:2fr 1fr;gap:10px;}
a.link{display:inline-block;margin-top:14px;background:#1F1B16;color:#fff;text-decoration:none;padding:11px 22px;border-radius:12px;font-size:14px;}
</style>
</head>
<body>
<div class="card">
  <h1>نصب‌کننده سروک</h1>
  <p class="sub">راه‌اندازی سریع دیتابیس MySQL و حساب کاربری روی هاست اشتراکی ایران</p>
  <?php if ($error): ?>
    <div class="alert err"><?= htmlspecialchars($error, ENT_QUOTES, 'UTF-8') ?></div>
  <?php endif; ?>
  <?php if ($installed): ?>
    <div class="alert ok">
      <?= $message !== '' ? htmlspecialchars($message, ENT_QUOTES, 'UTF-8') : 'فایل config.php از قبل وجود دارد و سروک آماده استفاده است.' ?>
    </div>
    <p class="sub">پیشنهاد امنیتی: بعد از اطمینان از ورود، فایل <code>install.php</code> را از هاست پاک کنید.</p>
    <a class="link" href="index.php">ورود به پنل وب سروک</a>
  <?php else: ?>
    <form method="post">
      <div class="section">۱. اطلاعات دیتابیس MySQL</div>
      <div class="row">
        <div><label>هاست دیتابیس</label><input type="text" name="db_host" value="localhost" required></div>
        <div><label>پورت</label><input type="number" name="db_port" value="3306" required></div>
      </div>
      <label>نام دیتابیس (DB Name)</label>
      <input type="text" name="db_name" placeholder="مثلاً username_sarvak" required>
      <label>نام کاربری دیتابیس (DB User)</label>
      <input type="text" name="db_user" placeholder="مثلاً username_sarvak" required>
      <label>رمز دیتابیس (DB Password)</label>
      <input type="password" name="db_pass">

      <div class="section">۲. حساب کاربری شما</div>
      <label>نام نمایشی</label>
      <input type="text" name="admin_name" value="مدیر سروک" required>
      <label>ایمیل ورود</label>
      <input type="email" name="admin_email" placeholder="you@example.com" required dir="ltr">
      <label>رمز عبور (حداقل ۶ کاراکتر)</label>
      <input type="password" name="admin_pass" minlength="6" required dir="ltr">

      <label class="check">
        <input type="checkbox" name="allow_registration">
        اجازه ثبت‌نام کاربران دیگر از داخل اپ/سایت
      </label>

      <button class="btn" type="submit">نصب و ساخت جداول</button>
    </form>
  <?php endif; ?>
</div>
</body>
</html>
