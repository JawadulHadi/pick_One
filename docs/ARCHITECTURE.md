# Architecture

**Pick One** uses a clean, single-screen **MVVM** (Model-View-ViewModel) architecture with unidirectional data flow. There is no navigation graph, repository layer, database, or network client because all data is intentionally ephemeral and kept in memory.

---

## High-Level Data Flow

```text
User Action (Add / Preset / Remove / Clear / Pick One / Mute)
        │
        ▼
  PickOneScreen (stateless Compose UI)
        │  invokes callback
        ▼
  PickOneViewModel (MutableStateFlow<PickOneUiState>)
        │  emits immutable snapshot
        ▼
  PickOneRoute (collectAsStateWithLifecycle)
        │  triggers side effects (Haptics, MediaPlayer, Snackbar, Confetti)
        ▼
  Recomposed UI
```

---

## Source File Responsibilities

| File | Role |
| --- | --- |
| `MainActivity.kt` | Enables edge-to-edge display, instantiates `PickOneViewModel` via `by viewModels()`, wraps UI in `PickOneTheme`, and hosts `PickOneRoute`. |
| `PickOneViewModel.kt` | Owns `PickOneUiState`, validates user input, loads/restores presets, manages `nextId`, runs the coroutine-based 500 ms shuffle loop (`pickJob`), and manages sound toggle state. |
| `PickOneScreen.kt` | Contains `PickOneRoute` (stateful shell + Snackbar Undo orchestration) and `PickOneScreen` plus modular UI components (`TopHeader`, `ResultCard`, `AddOptionBar`, `QuickPresetsRow`, `OptionRow`, `EmptyOptionsState`, `BottomPickBar`). |
| `PresetLists.kt` | Defines `OptionPreset` and the static `QuickOptionPresets` list (6 ready-made collections). |
| `ConfettiOverlay.kt` | Self-contained `Canvas` particle engine rendering a 56-particle burst on reveal with drag, gravity, horizontal wobble, rotation, and fade-out. |
| `SoundEffectsPlayer.kt` | Lifecycle-aware `MediaPlayer` helper managing alternating tick players and a reveal chime player with `USAGE_ASSISTANCE_SONIFICATION` attributes. |
| `ui/theme/Color.kt` | Semantic light and dark color tokens. |
| `ui/theme/Type.kt` | Material 3 typography scale referencing locally bundled TTF fonts. |
| `ui/theme/Theme.kt` | `PickOneTheme` composable with custom light/dark `ColorScheme`s and `PickOneShapes`. |

---

## State Model (`PickOneUiState`)

```kotlin
data class DecisionOption(
    val id: Long,
    val label: String,
)

enum class InputError { BLANK, DUPLICATE }

data class PickOneUiState(
    val options: List<DecisionOption> = emptyList(),
    val inputText: String = "",
    val inputError: InputError? = null,
    val activePresetId: String? = null,
    val highlightedOptionId: Long? = null,
    val winnerOptionId: Long? = null,
    val isShuffling: Boolean = false,
    val pickCount: Int = 0,
    val isSoundEnabled: Boolean = true,
)
```

### Derived Properties
- `canPick`: `true` when `options.size >= 2 && !isShuffling`.
- `displayedPick`: Resolves `highlightedOptionId` during shuffling, or `winnerOptionId` once revealed, directly against `options`. Looking up by **stable ID** instead of list index prevents out-of-bounds bugs if an option is removed during or after a pick.

---

## Shuffle Coroutine & Cancellation

When `pickOne()` is called:
1. Guards against `< 2` options or an already-running shuffle.
2. Cancels any prior `pickJob` before launching a new coroutine in `viewModelScope`.
3. Chooses the true final winner uniformly via `Random.nextInt(currentOptions.size)`.
4. Steps through 8 highlight delays: `[45, 45, 50, 55, 65, 75, 80, 85]` ms (total **500 ms**), always choosing a different option ID from the immediately preceding highlight so the visual shuffle stays crisp even with only 2 options.
5. Clears `isShuffling`, sets `winnerOptionId`, and increments `pickCount` (which triggers the reveal pop, haptic confirmation, reveal chime, and confetti burst).

Calling `removeOption()`, `loadPreset()`, `restoreOptions()`, or `clearAll()` cancels `pickJob` immediately so stale updates can never land after state changes.

---

## Audio Engine Lifecycle (`SoundEffectsPlayer`)

- **AudioAttributes**: Configured with `USAGE_ASSISTANCE_SONIFICATION` and `CONTENT_TYPE_SONIFICATION` so UI ticks behave like native system feedback alongside other media.
- **Alternating tick pool**: Holds **two** pre-prepared `MediaPlayer` instances for `sfx_shuffle_tick.wav` so consecutive 45 ms ticks alternate cleanly without clipping.
- **Safe failure handling**: Every `MediaPlayer` creation, `seekTo`, `start`, and `release` call is wrapped in `runCatching` so headless/test environments (e.g., Robolectric) or missing audio codecs never crash the app.
- **Cleanup**: `rememberSoundEffectsPlayer()` releases all native `MediaPlayer` handles inside `DisposableEffect.onDispose`.

---

## Confetti Rendering (`ConfettiOverlay`)

- Uses a single `Animatable(0f)` over `1450 ms` (`LinearEasing`) keyed on `triggerKey` (`pickCount` while a non-shuffling winner is active).
- Particle parameters are deterministically generated per `triggerKey` (`Random(triggerKey * 31 + 17)`) and cached with `remember(triggerKey)` to prevent allocations on every frame.
- Draws relative to `DrawScope.size` (`originX = 0.5 * width`, `originY = 0.24 * height`) with no hardcoded pixel coordinates.
- Applies a cubic ease-out drag curve (`1 - (1 - t)^3`), quadratic gravity (`t^2`), sinusoidal wobble, simulated 3D flip scaling via `abs(cos(...))`, and a linear fade-out during the final `38%`.
- Drawn in a root overlay `Box` above the `Scaffold` without intercepting touch events.

---

## Edge-to-Edge & Adaptive Layout

- `MainActivity` calls `enableEdgeToEdge()`.
- `Scaffold` uses `contentWindowInsets = WindowInsets.safeDrawing`, handling status bar, display cutouts, navigation bar, and IME insets in one place without redundant nested padding.
- Content column uses `fillMaxSize().widthIn(max = 600.dp)` centered horizontally inside the root container so the layout remains balanced on foldables, tablets, and landscape screens.
- The root container paints `colorScheme.background` underneath a subtle top-right radial `primaryContainer` glow via `Modifier.drawBehind`.
