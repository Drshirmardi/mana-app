# Android release updates

The app's startup check and Settings → Check for updates use `forceUpdateAndroid.php`.
Edit `system/app_update.php` on the host to select one of these modes:

- `optional`: show a skippable update prompt when a newer APK is available.
- `required`: show a non-skippable update prompt when a newer APK is available.
- `retired`: block app use with a non-skippable message and open the configured page.

The `updateUrl`, Persian/English messages, and version metadata are also configured in
that file. Update URLs must use HTTPS on `mana-app.ir` or `www.mana-app.ir`. For
`optional` and `required`, the endpoint reports a newer version only when
`downloads/mana-app-latest.apk` exists and is larger than 1 KB. The website download
page is `download.php`.

These modes control the app UI only. The backend does not reject API requests from old
app versions.

Before publishing a release:

1. Build a production APK with `versionCode` greater than 8 and the intended version name.
2. Sign it with the same release signing key used for the currently installed app. A
   debug-signed APK or a different signing key cannot update existing installations.
3. Upload the APK as `products/teb-soozani/downloads/mana-app-latest.apk`.
4. Update `versionCode`, `versionName`, `mode`, and `updateUrl` in `system/app_update.php`,
   then upload the PHP endpoint, config file, and APK together.
5. Open `/products/teb-soozani/download.php` and verify the download, then install it
   over an existing installation signed by the same key.

The repository does not contain a release signing key or a production-signed APK.
The default `optional` mode intentionally keeps the update prompt off until a release
APK is uploaded.
