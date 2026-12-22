# Mana Go backend

This service runs the Mana API, stores SQLite in `data/database/mana.sqlite`, published content artifacts in `data/content`, and private media under `data/media`. Caddy terminates TLS for `api.mana-app.ir`. The existing website remains on its current host.

Legacy catalog responses include signed, image-specific URLs for clients
that omit the bearer header on image requests. These URLs follow the session
expiry and are checked against the current session and entitlement on each
request. Treat their query strings as sensitive and omit them from access logs.
The new media API continues to require bearer authentication.

## Source layout

The API router and health endpoints live in `internal/api`. Endpoint handlers are grouped by feature under its subdirectories: `auth`, `billing`, `content`, `admin`, `ai`, and `updates`. `adminauth` shares admin-session validation with media handling, while `shared` contains response and data helpers used by multiple features. The router wires these handlers together without defining their behavior.

## Run locally

For a server installation using the published image, see
[Mana Go deployment](../deploy/README.md).

```sh
cp .env.example .env
sudo install -d -o 10001 -g 10001 -m 0750 data
if [ ! -e data/database/mana.sqlite ]; then
  sudo cp -a seed/database seed/media data/
  sudo chown -R 10001:10001 data
fi
docker compose up -d --build
```

On Linux, the API and migration containers run as UID/GID `10001`. Prepare the bind-mounted data directory with this ownership before starting or importing. For an existing restored directory, ensure its contents are writable by that UID as well. Configure `.env` before starting the service.

Configure provider SMS, OTP HMAC, and admin credentials before starting the production API. Startup rejects incomplete production SMS/auth/admin settings and an invalid public API origin; if payments are enabled, it also validates the gateway secrets and URLs. Keep `.env`, the migration source directory, and `data/` out of Git.

## External database and media

`seed/` contains the SQLite snapshot and its media. It includes real user, session, subscription, and payment records. Keep the repository private and review access before pushing this snapshot.

The image excludes `seed/`. The server requires `data/database/mana.sqlite`
and reads media from `data/media/`. Compose mounts the host data directory
into the container. Published media URLs are updated to
`MANA_PUBLIC_API_URL` at startup. The server never copies a snapshot over
the live database.

To export a new snapshot, run `python scripts/export-seed.py --output <new-directory>` from `backend/`. Review the new directory before replacing `seed/`. Runtime changes do not automatically update the bundled snapshot.

Go dependencies are fetched through `GOPROXY` during the image build. The default is `https://proxy.golang.com.cn,direct`; set `GOPROXY` in `.env` to another Go module mirror or `https://proxy.golang.org,direct` if the mirror is unavailable.

The Go admin panel at `/admin` uses the existing PHP admin username and `password_hash()` bcrypt digest from `MANA_ADMIN_USERNAME` and `MANA_ADMIN_PASSWORD_HASH`; PHP `$2y$` digests are accepted. Set `MANA_ADMIN_SESSION_KEY` to 32 random bytes encoded as hex (for example `openssl rand -hex 32`). Keep these values private. API endpoints also accept Basic authentication for scripts.

The **Users** tab lists known phone numbers from existing account, subscription, and payment records, including available legacy login and Zarinpal purchase records. A legacy login-code request alone does not confirm a number. The tab supports search, subscription-status filters, pagination, recent orders and transactions, and manual subscription extension or expiration. Manual changes require a reason and are recorded separately from payment records. Dates shown in the panel are UTC. The panel uses the current deployment's media routes for image previews, including references stored with the old domain.

## Migration from the PHP/MySQL service

1. On the existing production host, build the current published content snapshot using that installation's normal publishing process. Copy the snapshot, private media files, and complete legacy upload directory into a protected migration directory. Preserve filenames and permissions. Do not use the older rehearsal backups for cutover.
2. Set `MANA_MYSQL_DSN` to a read-only MySQL account with access to the application schema. Set `MANA_MIGRATION_SOURCE` to the migration directory on the Docker host, `MANA_MEDIA_SOURCE_DIR=/migration`, and `MANA_LEGACY_UPLOAD_DIR=/migration/upload` in `.env`.
3. Before writing to SQLite, run `docker compose --profile migration run --rm mana-migrate --check`. It verifies the required auth/payment/content tables, legacy `Users` and `Treatment` tables, the published snapshot, every registered media file, all files in the legacy upload directory, and each upload referenced by published content without modifying the destination. Stop API writes during the final copy, start from an empty `data/` directory, then run `docker compose --profile migration run --rm mana-migrate`. The migration imports every source table and index, compares source/copied/destination row counts and order-independent row-value SHA-256 checksums, copies and hashes registered media and legacy uploads, assigns stable media IDs to the legacy uploads, rewrites old media URLs to `api.mana-app.ir`, and imports the published content snapshot. Decimal values remain exact text in SQLite. It fails on missing/unsupported media, row-count or value-checksum mismatches, or missing/invalid snapshot files.
4. Review the printed row counts and SHA-256 checksums and verify database totals, content version, image counts, subscription dates, and payment reconciliation before starting the API.
5. Start `docker compose up -d mana-api caddy`, confirm `/health/ready` returns 200 (SQLite and a published compressed content snapshot are both required), verify Android and Flutter against the old and new hosts, then restore writes after cutover checks pass.

