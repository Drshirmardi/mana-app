<?php
$apkFileName = 'mana-app-1.8.apk';
$apkPath = __DIR__ . '/downloads/' . $apkFileName;
$apkExists = is_file($apkPath) && filesize($apkPath) > 1024;

if (isset($_GET['download']) && $_GET['download'] === '1') {
    if (!$apkExists) {
        http_response_code(404);
        header('Content-Type: text/plain; charset=utf-8');
        exit('نسخهٔ جدید هنوز برای دریافت آماده نشده است.');
    }

    header('Content-Type: application/vnd.android.package-archive');
    header('Content-Disposition: attachment; filename="' . $apkFileName . '"');
    header('Content-Length: ' . filesize($apkPath));
    header('X-Content-Type-Options: nosniff');
    header('Cache-Control: no-store');
    readfile($apkPath);
    exit;
}

header('Content-Type: text/html; charset=utf-8');
header('X-Content-Type-Options: nosniff');
header('Cache-Control: no-store');
?>
<!doctype html>
<html lang="fa" dir="rtl">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>به‌روزرسانی اپلیکیشن مانای دکتر شیرمردی</title>
    <style>
        * { box-sizing: border-box; }
        body { margin: 0; min-height: 100vh; display: grid; place-items: center; padding: 24px; background: #f5f6fa; color: #30313a; font-family: Tahoma, sans-serif; }
        main { width: 100%; max-width: 460px; padding: 32px 24px; border-radius: 20px; background: #fff; text-align: center; box-shadow: 0 8px 32px #20245a18; }
        h1 { margin: 0 0 14px; color: #30313a; font-size: 22px; line-height: 1.8; }
        p { color: #666b7d; line-height: 2; }
        a { display: inline-block; margin-top: 12px; padding: 14px 26px; border-radius: 12px; background: #3b46ea; color: #fff; text-decoration: none; font-weight: bold; }
        .note { font-size: 13px; }
    </style>
</head>
<body>
<main>
    <h1>اپلیکیشن مانای دکتر شیرمردی</h1>
    <?php if ($apkExists): ?>
        <p>نسخهٔ جدید برنامه آمادهٔ نصب است.</p>
        <a href="?download=1">دریافت نسخهٔ جدید</a>
        <p class="note">پس از دریافت، فایل را باز کنید و نصب را تأیید کنید.</p>
    <?php else: ?>
        <p>نسخهٔ جدید هنوز برای دریافت روی سایت قرار نگرفته است.</p>
        <p class="note">لطفاً کمی بعد دوباره بررسی کنید.</p>
    <?php endif; ?>
</main>
</body>
</html>
