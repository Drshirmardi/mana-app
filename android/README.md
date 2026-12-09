# Android app

Open this `android` folder in Android Studio.

`app/src/main/java` and `app/src/main/res-apktool` contain the recovered Java code and decoded Android resources from `input/Mana_1.4.apk`. Decompiled code may need manual correction where APK bytecode did not preserve the original source exactly.

Build outputs go in `output/` and are ignored by Git. Local SDK configuration and signing keys are also ignored.

The original Android Studio project and Gradle source were not present in the supplied files. This project is reconstructed from the APK. The reference APK is kept in `input/`.
