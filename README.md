# LYRA Keyboard

**A native Android keyboard with an iOS-inspired interface.** LYRA is built as a real Android Input Method Editor (IME), not a web simulation or overlay.

## Project status

Current version: **1.2.0** (development build).

This repository contains the first substantial native foundation:
- Android IME service and adaptive Canvas keyboard.
- QWERTY, symbol and numeric layouts, shift/caps, delete, space and editor actions.
- Offline word suggestions and conservative typo correction for Indonesian and English.
- Theme, key feedback, system blur and layout preferences.
- Editor-aware capitalization and suggestion suppression for password, email, URI and no-suggestions fields.
- Keyboard height measured from the actual active row count.
- Compose-based setup and settings screen.
- GitHub Actions build and unit-test workflow.

The project is intentionally honest about its scope: it is an extensible v1 foundation, not yet a feature-for-feature Gboard replacement. Swipe decoding, voice dictation, online GIF/sticker search, cloud sync and large downloadable language models are future modules.

## Requirements
- Android 10 (API 29) or newer.
- JDK 17.
- Android SDK platform 35.
- Gradle 8.11.1.

## Build on GitHub Actions
1. Push to `main` or open **Actions → Build LYRA → Run workflow**.
2. Wait for the workflow to finish.
3. Download the `LYRA-debug-apk` artifact.
4. Install the APK, open LYRA, enable it in Android's keyboard settings, then select it from the input method picker.

## Build from Termux
Install a JDK and Gradle package available for your Termux environment, then:

```bash
pkg update -y
pkg install git openjdk-17 gradle -y
git clone https://github.com/AvoluProject/LyraKey.git
cd LyraKey
gradle --no-daemon testDebugUnitTest assembleDebug
```

The APK is written to `app/build/outputs/apk/debug/app-debug.apk`. On devices where the Termux Gradle package is incompatible, use GitHub Actions instead.

## Enable LYRA
1. Open **LYRA Keyboard**.
2. Tap **Enable LYRA** and enable it in Android settings.
3. Tap **Choose LYRA** and select it.
4. Open any text field to use the keyboard.

## Privacy
The first release performs suggestion and correction locally. It does not upload typed text, create an account, or request network access. Password fields suppress suggestions and correction. The current build does not read or upload clipboard contents.

## Architecture
- `ime/`: Android InputMethodService and Canvas-rendered keyboard.
- `typing/`: local lexicon and suggestion logic.
- `data/`: preferences shared by the settings UI and IME.
- `ui/`: Jetpack Compose settings and onboarding.

## License
The project is currently unlicensed. Add a license before redistributing it.
