<?php

class BillingController
{
    public function access()
    {
        require_once __DIR__ . '/../system/auth.php';
        $phone = authRequireApiToken();
        $connection = authDatabase();
        $expiresAt = authPlanStatus($connection, $phone);
        $plan = $connection->query('SELECT price, durationDays, enabled FROM AppPlan WHERE id = 1')->fetch_assoc();
        $connection->close();
        customEcho(array(
            'status' => 'success',
            'active' => $expiresAt !== null,
            'expires_at' => $expiresAt,
            'plan' => array(
                'price' => $plan ? $plan['price'] : '0',
                'duration_days' => $plan ? (int) $plan['durationDays'] : 365,
                'enabled' => $plan ? (bool) $plan['enabled'] : false,
                'checkout_enabled' => false
            )
        ));
    }

    public function checkout()
    {
        http_response_code(503);
        customEcho(array('status' => 'fail', 'message' => 'payment provider is not configured'));
    }
}
