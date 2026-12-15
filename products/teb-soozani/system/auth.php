<?php

function authJson($status, $message, $extra = array())
{
    header('Content-Type: application/json; charset=utf-8');
    echo json_encode(array_merge(array('status' => $status, 'message' => $message), $extra));
    exit();
}

function authDatabase()
{
    global $config;
    $db = $config['db'];
    $port = isset($db['port']) ? (int) $db['port'] : 3306;
    $connection = new mysqli($db['name'], $db['user'], $db['pass'], $db['db'], $port);
    $connection->set_charset('utf8mb4');
    return $connection;
}

function authCodeHash($phone, $code)
{
    global $config;
    return hash_hmac('sha256', $phone . ':' . $code, $config['auth']['otp_hash_key']);
}

function authOtpKeyConfigured()
{
    global $config;
    return isset($config['auth']['otp_hash_key'])
        && preg_match('/^[a-f0-9]{64}$/iD', $config['auth']['otp_hash_key']) === 1;
}

function authTakeRateLimit($connection, $key, $limit, $windowSeconds)
{
    $key = hash('sha256', $key);
    $now = gmdate('Y-m-d H:i:s');
    $stmt = $connection->prepare(
        'INSERT INTO AuthRateLimits (rateKey, windowStartedAt, requestCount)
         VALUES (?, ?, 1)
         ON DUPLICATE KEY UPDATE rateKey = VALUES(rateKey)'
    );
    $stmt->bind_param('ss', $key, $now);
    $stmt->execute();
    $stmt->close();

    $stmt = $connection->prepare(
        'SELECT windowStartedAt, requestCount FROM AuthRateLimits WHERE rateKey = ? FOR UPDATE'
    );
    $stmt->bind_param('s', $key);
    $stmt->execute();
    $row = $stmt->get_result()->fetch_assoc();
    $stmt->close();

    $windowStart = strtotime($row['windowStartedAt'] . ' UTC');
    if (time() - $windowStart >= $windowSeconds) {
        $count = 0;
        $windowStartValue = $now;
    } else {
        $count = (int) $row['requestCount'];
        $windowStartValue = $row['windowStartedAt'];
    }

    if ($count >= $limit) {
        return false;
    }

    $count++;
    $stmt = $connection->prepare(
        'UPDATE AuthRateLimits SET windowStartedAt = ?, requestCount = ? WHERE rateKey = ?'
    );
    $stmt->bind_param('sis', $windowStartValue, $count, $key);
    $stmt->execute();
    $stmt->close();
    return true;
}

function authBearerToken()
{
    $header = isset($_SERVER['HTTP_AUTHORIZATION'])
        ? $_SERVER['HTTP_AUTHORIZATION']
        : (isset($_SERVER['REDIRECT_HTTP_AUTHORIZATION']) ? $_SERVER['REDIRECT_HTTP_AUTHORIZATION'] : '');
    if ($header === '' && function_exists('getallheaders')) {
        foreach (getallheaders() as $name => $value) {
            if (strcasecmp($name, 'Authorization') === 0) {
                $header = $value;
                break;
            }
        }
    }
    if (!preg_match('/^Bearer ([A-Za-z0-9_-]{40,})$/D', $header, $matches)) {
        return null;
    }
    return $matches[1];
}

function authCurrentPhone($connection)
{
    $token = authBearerToken();
    if ($token === null) {
        return null;
    }

    $tokenHash = hash('sha256', $token);
    $stmt = $connection->prepare(
        'SELECT phone FROM ApiTokens
         WHERE tokenHash = ? AND revokedAt IS NULL AND expiresAt > UTC_TIMESTAMP() LIMIT 1'
    );
    $stmt->bind_param('s', $tokenHash);
    $stmt->execute();
    $result = $stmt->get_result()->fetch_assoc();
    $stmt->close();
    return $result ? $result['phone'] : null;
}

function authRequireApiToken()
{
    try {
        $connection = authDatabase();
        $phone = authCurrentPhone($connection);
        $connection->close();
    } catch (Throwable $e) {
        error_log('[Mana Auth] Token validation failed: ' . get_class($e));
        authJson('fail', 'server error');
    }

    if ($phone === null) {
        http_response_code(401);
        authJson('fail', 'unauthorized');
    }
    return $phone;
}

function authRequestPhone()
{
    if (isset($GLOBALS['mana_authenticated_phone'])
        && is_string($GLOBALS['mana_authenticated_phone'])) {
        return $GLOBALS['mana_authenticated_phone'];
    }
    return authRequireApiToken();
}

