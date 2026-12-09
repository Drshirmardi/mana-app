# Android app

Open this `android` folder in Android Studio.

`app/src/main/java` contains Java recovered from the supplied APK. `app/src/main/res-apktool` and `app/src/main/assets-apktool` contain decoded resources. The reconstructed project keeps the APK package id and supports API 16 and later. Decompiled source can differ from the original source and may need manual corrections.

Build a debug APK with `gradlew assembleDebug`. The resulting file is `app/build/outputs/apk/debug/app-debug.apk`. Local copies can go in `output/`, which Git ignores.

The original Android Studio project and signing key were not included. Debug builds use a debug key and cannot update an existing release-signed installation.
