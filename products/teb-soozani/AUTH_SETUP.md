# Backend authentication setup

1. Back up production files and the database. Apply `migrations/20261209_authentication.sql` to the production database once.
2. Keep `system/config.php` out of Git. Configure database access, a 64-character hexadecimal OTP HMAC key, admin username/password hash, SMS credentials, the actual Apache document root, a private media folder outside that root, and the media base URL.
3. Before enabling the new `.htaccess`, run `php tools/migrate_private_media.php` from the backend folder for a count-only dry run. Verify the counts, then run `php tools/migrate_private_media.php --apply`; it copies referenced images, verifies their hashes, registers them, and rewrites database references. Do not remove the original `upload` folder until backups and app image access are checked.
4. Set environment to `production` and SMS mode to `provider`. Test mode only accepts loopback HTTP requests when environment is `testing`.
5. Before publishing, verify private files are outside the document root and direct `/upload/...` requests return 403. The migration script changes the configured database and filesystem only with `--apply`.

Mobile content and media routes require a bearer token. Premium content and images require a current row in `AppEntitlements`. The app checks token validity on startup and refreshes its local database before opening the content screens. Expired or revoked tokens return the user to OTP login.

`AppPlan` stores one full-app price, duration, and enabled flag; duration defaults to 365 days. `billing/checkout` deliberately stays unavailable until a payment provider is selected and its server-side verification is implemented. No client-supplied payment state grants access. Existing Bazaar and Zarinpal purchase tables are kept as history but do not grant entitlements. Access starts only after a provider adapter verifies payment on the server; renewals should extend from the later of current expiry and successful verification time.

The legacy `Login` table remains for history, while its OTP values are no longer read. API tokens expire after 30 days and are revoked by `POST /auth/logout`.
