<div align="center">

<img src="assets/logo.png" width="128" height="128" alt="Kuro Launcher Logo" />

# Kuro Launcher

A pitch-black, distraction-free Android launcher built for focus and AMOLED displays.

[![Download Latest](https://img.shields.io/badge/Download-v0.5.3-89b4fa?style=for-the-badge&logo=github&logoColor=1e1e2e)](https://github.com/Praveensenpai/KuroLauncher/releases/latest)
[![Platform](https://img.shields.io/badge/Android-7.0%2B-3DDC84?style=for-the-badge&logo=android&logoColor=black)](https://github.com/Praveensenpai/KuroLauncher)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.1-cba6f7?style=for-the-badge&logo=kotlin&logoColor=1e1e2e)](https://kotlinlang.org)
[![License](https://img.shields.io/badge/License-GPLv3-a6e3a1?style=for-the-badge)](LICENSE)
[![Support](https://img.shields.io/badge/Issues-Report_Bug-f38ba8?style=for-the-badge&logo=githubactions&logoColor=1e1e2e)](https://github.com/Praveensenpai/KuroLauncher/issues)

</div>

---

## Showcase

<div align="center">

| Home | App Drawer | Fuzzy Search |
| :---: | :---: | :---: |
| <img src="assets/screenshots/home.png" width="220" alt="Home screen" /> | <img src="assets/screenshots/drawer.png" width="220" alt="App drawer" /> | <img src="assets/screenshots/fuzzy_search.png" width="220" alt="Fuzzy search" /> |
| Clock, date, and essential apps | Clean vertical alphabetical list | Instant acronym and character matching |

| Settings | Text Tones |
| :---: | :---: |
| <img src="assets/screenshots/settings.png" width="220" alt="Settings screen" /> | <img src="assets/screenshots/text_tone.png" width="220" alt="Text tone menu" /> |
| Swipe actions, sizing, and wallpapers | Six neutral grayscale presets |

</div>

---

## Features

| | Feature | What it does |
| :---: | :--- | :--- |
| <img src="https://api.iconify.design/lucide/moon.svg?color=%23cba6f7" width="16" height="16" /> | **Pitch-Black AMOLED** | Permanently dark theme with a true black default wallpaper. |
| <img src="https://api.iconify.design/lucide/contrast.svg?color=%2389b4fa" width="16" height="16" /> | **Monochrome Text Tones** | Six neutral grayscale presets from 100% white down to 50% grey. |
| <img src="https://api.iconify.design/lucide/search.svg?color=%23a6e3a1" width="16" height="16" /> | **Instant Search** | Matches app names, acronyms, package names, and Japanese kana, romaji, and kanji readings. |
| <img src="https://api.iconify.design/lucide/lock.svg?color=%23f38ba8" width="16" height="16" /> | **Private & Hidden Apps** | Biometric lock for hidden apps and Private Space support on Android 15+. |
| <img src="https://api.iconify.design/lucide/type.svg?color=%23f9e2af" width="16" height="16" /> | **Minimal Styling** | Toggle bold text, font scale, alignment, and Default, lowercase, or UPPERCASE labels. |
| <img src="https://api.iconify.design/lucide/image.svg?color=%2394e2d5" width="16" height="16" /> | **Gallery Wallpaper** | Pick any image from your device with automatic downsampling. |
| <img src="https://api.iconify.design/lucide/shield-check.svg?color=%23a6e3a1" width="16" height="16" /> | **Zero Background Telemetry** | No analytics, ads, or background tracking. Network access runs only when you tap Check for updates, which queries the GitHub Releases API. |

---

## Quick Start

[![Download APK](https://img.shields.io/badge/Android-Download_APK-3DDC84?style=for-the-badge&logo=android&logoColor=black)](https://github.com/Praveensenpai/KuroLauncher/releases/latest)
[![All Releases](https://img.shields.io/badge/GitHub-All_Releases-cba6f7?style=for-the-badge&logo=github&logoColor=1e1e2e)](https://github.com/Praveensenpai/KuroLauncher/releases)

Download via GitHub CLI:

```bash
gh release download --repo Praveensenpai/KuroLauncher --pattern "*.apk"
```

Install via ADB:

```bash
adb install -r kuro-launcher-v0.5.3.apk
```

<details>
<summary>Build from source (developers)</summary>

Requires JDK 17 (or 21) and Android SDK 36.

```bash
git clone https://github.com/Praveensenpai/KuroLauncher.git
cd KuroLauncher
./gradlew testDebugUnitTest lintDebug assembleDebug
./gradlew assembleRelease
```

Release APK output: `app/build/outputs/apk/release/app-release.apk`

</details>

---

## Attribution & License

Kuro Launcher is a fork of [Olauncher](https://github.com/tanujnotes/Olauncher) by [Tanuj (@tanujnotes)](https://github.com/tanujnotes). Original minimalist design and core concepts come from Olauncher.

Licensed under the [GNU General Public License v3.0 (GPL-3.0)](LICENSE). Maintained by Praveen Senpai ([@Praveensenpai](https://github.com/Praveensenpai)).
