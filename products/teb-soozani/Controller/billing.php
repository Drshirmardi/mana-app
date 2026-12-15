<?php

require_once __DIR__ . '/../system/payment_gateway.php';

class BillingController
{
    public function __construct()
    {
        mysqli_report(MYSQLI_REPORT_ERROR | MYSQLI_REPORT_STRICT);
    }

    public function access()
    {
        require_once __DIR__ . '/../system/auth.php';
        $phone = authRequireApiToken();
        try {
            $connection = authDatabase();
            $period = $this->entitlementPeriod($connection, $phone);
            $result = $connection->query('SELECT price, durationDays, enabled FROM AppPlan WHERE id = 1');
            $plan = $result ? $result->fetch_assoc() : null;
            $connection->close();
        } catch (Throwable $e) {
            error_log('[Mana Billing] Access lookup failed: ' . get_class($e));
            manaPaymentJsonResponse(503, array('status' => 'fail', 'message' => 'service unavailable'));
        }

        $unit = isset($GLOBALS['config']['payment']['plan_price_unit'])
            ? strtoupper($GLOBALS['config']['payment']['plan_price_unit'])
            : null;
        $amountRial = $plan ? manaPaymentPlanAmount($plan['price']) : null;
        $checkoutEnabled = $plan && (int) $plan['enabled'] === 1
            && (int) $plan['durationDays'] >= 1 && (int) $plan['durationDays'] <= 3650
            && $amountRial !== null && manaPaymentCheckoutEnabled();

        manaPaymentJsonResponse(200, array(
            'status' => 'success',
            'active' => $period !== null,
            'starts_at' => $period ? $period['startsAt'] : null,
            'expires_at' => $period ? $period['expiresAt'] : null,
            'server_now' => gmdate('Y-m-d H:i:s'),
            'plan' => array(
                'price' => $plan ? (string) $plan['price'] : '0',
                'price_unit' => $unit,
                'price_irr' => $amountRial,
                'currency' => 'IRR',
                'duration_days' => $plan ? (int) $plan['durationDays'] : 365,
                'enabled' => $plan ? (bool) $plan['enabled'] : false,
                'checkout_enabled' => (bool) $checkoutEnabled
            )
        ));
    }

