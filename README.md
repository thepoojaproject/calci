# Neelam Calculator

A simple, modern, professional Android calculator app with a login screen.

## Features

- Login screen (fixed credentials, no backend required)
  - ID: `Neelam`
  - Password: `Neelam143`
- Login state is remembered until you tap **Logout**
- Full calculator: `+  −  ×  ÷  %  .  AC  ⌫  =`
- Correct operator precedence (× and ÷ evaluated before + and −)
- Clean light/dark adaptive Material design
- 100% offline, no network permissions, no ads, no data collection

## Project structure

```
Neelam-Calculator-APK/
├── app/                          # Android app module
│   ├── build.gradle
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── java/com/neelam/calculator/
│       │   ├── LoginActivity.kt
│       │   ├── MainActivity.kt
│       │   └── SessionManager.kt
│       └── res/                  # layouts, colors, styles, drawables, icons
├── gradle/wrapper/                # Gradle wrapper (jar + properties)
├── .github/workflows/
│   ├── build-apk.yml              # builds APK on every push, uploads as artifact
│   └── release-apk.yml            # builds + attaches APK to a GitHub Release on tag push
├── build.gradle
├── settings.gradle
├── gradlew / gradlew.bat
└── gradle.properties
```

## Building the APK via GitHub Actions

1. Create a new GitHub repository and push this project to it (root of the repo
   must be this project's root — i.e. `settings.gradle` should be at the repo root).
2. Go to the **Actions** tab. The **Build APK** workflow runs automatically on every push.
3. Open the latest workflow run, scroll to **Artifacts**, and download:
   - `NeelamCalculator-debug-apk` — installable debug build
   - `NeelamCalculator-release-apk` — unsigned release build

### Optional: create a GitHub Release with the APK attached

```bash
git tag v1.0.0
git push origin v1.0.0
```

This triggers **release-apk.yml**, which builds the release APK and publishes it as
a downloadable asset on a new GitHub Release.

## Building locally (optional)

```bash
./gradlew assembleDebug
```

The APK will be produced at `app/build/outputs/apk/debug/app-debug.apk`.

## Notes

- The release APK produced by CI is **unsigned**. Android will let you install it directly
  on a device with "install unknown apps" enabled, or you can sign it yourself with your
  own keystore before publishing to the Play Store.
- Minimum SDK: 21 (Android 5.0) · Target/Compile SDK: 34
- Kotlin + AndroidX, no backend/database — credentials are checked locally only.
