# Changelog

All notable changes to **Pick One** are documented in this file.

## [1.0.0] — 2026-12-19

### Added
- **Documentation suite**: Root `README.md`, `CHANGELOG.md`, and complete guides under `docs/` covering architecture, design system, feature specs, development/testing, release checklist, and privacy policy.
- **Subtle sound effects (`MediaPlayer`)**:
  - Added locally synthesized `sfx_shuffle_tick.wav` (alternating dual-player pool for crisp, non-clipping rapid ticks) and `sfx_pick_reveal.wav` (warm rising chime).
  - Added lifecycle-safe `SoundEffectsPlayer` with `USAGE_ASSISTANCE_SONIFICATION` attributes.
  - Added mute/unmute toggle icon button in the top header (preserved across **Clear all**).
- **Confetti celebration**:
  - Added `ConfettiBurstOverlay` custom Compose `Canvas` animation with 56 tumbling particles launching from behind the result card on every winner reveal without blocking taps.
- **Quick preset lists**:
  - Added one-tap `QuickPresetsRow` (`FilterChip` carousel) with **What to eat?**, **Movie night**, **Coin flip**, **Weekend vibe**, **Yes or No**, and **Who goes first?**.
  - Added **Undo** snackbar when replacing an existing non-empty list with a different preset.
- **Core decision maker app**:
  - Single-screen Jetpack Compose + Material 3 UI (`PickOneScreen`, `PickOneViewModel`).
  - Editable options list with blank/duplicate validation, per-row delete, **Clear all**, and friendly empty state.
  - 0.5-second ease-out shuffle animation (`8` steps totaling `500 ms`), haptic feedback, spring pop `ResultCard`, and uniform random winner selection.
  - Warm light & dark color palettes anchored on `#DD5336`, locally bundled **Bricolage Grotesque** and **Plus Jakarta Sans** fonts, custom empty-state illustration, and custom adaptive launcher icon with PNG fallbacks.
  - Unique `applicationId` (`com.aistudio.pickone.kzvrmp`) and trimmed dependency set (unused networking, database, and Firebase libraries commented out).
