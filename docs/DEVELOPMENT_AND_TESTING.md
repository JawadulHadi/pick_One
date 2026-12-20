# Development & Testing

Guide for building, running, testing, and extending **Pick One**.

---

## Prerequisites

- **JDK**: Java 11+ (project compiles with `JavaVersion.VERSION_11`).
- **Android SDK**: `compileSdk = 37`, `targetSdk = 37`, `minSdk = 24`.
- **Android Studio**: Latest version supporting AGP `9.1.1` and Kotlin `2.4.21`.
- **No secrets or cloud setup needed**: Even though the template includes `secrets` and `google-services` Gradle plugins, all Firebase/networking/Room libraries are commented out and the app runs 100% offline.

---

## Common Commands

Run from the repository root:

```bash
# Build debug APK
./gradlew assembleDebug

# Run local JVM unit & Robolectric tests
./gradlew :app:testDebugUnitTest

# Build release bundle (requires release keystore env vars)
./gradlew bundleRelease
```

---

## Dependencies

### Active Runtime Dependencies (`app/build.gradle.kts`)
- **Compose & Material 3**: `androidx.compose.bom` (`2026.06.01`), `ui`, `ui-graphics`, `ui-tooling-preview`, `material3`, `material-icons-core`, `material-icons-extended`.
- **AndroidX Core & Lifecycle**: `androidx.core.ktx`, `androidx.activity.compose`, `androidx.lifecycle.runtime.ktx`, `androidx.lifecycle.runtime.compose`, `androidx.lifecycle.viewmodel.compose`.
- **Coroutines**: `kotlinx-coroutines-core`, `kotlinx-coroutines-android`.

### Intentionally Commented Out (APK Size Optimization)
Room, Retrofit, OkHttp, Moshi, Coil, DataStore, Navigation Compose, CameraX, Play Services Location, Firebase BOM / AI / Firestore / Auth / App Check, Credentials, and KSP processors are commented out to keep the binary tiny and build times fast.

---

## UI Test Tags Reference

All key interactive controls and containers expose `Modifier.testTag(...)` in `snake_case` for Compose UI and Robolectric tests:

| Tag | Element |
| --- | --- |
| `clear_all_button` | Header **Clear all** text button |
| `sound_toggle_button` | Header mute/unmute icon button |
| `result_card` | Result card container |
| `result_text` | Displayed pick label inside `ResultCard` |
| `option_input` | Outlined text field for adding options |
| `add_option_button` | **Add** button |
| `presets_row` | Horizontal `LazyRow` of quick preset chips |
| `preset_chip_<id>` | Individual preset chip (`eat`, `movie`, `coin`, `weekend`, `yes_no`, `first`) |
| `empty_state` | Friendly empty state container |
| `options_list` | `LazyColumn` displaying options |
| `option_item_<id>` | Individual option row card |
| `remove_option_<id>` | Per-row delete (`X`) icon button |
| `pick_one_button` | Bottom **Pick One / Picking… / Pick Again** CTA |
| `confetti_overlay` | Confetti `Canvas` overlay (present while bursting) |

---

## Manual QA Checklist

- [ ] **First launch**: Shows empty state illustration, Quick lists row, disabled **Pick One** button, hidden **Clear all** button, unmuted speaker icon.
- [ ] **Blank validation**: Tapping **Add** or keyboard **Done** with spaces shows `"Type something first."`.
- [ ] **Duplicate validation**: Adding `"pizza"` after `"Pizza"` shows `"Already in your list."`.
- [ ] **Single option state**: Button remains disabled and `"Add one more option to pick randomly."` appears.
- [ ] **Quick preset loading**: Tap **What to eat?** -> 6 food items load. Tap **Movie night** -> items swap and Undo snackbar appears; tapping **Undo** restores the food items.
- [ ] **Coin flip**: Tap **Coin flip** -> loads `Heads` / `Tails` -> tap **Pick One** -> crisp alternating highlight without stutter -> lands on winner.
- [ ] **Shuffle & reveal polish**: Verify ~0.5s shuffle timing, tick sounds, rising chime, haptic feedback, spring pop on `ResultCard`, and non-blocking confetti burst.
- [ ] **Rapid delete / clear safety**: Delete an item or tap **Clear all** mid-shuffle -> animation cancels cleanly with no crash or phantom result card.
- [ ] **Mute toggle**: Mute sound -> shuffle and reveal play silently while animations & confetti remain active. Clearing the list preserves the muted state.
- [ ] **Dark mode & rotation**: Check contrast in dark mode and verify in-memory options survive configuration changes via `PickOneViewModel`.
- [ ] **Large screens**: Verify `maxWidth = 600.dp` keeps content comfortably centered on tablets/foldables.
- [ ] **Keyboard insets**: Verify bottom **Pick One** button stays cleanly above the soft keyboard without double padding.

---

## Troubleshooting

- **No sound on emulator**: Ensure emulator media volume is raised and check the speaker toggle in the top header is unmuted.
- **Custom fonts missing**: Verify `bricolage_grotesque.ttf` and `plus_jakarta_sans.ttf` exist inside `app/src/main/res/font/`.
- **Launcher icon conflicts**: Only PNG files should live in `res/mipmap-*/` (legacy `.webp` icons were intentionally removed).
- **Signing release builds**: Release signing reads `KEYSTORE_PATH`, `STORE_PASSWORD`, and `KEY_PASSWORD` environment variables. Do not modify `signingConfigs` in `app/build.gradle.kts` if deploying through AI Studio.
