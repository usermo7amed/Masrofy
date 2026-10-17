# Material 3 Expressive — Stage K12-H

## Scope

Elevate app-wide visual polish by replacing the default Material 3 system
typeface with a bundled, Arabic-native font — the single highest-impact,
lowest-risk lever for a more "professional and beautiful" feel across every
screen at once.

## Reference

Reviewed [PixelPlayerHQ/PixelPlayer](https://github.com/PixelPlayerHQ/PixelPlayer)
(`ui/theme/Type.kt`, `Theme.kt`, `Shape.kt`) for what actually differentiates
its look from a stock Material app. Their shape scale is close to plain
Material defaults; the real differentiator is that **every** typography role
(display through label) is rebuilt on a single custom rounded font instead of
the system default. Their font is fetched at runtime through the Google Fonts
downloadable-fonts API, which requires Google Play Services and a network
fetch on first use.

That fetch-based approach doesn't fit Masrofy: the app is local-first by
design (K9's own words — "Masrofy works locally"), and their font (Google
Sans Flex / Montserrat) has no Arabic glyphs anyway, which is this app's
primary script. So the same *idea* — one deliberate custom typeface driving
the whole type scale — was adapted with a different, dependency-free
mechanism.

## Changes

- Bundled **Cairo** (SIL Open Font License) as four static weights —
  Regular/Medium/SemiBold/Bold — instantiated from Google's variable-font
  source and placed under `res/font/`. License text kept at
  `/licenses/Cairo-OFL.txt`. No new Gradle dependency, no Play Services
  requirement, no network fetch: the font renders identically offline and on
  first launch.
- Added `ui/theme/Type.kt`: `CairoFamily` (`FontFamily` with the four
  weights) and `MasrofyTypography`, built from `Typography()`'s own defaults
  with only `fontFamily` (and, for headline/title/label roles, a slightly
  heavier default weight to match Cairo's friendlier character) overridden
  per role. Every size, line height, and letter spacing from the Material 3
  default type scale is preserved untouched.
- `Theme.kt`: `MasrofyTheme` now passes `typography = MasrofyTypography`
  instead of a bare `Typography()`.

## Why this is low-risk

- No screen file was touched. Every `MaterialTheme.typography.*` call across
  every screen picks this up automatically.
- Existing per-`Text` `fontWeight` overrides (e.g. `FontWeight.SemiBold` on
  the Add Expense title) are unaffected — an explicit override on a `Text`
  composable always wins over the role's default weight.
- Sizes/line-heights are the same numbers Material 3 already shipped, so no
  screen's spacing or wrapping changes — only glyph shapes and, for
  headline/title/label roles, weight.

## Verification performed

- Confirmed Cairo's OFL license permits bundling and redistribution.
- Extracted static instances from the variable source with `fonttools`
  and confirmed weight axis values (400/500/600/700) match the named
  instances Google ships (Regular/Medium/SemiBold/Bold).
- Balanced-braces/parens check on `Type.kt` and `Theme.kt`.
- Android/Gradle compilation still requires the Android SDK/toolchain
  environment; this archive has no `gradlew`, consistent with every prior
  K12 stage note.
