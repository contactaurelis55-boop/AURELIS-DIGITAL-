# AURÉLIS DIGITAL for Android

An Android WebView application for the existing AURÉLIS DIGITAL website. It does not duplicate the website, add a backend, or modify its accounts or data. The application loads the live site at `https://aurelis-digital.romanempire4777.workers.dev/`.

## Features

- Full-screen, immersive website experience with persistent first-party cookies and WebView storage.
- Premium native AURÉLIS header and quick-navigation dock for Home, Back, Forward, Refresh, and Share.
- Options menu with open-in-browser and adjustable website text size.
- Live online/offline indicator and animated native app chrome.
- Gold-framed AD monogram, rising-chart motif, AURÉLIS DIGITAL wordmark, and crown/laurel artwork on the splash screen and app branding.
- Branded animated launch, loading, offline, timeout, and website-unavailable screens.
- Pull-to-refresh, Android back navigation, and automatic retry when connectivity returns.
- Website-domain allowlist; other HTTPS/HTTP, Telegram, WhatsApp, mail, and telephone links open outside the WebView.
- HTTPS-only WebView transport, system certificate validation, safe browsing, no mixed content, and no file/content URL access.
- Website file chooser and HTTPS downloads.
- Android 8.0+ (`minSdk 26`), Material 3 theme, adaptive launcher icon.

## Build a debug APK

Requirements: Android Studio with Android SDK Platform 36 and JDK 17, or an equivalent Android SDK installation.

```bash
./gradlew testDebugUnitTest lintDebug assembleDebug
```

The APK is generated at `app/build/outputs/apk/debug/app-debug.apk`. To use the requested filename:

```bash
cp app/build/outputs/apk/debug/app-debug.apk AURELIS-DIGITAL.apk
```

GitHub Actions runs tests and lint, builds this APK, and uploads `AURELIS-DIGITAL` as a downloadable workflow artifact.

## Create and publish the GitHub repository

Repository creation is unavailable to the current GitHub integration. Create a **public** repository named `AURELIS-DIGITAL-APP` in your account, with no README, license, or `.gitignore` pre-created. From this project directory, publish only this app project:

```bash
git init -b main
git add .
git status --short
git commit -m "Create AURÉLIS DIGITAL Android app"
git remote add origin https://github.com/YOUR-USERNAME/AURELIS-DIGITAL-APP.git
git push -u origin main
```

GitHub Actions then validates and builds the debug APK on each push. To publish a GitHub Release, tag a commit after its build is green:

```bash
git tag v1.0.0
git push origin v1.0.0
```

The workflow publishes a prerelease with the downloadable debug APK. Configure the signing secrets below before tagging if you want signed APK/AAB assets instead.

## Release signing

Create and safeguard your own upload keystore. Never commit it or its passwords:

```bash
keytool -genkeypair -v -keystore aurelis-release.jks -alias aurelis \
  -keyalg RSA -keysize 2048 -validity 10000
```

For a local signed build, set `ANDROID_KEYSTORE_FILE`, `ANDROID_KEYSTORE_PASSWORD`, `ANDROID_KEY_ALIAS`, and `ANDROID_KEY_PASSWORD`, then run:

```bash
./gradlew assembleRelease bundleRelease
```

For GitHub Actions, add repository Actions secrets named `ANDROID_KEYSTORE_BASE64` (base64-encoded keystore), `ANDROID_KEYSTORE_PASSWORD`, `ANDROID_KEY_ALIAS`, and `ANDROID_KEY_PASSWORD`. Push a version tag such as `v1.0.0` to publish a GitHub release containing the CI APK; when all four secrets are set, the release also includes a signed APK and AAB. Without signing secrets, the release is marked as a prerelease and contains the debug APK only.

## Website trust boundary

Only HTTPS URLs on the exact website host remain inside the WebView. External HTTP/HTTPS links open in the system handler. TLS validation is left to Android's normal trust store; the app does not override certificate errors.