    public function checkout()
    {
        require_once __DIR__ . '/../system/auth.php';
        if (strtoupper(isset($_SERVER['REQUEST_METHOD']) ? $_SERVER['REQUEST_METHOD'] : '') !== 'POST') {
            manaPaymentJsonResponse(405, array('status' => 'fail', 'message' => 'method not allowed'));
        }
        $phone = authRequireApiToken();
        if (!manaPaymentConfigurationReady()) {
            manaPaymentJsonResponse(503, array('status' => 'fail', 'message' => 'purchases are temporarily unavailable'));
        }

        $requestKey = isset($_SERVER['HTTP_IDEMPOTENCY_KEY']) ? trim($_SERVER['HTTP_IDEMPOTENCY_KEY']) : '';
        if (!preg_match('/^[A-Za-z0-9._:-]{16,128}$/D', $requestKey)) {
            manaPaymentJsonResponse(400, array('status' => 'fail', 'message' => 'invalid checkout request'));
        }
        $requestKeyHash = hash('sha256', $requestKey);
        // This header is sent only after the user confirms that no money was deducted.
        $retryOrderId = $_SERVER['HTTP_X_RETRY_ORDER_ID'] ?? '';
        if (!is_string($retryOrderId) || ($retryOrderId !== '' && !preg_match('/^[a-f0-9]{32}$/D', $retryOrderId))) {
            manaPaymentJsonResponse(400, array('status' => 'fail', 'message' => 'invalid retry order'));
        }
        $retryPaymentId = null;
        $retryEligible = false;
        if ($retryOrderId !== '') {
            try {
                $lookup = authDatabase();
                $stmt = $lookup->prepare('SELECT * FROM ManaPaymentOrders WHERE orderId = ? AND phone = ? LIMIT 1');
                $stmt->bind_param('ss', $retryOrderId, $phone);
                $stmt->execute();
                $candidate = $stmt->get_result()->fetch_assoc();
                $stmt->close();
                $lookup->close();
                if (!$candidate) {
                    manaPaymentJsonResponse(404, array('status' => 'fail', 'message' => 'payment not found'));
                }
                $retryPaymentId = $candidate['gatewayPaymentId'];
                if ($retryPaymentId !== null && $candidate['status'] === 'REQUIRES_RECONCILIATION') {
                    // Do not hold database locks during a network call.
                    $fresh = $this->refreshOrder($candidate);
                    $retryEligible = ($fresh['body']['retry_requires_confirmation'] ?? false) === true;
                }
            } catch (Throwable $e) {
                error_log('[Mana Billing] Retry lookup failed: ' . get_class($e));
                manaPaymentJsonResponse(503, array('status' => 'fail', 'message' => 'service unavailable'));
            }
        }
        $replacementFor = null;
        $retryRootOrderId = null;

        try {
            $connection = authDatabase();
            $connection->begin_transaction();
            $planResult = $connection->query(
                'SELECT price, durationDays, enabled FROM AppPlan WHERE id = 1 FOR UPDATE'
            );
            $plan = $planResult->fetch_assoc();

            $stmt = $connection->prepare(
                'SELECT o.* FROM ManaPaymentRequests r
                 JOIN ManaPaymentOrders o ON o.orderId = r.orderId AND o.phone = r.phone
                 WHERE r.phone = ? AND r.requestKey = ? LIMIT 1 FOR UPDATE'
            );
            $stmt->bind_param('ss', $phone, $requestKeyHash);
            $stmt->execute();
            $order = $stmt->get_result()->fetch_assoc();
            $stmt->close();

            $knownKey = (bool) $order;
            if (!$order) {
                $stmt = $connection->prepare(
                    "SELECT o.*
                     FROM ManaPaymentOrders o
                     WHERE o.phone = ? AND o.status NOT IN ('PAID', 'FAILED')
                       AND NOT EXISTS (SELECT 1 FROM ManaPaymentOrders nextOrder WHERE nextOrder.retryOfOrderId = o.orderId)
                       AND NOT EXISTS (SELECT 1 FROM ManaPaymentOrders settled
                           WHERE settled.phone = o.phone AND settled.status = 'PAID'
                             AND (settled.orderId = COALESCE(o.retryRootOrderId, o.orderId)
                               OR settled.retryRootOrderId = COALESCE(o.retryRootOrderId, o.orderId)))
                     ORDER BY o.createdAt DESC, o.orderId DESC LIMIT 1 FOR UPDATE"
                );
                $stmt->bind_param('s', $phone);
                $stmt->execute();
                $order = $stmt->get_result()->fetch_assoc();
                $stmt->close();
            }

            if (!$knownKey && $retryOrderId !== '') {
                $stmt = $connection->prepare('SELECT * FROM ManaPaymentOrders WHERE orderId = ? AND phone = ? LIMIT 1 FOR UPDATE');
                $stmt->bind_param('ss', $retryOrderId, $phone);
                $stmt->execute();
                $previous = $stmt->get_result()->fetch_assoc();
                $stmt->close();
                if (!$previous) {
                    $connection->rollback();
                    $connection->close();
                    manaPaymentJsonResponse(404, array('status' => 'fail', 'message' => 'payment not found'));
                }
                $stmt = $connection->prepare('SELECT * FROM ManaPaymentOrders WHERE retryOfOrderId = ? AND phone = ? LIMIT 1 FOR UPDATE');
                $stmt->bind_param('ss', $retryOrderId, $phone);
                $stmt->execute();
                $replacement = $stmt->get_result()->fetch_assoc();
                $stmt->close();

                if ($replacement) {
                    // A second device or a lost response must reuse the same replacement.
                    $order = $replacement;
                } elseif (in_array($previous['status'], array('PAID', 'FAILED'), true)) {
                    // The original has settled since the screen was displayed.
                    $order = $previous;
                } elseif ($order && $order['orderId'] === $retryOrderId && $retryEligible
                    && $previous['status'] === 'REQUIRES_RECONCILIATION'
                    && $retryPaymentId !== null && $previous['gatewayPaymentId'] === $retryPaymentId) {
                    $retryRootOrderId = $previous['retryRootOrderId'] ?: $previous['orderId'];
                    if ($this->retryGroupHasPaid($connection, $phone, $retryRootOrderId, $previous['orderId'])) {
                        // An earlier attempt paid the same subscription intent.
                        $order = $previous;
                    } else {
                        $replacementFor = $previous['orderId'];
                        $order = null;
                    }
                } else {
                    $order = $order ?: $previous;
                }
            }

            if (!$order) {
                $amount = $plan ? manaPaymentPlanAmount($plan['price']) : null;
                $durationDays = $plan ? (int) $plan['durationDays'] : 0;
                if (!manaPaymentCheckoutEnabled()) {
                    $connection->rollback();
                    $connection->close();
                    manaPaymentJsonResponse(503, array('status' => 'fail', 'message' => 'purchases are temporarily unavailable'));
                }
                if (!$plan || (int) $plan['enabled'] !== 1 || $amount === null
                    || $durationDays < 1 || $durationDays > 3650) {
                    $connection->rollback();
                    $connection->close();
                    manaPaymentJsonResponse(409, array('status' => 'fail', 'message' => 'plan is unavailable'));
                }
                $orderId = bin2hex(random_bytes(16));
                $reference = 'mana-plan-' . bin2hex(random_bytes(16));
                $status = 'CREATING';
                $currency = 'IRR';
                $createBody = json_encode(array(
                    'reference' => $reference,
                    'amount' => $amount,
                    'description' => 'اشتراک برنامهٔ مانا',
                    'returnUrl' => manaPaymentMakeReturnUrl($reference)
                ), JSON_UNESCAPED_UNICODE | JSON_UNESCAPED_SLASHES | JSON_THROW_ON_ERROR);
                $stmt = $connection->prepare(
                    "INSERT INTO ManaPaymentOrders
                        (orderId, reference, phone, planId, requestKey, amount, currency, durationDays,
                         status, gatewayCreateBody, retryOfOrderId, retryRootOrderId, createdAt, updatedAt)
                     VALUES (?, ?, ?, 1, ?, ?, ?, ?, ?, ?, ?, ?, UTC_TIMESTAMP(), UTC_TIMESTAMP())"
                );
                $amountValue = (string) $amount;
                $stmt->bind_param('ssssssissss', $orderId, $reference, $phone, $requestKeyHash, $amountValue,
                    $currency, $durationDays, $status, $createBody, $replacementFor, $retryRootOrderId);
                $stmt->execute();
                $stmt->close();
                $order = array(
                    'orderId' => $orderId, 'reference' => $reference, 'phone' => $phone, 'planId' => 1,
                    'requestKey' => $requestKeyHash, 'amount' => $amount, 'currency' => $currency,
                    'durationDays' => $durationDays, 'status' => $status, 'gatewayPaymentId' => null,
                    'gatewayStatus' => null, 'gatewayCreateBody' => $createBody,
                    'retryOfOrderId' => $replacementFor, 'retryRootOrderId' => $retryRootOrderId
                );
            }
            if (!$knownKey) {
                $stmt = $connection->prepare(
                    'INSERT INTO ManaPaymentRequests (phone, requestKey, orderId) VALUES (?, ?, ?)'
                );
                $stmt->bind_param('sss', $phone, $requestKeyHash, $order['orderId']);
                $stmt->execute();
                $stmt->close();
            }
            $connection->commit();
            $connection->close();
        } catch (Throwable $e) {
            if (isset($connection) && $connection instanceof mysqli) {
                try { $connection->rollback(); $connection->close(); } catch (Throwable $ignored) { }
            }
            error_log('[Mana Billing] Order creation failed: ' . get_class($e));
            manaPaymentJsonResponse(503, array('status' => 'fail', 'message' => 'service unavailable'));
        }

        $result = $this->refreshOrder($order);
        $body = $result['body'];
        if ($result['link'] !== null && manaPaymentCheckoutEnabled()) {
            $body['checkout_url'] = $result['link'];
        }
        manaPaymentJsonResponse($result['code'], $body);
    }

