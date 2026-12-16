# Release acceptance

## Local checks

Run from `backend`.

```sh
go test ./...
go test -race ./internal/httpapi -run 'TestAIChatProviderContractAndStream|TestCheckoutRecoveryAndDuplicateWebhook'
go vet ./...
docker build -t mana-api:verify .
```

The Go tests cover SQLite migration checksums, OTP compatibility, entitlement
renewal, concurrent checkout and duplicate webhooks, media ranges and hashes,
publication, AI provider responses and SSE, admin authentication, and APK
download policy. The MySQL rehearsal tests require a disposable restored
database and the environment described in the README. A default test run skips
those tests when the database is unavailable.

The native Android debug and release builds can be checked with
`gradlew assembleDebug assembleRelease` from `android`. An unsigned release
cannot upgrade an installed release. The original signing key is required.
Use `-PmanaLocalTest` only for emulator testing against a local Go server.

The local browser rehearsal exercised session login, editing a pain, creating
and selecting a treatment, saving a draft, and publishing. The native emulator
rehearsal used synthetic content to check offline restart, interrupted media
resume, account-bound access, and expiry. Compose was rehearsed with an isolated
data volume and Caddy health routing.

The emulator also verified recovery of committed content metadata after a
simulated interruption before preference updates. Metadata belonging to a
different account was not restored. This used synthetic local state.

The supplied `android/app/release/mana-app-1.8-fix.apk` was installed on the
visible emulator. Its OTP validation and billing access reached Go through
a loopback TLS proxy. A separate rehearsal restored the December 10 backup
with the PHP migrations applied, exported the PHP catalog and imported all
tables into SQLite. With a synthetic entitled session, legacy catalog,
category and method responses, the compressed content hash and a media
range request passed. The 400 private media IDs were subsequently matched to
their original upload filenames using the December 3 and December 10 backups.
All 400 matched without conflicts. File signatures, MIME types and copied
SHA-256 hashes were verified. The 683 original public uploads were also copied.
The local rehearsal now serves these originals. Production media and installed
client acceptance still require verification against the latest backup.

On the installed 1.8 APK, image requests without bearer headers initially
returned 401. After adding token-bound legacy image URLs, the same emulator
loaded the method, category and detail screens and image requests returned
200 in the earlier rehearsal. The media source was subsequently replaced with
verified originals and the emulator image cache cleared. Automated tests cover
tampering, expiration, session revocation and subscription expiry.

The local 1.9 Android build uses `http://10.0.2.2:8080`, while the rehearsal
catalog contains production-host media URLs. The image loader now resolves
versioned media by its stable ID and uses the account's verified local file,
even when the catalog host differs. The emulator has 566 unique original
image files for 585 catalog references, all SHA-256 verified. The 1.9 debug
package starts in English because it has separate fresh app preferences.

The local server returned HTTP 200 and matching SHA-256 for all 1,083
imported images, including the 400 private assets. This verifies delivery
and byte integrity. Visual review on installed clients remains necessary.
The rehearsal also identified 401 legacy upload aliases with bytes matching
private media. These aliases now use the authenticated media route in catalog
responses. Direct public access is denied unless the alias is a public method
icon. The full migration test compares both private and legacy files against
their originals.

The separate payment gateway was also run in mock mode against the Go API.
The rehearsal verified checkout idempotency, actual signed webhook delivery
and replay, and a single recorded settlement. From the backend directory,
build both binaries and run the rehearsal with Python 3 and OpenSSL.

```sh
go build -o /tmp/mana-server ./cmd/server
(cd /path/to/payment-gateway && GOPROXY=https://proxy.golang.com.cn,direct go build -o /tmp/mana-gateway ./cmd/gateway)
python3 scripts/rehearse-gateway.py /tmp/mana-server /tmp/mana-gateway
```

This uses isolated databases and a temporary loopback TLS relay. Bank
authorization and live gateway credentials remain part of production acceptance.

## Required before production cutover

- Restore the latest production MySQL backup into a disposable instance and
  run the migration and PHP catalog comparison. Review all differences.
- Verify every production media file and the published snapshot. Run a
  restore from the actual encrypted offsite backup.
- Exercise the installed Android 1.8 and current Flutter releases through
  both legacy domains, including images, login, downloads, and payment return.
- Sign the new Android release with the original key and verify an in-place
  upgrade, offline access, interrupted downloads, account switching, expiry,
  low storage, and corrupted media on a device.
- Verify real SMS delivery, payment status, delayed and duplicate webhooks,
  gateway reconciliation, and AI responses with representative content.
- Have an operator review the admin screens and publishing workflow.
- Run the 10/25/50/100 user load checks on the target VPS and review latency,
  resource use, and error rates.
- Follow CUTOVER.md for the final write freeze, reconciliation, routing switch,
  monitoring, and rollback. Preserve the baseline and financial journal.

Production acceptance remains open until these checks pass. No production
traffic or DNS changes are made by the local tests.
