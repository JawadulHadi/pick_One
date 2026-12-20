# Design System

**Pick One** uses a **warm editorial minimal** Material 3 visual language: soft alabaster paper surfaces, deep slate ink typography, and energetic terracotta-coral accents inspired by tactile stationery and analog dials. Dynamic wallpaper color is disabled (`PickOneTheme` uses curated schemes) so brand identity remains consistent across devices.

---

## Color Tokens

Defined in `app/src/main/java/com/example/ui/theme/Color.kt` and mapped in `Theme.kt`.

### Light Theme

| Role | Token | Hex | Usage |
| --- | --- | --- | --- |
| Primary | `CoralPrimary` | `#DD5336` | App icon, header badge, **Pick One** CTA, winner border/badge |
| On Primary | `Color.White` | `#FFFFFF` | Icons and text on primary coral |
| Primary Container | `CoralContainer` | `#FDE8E3` | Winner result card, winning option row, selected preset chip, top glow |
| On Primary Container | `OnCoralContainer` | `#56180A` | Winner text and high-contrast labels on blush coral |
| Secondary | `InkSecondary` | `#1E242B` | **Add** button and Undo snackbar background |
| Tertiary | `MarigoldTertiary` | `#D99B26` | Shuffle-highlight border and badge |
| Tertiary Container | `MarigoldContainer` | `#FBF0D5` | Active shuffle row highlight, snackbar Undo action |
| Background | `WarmBackground` | `#FAF8F5` | Full-bleed edge-to-edge canvas |
| Surface | `WarmSurface` | `#FFFFFF` | Input field and option cards |
| Surface Container Low | `WarmSurfaceLow` | `#F5F2EC` | Unselected preset chips |
| Surface Container | `WarmSurfaceContainer` | `#F2EFE9` | Empty illustration frame |
| Surface Container High | `WarmSurfaceHigh` | `#EBE6DD` | Disabled CTA, option count pill, shuffle card background |
| Outline | `WarmOutline` | `#D8D2C7` | Shuffling result card border |
| Outline Variant | `WarmOutlineVariant` | `#E8E2D8` | Input border, option row hairlines, preset chip borders |
| On Surface | `WarmOnSurface` | `#1B1B1E` | Primary body and heading text |
| On Surface Variant | `WarmOnSurfaceVariant` | `#635F59` | Subtitles, section headers, secondary icons |
| Error | `ErrorLight` | `#BA1A1A` | Blank/duplicate inline validation message |

### Dark Theme

| Role | Token | Hex |
| --- | --- | --- |
| Primary | `DarkCoralPrimary` | `#FF7A5C` |
| On Primary | `DarkOnCoralPrimary` | `#4A1205` |
| Primary Container | `DarkCoralContainer` | `#6E2414` |
| On Primary Container | `DarkOnCoralContainer` | `#FFDAD1` |
| Secondary | `DarkInkSecondary` | `#DCE2E8` |
| Tertiary | `DarkMarigoldTertiary` | `#F2C45A` |
| Tertiary Container | `DarkMarigoldContainer` | `#5B3F06` |
| Background | `DarkBackground` | `#141416` |
| Surface | `DarkSurface` | `#1C1C20` |
| Surface Container Low | `DarkSurfaceLow` | `#18181B` |
| Surface Container | `DarkSurfaceContainer` | `#232328` |
| Surface Container High | `DarkSurfaceHigh` | `#2D2D33` |
| Outline | `DarkOutline` | `#3F3D43` |
| Outline Variant | `DarkOutlineVariant` | `#2E2C32` |
| On Surface | `DarkOnSurface` | `#F3F0EB` |
| On Surface Variant | `DarkOnSurfaceVariant` | `#ABA69E` |
| Error | `ErrorDark` | `#FFB4AB` |

### Confetti Palette
`#DD5336` (Coral), `#F2C45A` (Marigold), `#4F9D8A` (Sage Teal), `#F6997E` (Soft Peach), `#E86F8A` (Rose), and `#2B3540` (Slate Ink on light mode / `#F3F0EB` Cream on dark mode).

