# Feature Specifications

This document describes the exact user-facing behavior of every feature in **Pick One**.

---

## 1. Option Input & Validation

- Single-line text field with placeholder `"Add an option (e.g. Tacos)"` and sentence capitalization.
- Submitting via either the **Add** button or the keyboard **Done** action calls `addOption()`.
- Input is trimmed before validation:
  - **Blank input**: Displays `"Type something first."` inline under the field and does not add an entry.
  - **Duplicate input (case-insensitive)**: Displays `"Already in your list."` inline (e.g., `"pizza"` conflicts with `"Pizza"`).
- Typing any new character clears the inline error state immediately.
- Adding a valid option appends it to the end of the list, clears the field, and clears `activePresetId`.

---

## 2. Option List & Empty State

- **Empty state** (`0` options): Displays the custom card-fan illustration (`img_empty_choices_1797749110153.jpg`), headline `"Add a few options to get started."`, and tip `"Type a choice above and tap Add."`.
- **Single-option hint** (`1` option): Displays `"Add one more option to pick randomly."` in coral next to the section header count badge.
- **Populated list**: Each row shows:
  - Numbered circular index badge (turns marigold gold during shuffle highlight, coral with sparkle icon when winner).
  - Option label (bold when highlighted or winner, up to 2 lines with ellipsis).
  - Dedicated remove `IconButton` (`X`) with `48.dp` touch target.
- List insertions, removals, and reordering animate smoothly via `LazyColumn`'s `animateItem()`.
- **Clear all** button appears in the top header whenever at least 1 option exists. Tapping it hides the keyboard, clears all options and any result card, cancels any active shuffle, and **preserves** the user's sound mute preference.

---

## 3. Quick Preset Lists

Defined in `PresetLists.kt` and displayed in a horizontal scrolling `LazyRow` right below the input bar so starter lists are always one tap away.

| Preset ID | Label | Options |
| --- | --- | --- |
| `eat` | What to eat? | Pizza, Sushi, Tacos, Burgers, Thai, Salad |
| `movie` | Movie night | Comedy, Sci-Fi, Thriller, Drama, Animated |
| `coin` | Coin flip | Heads, Tails |
| `weekend` | Weekend vibe | Coffee walk, Game night, Explore, Cook, Relax |
| `yes_no` | Yes or No | Yes, No, Maybe later |
| `first` | Who goes first? | Player 1, Player 2, Player 3, Player 4 |

### Behavior
- Tapping a preset cancels any active shuffle, replaces the current option list, clears any prior result card, clears input errors, hides the keyboard, and marks that preset chip as selected.
- Editing the list afterward (adding or removing an item) clears the active preset selection highlight.
- If the user already had non-empty options from a **different** list or preset, a short **Snackbar** appears (`"Loaded <Preset>"`) with an **Undo** button that restores the exact previous options snapshot.

---

## 4. Random Selection & 0.5s Shuffle Animation

- Bottom CTA states:
  - **Disabled** (`< 2` options): Shows `"Pick One"` in muted container colors.
  - **Ready** (`>= 2` options, no winner yet): Shows `"Pick One"` in primary coral.
  - **Shuffling**: Shows `"Picking…"` and disables repeated taps until finished.
  - **After reveal**: Shows `"Pick Again"` with a refresh icon.
- Shuffle sequence:
  - Runs 8 steps with ease-out delays: `45, 45, 50, 55, 65, 75, 80, 85` ms (**500 ms** total).
  - Each step highlights a different option than the previous step, animating both the list row (marigold gold highlight) and the `ResultCard` (vertical slide-and-fade text transition).
  - The final winner is chosen uniformly at random (`Random.nextInt(options.size)`).
- Deleting the winning option or reducing the list below 2 items automatically dismisses the result card.

---

## 5. Result Card & Confetti Burst

- Appears above the input bar with `AnimatedVisibility` (fade + bouncy expand + subtle scale-in).
- **While shuffling**: Neutral elevated container, rotating refresh icon, `"Shuffling choices"` pill badge.
- **On winner reveal**: Blush coral container with coral border, spring pop bounce (`0.92f -> 1.0f`), sparkle icon (`AutoAwesome`), `"Your pick"` badge, and `displayMedium` winner text.
- **Confetti overlay**: Fires 56 particles (ribbons, circles, diamonds) from behind the result card over `1450 ms` with upward fountain spread, soft air drag, gravity, horizontal wobble, rotation flip, and smooth fade-out. Touch events pass straight through so the user can tap **Pick Again** immediately.

---

## 6. Sound Effects & Haptics

| Event | Audio File | Spec | Volume | Haptic |
| --- | --- | --- | --- | --- |
| Shuffle step | `res/raw/sfx_shuffle_tick.wav` | 44.1 kHz, 16-bit mono PCM, `34 ms` downward wooden pitch sweep (`940→280 Hz`, `~3 KB`) | `0.42f` | `TextHandleMove` |
| Winner reveal | `res/raw/sfx_pick_reveal.wav` | 44.1 kHz, 16-bit mono PCM, `460 ms` rising E5–G#5–B5 chime (`~40 KB`) | `0.65f` | `LongPress` |

- Sound effects are **enabled by default** and controlled via the speaker `IconButton` in the top header.
- Muting silences `MediaPlayer` playback while keeping visual animations and subtle haptics active.
