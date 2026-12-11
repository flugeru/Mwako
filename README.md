<h1 align="center"><picture><source media="(prefers-color-scheme: dark)" srcset="docs/media/mwako.png"><img src="docs/media/mwako-light.png" width="720" alt="Mwako"></picture></h1>

<p align="center">Turn the flashlight on or off with two sideways strokes of your wrist.</p>
<p align="center"><img src="https://img.shields.io/badge/Android-8.0%2B-ffbe58" alt="Android 8.0+"> · <strong>English</strong> · <a href="README.pt-BR.md">Português (Brasil)</a></p>
<p align="center"><strong><a href="https://github.com/flugeru/Mwako/archive/refs/heads/main.zip">Download source (.zip)</a></strong></p>

<p align="center">
<a href="docs/media/home-en.png"><img src="docs/media/home-en.png" width="32%" alt="Home"></a>
<a href="docs/media/settings-en.png"><img src="docs/media/settings-en.png" width="32%" alt="Settings"></a>
<a href="docs/media/practice-en.png"><img src="docs/media/practice-en.png" width="32%" alt="Gesture training"></a>
</p>

## Using Mwako

1. Enable **Gesture recognition** on the home screen. Move your wrist sideways twice to toggle the light, or tap the flashlight button for manual control.
2. In **Settings**, choose two or three strokes. Open **Gesture training** to tune sensitivity without switching on the flashlight.
3. Enable **Background recognition** to use the gesture in other apps. Screen-off detection depends on the device’s sensors and battery settings.

## Build from source

Run `scripts/build-native.ps1` from the project root, then `gradle :android:assembleDebug`. To test the Rust detector separately, run `cargo test --manifest-path engine/Cargo.toml`.

Prerequisites: Android SDK with NDK 27.0.12077973, Rust with the four Android targets, JDK 17 and Gradle. The native build script is PowerShell (Windows).

## Privacy, security and contributing

No account, no ads, no network use for gestures. Read the [privacy policy](docs/legal/privacy.html) and [terms](docs/legal/terms.html). Report vulnerabilities as described in [SECURITY.md](SECURITY.md); see [CONTRIBUTING.md](CONTRIBUTING.md) to help.