    public function paymentStatus()
    {
        require_once __DIR__ . '/../system/auth.php';
        if (strtoupper(isset($_SERVER['REQUEST_METHOD']) ? $_SERVER['REQUEST_METHOD'] : '') !== 'POST') {
            manaPaymentJsonResponse(405, array('status' => 'fail', 'message' => 'method not allowed'));
        }
        $phone = authRequireApiToken();
        $contentLength = isset($_SERVER['CONTENT_LENGTH']) ? (int) $_SERVER['CONTENT_LENGTH'] : 0;
        if ($contentLength > 2048) {
            manaPaymentJsonResponse(400, array('status' => 'fail', 'message' => 'invalid payment request'));
        }
        $rawInput = file_get_contents('php://input', false, null, 0, 2049);
        if (!is_string($rawInput) || strlen($rawInput) > 2048) {
            manaPaymentJsonResponse(400, array('status' => 'fail', 'message' => 'invalid payment request'));
        }
        $input = json_decode($rawInput, true);
        $orderId = $input['order_id'] ?? '';
        if (!is_string($orderId) || !preg_match('/^[a-f0-9]{32}$/D', $orderId)) {
            manaPaymentJsonResponse(400, array('status' => 'fail', 'message' => 'invalid payment request'));
        }

        try {
            $connection = authDatabase();
            $stmt = $connection->prepare(
                'SELECT * FROM ManaPaymentOrders WHERE orderId = ? AND phone = ? LIMIT 1'
            );
            $stmt->bind_param('ss', $orderId, $phone);
            $stmt->execute();
            $order = $stmt->get_result()->fetch_assoc();
            $stmt->close();
            $connection->close();
        } catch (Throwable $e) {
            error_log('[Mana Billing] Status lookup failed: ' . get_class($e));
            manaPaymentJsonResponse(503, array('status' => 'fail', 'message' => 'service unavailable'));
        }
        if (!$order) {
            manaPaymentJsonResponse(404, array('status' => 'fail', 'message' => 'payment not found'));
        }

        $result = $this->refreshOrder($order);

        try {
            $connection = authDatabase();
            $period = $this->entitlementPeriod($connection, $phone);
            $connection->close();
        } catch (Throwable $e) {
            error_log('[Mana Billing] Entitlement lookup failed: ' . get_class($e));
            manaPaymentJsonResponse(503, array('status' => 'fail', 'message' => 'service unavailable'));
        }
        manaPaymentJsonResponse($result['code'], $result['body'] + array(
            'active' => $period !== null,
            'starts_at' => $period ? $period['startsAt'] : null,
            'expires_at' => $period ? $period['expiresAt'] : null,
            'server_now' => gmdate('Y-m-d H:i:s'),
            'checkout_ready' => $result['link'] !== null && manaPaymentCheckoutEnabled()
        ));
    }

