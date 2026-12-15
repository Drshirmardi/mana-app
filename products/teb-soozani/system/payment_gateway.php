<?php

function manaPaymentConfigurationReady()
{
    global $config;
    $payment = isset($config['payment']) ? $config['payment'] : array();
    $apiKey = isset($payment['gateway_api_key']) ? $payment['gateway_api_key'] : '';
    $webhookSecret = isset($payment['webhook_secret']) ? $payment['webhook_secret'] : '';
    $apiUrl = isset($payment['gateway_api_url']) ? $payment['gateway_api_url'] : '';
    $checkoutOrigin = isset($payment['gateway_checkout_origin']) ? $payment['gateway_checkout_origin'] : '';
    $returnUrl = isset($payment['return_url']) ? $payment['return_url'] : '';

    if (!function_exists('curl_init')
        || !preg_match('/^[!-~]{32,256}$/D', $apiKey)
        || !preg_match('/^[!-~]{32,256}$/D', $webhookSecret)
        || $apiKey === $webhookSecret
        || strpos($apiKey, 'REPLACE_WITH_') === 0 || strpos($webhookSecret, 'REPLACE_WITH_') === 0
        || !manaPaymentValidGatewayApiUrl($apiUrl)
        || !manaPaymentValidCheckoutOrigin($checkoutOrigin)
        || !manaPaymentValidReturnUrl($returnUrl)) {
        return false;
    }
    return true;
}

function manaPaymentCheckoutEnabled()
{
    global $config;
    return !empty($config['payment']['enabled']) && manaPaymentConfigurationReady();
}

function manaPaymentValidGatewayApiUrl($rawUrl)
{
    global $config;
    $parts = parse_url($rawUrl);
    if (!is_array($parts) || !isset($parts['scheme'], $parts['host'], $parts['path'])
        || isset($parts['user']) || isset($parts['pass']) || isset($parts['query']) || isset($parts['fragment'])
        || rtrim($parts['path'], '/') !== '/pay/api/v1/payments') {
        return false;
    }

    if (strtolower($parts['scheme']) === 'https') {
        return true;
    }

    $testing = isset($config['environment']) && $config['environment'] === 'testing';
    return $testing && strtolower($parts['scheme']) === 'http'
        && in_array(strtolower($parts['host']), array('localhost', '127.0.0.1', '::1'), true);
}

function manaPaymentValidCheckoutOrigin($rawUrl)
{
    global $config;
    $parts = parse_url($rawUrl);
    if (!is_array($parts) || !isset($parts['scheme'], $parts['host'])
        || isset($parts['user']) || isset($parts['pass'])
        || (isset($parts['path']) && $parts['path'] !== '' && $parts['path'] !== '/')
        || isset($parts['query']) || isset($parts['fragment'])) {
        return false;
    }
    if (strtolower($parts['scheme']) === 'https') return true;
    return isset($config['environment']) && $config['environment'] === 'testing'
        && strtolower($parts['scheme']) === 'http'
        && in_array(strtolower($parts['host']), array('localhost', '127.0.0.1', '::1'), true);
}

function manaPaymentValidReturnUrl($rawUrl)
{
    $parts = parse_url($rawUrl);
    return is_array($parts) && isset($parts['scheme'], $parts['host'], $parts['path'])
        && strtolower($parts['scheme']) === 'https'
        && !isset($parts['user']) && !isset($parts['pass'])
        && $parts['path'] === '/products/teb-soozani/billing/return'
        && !isset($parts['query']) && !isset($parts['fragment']);
}

function manaPaymentPlanAmount($rawPrice)
{
    global $config;
    $price = (string) $rawPrice;
    if (!preg_match('/^[0-9]{1,15}$/D', $price)) {
        return null;
    }

    $normalized = ltrim($price, '0');
    if ($normalized === '' || strlen($normalized) > 15) return null;
    $amount = (int) $normalized;
    $unit = isset($config['payment']['plan_price_unit'])
        ? strtoupper($config['payment']['plan_price_unit'])
        : '';
    if ($unit === 'TOMAN') {
        if ($amount > 900719925474099) {
            return null;
        }
        $amount *= 10;
    } elseif ($unit !== 'IRR') {
        return null;
    }
    return $amount > 0 && $amount <= 9007199254740991 ? $amount : null;
}

function manaPaymentMakeReturnUrl($reference)
{
    global $config;
    return $config['payment']['return_url'] . '?reference=' . rawurlencode($reference);
}

