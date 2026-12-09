# Mwako

**English** · [Português (Brasil)](README.pt-BR.md)

![Mwako · Flügel / Android](docs/media/mwako-en.png)

Two sideways strokes of your wrist turn the flashlight on. Repeat the gesture to turn it off. Mwako recognizes movement on the device, without an account or an internet connection.

**Android 8.0 and later** · **Version 1.0.5** · Developed by **Flügel** · [Official website](https://flugel.dev/Mwako)

**App screenshots:** [Home](docs/media/home-en.png) · [Settings](docs/media/settings-en.png) · [Gesture training](docs/media/practice-en.png)

## Getting started

1. Turn on **Gesture recognition** on the home screen. You can also tap the flashlight button; its indicator reflects the state reported by Android.
2. Open **Settings → Calibrate gesture** to practice without turning on the light. Adjust sensitivity until each sequence registers once.
3. Enable background recognition to use the gesture in other apps. With the screen off, availability depends on the phone’s sensors and battery settings.

## Project layout

| Directory | Purpose |
| --- | --- |
| [android/](android/) | Android interface in 15 languages, sensor service and flashlight control. |
| [engine/](engine/) | Rust detector that recognizes changes in wrist direction. |
| [replay/](replay/) | Desktop replay of recorded sensor events through the same detector. |
| [scripts/](scripts/) | Native builds for 32-bit and 64-bit ARM and x86. |

## Development

From the project root, run `scripts/build-native.ps1`, then `gradle :android:assembleDebug`. To test the detector independently, run `cargo test --manifest-path engine/Cargo.toml`.

The Android application ID is `com.flugel.mwako`. Diagnostic recordings are optional, stay on the device and can be exported by the user.
