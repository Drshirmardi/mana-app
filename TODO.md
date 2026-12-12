# TODO

## Subscription-aware local content cache

- [x] Fetch the server-confirmed subscription start/end and server time at login/payment return, then cache them locally for UI access checks. The server remains authoritative for protected requests.
- [x] Keep downloaded content in local SQLite across app restarts; leave it untouched when the server's content date is unchanged.
- [ ] Add a lightweight server content-version check so the app does not need to download the full payload just to compare its date. The app currently stores `date_publish` locally and skips rewriting SQLite when it matches.
- [ ] Keep the server authoritative for access. The device clock may help the UI, but must not be the sole way to decide whether premium content is allowed.
- [x] When the server confirms an inactive entitlement or invalid session, clear the local content cache; preserve it on temporary network failures.
- [ ] Verify active, expired, revoked, offline, altered-device-clock, and empty-cache cases.
