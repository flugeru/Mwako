<h1 align="center"><picture><source media="(prefers-color-scheme: dark)" srcset="docs/media/mwako.png"><img src="docs/media/mwako-light.png" width="720" alt="Mwako"></picture></h1>

<p align="center">Turn the flashlight on or off with two sideways strokes of your wrist.</p>
<p align="center">
<a href="https://github.com/flugeru/Mwako/releases/latest"><img src="https://img.shields.io/github/v/release/flugeru/Mwako?color=ffbe58" alt="Release"></a>
<a href="LICENSE"><img src="https://img.shields.io/github/license/flugeru/Mwako?color=ffbe58" alt="License"></a>
<a href="https://flugel.dev/Mwako/"><img src="https://img.shields.io/badge/website-flugel.dev-ffbe58" alt="Project page"></a>
<img src="https://img.shields.io/badge/Android-8.0%2B-ffbe58" alt="Android 8.0+">
</p>
<p align="center"><strong>English</strong> · <a href="README.pt-BR.md">Português (Brasil)</a></p>
<p align="center"><strong><a href="https://github.com/flugeru/Mwako/releases/latest/download/Mwako-universal.apk">Download APK</a></strong> · <a href="https://flugel.dev/Mwako/">Project page</a></p>

<p align="center">
<a href="docs/media/home-en.png"><img src="docs/media/home-en.png" width="32%" alt="Home"></a>
<a href="docs/media/settings-en.png"><img src="docs/media/settings-en.png" width="32%" alt="Settings"></a>
<a href="docs/media/practice-en.png"><img src="docs/media/practice-en.png" width="32%" alt="Gesture training"></a>
</p>

## Using Mwako

1. Enable **Gesture recognition** on the home screen. Move your wrist sideways twice to toggle the light, or tap the flashlight button for manual control.
2. In **Settings**, choose two or three strokes. Open **Gesture training** to tune sensitivity without switching on the flashlight.
3. Enable **Background recognition** to use the gesture in other apps. Screen-off detection depends on the device’s sensors and battery settings.

## Download

[Latest release](https://github.com/flugeru/Mwako/releases/latest) · [All releases](https://github.com/flugeru/Mwako/releases)

| File | For |
|---|---|
| `Mwako-universal.apk` | Any phone (arm64, 32-bit ARM, x86, x86_64) |
| `Mwako-arm64-v8a.apk` | Most recent devices, smaller |
| `Mwako-armeabi-v7a.apk` | 32-bit ARM devices |

All releases use the same signing key, so new versions install over the previous one. If you have an older test build, uninstall it once.

## Privacy

Mwako does not ask for internet permission, needs no account and shows no ads. Movement is analysed on the phone. See the [privacy policy](docs/legal/privacidade.html) and [terms](docs/legal/termos.html) (in Portuguese).

## Build from source

Requirements: JDK 17 or newer, Android SDK 36 with NDK 27.0.12077973, Gradle 8.13, Rust with the four Android targets and PowerShell.

Run `scripts/build-native.ps1` from the project root, then `gradle :android:assembleDebug`. To test the Rust detector separately, run `cargo test --manifest-path engine/Cargo.toml`.

## License

[GPL-3.0](LICENSE). The Google Sans font and the Material Symbols icons keep [their own licenses](android/src/main/assets/licenses).