---

## Typography

Fonts are bundled locally in `app/src/main/res/font/` (no runtime Downloadable Fonts required):
- **Display & Headings**: `Bricolage Grotesque` (`bricolage_grotesque.ttf`)
- **UI & Body**: `Plus Jakarta Sans` (`plus_jakarta_sans.ttf`)

| Style | Family | Weight | Size / Line Height | Tracking |
| --- | --- | --- | --- | --- |
| `displayMedium` | Bricolage Grotesque | Bold | `38sp` / `42sp` | `-1.0sp` |
| `headlineLarge` | Bricolage Grotesque | Bold | `32sp` / `36sp` | `-0.8sp` |
| `headlineMedium` | Bricolage Grotesque | Bold | `26sp` / `32sp` | `-0.5sp` |
| `titleLarge` | Bricolage Grotesque | SemiBold | `22sp` / `28sp` | `-0.25sp` |
| `titleMedium` | Plus Jakarta Sans | SemiBold | `16sp` / `22sp` | `0sp` |
| `bodyLarge` | Plus Jakarta Sans | Normal | `16sp` / `24sp` | `0.1sp` |
| `bodyMedium` | Plus Jakarta Sans | Normal | `14sp` / `20sp` | `0.15sp` |
| `labelLarge` | Plus Jakarta Sans | SemiBold | `15sp` / `20sp` | `0.1sp` |
| `labelMedium` | Plus Jakarta Sans | SemiBold | `12sp` / `16sp` | `0.4sp` |
| `labelSmall` | Plus Jakarta Sans | Medium | `11sp` / `14sp` | `0.5sp` |

---

## Shapes & Spacing

- **Spacing grid**: `20.dp` horizontal screen margin, `10–16.dp` vertical section rhythm, `8–12.dp` row/chip spacing.
- **Shapes (`PickOneShapes`)**:
  - `small`: `12.dp`
  - `medium`: `16.dp` (snackbars)
  - `large`: `24.dp` (result card)
  - `extraLarge`: `28.dp`
- **Custom component radii**:
  - Header icon badge & preset chips: `14.dp`
  - Input field, Add button, option cards: `18.dp`
  - Bottom **Pick One** CTA: `20.dp` (`height = 60.dp`)
  - Count badges, status pills, empty-state frame: `CircleShape`

---

## Visual Assets

| Asset | Path | Notes |
| --- | --- | --- |
| Adaptive launcher icon | `res/drawable/ic_launcher_foreground.xml` + `ic_launcher_background.xml` | Solid `#DD5336` background with centered `66.dp` safe-zone white dial (`ic_pick_one_icon.png`). |
| Legacy raster icons | `res/mipmap-{mdpi..xxxhdpi}/ic_launcher.png` & `ic_launcher_round.png` | Generated square and circular-masked PNGs (default `.webp` assets removed). |
| Empty state artwork | `res/drawable/img_empty_choices_1797749110153.jpg` | Flat editorial fan of choice cards framed in a `136.dp` circle. |

---

## Accessibility

- **Touch targets**: All interactive elements (remove `IconButton`, sound toggle `IconButton`, **Clear all** `TextButton`, **Add** button, preset `FilterChip`s, **Pick One** CTA) meet or exceed the `48.dp` minimum touch target.
- **Screen readers**:
  - `ResultCard` declares `liveRegion = LiveRegionMode.Polite` so TalkBack announces the final pick automatically.
  - Every remove button uses `"Remove %1$s"` for clear per-item context.
  - Sound toggle dynamically switches between `"Mute sound effects"` and `"Unmute sound effects"`.
  - Purely decorative icons use `contentDescription = null`.
- **Dynamic font scaling**: All typography uses `sp` units; option rows and result text handle multi-line wrapping with `maxLines = 2` and `TextOverflow.Ellipsis`.
- **Directional icons**: Uses `Icons.AutoMirrored.Rounded.VolumeUp` / `VolumeOff` for proper RTL support.