    public function gatewayWebhook()
    {
        if (strtoupper(isset($_SERVER['REQUEST_METHOD']) ? $_SERVER['REQUEST_METHOD'] : '') !== 'POST'
            || !manaPaymentConfigurationReady()) {
            http_response_code(503);
            exit();
        }
        $contentType = isset($_SERVER['CONTENT_TYPE']) ? strtolower(trim(explode(';', $_SERVER['CONTENT_TYPE'], 2)[0])) : '';
        if ($contentType !== 'application/json') {
            http_response_code(415);
            exit();
        }
        $rawBody = file_get_contents('php://input', false, null, 0, 16385);
        if (!is_string($rawBody) || strlen($rawBody) > 16384 || !manaPaymentVerifyWebhookSignature($rawBody)) {
            http_response_code(401);
            exit();
        }

        $event = json_decode($rawBody, true);
        if (!is_array($event) || !isset($event['id'], $event['type'], $event['client'], $event['paymentId'],
                $event['reference'], $event['amount'], $event['currency'], $event['status'])
            || $event['client'] !== 'mana'
            || !is_string($event['paymentId']) || !is_string($event['reference'])
            || !in_array($event['type'], array('payment.paid', 'payment.failed'), true)
            || !preg_match('/^[a-f0-9]{32}$/iD', (string) $event['paymentId'])
            || !preg_match('/^mana-plan-[a-f0-9]{32}$/iD', (string) $event['reference'])
            || !in_array($event['status'], array('PAID', 'FAILED'), true)
            || $event['id'] !== $event['paymentId'] . '.' . $event['status']
            || $event['currency'] !== 'IRR'
            || !is_int($event['amount'])
            || $event['amount'] <= 0
            || $event['amount'] > 9007199254740991
            || ($event['status'] === 'PAID' && $event['type'] !== 'payment.paid')
            || ($event['status'] === 'FAILED' && $event['type'] !== 'payment.failed')) {
            http_response_code(400);
            exit();
        }

        try {
            $connection = authDatabase();
            $stmt = $connection->prepare(
                'SELECT eventId FROM ManaPaymentWebhookEvents WHERE eventId = ? AND reference = ?
                 AND paymentId = ? AND eventType = ? AND processedAt IS NOT NULL'
            );
            $stmt->bind_param('ssss', $event['id'], $event['reference'], $event['paymentId'], $event['type']);
            $stmt->execute();
            $processed = $stmt->get_result()->fetch_assoc();
            $stmt->close();
            $connection->close();
        } catch (Throwable $e) {
            error_log('[Mana Billing] Webhook lookup failed: ' . get_class($e));
            http_response_code(503);
            return;
        }
        if ($processed) {
            http_response_code(200);
            return;
        }

        $gatewayResponse = manaPaymentGatewayRequest('GET', $event['paymentId']);
        $payment = $gatewayResponse ? $gatewayResponse['payment'] : null;
        if (!manaPaymentValidGatewayPayment($payment, (string) $event['reference'], (string) $event['amount'])
            || $payment['paymentId'] !== $event['paymentId'] || $payment['status'] !== $event['status']) {
            http_response_code(503);
            exit();
        }

        if (!$this->recordGatewayResult((string) $event['reference'], $payment, $event)) {
            http_response_code(503);
            exit();
        }
        http_response_code(200);
    }

