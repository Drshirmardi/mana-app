# Explicit retry after an inconclusive Sadad cancellation

Requires the Gateway change in https://github.com/Drshirmardi/payment-gateway/pull/6 and migration `20261215_checkout_retry.sql` before deploying this backend.

## Client contract (Android and Flutter)

- `billing/payment-status` and `billing/checkout` return `retry_requires_confirmation: true` only when the authenticated Gateway reports a matched negative return and Verify -1. This is not a terminal bank outcome. A successful response with no such field is treated as false.
- Show a retry button, not an indefinite spinner, when the flag is true. Ask the user to confirm that no funds were deducted; if any money was deducted, they must not retry and should contact support.
- On confirmation, POST `billing/checkout` with a **new** `Idempotency-Key` and `X-Retry-Order-Id: <original order_id>`. Persist both until the request succeeds; a timeout must reuse the same pair. Do not clear the original pending ID until the server returns the order to use. The backend may return the same order, a replacement, or a terminal result. Use only its trusted checkout URL. No automatic retry.
- When `checkout_intent_fulfilled: true`, clear the local pending checkout/key and refresh `billing/access` because another attempt of that same subscription intent paid. Do not claim that the queried bank attempt itself was paid.
- When `duplicate_payment_review: true`, a second payment for the same intent was confirmed; show that the subscription is active and the additional payment requires support/refund review.
- After browser return, check once immediately and up to three more times 5 seconds apart; stop on final status, a resumable link, or explicit retry eligibility. Keep manual status checks available for genuine unknown outcomes.

## Financial invariants

The original order remains in reconciliation until the Gateway has authoritative evidence. Each replacement references its predecessor and its root intent. A unique index allows only one replacement per predecessor; the existing AppPlan lock serializes checkout and settlement. Every verified payment is recorded, but only the first paid attempt in a retry chain grants the subscription. Additional paid attempts set `duplicateReviewAt` and require operational refund review (no automatic refund is implemented). Orders without a matched negative return, without a token, with transport errors, or with a verification mismatch are not automatically released.

Operator query:

```sql
SELECT orderId, retryRootOrderId, amount, gatewayPaymentId, verifiedAt, duplicateReviewAt
FROM ManaPaymentOrders
WHERE duplicateReviewAt IS NOT NULL
ORDER BY duplicateReviewAt DESC;
```

## Acceptance before production

Run the PHP test `php products/teb-soozani/tools/test_checkout_retry.php`, lint changed PHP files, build Android, and test with a mock Gateway and an isolated MySQL database: cancellation plus -1, existing ambiguous cancellation, both devices retrying concurrently, request timeout/replay, old payment wins before replacement, old payment wins after replacement, both attempts later paid (only one entitlement), success hint, verification mismatch, disabled checkout and unrelated renewal. Test one live cancellation without entering card information after staging passes. Do not manually mark unknown payments FAILED.
