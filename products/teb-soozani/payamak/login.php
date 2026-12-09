
<?php

header('Content-Type: application/json; charset=utf-8');

ini_set('display_errors', '0');
ini_set('log_errors', '1');

mysqli_report(MYSQLI_REPORT_ERROR | MYSQLI_REPORT_STRICT);

// ==========================================
// Database Configuration
// ==========================================

$dbHost = 'localhost';
$dbUser = 'manaappi_teb';
$dbPass = '#]lbDWe!e?rf';
$dbName = 'manaappi_acupuncture';

// ==========================================
// FarazSMS Configuration
// ==========================================

$apiKey = 'WSHMi8TM2K6fz0fyEUG2M7i4vN57hBt3du3y1mF4QTeRGy0tzD';
$patternCode = '5k9VJ4lCE1';
$lineNumber = '90008361';

$apiUrl = 'https://api.iranpayamak.com/ws/v1/sms/pattern';

// ==========================================
// JSON Response
// ==========================================

function sendResponse($status, $message)
{
    echo json_encode(array(
        'status' => $status,
        'message' => $message
    ));

    exit;
}

// ==========================================
// Validate Request
// ==========================================

if ($_SERVER['REQUEST_METHOD'] !== 'POST') {
    sendResponse('fail', 'invalid request');
}

$number = $_POST['number'] ?? '';

if (!is_string($number)) {
    sendResponse('fail', 'invalid number');
}

$number = trim($number);

if (!preg_match('/^9[0-9]{9}$/D', $number)) {
    sendResponse('fail', 'invalid number');
}

// Original database format: 9123456789
$toNum = $number;

// FarazSMS format: 09123456789
$recipient = '0' . $number;

try {

    // ======================================
    // Connect to Database
    // ======================================

    $conn = new mysqli(
        $dbHost,
        $dbUser,
        $dbPass,
        $dbName
    );

    $conn->set_charset('utf8mb4');

    // ======================================
    // Generate OTP
    // ======================================

    $activateCode = random_int(1000, 9999);

    // ======================================
    // Prepare FarazSMS Request
    // ======================================

    $payload = array(
        'code' => $patternCode,
        'attributes' => array(
            'code' => (string) $activateCode
        ),
        'recipient' => $recipient,
        'line_number' => $lineNumber,
        'number_format' => 'english'
    );

    if (!function_exists('curl_init')) {
        error_log('[Mana Login] PHP cURL is unavailable');

        sendResponse('fail', 'sms error');
    }

    $ch = curl_init($apiUrl);

    if ($ch === false) {
        error_log('[Mana Login] Cannot initialize cURL');

        sendResponse('fail', 'sms error');
    }

    curl_setopt_array($ch, array(
        CURLOPT_POST => true,
        CURLOPT_RETURNTRANSFER => true,
        CURLOPT_CONNECTTIMEOUT => 10,
        CURLOPT_TIMEOUT => 20,
        CURLOPT_SSL_VERIFYPEER => true,
        CURLOPT_SSL_VERIFYHOST => 2,

        CURLOPT_HTTPHEADER => array(
            'Api-Key: ' . $apiKey,
            'Accept: application/json',
            'Content-Type: application/json'
        ),

        CURLOPT_POSTFIELDS => json_encode($payload)
    ));

    // ======================================
    // Send SMS
    // ======================================

    $response = curl_exec($ch);

    $httpCode = curl_getinfo(
        $ch,
        CURLINFO_HTTP_CODE
    );

    $curlErrno = curl_errno($ch);
    $curlError = curl_error($ch);

    curl_close($ch);

    // ======================================
    // Validate FarazSMS Response
    // ======================================

    if ($response === false || $curlErrno !== 0) {

        error_log(
            '[Mana Login] FarazSMS connection error: ' .
            $curlErrno . ' - ' . $curlError
        );

        sendResponse('fail', 'sms error');
    }

    $result = json_decode($response, true);

    if (
        $httpCode < 200 ||
        $httpCode >= 300 ||
        !is_array($result) ||
        ($result['status'] ?? '') !== 'success'
    ) {

        error_log(
            '[Mana Login] FarazSMS request rejected. HTTP: ' .
            $httpCode
        );

        sendResponse('fail', 'sms error');
    }

    // ======================================
    // Check Existing Phone Number
    // ======================================

    $stmt = $conn->prepare(
        'SELECT id FROM Login WHERE phone = ? LIMIT 1'
    );

    $stmt->bind_param('s', $toNum);
    $stmt->execute();
    $stmt->store_result();

    $exists = $stmt->num_rows > 0;

    $stmt->close();

    // Preserve original expiration behavior
    $dateNow = date('Y-m-d H:i:s');

    // ======================================
    // Update or Insert Verification Code
    // ======================================

    if ($exists) {

        $stmt = $conn->prepare(
            'UPDATE Login
             SET code = ?, expire = ?
             WHERE phone = ?'
        );

        $stmt->bind_param(
            'iss',
            $activateCode,
            $dateNow,
            $toNum
        );

    } else {

        $stmt = $conn->prepare(
            'INSERT INTO Login (phone, code, expire)
             VALUES (?, ?, ?)'
        );

        $stmt->bind_param(
            'sis',
            $toNum,
            $activateCode,
            $dateNow
        );
    }

    $stmt->execute();
    $stmt->close();

    $conn->close();

    // ======================================
    // Preserve Original Application Response
    // ======================================

    sendResponse('success', 'add to sql');

} catch (Throwable $e) {

    error_log(
        '[Mana Login] Exception: ' .
        get_class($e) . ' | Code: ' . $e->getCode()
    );

    sendResponse('fail', 'server error');
}
