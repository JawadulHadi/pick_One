# Release & Google Play Checklist

Ready-to-use launch preparation guide for publishing **Pick One**.

---

## Store Listing Draft

- **App Title** (8 / 30 chars): `Pick One`
- **Short Description** (74 / 80 chars): `Tiny random decision maker with quick lists, confetti, and shuffle sounds.`
- **Full Description**:
  > Stuck deciding between dinner spots, movies, or who goes first? **Pick One** makes everyday micro-decisions quick and fun.
  >
  > - Type two or more options—or load a one-tap preset like **What to eat?**, **Movie night**, **Coin flip**, **Weekend vibe**, **Yes or No**, or **Who goes first?**
  > - Tap **Pick One** to watch a crisp half-second shuffle animation land on a truly random choice with confetti, subtle sound effects, and haptic feedback.
  > - Mute sounds anytime from the top bar, or undo a preset swap with a single tap.
  > - 100% offline and private: no accounts, no ads, no tracking, no permissions, and no internet required.
- **Suggested Category**: Tools or Entertainment
- **Content Rating**: Everyone (no user-generated sharing, ads, violence, or network access)

---

## Technical Pre-Release Verification

- [x] Unique `applicationId` configured (`com.aistudio.pickone.kzvrmp`).
- [x] `app_name` synced in `res/values/strings.xml`, `settings.gradle.kts`, and `metadata.json`.
- [x] Custom adaptive launcher icon configured (`ic_launcher_background.xml` + `ic_launcher_foreground.xml`) and legacy PNG fallbacks generated across `mdpi`–`xxxhdpi` (default `.webp` icons removed).
- [x] Unused template dependencies (Firebase, Room, Retrofit, OkHttp, Moshi, KSP) commented out for minimal APK size.
- [x] Edge-to-edge enabled with proper `WindowInsets.safeDrawing` handling.
- [x] Zero dangerous or normal Android permissions declared in `AndroidManifest.xml`.
- [x] Dark mode and light mode palettes tested and legible.
- [x] Bundled local fonts and audio assets require zero runtime network fetches.
- [ ] Configure release signing keystore secrets (`KEYSTORE_PATH`, `STORE_PASSWORD`, `KEY_PASSWORD`) if distributing outside AI Studio.
- [ ] Upload **512×512** hi-res store icon, **1024×500** feature graphic, and at least 2 phone screenshots (empty state with presets + winner reveal with confetti).
- [ ] Host [PRIVACY_POLICY.md](PRIVACY_POLICY.md) at a public URL and link it in Google Play Console.

---

## Google Play Data Safety Form Answers

Because **Pick One** collects zero data and makes zero network requests:
- **Does your app collect or share any required user data types?** → **No**
- **Is all user data encrypted in transit?** → Not applicable (no data transmitted)
- **Can users request data deletion?** → Not applicable (no data stored off-device)
- **Permissions declared**: None

---

## Post-Launch Roadmap Ideas

Natural next steps if evolving **Pick One** beyond a tiny prototype:
1. **Saved custom lists** — Persist user-created presets across app restarts (DataStore/Room for local-only, or Firestore for cross-device sync).
2. **Elimination ("no repeat") mode** — Remove each picked option until the whole list has been chosen (great for classrooms, chores, and game nights).
3. **Interactive Spin Wheel view** — Optional visual wheel mode alongside the list-shuffle card.
4. **Share winner button** — Send the revealed choice directly to a group chat using Android's share sheet.
5. **Home screen widget** — One-tap random flip or spin from the launcher.
