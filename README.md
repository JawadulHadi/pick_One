# Pick One

A tiny, tactile random decision maker for Android built with **Kotlin** and **Jetpack Compose**. Add two or more choices (or load a one-tap preset), tap **Pick One**, and watch a half-second shuffle animation land on your winner with confetti, subtle sound effects, and haptics.

---

## Features

- **Simple option management** — Type an option and tap **Add** (or press **Done** on the keyboard). Blank and case-insensitive duplicate entries show gentle inline hints. Remove any item with a single tap, or clear the list with **Clear all**.
- **0.5-second shuffle animation** — Eight ease-out steps (`45–85 ms` each) cycle through options on both the result card and the list rows before landing on a uniform random pick.
- **Confetti reveal** — A 56-particle Compose `Canvas` burst launches behind the result card when a winner is revealed without blocking touch input.
- **Subtle sound effects & haptics** — Bundled `MediaPlayer` audio (`sfx_shuffle_tick.wav` and `sfx_pick_reveal.wav`) pairs with haptic ticks and a mute/unmute toggle in the header.
- **Quick preset lists** — One-tap starter lists (**What to eat?**, **Movie night**, **Coin flip**, **Weekend vibe**, **Yes or No**, **Who goes first?**) with an **Undo** snackbar when replacing existing items.
- **Warm Material 3 design** — Custom light and dark palettes anchored on coral (`#DD5336`), locally bundled Google Fonts (**Bricolage Grotesque** and **Plus Jakarta Sans**), adaptive launcher icon, and a custom empty-state illustration.
- **Private & offline by design** — Zero backend, zero accounts, zero database, zero network calls, and zero Android permissions. All state lives purely in memory.

---

## Documentation Index

| Document | Purpose |
| --- | --- |
| [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) | MVVM structure, state flow, shuffle timing, audio lifecycle, confetti physics, and adaptive layout |
| [docs/DESIGN_SYSTEM.md](docs/DESIGN_SYSTEM.md) | Color tokens (light & dark), typography, shapes, assets, iconography, and accessibility rules |
| [docs/FEATURES.md](docs/FEATURES.md) | Detailed behavioral spec for options, presets, shuffle, confetti, haptics, and sound effects |
| [docs/DEVELOPMENT_AND_TESTING.md](docs/DEVELOPMENT_AND_TESTING.md) | Environment setup, Gradle commands, dependency notes, `testTag` reference, and QA checklist |
| [docs/RELEASE_CHECKLIST.md](docs/RELEASE_CHECKLIST.md) | Google Play listing draft, Data Safety answers, pre-release checks, and roadmap ideas |
| [docs/PRIVACY_POLICY.md](docs/PRIVACY_POLICY.md) | Ready-to-publish privacy policy for this zero-data, offline app |
| [CHANGELOG.md](CHANGELOG.md) | Version history of implemented features |

---

## Project Metadata

| Property | Value |
| --- | --- |
| App Name | `Pick One` |
| Application ID | `com.aistudio.pickone.kzvrmp` |
| Namespace | `com.example` |
| Min / Target / Compile SDK | `24` / `37` / `37` |
| Version | `1.0` (`versionCode = 1`) |
| Kotlin / AGP | `2.4.21` / `9.1.1` |
| Compose BOM | `2026.06.01` |
| Java Compatibility | `11` |
| Permissions Required | None |

---

## Directory Structure

```text
.
├── README.md
├── CHANGELOG.md
├── metadata.json
├── settings.gradle.kts
├── build.gradle.kts
├── gradle/libs.versions.toml
├── docs/
│   ├── ARCHITECTURE.md
│   ├── DESIGN_SYSTEM.md
│   ├── FEATURES.md
│   ├── DEVELOPMENT_AND_TESTING.md
│   ├── RELEASE_CHECKLIST.md
│   └── PRIVACY_POLICY.md
└── app/
    ├── build.gradle.kts
    └── src/main/
        ├── AndroidManifest.xml
        ├── java/com/example/
        │   ├── MainActivity.kt
        │   ├── PickOneViewModel.kt
        │   ├── PickOneScreen.kt
        │   ├── PresetLists.kt
        │   ├── ConfettiOverlay.kt
        │   ├── SoundEffectsPlayer.kt
        │   └── ui/theme/
        │       ├── Color.kt
        │       ├── Theme.kt
        │       └── Type.kt
        └── res/
            ├── drawable/
            │   ├── ic_launcher_background.xml
            │   ├── ic_launcher_foreground.xml
            │   ├── ic_pick_one_icon.png
            │   └── img_empty_choices_1797749110153.jpg
            ├── font/
            │   ├── bricolage_grotesque.ttf
            │   └── plus_jakarta_sans.ttf
            ├── mipmap-{mdpi,hdpi,xhdpi,xxhdpi,xxxhdpi}/
            │   ├── ic_launcher.png
            │   └── ic_launcher_round.png
            ├── raw/
            │   ├── sfx_shuffle_tick.wav
            │   └── sfx_pick_reveal.wav
            └── values/
                ├── strings.xml
                └── themes.xml
```

---

## Quick Start

1. Open the project in Android Studio (or build from the command line with `./gradlew`).
2. Run a debug build or unit tests:
   ```bash
   ./gradlew assembleDebug
   ./gradlew :app:testDebugUnitTest
   ```
3. Launch on an Android 7.0+ (API 24+) device or emulator. No API keys, Firebase project, or `.env` configuration are required.