    public function returnPage()
    {
        if (strtoupper(isset($_SERVER['REQUEST_METHOD']) ? $_SERVER['REQUEST_METHOD'] : '') !== 'GET') {
            http_response_code(405);
            exit();
        }
        header('Content-Type: text/html; charset=utf-8');
        header('Cache-Control: no-store');
        header('X-Content-Type-Options: nosniff');
        header('Referrer-Policy: no-referrer');
        $reference = isset($_GET['reference']) && is_string($_GET['reference'])
            && preg_match('/^mana-plan-[a-f0-9]{32}$/D', $_GET['reference'])
            ? $_GET['reference'] : '';
        $appPath = '/products/teb-soozani/billing/return';
        $query = $reference !== '' ? '?reference=' . rawurlencode($reference) : '';
        $appLink = 'https://www.mana-app.ir' . $appPath . $query;
        $fallbackLink = $appLink . ($query === '' ? '?' : '&') . 'web_fallback=1';
        $intentLink = 'intent://www.mana-app.ir' . $appPath . $query
            . '#Intent;scheme=https;package=ir.persiscode.subscribebazaar;S.browser_fallback_url='
            . rawurlencode($fallbackLink) . ';end';
        $intentJson = json_encode($intentLink, JSON_HEX_TAG | JSON_HEX_APOS | JSON_HEX_QUOT | JSON_HEX_AMP);
        $safeIntentLink = htmlspecialchars($intentLink, ENT_QUOTES, 'UTF-8');
        $safeAppLink = htmlspecialchars($appLink, ENT_QUOTES, 'UTF-8');
        echo '<!doctype html><html lang="fa" dir="rtl"><meta charset="utf-8">'
            . '<meta name="viewport" content="width=device-width,initial-scale=1">'
            . '<title>وضعیت پرداخت مانا</title><body><main><h1>بازگشت از پرداخت</h1>'
            . '<p>برای مشاهدهٔ نتیجه، وضعیت پرداخت را در برنامهٔ مانا بررسی کنید. فعال‌شدن اشتراک فقط پس از تأیید سرور انجام می‌شود.</p>'
            . '<p><a href="' . $safeIntentLink . '">بازگشت به برنامهٔ مانا</a></p>'
            . '<noscript><p><a href="' . $safeAppLink . '">ادامه در صفحهٔ مانا</a></p></noscript>'
            . '</main>'
            . (isset($_GET['web_fallback']) ? '' : '<script>window.setTimeout(function(){window.location.href=' . $intentJson . ';},250);</script>')
            . '</body></html>';
    }

