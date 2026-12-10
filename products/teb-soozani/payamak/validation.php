<?php

header('Content-Type: application/json; charset=utf-8');
ini_set('display_errors', '0');
ini_set('log_errors', '1');
mysqli_report(MYSQLI_REPORT_ERROR | MYSQLI_REPORT_STRICT);

require_once __DIR__ . '/../system/config.php';
require_once __DIR__ . '/../system/auth.php';

if (!authOtpKeyConfigured()) {
    http_response_code(503);
    authJson('fail', 'service unavailable');
}

if ($_SERVER['REQUEST_METHOD'] !== 'POST') {
    http_response_code(405);
    authJson('fail', 'invalid request');
}

$phone = isset($_POST['phone']) && is_string($_POST['phone']) ? trim($_POST['phone']) : '';
$code = isset($_POST['code']) && is_string($_POST['code']) ? trim($_POST['code']) : '';
if (!preg_match('/^9[0-9]{9}$/D', $phone) || !preg_match('/^[0-9]{4}$/D', $code)) {
    http_response_code(400);
    authJson('fail', 'invalid code');
}

$connection = null;
try {
    $connection = authDatabase();
    $connection->begin_transaction();
    $stmt = $connection->prepare(
        'SELECT codeHash, expiresAt, attempts FROM AuthOtpChallenges WHERE phone = ? FOR UPDATE'
    );
    $stmt->bind_param('s', $phone);
    $stmt->execute();
    $challenge = $stmt->get_result()->fetch_assoc();
    $stmt->close();

    if (!$challenge || strtotime($challenge['expiresAt'] . ' UTC') <= time() || (int) $challenge['attempts'] >= 5) {
        $connection->rollback();
        http_response_code(401);
        authJson('fail', 'invalid or expired code');
    }

    if (!hash_equals($challenge['codeHash'], authCodeHash($phone, $code))) {
        $stmt = $connection->prepare('UPDATE AuthOtpChallenges SET attempts = attempts + 1 WHERE phone = ?');
        $stmt->bind_param('s', $phone);
        $stmt->execute();
        $stmt->close();
        $connection->commit();
        http_response_code(401);
        authJson('fail', 'invalid or expired code');
    }

    $rawToken = bin2hex(random_bytes(32));
    $tokenHash = hash('sha256', $rawToken);
    $stmt = $connection->prepare(
        'INSERT INTO ApiTokens (tokenHash, phone, createdAt, expiresAt)
         VALUES (?, ?, UTC_TIMESTAMP(), DATE_ADD(UTC_TIMESTAMP(), INTERVAL 30 DAY))'
    );
    $stmt->bind_param('ss', $tokenHash, $phone);
    $stmt->execute();
    $stmt->close();

    $stmt = $connection->prepare('DELETE FROM AuthOtpChallenges WHERE phone = ?');
    $stmt->bind_param('s', $phone);
    $stmt->execute();
    $stmt->close();
    $connection->commit();
    $connection->close();
    authJson('success', 'authenticated', array('access_token' => $rawToken, 'expires_in' => 2592000));
} catch (Throwable $e) {
    if ($connection instanceof mysqli) {
        try { $connection->rollback(); } catch (Throwable $ignored) {}
        $connection->close();
    }
    error_log('[Mana Auth] OTP validation failed: ' . get_class($e));
    http_response_code(500);
    authJson('fail', 'server error');
}
