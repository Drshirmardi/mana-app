<?php

header('Content-Type: application/json; charset=utf-8');
ini_set('display_errors', '0');
ini_set('log_errors', '1');
mysqli_report(MYSQLI_REPORT_ERROR | MYSQLI_REPORT_STRICT);

require_once __DIR__ . '/../system/config.php';
require_once __DIR__ . '/../system/auth.php';

if ($_SERVER['REQUEST_METHOD'] !== 'POST') {
    http_response_code(405);
    authJson('fail', 'invalid request');
}

$phone = isset($_POST['number']) && is_string($_POST['number']) ? trim($_POST['number']) : '';
if (!preg_match('/^9[0-9]{9}$/D', $phone)) {
    authJson('fail', 'invalid number');
}
$testMode = isset($config['sms']['mode']) && $config['sms']['mode'] === 'test';
$providerConfigMissing = !$testMode && (
    empty($config['sms']['api_key']) || strpos($config['sms']['api_key'], 'REPLACE_') === 0
    || empty($config['sms']['pattern_code']) || empty($config['sms']['line_number'])
    || empty($config['sms']['api_url']) || parse_url($config['sms']['api_url'], PHP_URL_SCHEME) !== 'https'
);
if (!authOtpKeyConfigured() || $providerConfigMissing) {
    error_log('[Mana Auth] OTP configuration is incomplete');
    http_response_code(503);
    authJson('fail', 'service unavailable');
}

$connection = null;
try {
    $connection = authDatabase();
    $connection->begin_transaction();
    $now = gmdate('Y-m-d H:i:s');
    $code = (string) random_int(1000, 9999);
    $codeHash = authCodeHash($phone, $code);

    $stmt = $connection->prepare(
        'INSERT INTO AuthOtpChallenges
         (phone, codeHash, createdAt, expiresAt, attempts, lastSentAt, dailyWindowStartedAt, dailySendCount)
         VALUES (?, ?, ?, DATE_ADD(?, INTERVAL 2 MINUTE), 0, DATE_SUB(?, INTERVAL 60 SECOND), ?, 0)
         ON DUPLICATE KEY UPDATE phone = VALUES(phone)'
    );
    $stmt->bind_param('ssssss', $phone, $codeHash, $now, $now, $now, $now);
    $stmt->execute();
    $stmt->close();

    $stmt = $connection->prepare(
        'SELECT lastSentAt, dailyWindowStartedAt, dailySendCount
         FROM AuthOtpChallenges WHERE phone = ? FOR UPDATE'
    );
    $stmt->bind_param('s', $phone);
    $stmt->execute();
    $challenge = $stmt->get_result()->fetch_assoc();
    $stmt->close();

    if (time() - strtotime($challenge['lastSentAt'] . ' UTC') < 60) {
        $connection->rollback();
        http_response_code(429);
        authJson('fail', 'too many requests');
    }

    $dailyCount = (int) $challenge['dailySendCount'];
    $dailyWindow = $challenge['dailyWindowStartedAt'];
    if (time() - strtotime($dailyWindow . ' UTC') >= 86400) {
        $dailyCount = 0;
        $dailyWindow = $now;
    }
    if ($dailyCount >= 5 || !authTakeRateLimit($connection, 'ip:' . ($_SERVER['REMOTE_ADDR'] ?? 'unknown'), 30, 3600)) {
        $connection->rollback();
        http_response_code(429);
        authJson('fail', 'too many requests');
    }

    $dailyCount++;
    $stmt = $connection->prepare(
        'UPDATE AuthOtpChallenges SET codeHash = ?, createdAt = ?, expiresAt = DATE_ADD(?, INTERVAL 2 MINUTE),
         attempts = 0, lastSentAt = ?, dailyWindowStartedAt = ?, dailySendCount = ? WHERE phone = ?'
    );
    $stmt->bind_param('sssssis', $codeHash, $now, $now, $now, $dailyWindow, $dailyCount, $phone);
    $stmt->execute();
    $stmt->close();
    $connection->commit();

    if (!authSendOtp($phone, $code)) {
        $invalidHash = hash('sha256', random_bytes(32));
        $stmt = $connection->prepare(
            'UPDATE AuthOtpChallenges SET codeHash = ?, expiresAt = UTC_TIMESTAMP(), attempts = 5
             WHERE phone = ? AND codeHash = ?'
        );
        $stmt->bind_param('sss', $invalidHash, $phone, $codeHash);
        $stmt->execute();
        $stmt->close();
        http_response_code(502);
        authJson('fail', 'sms error');
    }
    authJson('success', 'code sent');
} catch (Throwable $e) {
    if ($connection instanceof mysqli) {
        try { $connection->rollback(); } catch (Throwable $ignored) {}
        $connection->close();
    }
    error_log('[Mana Auth] OTP request failed: ' . get_class($e));
    http_response_code(500);
    authJson('fail', 'server error');
}
