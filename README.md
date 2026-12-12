# LYRA Keyboard 2.0.0

LYRA is a native Android Input Method Editor (IME) with an iOS-inspired keyboard surface and a configurable Liquid Glass settings experience.

## What's new in 2.0.0

- Rebuilt settings into separate Home, Keyboard, Liquid Glass, Typing and More destinations.
- Added animated page transitions and a floating glass navigation surface.
- Integrated the original **Kyant Backdrop 2.0.1** Compose library for backdrop sampling, blur, vibrancy, lens refraction, chromatic dispersion and highlights.
- Added live glass preview and controls for blur and dispersion.
- Added persisted keyboard geometry controls: key height, spacing and corner radius.
- Added persisted per-key press animation and motion-intensity controls.
- Added diagnostics for Android API, RuntimeShader and system cross-window blur.
- Added clearly disabled Coming soon entries for planned features.
- Kept the native IME input path, offline Indonesian/English starter lexicon and password-field protections.

## Liquid Glass compatibility

LYRA keeps **Android 10 (API 29)** as its minimum version.

- Android 10–11: translucent glass styling and highlights; no claim of live Backdrop blur or shader refraction.
- Android 12+: Backdrop blur uses Compose RenderEffect when the platform supports it. The IME window may separately use Android cross-window blur.
- Android 13+: the Backdrop lens can use RuntimeShader for refraction and chromatic dispersion.

System cross-window blur and the Backdrop Compose layer are different rendering paths. The settings preview captures content within its own Compose surface. The IME window uses the Android compositor's cross-window blur capability when enabled by the system.

## Build

GitHub Actions runs unit tests and produces a debug APK plus an unsigned release APK. Both are uploaded as the `LYRA-2.0.0-APKs` workflow artifact.

Build toolchain:
- JDK 17
- Gradle 9.6.0
- Android Gradle Plugin 9.4.1
- Kotlin 2.5.0
- Android SDK 37

## Setup

1. Install the APK and open LYRA.
2. Tap **Enable LYRA** and enable it in Android's input method settings.
3. Tap **Choose keyboard** and select LYRA.
4. Open a text field to type.

## Privacy

The current keyboard is offline-first. No account or typed-text upload is used. Password fields suppress suggestions and autocorrection. The current keyboard flow does not access the clipboard.

## Third-party engine

Liquid Glass is powered by [Kyant0/AndroidLiquidGlass](https://github.com/Kyant0/AndroidLiquidGlass), Backdrop 2.0.1, licensed under Apache License 2.0. See `THIRD_PARTY_NOTICES.md`.

## License

This repository does not yet declare a project license. The third-party notice applies only to the Backdrop dependency.