`mana-migrate` refuses to overwrite an existing SQLite file unless invoked with `--replace`. Use that flag only for an intentional, backed-up migration rerun. The importer does not connect to production unless its DSN is explicitly configured; it does not delete or update anything in MySQL.

### Rehearse database and content parity

The optional `TestMySQLTableMigrationRehearsal` imports every table into a temporary SQLite database and compares row counts and checksums. Set `MANA_REHEARSAL_MYSQL_DSN` to a disposable MySQL database restored from a backup and run `go test ./cmd/migrate -run TestMySQLTableMigrationRehearsal -count=1`. Apply the PHP migrations in order to the disposable database first. The test only reads MySQL.

For a full comparison of the published catalog, export a read-only JSON catalog from the legacy installation and set `MANA_REHEARSAL_PHP_SNAPSHOT` to that private file when running the Go test. The comparison normalizes media URLs and checks the full catalog tree, including nested image lists. Production migration uses the published snapshot envelope from the existing installation.

The full migration rehearsal `TestMySQLFullMigrationRehearsal` also requires
`MANA_REHEARSAL_UPLOAD_DIR` and `MANA_REHEARSAL_PRIVATE_MEDIA_DIR` pointing to
the original public and private image directories. It imports the raw PHP
catalog and verifies every private image against its original bytes.

## Existing app domains

Set `MANA_PUBLIC_API_URL=https://api.mana-app.ir` in `.env`. New app releases should use that base URL. During compatibility, configure the existing `www.mana-app.ir` and `mana-app.ir` web server to proxy the legacy API paths below to the same paths on the Go host. Do not proxy website routes globally.

```apache
# Enable mod_proxy, mod_proxy_http, and SSL on the existing web host.
ProxyPreserveHost Off
ProxyPassMatch ^/(products/teb-soozani/(?:admin-panel/[^/]+|payamak/(?:login|validation)\.php|auth/logout|billing/.*|data/(?:showAll|getConf|showMethod/[^/]+)|category/showAll|pain/showPainsOfCategory|media/serve/[a-f0-9]{32}|upload/[^/]+|forceUpdateAndroid\.php|forceUpdateIos\.php|download\.php|ai/chat\.php))$ https://api.mana-app.ir/$1
ProxyPassReverse /products/teb-soozani/ https://api.mana-app.ir/products/teb-soozani/
```

The rule keeps existing installed API clients working while moving their JSON responses, images, payment callbacks, and downloads to Go. Keep website pages and unrelated assets on their current host. Remove this compatibility proxy only after the installed-client support window has ended.

Caddy forwards the client IP for OTP and admin rate limits. If the old web host proxies legacy requests through Caddy, add only that host's fixed egress IP to Caddy's `trusted_proxies` configuration so its forwarded client IP is accepted; do not trust arbitrary forwarded headers or all public IP ranges.

Copy the approved, release-signed Android APK into `data/releases/` and set
`MANA_ANDROID_APK_FILE`, `MANA_ANDROID_VERSION_CODE` and
`MANA_ANDROID_VERSION_NAME` in `.env`. The example points to version 1.9,
code 10. The update endpoint will not announce a release until the file is present.

## API and content publishing

Legacy routes remain available under `/products/teb-soozani/`; new clients can use `/v1/access`, `/v1/content/manifest`, `/v1/content/download`, and `/v1/media/{id}`. `/v1/access` includes both `content_version` and `manifest_version`, so a complete local bundle can skip the manifest request when nothing changed. The manifest accepts `known`, a base64url-encoded JSON map of local image IDs to SHA-256 hashes, and returns changed images plus removed IDs. It includes a hash and byte size for the compressed text plus a versioned download URL. The download accepts `?version=<text-version>` and returns HTTP 409 if that snapshot has changed since the manifest was read. Publishing writes `data/content/content.json.gz` and `data/content/manifest.json` via temporary files and atomic replacement; SQLite remains the API source of truth and startup regenerates the files after restore.