    private function refreshOrder($order)
    {
        $status = $order['status'];
        $reason = $order['failureReason'] ?? null;
        $cancellationPending = false;
        $retryRequiresConfirmation = false;
        $link = null;
        $code = 200;
        if (!in_array($status, array('PAID', 'FAILED'), true)) {
            $code = 202;
            $response = null;
            if ($order['gatewayPaymentId'] !== null) {
                $response = manaPaymentGatewayRequest('GET', $order['gatewayPaymentId']);
            } elseif ($status !== 'REQUIRES_RECONCILIATION' && $order['gatewayCreateBody'] !== null
                && manaPaymentCheckoutEnabled()) {
                $response = manaPaymentGatewayRequest('POST', null, $order['gatewayCreateBody']);
            }
            $payment = $response['payment'] ?? null;
            $httpStatus = $response['http_status'] ?? 0;
            if ($httpStatus === 409 || ($payment !== null &&
                (!manaPaymentValidGatewayPayment($payment, $order['reference'], $order['amount'])
                 || ($order['gatewayPaymentId'] !== null && $order['gatewayPaymentId'] !== $payment['paymentId'])))) {
                if ($this->markOrderForReview($order['orderId'])) {
                    $status = 'REQUIRES_RECONCILIATION';
                }
            } elseif ($payment !== null) {
                $saved = $this->recordGatewayResult($order['reference'], $payment, null);
                if ($saved !== false) {
                    $status = $saved;
                    if ($status !== 'REQUIRES_RECONCILIATION') {
                        $code = 200;
                    }
                    if ($status === 'FAILED' && $payment['status'] === 'FAILED') {
                        $reason = $this->failureReason($payment);
                    }
                    $cancellationPending = in_array($status, array('PENDING', 'REQUIRES_RECONCILIATION'), true)
                        && ($payment['cancellationPending'] ?? false) === true;
                    $retryRequiresConfirmation = manaPaymentRetryRequiresConfirmation($payment, $status);
                    $canContinue = $payment['checkoutReady'] ?? in_array($payment['status'], array('PENDING', 'REDIRECT_READY'), true);
                    if (in_array($status, array('PENDING', 'REQUIRES_RECONCILIATION'), true)
                        && !$cancellationPending && $canContinue === true) {
                        if (manaPaymentValidCheckoutUrl($payment['checkoutUrl'] ?? null)) {
                            $link = $payment['checkoutUrl'];
                        } else {
                            $code = 202;
                        }
                    }
                }
            } elseif ($order['gatewayPaymentId'] === null && $order['gatewayCreateBody'] === null) {
                // Older orders need an operator to recover the original request or Gateway ID.
                if ($this->markOrderForReview($order['orderId'])) {
                    $status = 'REQUIRES_RECONCILIATION';
                }
            }
        }
        // A paid attempt in the same intent must not lead to another checkout.
        $intentFulfilled = false;
        $duplicateReview = false;
        try {
            $connection = authDatabase();
            if ($status !== 'PAID') {
                $root = ($order['retryRootOrderId'] ?? null) ?: $order['orderId'];
                $intentFulfilled = $this->retryGroupHasPaid($connection, $order['phone'], $root, $order['orderId'], false);
                if ($intentFulfilled) {
                    $link = null;
                    $retryRequiresConfirmation = false;
                }
            } else {
                $stmt = $connection->prepare('SELECT duplicateReviewAt FROM ManaPaymentOrders WHERE orderId = ? LIMIT 1');
                $stmt->bind_param('s', $order['orderId']);
                $stmt->execute();
                $current = $stmt->get_result()->fetch_assoc();
                $stmt->close();
                $duplicateReview = !empty($current['duplicateReviewAt']);
            }
            $connection->close();
        } catch (Throwable $e) {
            $link = null;
            $retryRequiresConfirmation = false; // Fail closed on lookup failure.
            error_log('[Mana Billing] Retry intent lookup failed: ' . get_class($e));
        }
        return array('code' => $code, 'link' => $link, 'body' => array(
            'status' => 'success', 'order_id' => $order['orderId'], 'payment_status' => $status,
            'failure_reason' => $status === 'FAILED' ? $reason : null,
            'cancellation_pending' => $cancellationPending,
            'retry_requires_confirmation' => $retryRequiresConfirmation,
            'checkout_intent_fulfilled' => $intentFulfilled,
            'duplicate_payment_review' => $duplicateReview
        ));
    }

    private function retryGroupHasPaid($connection, $phone, $rootOrderId, $excludeOrderId, $lock = true)
    {
        $stmt = $connection->prepare(
            "SELECT orderId FROM ManaPaymentOrders
             WHERE phone = ? AND status = 'PAID' AND orderId <> ?
               AND (orderId = ? OR retryRootOrderId = ?)
             LIMIT 1" . ($lock ? ' FOR UPDATE' : '')
        );
        $stmt->bind_param('ssss', $phone, $excludeOrderId, $rootOrderId, $rootOrderId);
        $stmt->execute();
        $row = $stmt->get_result()->fetch_assoc();
        $stmt->close();
        return (bool) $row;
    }

    private function failureReason($payment)
    {
        $reason = $payment['failureReason'] ?? null;
        return in_array($reason, array('USER_CANCELLED', 'PAYMENT_EXPIRED'), true) ? $reason : null;
    }

    private function entitlementPeriod($connection, $phone)
    {
        $stmt = $connection->prepare(
            'SELECT startsAt, expiresAt FROM AppEntitlements
             WHERE phone = ? AND startsAt <= UTC_TIMESTAMP() AND expiresAt > UTC_TIMESTAMP() LIMIT 1'
        );
        $stmt->bind_param('s', $phone);
        $stmt->execute();
        $period = $stmt->get_result()->fetch_assoc();
        $stmt->close();
        return $period ?: null;
    }

    private function markOrderForReview($orderId)
    {
        try {
            $connection = authDatabase();
            $stmt = $connection->prepare(
                "UPDATE ManaPaymentOrders SET status = 'REQUIRES_RECONCILIATION', updatedAt = UTC_TIMESTAMP()
                 WHERE orderId = ? AND status NOT IN ('PAID', 'FAILED', 'REQUIRES_RECONCILIATION')"
            );
            $stmt->bind_param('s', $orderId);
            $stmt->execute();
            $changed = $stmt->affected_rows === 1;
            $stmt->close();
            $connection->close();
            if ($changed) {
                error_log('[Mana Billing] Order requires review: ' . $orderId);
            }
            return $changed;
        } catch (Throwable $e) {
            error_log('[Mana Billing] Gateway order update failed: ' . get_class($e));
            return false;
        }
    }

