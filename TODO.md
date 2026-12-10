# TODO

## Subscription-aware local content cache

- [ ] Keep downloaded content in local SQLite across app restarts instead of clearing and downloading everything at every launch.
- [ ] Store the server-provided subscription start/end and content version locally; request content when the cache is missing or outdated.
- [ ] Keep the server authoritative for access. The device clock may help the UI, but must not be the sole way to decide whether premium content is allowed.
- [ ] When the server confirms expiry, revocation, or logout, remove cached premium content; define how cached content behaves during a temporary network outage.
- [ ] Verify active, expired, revoked, offline, altered-device-clock, and empty-cache cases.
