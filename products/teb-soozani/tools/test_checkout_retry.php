<?php
require_once __DIR__ . '/../system/payment_gateway.php';

$base = array('status' => 'REQUIRES_RECONCILIATION', 'providerResultCode' => '-1',
    'checkoutReady' => false, 'retryRequiresConfirmation' => true);
$cases = array(
    array($base, 'REQUIRES_RECONCILIATION', true),
    array(array_replace($base, array('status' => 'PAID')), 'REQUIRES_RECONCILIATION', false),
    array(array_replace($base, array('providerResultCode' => 'VERIFY_MISMATCH')), 'REQUIRES_RECONCILIATION', false),
    array(array_replace($base, array('checkoutReady' => true)), 'REQUIRES_RECONCILIATION', false),
    array(array_replace($base, array('retryRequiresConfirmation' => 'true')), 'REQUIRES_RECONCILIATION', false),
    array($base, 'PAID', false),
    array(null, 'REQUIRES_RECONCILIATION', false)
);
foreach ($cases as $index => $case) {
    if (manaPaymentRetryRequiresConfirmation($case[0], $case[1]) !== $case[2]) {
        fwrite(STDERR, "Retry eligibility case $index failed\n");
        exit(1);
    }
}
echo "Checkout retry eligibility tests passed\n";
