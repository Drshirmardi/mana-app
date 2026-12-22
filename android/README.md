# Android app

Open this `android` folder in Android Studio.

`app/src/main/java` contains Java recovered from the supplied APK. `app/src/main/res-apktool` and `app/src/main/assets-apktool` contain decoded resources. The reconstructed project keeps the APK package id and supports API 16 and later. Decompiled source can differ from the original source and may need manual corrections.

Build a debug APK with `gradlew assembleDebug`. The resulting file is `app/build/outputs/apk/debug/app-debug.apk`. Local copies can go in `output/`, which Git ignores.

Debug builds use a debug key and cannot update an existing release-signed installation.

## GitHub releases for mana-go

The `Release Mana Go Android` workflow builds a signed APK when Android files
or the workflow change on `mana-go`. It publishes the APK in GitHub Releases
with a `mana-go-android` tag and the production API origin
`https://api.mana-app.ir`.

Configure these repository Actions secrets once

- `MANA_ANDROID_KEYSTORE_BASE64` contains the base64-encoded release keystore.
- `MANA_ANDROID_STORE_PASSWORD` contains its store password.
- `MANA_ANDROID_KEY_ALIAS` contains the release key alias.
- `MANA_ANDROID_KEY_PASSWORD` contains the key password.

The workflow checks the APK certificate against the existing release
certificate. Keep the keystore and passwords outside Git. Optional repository
variables `MANA_GOOGLE_MIRROR` and `MANA_MAVEN_MIRROR` select dependency
mirrors.

Increase `versionCode` in `app/build.gradle` for every update users should
receive, and set `versionName` to the intended display version. A separate
release is created for each matching push.

The Go update endpoint serves an APK from the server's `data/releases/`
directory. To offer a GitHub release through the app, copy its APK there and
set `MANA_ANDROID_APK_FILE`, `MANA_ANDROID_VERSION_CODE` and
`MANA_ANDROID_VERSION_NAME` in the server's `.env`. Restart the API after
updating the configuration.

## Go backend integration

The native app uses `https://api.mana-app.ir`. The catalog is downloaded as a
verified gzip snapshot into the existing SQLite database. Images are stored
under their SHA-256 hashes in private app storage. Interrupted image downloads
retain their partial files and resume with HTTP Range requests. Screens use
local files, and the previous catalog remains available if a refresh fails.
Access is limited by the earlier of the token and subscription expiries.
The app compares the complete image manifest locally and requests only
missing or changed images. This keeps requests small even for large catalogs.

For emulator-only testing against a Go server on the host's port 8080, build
with `gradlew assembleDebug -PmanaLocalTest`. This creates a separate
`.localtest` application ID and uses `http://10.0.2.2:8080`. The normal
debug and release builds retain the production HTTPS origin.

For builds that need a dependency mirror, set `MANA_GOOGLE_MIRROR` and/or
`MANA_MAVEN_MIRROR` to trusted HTTPS Maven repository URLs in the build
environment. The standard repositories remain available as fallbacks.

The new build uses version 1.9, version code 10. A debug build uses the debug
signing key. An upgrade over an installed release requires the original release
signing key. Test
real login, payment return, offline restart, interrupted downloads and
expiry on a device before releasing. Configure the legacy web proxy described
in `backend/README.md` before moving installed clients to the Go service.
