<?php
/**
 * تنظیمات اتصال به دیتابیس سروک (Sarvak)
 * پس از کپی روی هاست اشتراکی، این فایل را به نام config.php تغییر نام دهید
 * یا از طریق صفحه install.php به صورت گرافیکی بسازید.
 */
return [
    // نوع دیتابیس: برای هاست اشتراکی ایران همیشه 'mysql' بگذارید
    // (گزینه 'sqlite' فقط برای تست لوکال است)
    'driver' => 'mysql',

    // تنظیمات MySQL (از بخش MySQL Databases در cPanel یا DirectAdmin بگیرید)
    'mysql' => [
        'host' => 'localhost',
        'port' => 3306,
        'database' => 'YOUR_DB_NAME',
        'username' => 'YOUR_DB_USER',
        'password' => 'YOUR_DB_PASSWORD',
        'charset' => 'utf8mb4',
    ],

    // مسیر فایل SQLite (فقط در صورت استفاده از driver = 'sqlite')
    'sqlite_path' => __DIR__ . '/sarvak_data.sqlite',

    // اجازه ثبت‌نام کاربر جدید (پس از ساخت حساب خودتان می‌توانید false کنید)
    'allow_registration' => true,

    // دامنه‌های مجاز برای CORS (برای اپلیکیشن موبایل نیازی به تغییر نیست)
    'cors_origin' => '*',
];
