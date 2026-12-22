# Mana Go

This branch contains the native Android app and the Go backend for Mana. The
backend uses Go, SQLite, local media files, Docker Compose, and Caddy.

## Projects

- [Android app](android/README.md)
- [Go backend and deployment](backend/README.md)
- [Mana Go image and server installer](deploy/README.md)
- [Production cutover and rollback](backend/CUTOVER.md)

The Android app keeps its existing package name and uses
`https://api.mana-app.ir` for production builds. Emulator builds can use
`gradlew assembleDebug -PmanaLocalTest`.

The backend runs as the `mana-api` Compose service, with optional Caddy
for server deployments. Runtime database, published content, release files,
and media live in the host data directory. The checked-in snapshot lives
in `backend/seed/` and is excluded from the Docker image. Local migration
sources remain in the ignored `backend/migration-source/` directory.

## Production data

The checked-in snapshot is the starting data for new installations.
Refresh it from the latest verified production data before cutover.
Existing installations retain their live database on image updates.