The panel provides table CRUD for the existing content tables, grouped navigation for the five methods, parent filters for categories and related pains, the legacy `Treatment` image-library workflow, subscription plan settings, image uploads, and publication status/error history. It loads up to 500 content records and 2,000 media entries, covering the current catalog and migrated image library without adding search infrastructure. Simple lists of images or signs can be edited one value per line. Treatment arrays and the shortcut/diverjent point selectors use the existing `Treatment` library, show up to three preview images, and save the same JSON shape as the PHP panel. Other nested treatment structures remain validated JSON. Legacy admin-panel URLs open the Go panel so old bookmarks remain useful. Editing a publishable content record marks it as an unpublished draft. Publishing marks the content rows published, rebuilds the full content snapshot from SQLite, verifies media references, writes its version and gzip body, and records the result. The reusable `Treatment` library stays outside app-content publication, as it does not have the legacy `isPublish` field.

The current publishing and media endpoints are:

- `POST /v1/admin/content/publish` with `{"content":{"methods":[...]}}`
- `GET /v1/admin/content/publish-status`
- `POST /v1/admin/media` as multipart field `file`
- `PUT /v1/admin/plan` with `price`, `duration_days`, and `enabled`

Each requires the Go admin session or configured Basic credentials. The Go panel now uses the Mana Persian font and brand palette and includes the primary method groups and treatment-image library. Editing a `DiverjentPains` or `ShortcutPains` item also opens its linked parent record in the same form; the parent is saved through the existing record API and still requires publication before apps receive the change. Review the remaining PHP screen details against representative operator workflows before retiring the PHP admin panel.

## Backups

`/app/mana-server backup` creates a consistent SQLite snapshot under `data/backups/`. `scripts/backup.sh` bundles that snapshot with `data/content`, `data/media`, `data/releases`, `.env`, `compose.yml`, and `Caddyfile`, encrypts the archive to a GPG recipient, and transfers it over rsync/SSH. Run it daily from the host scheduler with `MANA_BACKUP_RECIPIENT` and `MANA_BACKUP_DEST` set. Keep the encryption private key outside the VPS, and rehearse a restore into a separate data directory before cutover and on a regular schedule.

To stage a restore, fetch an encrypted archive to a trusted machine with the GPG private key and run `scripts/restore.sh <archive.gpg> <empty-directory>`. The script rejects non-empty destinations and unexpected archive paths. Review the staged `.env` and data, then start Compose from that directory only after verification.

## Implemented compatibility and remaining product work

The service includes OTP login/logout, entitlement lookup, versioned content delivery, private media, Android update/download compatibility, payment checkout/status/webhook settlement, and an HTTPS-only AI chat proxy. AI retrieval reads the published shapes for all five methods, ranks each planned query independently, applies entitlement redaction, returns requested image galleries and ambiguity status, and preserves the legacy SSE `ready`/`delta`/`sources`/`done` flow. The management API publishes content and media, edits the subscription plan, and exposes CRUD for every publishable content table.

Before final production cutover, review the Go panel against the PHP screens, compare AI source/answer behavior against PHP with representative production content, implement the separate Flutter ObjectBox-based resumable download/sync phase, and run the complete old-client, payment recovery, restore, and load acceptance checks in the plan.
# Recovering original images from backups

If the private media directory is unavailable, restore the pre-media-migration
and post-migration MySQL backups into separate disposable schemas on the same
server. Keep the original legacy upload directory. The recovery
tool matches unchanged row content and refuses ambiguous or missing files.
Configure a read-only MySQL client connection in a protected option file.

```sh
python3 scripts/recover-legacy-media.py --mysql-config /secure/mysql.cnf \
  --old-schema mana_old --new-schema mana_new --uploads /path/to/upload
```

After validation, add `--output /secure/new-private-media` to create a new
directory containing the verified original files. Use this directory as
`MANA_MEDIA_SOURCE_DIR` for the migration. Keep the original backups and
uploads until production verification is complete.

The local `migration-source/` directory is ignored by Git. It holds the older
rehearsal backups and original image files for local migration checks. Replace
these with files from the latest production snapshot before cutover.
