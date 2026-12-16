# Production cutover and rollback

## Before the maintenance window

1. Prepare the VPS, DNS, TLS and the narrowly scoped legacy proxy described in the README. Keep the existing website on its current host. Verify both legacy domains, including upload and payment-return paths.
2. Configure SMS, admin, AI, gateway and APK release settings in the private environment file. Copy the PHP OTP hash key unchanged to `MANA_OTP_HMAC_KEY` to preserve outstanding challenges. Confirm price units against the live plan. Prefer HTTPS to the gateway. The existing firewall-restricted IP-only HTTP gateway requires explicit `MANA_GATEWAY_ALLOW_HTTP=true` and exposes credentials to the network. Restrict its firewall to the VPS egress IP and arrange TLS or a private tunnel when possible.
3. Configure and rehearse offsite backups. The example systemd units under `scripts/systemd` assume `/opt/mana/backend`. Adjust the paths, put `MANA_BACKUP_RECIPIENT` and `MANA_BACKUP_DEST` in `/etc/mana/backup.env` with mode 0600, install the units and enable `mana-backup.timer`. Check the first service run and restore an encrypted archive on a separate machine. Keep the GPG private key off the VPS.
4. Test old Android and Flutter against the proxy, new Android against the API, real SMS and a controlled payment including browser return, delayed webhook, status retry and duplicate notification. Verify the signed APK upgrade on a device. Check the admin workflows and AI streaming against the PHP reference. Keep production credentials and private data outside Git.

## Cutover

1. Stop PHP writes, including admin changes and new checkouts. Arrange gateway webhook retry or durable capture during the window. Record open orders and reconcile their gateway status. Take a final MySQL backup and copy all media and the published snapshot.
2. Run migration preflight and import into a fresh staging data directory as described in the README. Review all row counts and checksums, entitlement end dates, open orders and media hashes. Preserve a consistent SQLite backup of this exact baseline outside the live data directory.
3. Start Go and Caddy with writes still restricted. Check `/health/ready`, login with an existing token, catalog and image hashes, old app paths and payment status. Switch only the legacy paths and API DNS as planned. Enable writes after acceptance checks pass. Keep admin edits frozen until rollback is no longer needed or record all content changes separately.
4. Monitor errors, payment reconciliation and backups. Record the cutover time and retain the baseline and final MySQL backup securely.

## Rollback

1. Stop Go writes and capture incoming gateway notifications for later replay. Make a consistent SQLite backup with `/app/mana-server backup` in the API container. Retain the live database and media unchanged.
2. Compare the cutover baseline with the new backup using `/app/mana-server financial-diff <baseline.sqlite> <current.sqlite> <new-journal.jsonl>`. The files must be accessible in the command environment. The command refuses to overwrite a journal. The journal includes before/after rows for sessions, OTP limits, plan, entitlements, transactions, orders, idempotency requests and webhook events. It contains sensitive data. Encrypt it before transfer.
3. Review the journal against the current MySQL schema and gateway records. Binary values are represented as objects containing a `$base64` field. Decode these values before binding them as binary SQL parameters. Apply reviewed changes in a MySQL transaction using primary keys, checking each before value and unique provider transaction ID. Preserve order references, idempotency keys and entitlement end dates. Reconcile pending payments with the gateway before replaying captured webhooks. Never grant a second entitlement for an already recorded payment. Resolve every conflict before reopening writes.
4. Verify row counts and financial totals, valid sessions and an end-to-end status lookup. Restore the legacy proxy routing to PHP only after reconciliation. Keep Go data and the encrypted journal for audit. Transfer any content or media edits made after cutover separately before reopening admin editing.

This procedure requires operator review and access to the live gateway and databases. The journal is an export for reconciliation and does not apply changes automatically.
