<?php

// Run once from cPanel Cron Jobs. This script never creates a payment.
if (PHP_SAPI !== 'cli') {
    http_response_code(404);
    exit();
}

$configFile = __DIR__ . '/../system/config.php';
if (!is_file($configFile)) {
    echo "{\"result\":\"config_missing\"}\n";
    exit(1);
}

require $configFile;

$result = array('result' => 'configuration_error');
$payment = isset($config['payment']) && is_array($config['payment']) ? $config['payment'] : array();
$apiUrl = isset($payment['gateway_api_url']) ? $payment['gateway_api_url'] : '';
$apiKey = isset($payment['gateway_api_key']) ? $payment['gateway_api_key'] : '';
$parts = parse_url($apiUrl);

if (!function_exists('curl_init')) {
    $result['result'] = 'curl_unavailable';
} elseif (!is_array($parts) || !isset($parts['scheme'], $parts['host'], $parts['path'])
    || strtolower($parts['scheme']) !== 'https'
    || strtolower($parts['host']) !== 'gateway-api.drshirmardi.com'
    || rtrim($parts['path'], '/') !== '/pay/api/v1/payments'
    || isset($parts['user']) || isset($parts['pass']) || isset($parts['query']) || isset($parts['fragment'])) {
    $result['result'] = 'gateway_url_invalid';
} elseif (!is_string($apiKey) || !preg_match('/^[!-~]{32,256}$/D', $apiKey)
    || strpos($apiKey, 'REPLACE_WITH_') === 0) {
    $result['result'] = 'gateway_api_key_missing';
} else {
    // An all-zero ID is deliberately synthetic. This GET does not create or alter a payment.
    $url = rtrim($apiUrl, '/') . '/' . str_repeat('0', 32);
    $body = '';
    $curl = curl_init($url);
    if ($curl === false) {
        $result['result'] = 'curl_initialization_failed';
    } else {
        curl_setopt_array($curl, array(
            CURLOPT_RETURNTRANSFER => false,
            CURLOPT_FOLLOWLOCATION => false,
            CURLOPT_CONNECTTIMEOUT => 10,
            CURLOPT_TIMEOUT => 20,
            CURLOPT_SSL_VERIFYPEER => true,
            CURLOPT_SSL_VERIFYHOST => 2,
            CURLOPT_HTTPHEADER => array(
                'Authorization: Bearer ' . $apiKey,
                'Accept: application/json'
            ),
            CURLOPT_WRITEFUNCTION => function ($handle, $chunk) use (&$body) {
                if (strlen($body) + strlen($chunk) > 4096) {
                    return 0;
                }
                $body .= $chunk;
                return strlen($chunk);
            }
        ));
        if (defined('CURLOPT_PROTOCOLS')) {
            curl_setopt($curl, CURLOPT_PROTOCOLS, CURLPROTO_HTTPS);
        }

        $executed = curl_exec($curl);
        $curlError = curl_errno($curl);
        $httpStatus = (int) curl_getinfo($curl, CURLINFO_HTTP_CODE);
        curl_close($curl);

        $result['http_status'] = $httpStatus;
        if ($executed === false || $curlError !== 0) {
            $result['result'] = 'network_or_tls_error';
            $result['curl_error_code'] = $curlError;
        } elseif ($httpStatus === 404) {
            $decoded = json_decode($body, true);
            $gatewayCode = is_array($decoded) && isset($decoded['error']) && is_string($decoded['error'])
                ? $decoded['error']
                : '';
            if ($gatewayCode === 'PAYMENT_NOT_FOUND') {
                $result['result'] = 'connected';
                $result['gateway_error_code'] = $gatewayCode;
            } else {
                $result['result'] = 'unexpected_404';
            }
        } elseif ($httpStatus === 401) {
            $result['result'] = 'api_key_rejected';
        } elseif ($httpStatus === 403) {
            $result['result'] = 'source_not_allowed';
        } else {
            $result['result'] = 'unexpected_http_status';
        }
    }
}

$result['checked_at_utc'] = gmdate('Y-m-d\TH:i:s\Z');
$logDirectory = isset($config['media']['private_dir']) && is_string($config['media']['private_dir'])
    ? dirname($config['media']['private_dir'])
    : '';
$logFile = $logDirectory !== '' ? $logDirectory . '/payment-gateway-connection.log' : '';
$line = json_encode($result, JSON_UNESCAPED_SLASHES) . PHP_EOL;
$logged = $logFile !== '' && is_dir($logDirectory) && is_writable($logDirectory)
    && file_put_contents($logFile, $line, FILE_APPEND | LOCK_EX) !== false;

if ($logged) {
    @chmod($logFile, 0600);
    $result['log'] = 'written_outside_document_root';
} else {
    $result['log'] = 'not_written_check_private_directory_permissions';
}

echo json_encode($result, JSON_UNESCAPED_SLASHES) . PHP_EOL;
exit(isset($result['result']) && $result['result'] === 'connected' ? 0 : 1);