function manaPaymentGatewayRequest($method, $paymentId = null, $encoded = null)
{
    global $config;
    if (!manaPaymentConfigurationReady()) {
        return null;
    }

    $base = rtrim($config['payment']['gateway_api_url'], '/');
    $url = $base;
    if ($method === 'GET') {
        if (!is_string($paymentId) || !preg_match('/^[a-f0-9]{32}$/iD', $paymentId)) {
            return null;
        }
        $url .= '/' . rawurlencode($paymentId);
    }

    if ($method !== 'GET' && ($method !== 'POST' || !is_string($encoded))) {
        return null;
    }

    $body = '';
    $ch = curl_init($url);
    if ($ch === false) {
        return null;
    }
    $options = array(
        CURLOPT_RETURNTRANSFER => false,
        CURLOPT_FOLLOWLOCATION => false,
        CURLOPT_CONNECTTIMEOUT => 5,
        CURLOPT_TIMEOUT => 15,
        CURLOPT_SSL_VERIFYPEER => true,
        CURLOPT_SSL_VERIFYHOST => 2,
        CURLOPT_HTTPHEADER => array(
            'Authorization: Bearer ' . $config['payment']['gateway_api_key'],
            'Accept: application/json',
            'Content-Type: application/json'
        ),
        CURLOPT_WRITEFUNCTION => function ($curl, $chunk) use (&$body) {
            if (strlen($body) + strlen($chunk) > 32768) {
                return 0;
            }
            $body .= $chunk;
            return strlen($chunk);
        }
    );
    if ($method === 'POST') {
        $options[CURLOPT_POST] = true;
        $options[CURLOPT_POSTFIELDS] = $encoded;
    }
    if (defined('CURLOPT_PROTOCOLS')) {
        $options[CURLOPT_PROTOCOLS] = strtolower(parse_url($url, PHP_URL_SCHEME)) === 'https'
            ? CURLPROTO_HTTPS
            : CURLPROTO_HTTP;
    }
    if (!curl_setopt_array($ch, $options)) {
        curl_close($ch);
        return null;
    }
    $ok = curl_exec($ch);
    $httpStatus = (int) curl_getinfo($ch, CURLINFO_HTTP_CODE);
    $failed = $ok === false || curl_errno($ch) !== 0;
    curl_close($ch);

    $decoded = json_decode($body, true);
    $validStatus = $httpStatus === 200 || ($method === 'POST' && $httpStatus === 201);
    if ($failed || !$validStatus || !is_array($decoded)) {
        return array('http_status' => $httpStatus, 'payment' => null);
    }
    return array('http_status' => $httpStatus, 'payment' => $decoded);
}

function manaPaymentValidGatewayPayment($payment, $expectedReference, $expectedAmount)
{
    if (!is_array($payment) || !isset($payment['paymentId'], $payment['reference'], $payment['amount'],
        $payment['currency'], $payment['status'])) {
        return false;
    }

    if (!is_string($payment['paymentId']) || !preg_match('/^[a-f0-9]{32}$/D', $payment['paymentId'])
        || !is_string($payment['reference']) || !hash_equals($expectedReference, $payment['reference'])
        || !is_int($payment['amount']) || $payment['amount'] <= 0 || $payment['amount'] > 9007199254740991
        || (string) $payment['amount'] !== (string) $expectedAmount
        || $payment['currency'] !== 'IRR'
        || !in_array($payment['status'], array('PENDING', 'STARTING', 'REDIRECT_READY', 'REQUIRES_RECONCILIATION', 'PAID', 'FAILED'), true)) {
        return false;
    }

    return true;
}


/** A retry is an explicit customer decision, not proof that the old payment failed. */
function manaPaymentRetryRequiresConfirmation($payment, $localStatus)
{
    return is_array($payment)
        && $localStatus === 'REQUIRES_RECONCILIATION'
        && ($payment['status'] ?? null) === 'REQUIRES_RECONCILIATION'
        && ($payment['providerResultCode'] ?? null) === '-1'
        && ($payment['checkoutReady'] ?? null) === false
        && ($payment['retryRequiresConfirmation'] ?? null) === true;
}

function manaPaymentValidCheckoutUrl($url)
{
    global $config;
    if (!is_string($url)) {
        return false;
    }
    $origin = parse_url($config['payment']['gateway_checkout_origin']);
    $checkout = parse_url($url);
    $defaultPort = ($origin['scheme'] ?? '') === 'http' ? 80 : 443;
    if (!is_array($origin) || !is_array($checkout)
        || !isset($checkout['scheme'], $checkout['host'], $checkout['path'])
        || strtolower($checkout['scheme']) !== strtolower($origin['scheme'])
        || (strtolower($checkout['scheme']) !== 'https'
            && !(isset($config['environment']) && $config['environment'] === 'testing'
                && in_array(strtolower($checkout['host']), array('localhost', '127.0.0.1', '::1'), true)))
        || strtolower($checkout['host']) !== strtolower($origin['host'])
        || ($checkout['port'] ?? $defaultPort) !== ($origin['port'] ?? $defaultPort)
        || isset($checkout['user']) || isset($checkout['pass']) || isset($checkout['query']) || isset($checkout['fragment'])
        || !preg_match('#^/pay/checkout/[a-f0-9]{64}$#iD', $checkout['path'])) {
        return false;
    }
    return true;
}

function manaPaymentVerifyWebhookSignature($rawBody)
{
    global $config;
    $timestamp = isset($_SERVER['HTTP_X_PAYMENT_TIMESTAMP']) ? $_SERVER['HTTP_X_PAYMENT_TIMESTAMP'] : '';
    $signature = isset($_SERVER['HTTP_X_PAYMENT_SIGNATURE']) ? $_SERVER['HTTP_X_PAYMENT_SIGNATURE'] : '';
    if (!preg_match('/^[0-9]{10}$/D', $timestamp)
        || abs(time() - (int) $timestamp) > 300
        || !preg_match('/^sha256=([a-f0-9]{64})$/iD', $signature, $matches)) {
        return false;
    }
    $expected = hash_hmac('sha256', $timestamp . '.' . $rawBody, $config['payment']['webhook_secret']);
    return hash_equals($expected, strtolower($matches[1]));
}

function manaPaymentJsonResponse($httpStatus, $body)
{
    http_response_code($httpStatus);
    header('Content-Type: application/json; charset=utf-8');
    header('Cache-Control: no-store');
    echo json_encode($body, JSON_UNESCAPED_UNICODE | JSON_UNESCAPED_SLASHES);
    exit();
}
