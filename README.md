# Mana Go

This branch contains the native Android app and the Go backend for Mana. The
backend uses Go, SQLite, local media files, Docker Compose, and Caddy.

## Projects

- [Android app](android/README.md)
- [Go backend and deployment](backend/README.md)
- [Production cutover and rollback](backend/CUTOVER.md)

The Android app keeps its existing package name and uses
`https://api.mana-app.ir` for production builds. Emulator builds can use
`gradlew assembleDebug -PmanaLocalTest`.

The backend runs as the `mana-api` and `caddy` Compose services. Database,
published content, release files, and media are stored in the ignored
`backend/data/` directory. Local database backups and original images used
for migration are kept in the ignored `backend/migration-source/` directory
and are not included in Git.

## Production data

Use the latest production database and media for cutover. The older local
backups and recovered image files are for rehearsal only. Keep the current
production services on their existing host while the Go backend is prepared
and verified.