    private function recordGatewayResult($reference, $payment, $event)
    {
        if (!manaPaymentValidGatewayPayment($payment, $reference, isset($payment['amount']) ? $payment['amount'] : 0)) {
            return false;
        }
        try {
            $connection = authDatabase();
            $connection->begin_transaction();
            // Checkout and settlement take the plan lock before touching any order.
            $connection->query('SELECT id FROM AppPlan WHERE id = 1 FOR UPDATE')->fetch_assoc();
            if ($event !== null) {
                $eventId = (string) $event['id'];
                $eventPaymentId = (string) $event['paymentId'];
                $eventType = (string) $event['type'];
                $eventReference = (string) $event['reference'];
                $stmt = $connection->prepare(
                    'INSERT INTO ManaPaymentWebhookEvents
                        (eventId, paymentId, reference, eventType, receivedAt)
                     VALUES (?, ?, ?, ?, UTC_TIMESTAMP())
                     ON DUPLICATE KEY UPDATE eventId = eventId'
                );
                $stmt->bind_param('ssss', $eventId, $eventPaymentId, $eventReference, $eventType);
                $stmt->execute();
                $insertedEvent = $stmt->affected_rows === 1;
                $stmt->close();
                if (!$insertedEvent) {
                    $connection->commit();
                    $connection->close();
                    return $payment['status'];
                }
            }

            $stmt = $connection->prepare(
                'SELECT orderId, phone, amount, currency, durationDays, status, gatewayPaymentId, retryRootOrderId
                 FROM ManaPaymentOrders WHERE reference = ? LIMIT 1 FOR UPDATE'
            );
            $stmt->bind_param('s', $reference);
            $stmt->execute();
            $order = $stmt->get_result()->fetch_assoc();
            $stmt->close();
            if (!$order || (string) $order['amount'] !== (string) $payment['amount']
                || $order['currency'] !== $payment['currency']
                || (!empty($order['gatewayPaymentId']) && $order['gatewayPaymentId'] !== $payment['paymentId'])) {
                $connection->rollback();
                $connection->close();
                return false;
            }

            if (in_array($order['status'], array('PAID', 'FAILED'), true)) {
                if ($event !== null && $order['status'] !== $payment['status']) {
                    $connection->rollback();
                    $connection->close();
                    return false;
                }
                $this->markWebhookProcessed($connection, $event);
                $connection->commit();
                $connection->close();
                return $order['status'];
            }

            $paymentId = $payment['paymentId'];
            $gatewayStatus = $payment['status'];
            if (!in_array($gatewayStatus, array('PAID', 'FAILED'), true)) {
                $status = ($gatewayStatus === 'REQUIRES_RECONCILIATION'
                    || $order['status'] === 'REQUIRES_RECONCILIATION') ? 'REQUIRES_RECONCILIATION' : 'PENDING';
                $stmt = $connection->prepare(
                    'UPDATE ManaPaymentOrders SET gatewayPaymentId = ?, gatewayStatus = ?, status = ?,
                        updatedAt = UTC_TIMESTAMP() WHERE orderId = ?'
                );
                $stmt->bind_param('ssss', $paymentId, $gatewayStatus, $status, $order['orderId']);
                $stmt->execute();
                $stmt->close();
                $connection->commit();
                $connection->close();
                return $status;
            }
            if ($payment['status'] === 'FAILED') {
                $status = 'FAILED';
                $reason = $this->failureReason($payment);
                $stmt = $connection->prepare(
                    'UPDATE ManaPaymentOrders SET gatewayPaymentId = ?, gatewayStatus = ?, status = ?, failureReason = ?,
                        updatedAt = UTC_TIMESTAMP(), verifiedAt = UTC_TIMESTAMP() WHERE orderId = ?'
                );
                $stmt->bind_param('sssss', $paymentId, $gatewayStatus, $status, $reason, $order['orderId']);
                $stmt->execute();
                $stmt->close();
                $this->markWebhookProcessed($connection, $event);
                $connection->commit();
                $connection->close();
                return $status;
            }

            $stmt = $connection->prepare(
                "SELECT providerTransactionId FROM PaymentTransactions
                 WHERE provider = 'payment_gateway' AND providerTransactionId = ? LIMIT 1 FOR UPDATE"
            );
            $stmt->bind_param('s', $paymentId);
            $stmt->execute();
            $duplicate = $stmt->get_result()->fetch_assoc();
            $stmt->close();
            if ($duplicate) {
                $connection->rollback();
                $connection->close();
                return false;
            }

            // All attempts in a retry chain represent one subscription intent.
            // If a second bank payment is confirmed, preserve it for refund/review
            // without granting the same subscription twice.
            $phone = $order['phone'];
            $root = $order['retryRootOrderId'] ?: $order['orderId'];
            $duplicatePaid = $this->retryGroupHasPaid($connection, $phone, $root, $order['orderId']);
            if (!$duplicatePaid) {
                $nowResult = $connection->query('SELECT UTC_TIMESTAMP() AS nowUtc')->fetch_assoc();
                $now = new DateTimeImmutable($nowResult['nowUtc'], new DateTimeZone('UTC'));
                $stmt = $connection->prepare(
                    'SELECT startsAt, expiresAt FROM AppEntitlements WHERE phone = ? LIMIT 1 FOR UPDATE'
                );
                $phone = $order['phone'];
                $stmt->bind_param('s', $phone);
                $stmt->execute();
                $entitlement = $stmt->get_result()->fetch_assoc();
                $stmt->close();

                if ($entitlement && new DateTimeImmutable($entitlement['expiresAt'], new DateTimeZone('UTC')) > $now) {
                    $startsAt = $entitlement['startsAt'];
                    $base = new DateTimeImmutable($entitlement['expiresAt'], new DateTimeZone('UTC'));
                    if ($base < $now) $base = $now;
                } else {
                    $startsAt = $now->format('Y-m-d H:i:s');
                    $base = $now;
                }
                $expiresAt = $base->add(new DateInterval('P' . (int) $order['durationDays'] . 'D'))
                    ->format('Y-m-d H:i:s');
                $updatedAt = $now->format('Y-m-d H:i:s');
                if ($entitlement) {
                    $stmt = $connection->prepare(
                        'UPDATE AppEntitlements SET startsAt = ?, expiresAt = ?, updatedAt = ? WHERE phone = ?'
                    );
                    $stmt->bind_param('ssss', $startsAt, $expiresAt, $updatedAt, $phone);
                } else {
                    $stmt = $connection->prepare(
                        'INSERT INTO AppEntitlements (phone, startsAt, expiresAt, updatedAt) VALUES (?, ?, ?, ?)'
                    );
                    $stmt->bind_param('ssss', $phone, $startsAt, $expiresAt, $updatedAt);
                }
                $stmt->execute();
                $stmt->close();

            }

            $amount = (string) $order['amount'];
            $status = 'PAID';
            $stmt = $connection->prepare(
                "INSERT INTO PaymentTransactions
                    (provider, providerTransactionId, phone, amount, status, createdAt, verifiedAt)
                 VALUES ('payment_gateway', ?, ?, ?, ?, UTC_TIMESTAMP(), UTC_TIMESTAMP())"
            );
            $stmt->bind_param('ssss', $paymentId, $phone, $amount, $status);
            $stmt->execute();
            $stmt->close();

            $stmt = $connection->prepare(
                "UPDATE ManaPaymentOrders SET gatewayPaymentId = ?, gatewayStatus = ?, status = 'PAID',
                    updatedAt = UTC_TIMESTAMP(), verifiedAt = UTC_TIMESTAMP(),
                    duplicateReviewAt = CASE WHEN ? = 1 THEN UTC_TIMESTAMP() ELSE NULL END WHERE orderId = ?"
            );
            $duplicateFlag = $duplicatePaid ? 1 : 0;
            $stmt->bind_param('ssis', $paymentId, $gatewayStatus, $duplicateFlag, $order['orderId']);
            $stmt->execute();
            $stmt->close();
            $this->markWebhookProcessed($connection, $event);
            $connection->commit();
            $connection->close();
            if ($duplicatePaid) {
                error_log('[Mana Billing] Duplicate paid retry requires refund review: ' . $order['orderId']);
            }
            return 'PAID';
        } catch (Throwable $e) {
            if (isset($connection) && $connection instanceof mysqli) {
                try { $connection->rollback(); $connection->close(); } catch (Throwable $ignored) { }
            }
            error_log('[Mana Billing] Payment settlement failed: ' . get_class($e));
            return false;
        }
    }

    private function markWebhookProcessed($connection, $event)
    {
        if ($event === null) return;
        $eventId = (string) $event['id'];
        $stmt = $connection->prepare(
            'UPDATE ManaPaymentWebhookEvents SET processedAt = UTC_TIMESTAMP() WHERE eventId = ?'
        );
        $stmt->bind_param('s', $eventId);
        $stmt->execute();
        $stmt->close();
    }
}
