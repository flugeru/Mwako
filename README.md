<div align="center">

<picture><source media="(prefers-color-scheme: dark)" srcset="docs/media/mwako.png"><img src="docs/media/mwako-light.png" width="440" alt="Mwako"></picture>

Turn the flashlight on or off with two sideways strokes of your wrist.<br>
No internet permission, no account and no ads.

[![Release](https://img.shields.io/github/v/release/flugeru/Mwako?color=ffbe58)](https://github.com/flugeru/Mwako/releases/latest)
[![License](https://img.shields.io/github/license/flugeru/Mwako?color=ffbe58)](LICENSE)
[![Project page](https://img.shields.io/badge/website-flugel.dev-ffbe58)](https://flugel.dev/Mwako/)

English · [Português (Brasil)](README.pt-BR.md)

<br>

<img src="docs/media/home-en.png" width="30%" alt="Home screen with the flashlight button">
<img src="docs/media/settings-en.png" width="30%" alt="Settings">
<img src="docs/media/practice-en.png" width="30%" alt="Gesture training">

</div>

## What it does

Mwako turns a wrist movement into a flashlight switch, so you do not have to unlock the phone and look for a button. The movement is analysed on the phone by a small detector written in Rust.

- Works from the gesture or from the button on the home screen.
- Can keep listening while you use other apps.
- Two or three strokes per gesture, with adjustable sensitivity.
- A training screen that counts gestures without switching on the light.
- Interface in 15 languages.

## Using Mwako

1. Enable **Gesture recognition** on the home screen. Move your wrist sideways twice to toggle the light, or tap the flashlight button for manual control.
2. In **Settings**, choose two or three strokes. Open **Gesture training** to tune sensitivity without switching on the flashlight.
3. Enable **Background recognition** to use the gesture in other apps. Screen-off detection depends on the device’s sensors and battery settings.

## Download

[Latest release](https://github.com/flugeru/Mwako/releases/latest) · [All releases](https://github.com/flugeru/Mwako/releases)

Android 8.0 or later.

| File | For |
|---|---|
| [`Mwako-universal.apk`](https://github.com/flugeru/Mwako/releases/latest/download/Mwako-universal.apk) | Any phone. Pick this one if unsure |
| [`Mwako-arm64-v8a.apk`](https://github.com/flugeru/Mwako/releases/latest/download/Mwako-arm64-v8a.apk) | Most recent devices, smaller file |
| [`Mwako-armeabi-v7a.apk`](https://github.com/flugeru/Mwako/releases/latest/download/Mwako-armeabi-v7a.apk) | Older 32-bit ARM devices |

All releases use the same signing key, so new versions install over the previous one. If you have an older test build, uninstall it once.

## Privacy

Mwako does not ask for internet permission, needs no account and shows no ads. Movement is analysed on the phone. See the [privacy policy](docs/legal/privacidade.html) and [terms](docs/legal/termos.html) (in Portuguese).

## Build from source

Requirements: JDK 17 or newer, Android SDK 36 with NDK 27.0.12077973, Gradle 8.13, Rust with the four Android targets and PowerShell.

Run `scripts/build-native.ps1` from the project root, then `gradle :android:assembleDebug`. To test the Rust detector separately, run `cargo test --manifest-path engine/Cargo.toml`.

## License

[GPL-3.0](LICENSE). The Google Sans font and the Material Symbols icons keep [their own licenses](android/src/main/assets/licenses).
