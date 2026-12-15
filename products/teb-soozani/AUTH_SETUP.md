# Backend authentication setup

## Published content snapshot

Content snapshots are private files under `system/config.php`'s `media.private_dir/content-cache` folder. This folder must be outside the configured document root. The `admin/publishContents` action marks the snapshot for rebuilding after the database publish succeeds. While the next snapshot is being prepared, the last complete snapshot remains available. Before the first snapshot exists, the existing app endpoint builds from MySQL.

Create a cPanel Cron Job to run `tools/build_content_snapshot.php` with the PHP 7.4 CLI binary and the absolute path to the deployed backend folder. First run it once manually from cPanel Cron Jobs, then use a schedule such as every five minutes. The command should follow this shape, with the actual PHP binary, account home and folder filled in from cPanel:

```text
/path/to/php /home/CPANEL_USER/public_html/products/teb-soozani/tools/build_content_snapshot.php
```

The script accepts CLI execution only, writes the completed snapshot atomically, and prints a short status line. Check its cron output and confirm `content-cache/published.json` exists in the private folder. Do not place the cache folder or snapshots under `public_html`. If the content is edited directly in phpMyAdmin, publish the content in the admin panel so a new snapshot is queued.

## Slow API requests

`index.php` writes a `[Mana Slow API]` entry to the PHP error log when `data/showAll`, `data/showMethod`, `billing/access`, or `media/serve` takes at least 1.5 seconds inside PHP. Entries contain only the route, HTTP status, elapsed milliseconds, and peak memory. In cPanel, compare these entries with Resource Usage while a client syncs. Short PHP execution times with long client waits point to worker queueing, network transfer, or a host limit outside the request code.

1. Back up production files and the database. Apply `migrations/20261209_authentication.sql` to the production database once.
2. Keep `system/config.php` out of Git. Configure database access, a 64-character hexadecimal OTP HMAC key, admin username/password hash, SMS credentials, the actual Apache document root, a private media folder outside that root, and the media base URL.
3. Before enabling the new `.htaccess`, run `php tools/migrate_private_media.php` from the backend folder for a count-only dry run. Verify the counts, then run `php tools/migrate_private_media.php --apply`; it copies referenced images, verifies their hashes, registers them, and rewrites database references. Do not remove the original `upload` folder until backups and app image access are checked.
4. Set environment to `production` and SMS mode to `provider`. Test mode only accepts loopback HTTP requests when environment is `testing`.
5. Before publishing, verify private files are outside the document root and direct `/upload/...` requests return 403. The migration script changes the configured database and filesystem only with `--apply`.

If the app still reports failed images after `.htaccess` denies `/upload/`, do not make that directory public. Run the migration dry-run from the deployed backend folder and confirm the referenced-file count, then back up the database and upload files before applying it. The original upload files are kept; after a successful migration, use the app's Home retry action to fetch fresh `/media/serve/...` references from MySQL and cache the private images with the signed-in user's token.

## AI assistant

Set `$config['ai']['api_url']`, `$config['ai']['api_key']`, and `$config['ai']['model']` in the private `system/config.php`, using the HTTPS Chat Completions URL and model format shown in `system/config.example.php`. Keep the API key on the host; never add it to Git or the Flutter app. `POST /ai/chat.php` accepts a bearer-authenticated JSON body with a `message`, searches published Mana content in MySQL, and returns a normal JSON response containing `answer` and related `sources`. Source images are included only for users with an active plan, matching the protected media route. Configure and test the endpoint before enabling AI in a release build.

Mobile content and media routes require a bearer token. Premium content and images require a current row in `AppEntitlements`. The app checks token validity on startup and refreshes its local database before opening the content screens. Expired or revoked tokens return the user to OTP login.

`AppPlan` stores one full-app price, duration, and enabled flag; duration defaults to 365 days. The Mana backend is authoritative for account ownership, amount, duration, provider verification, and entitlement changes. The Android app must not submit an amount or activate an entitlement locally. Existing Bazaar and Zarinpal purchase tables are kept as history and do not grant entitlements.

The Sadad Gateway integration starts with `payment.enabled = false`. Back up the database, then apply `migrations/20261210_payment_gateway.sql`, `migrations/20261211_payment_recovery.sql`, and `migrations/20261211_payment_failure_reason.sql` in order in phpMyAdmin. Apply each migration once. The recovery migration preserves existing orders and copies their original request keys into the new lookup table. If an older order has neither a saved request nor a Gateway payment ID, retrieve its original request or payment ID from the Gateway records before resolving it.

Configure the private `system/config.php` using `system/config.example.php`. Confirm the stored `AppPlan.price` unit and set `plan_price_unit` to `IRR` or `TOMAN`. Use the separate Gateway API and browser origins shown in the example. Configure the Gateway client name as `mana` with its own API key, a different webhook secret, the Mana return origin matching the configured return URL exactly, and the HTTPS webhook URL below. The Gateway build must include `e30f713` or an equivalent release. Confirm HTTPS health and authenticated API access from cPanel before enabling checkout. A `403` from another network does not establish whether cPanel has access. Loopback HTTP is supported only in the testing environment.

- `POST /products/teb-soozani/billing/checkout` requires a bearer token and a stable `Idempotency-Key` (16–128 characters using letters, digits, dot, underscore, colon or hyphen). Send an empty body. The backend snapshots the amount in whole IRR, the duration and the exact Gateway request. The response includes `order_id`, `payment_status` and, when payable, `checkout_url`. Keep the same key when recovering the same purchase.
- `POST /products/teb-soozani/billing/payment-status` requires the same account's token and JSON containing `order_id`. It returns persisted payment status and the current account entitlement. Both endpoints can return HTTP 202 with an order ID while the Gateway is unavailable or the payment needs reconciliation. Treat HTTP 202 as a trackable order.
- `POST /products/teb-soozani/billing/gateway-webhook` requires the Gateway HMAC signature and a server-to-server status check. A verified `PAID` result updates `PaymentTransactions` and `AppEntitlements` together. `GET /products/teb-soozani/billing/return` is informational.
- Setting `payment.enabled` to false stops new orders and the release of checkout links. Keep the Gateway settings in place so the server can process webhooks and check existing Gateway payment IDs. An order awaiting review remains open until its original payment is resolved. Use its opaque order ID to correlate the server log and database.

The Flutter client now creates and persists an idempotency key before checkout, opens only the HTTPS `checkout_url` returned by Mana, and checks `payment-status` when the app returns from the browser. The profile page also offers a manual status refresh. Device time and browser return state never unlock content. Existing content APIs continue to enforce `AppEntitlements` on the server. Keep `payment.enabled` false until the migrations, private configuration, HTTPS, and Gateway credentials have been verified on the production host.

The app's Android return route uses the Production package `ir.manaapp.mana` and `https://mana-app.ir/products/teb-soozani/billing/return`. The domain's `/.well-known/assetlinks.json` currently returns 404. Before release, publish the Digital Asset Links JSON for the Production signing certificate and verify the link on a signed Production build. Debug/dev builds use a different package name and signing key.

## Incremental mobile content API

The Flutter home page requests `data/showMethod/1` through `data/showMethod/5` one at a time and stores each response and its images in app-private storage. Deploy the current `Controller/data.php` and `index.php` to enable this route. The client falls back to the authenticated `data/showAll` route when an older deployment redirects to the admin login page or does not recognize `showMethod`.

The legacy `Login` table remains for history, while its OTP values are no longer read. API tokens expire after 30 days and are revoked by `POST /auth/logout`.