function authPlanStatus($connection, $phone)
{
    $stmt = $connection->prepare(
        'SELECT expiresAt FROM AppEntitlements
         WHERE phone = ? AND startsAt <= UTC_TIMESTAMP() AND expiresAt > UTC_TIMESTAMP() LIMIT 1'
    );
    $stmt->bind_param('s', $phone);
    $stmt->execute();
    $row = $stmt->get_result()->fetch_assoc();
    $stmt->close();
    return $row ? $row['expiresAt'] : null;
}

function authHasActivePlan($phone)
{
    $connection = authDatabase();
    $expiresAt = authPlanStatus($connection, $phone);
    $connection->close();
    return $expiresAt !== null;
}

function authRedactPremiumData($value, $inheritedPremium = false)
{
    if (!is_array($value)) {
        return $value;
    }
    $isRecord = count($value) > 0 && array_keys($value) !== range(0, count($value) - 1);
    $premium = $inheritedPremium || ($isRecord && isset($value['isPremium'])
        && in_array((string) $value['isPremium'], array('1', 'true'), true));

    if ($premium && $isRecord) {
        $allowed = array('id', 'catId', 'pId', 'sId', 'diverjentId', 'nameFa', 'nameEn',
            'title', 'titleFa', 'titleEn', 'date', 'icon', 'isPublish', 'isPremium');
        $value = array_intersect_key($value, array_flip($allowed));
        $value['isPremium'] = 1;
    }

    foreach ($value as $key => $child) {
        $value[$key] = authRedactPremiumData($child, $premium);
    }
    return $value;
}

function authStripLegacyPurchaseFields($value)
{
    if (!is_array($value)) return $value;
    if (count($value) > 0 && array_keys($value) !== range(0, count($value) - 1)) {
        unset($value['sku'], $value['price']);
    }
    foreach ($value as $key => $child) {
        $value[$key] = authStripLegacyPurchaseFields($child);
    }
    return $value;
}

function authUnlockPremiumData($value)
{
    if (!is_array($value)) return $value;
    if (isset($value['isPremium'])) $value['isPremium'] = 0;
    foreach ($value as $key => $child) {
        $value[$key] = authUnlockPremiumData($child);
    }
    return $value;
}

function authSendOtp($phone, $code)
{
    global $config;
    $sms = $config['sms'];
    if (isset($sms['mode']) && $sms['mode'] === 'test') {
        $host = isset($_SERVER['HTTP_HOST'])
            ? strtolower((string) parse_url('http://' . $_SERVER['HTTP_HOST'], PHP_URL_HOST))
            : '';
        $remote = isset($_SERVER['REMOTE_ADDR']) ? $_SERVER['REMOTE_ADDR'] : '';
        if (($config['environment'] ?? '') !== 'testing'
            || !in_array($remote, array('127.0.0.1', '::1'), true)
            || !in_array($host, array('localhost', '127.0.0.1'), true)
            || empty($sms['test_capture_file'])) {
            return false;
        }
        $written = file_put_contents($sms['test_capture_file'], json_encode(array(
            'phone' => $phone,
            'code' => $code
        )), LOCK_EX);
        if ($written === false) {
            return false;
        }
        @chmod($sms['test_capture_file'], 0600);
        return true;
    }

    $payload = array(
        'code' => $sms['pattern_code'],
        'attributes' => array('code' => (string) $code),
        'recipient' => '0' . $phone,
        'line_number' => $sms['line_number'],
        'number_format' => 'english'
    );
    $ch = curl_init($sms['api_url']);
    if ($ch === false) {
        return false;
    }
    curl_setopt_array($ch, array(
        CURLOPT_POST => true,
        CURLOPT_RETURNTRANSFER => true,
        CURLOPT_CONNECTTIMEOUT => 10,
        CURLOPT_TIMEOUT => 20,
        CURLOPT_SSL_VERIFYPEER => true,
        CURLOPT_SSL_VERIFYHOST => 2,
        CURLOPT_HTTPHEADER => array(
            'Api-Key: ' . $sms['api_key'],
            'Accept: application/json',
            'Content-Type: application/json'
        ),
        CURLOPT_POSTFIELDS => json_encode($payload)
    ));
    $response = curl_exec($ch);
    $status = curl_getinfo($ch, CURLINFO_HTTP_CODE);
    $failed = $response === false || curl_errno($ch) !== 0;
    curl_close($ch);
    $decoded = json_decode((string) $response, true);
    return !$failed && $status >= 200 && $status < 300 && is_array($decoded)
        && isset($decoded['status']) && $decoded['status'] === 'success';
}
