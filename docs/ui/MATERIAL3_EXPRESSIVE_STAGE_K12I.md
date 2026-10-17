# Material 3 Expressive — Stage K12-I

## Reference

Reviewed the Material 3 coding-rules document supplied by the user (originally
written for another app, "Color Calendar"). Audited Masrofy against the
concrete, checkable rules in it — hardcoded hex colors outside the theme
file, hardcoded `RoundedCornerShape(x.dp)` outside the theme file, custom
sub-48dp touch targets, and consistent `MaterialTheme.colorScheme` /
`MaterialTheme.typography` usage — and found the codebase already clean on
all of those (zero hits outside `ui/theme/`, no custom-sized interactive
elements; standard M3 components already enforce the 48dp minimum touch
target internally). The real, actionable gaps were elsewhere, driven by the
user's specific priorities: language/direction correctness, functional color
use, and — the most concrete ask — a genuinely fast, one-handed "record an
expense" flow.

## Changes

### 1. One-handed quick entry (the main ask)
`AddExpenseScreen` — recording an expense used to require: open the screen,
tap the amount field, wait for the keyboard, type, then either scroll or
already be scrolled to reach Save.
- The amount field now grabs focus and opens the keyboard automatically the
  instant the screen appears (`FocusRequester` + `LocalSoftwareKeyboardController`
  in a `LaunchedEffect(editingId)`), for both add and edit.
- The Save button (and the Clear-fields action) moved out of the scrollable
  form into a **pinned bottom bar** that never scrolls away — a `Surface`
  with `shadowElevation` sitting below a `weight(1f)` scrollable
  `ResponsiveContent`, inside a `Column` with `.imePadding()` applied at the
  outer level so the whole bar rides up and stays glued just above the
  keyboard. Save is now reachable with one thumb at all times, keyboard
  open or not, scrolled or not.

### 2. Text direction / language
Only two screens (`AddExpenseScreen`, `HistoryScreen`) were forcing RTL
layout direction; every other screen — Insights, Weekly, Settings,
Onboarding, the missing-expense error screen, and the nav shell itself —
relied on the *device's* system locale. On a phone set to a non-Arabic
system language, those screens would silently mirror against their own
Arabic text (wrong icon/chip order, wrong nav direction) even though the
app's UI is 100% Arabic. Fixed once, centrally: `MasrofyTheme` now wraps its
`content` in `CompositionLocalProvider(LocalLayoutDirection provides
LayoutDirection.Rtl)`, so every screen is correct regardless of device
locale. (The two screens with their own local override still work — a
nested provider setting the same value is a harmless no-op — but are now
redundant and can be trimmed in a later pass.)

### 3. Color that carries meaning
`tertiary`/`onTertiary` in the color scheme were mapped to `palette.primary`/
`onPrimary` — i.e. a spare role duplicating the brand color, doing nothing.
Meanwhile `MasrofyPalette.success` (defined in all 5 palettes) was never
referenced anywhere. Added `onSuccess` to the palette (all 5 themes) and
remapped `tertiary = palette.success` / `onTertiary = palette.onSuccess`.
Wired it into the two places that actually have a "good vs. over" state to
report — the monthly and per-category budget progress bars in
`InsightsScreen` (`BudgetCard`, `CategoryBudgetsCard`): red when over
budget (unchanged, `error`), and now a distinct green (`tertiary`) instead
of the generic brand purple (`primary`) when within budget. Confirmed
`colorScheme.tertiary` had zero prior usages anywhere in the app, so this
carried no regression risk.

## Invariants preserved

- No ViewModel/repository/domain code touched.
- Save button's `onClick` body (expense construction, haptic feedback,
  success/error messaging, field-clearing) is byte-for-byte the same code,
  only its container moved.
- `paddingValues` from the Scaffold is still applied exactly once, now at
  the outer `Column` instead of inside `ResponsiveContent`.
- Every other screen's per-`Text` explicit color/weight overrides still win
  over the theme defaults, as before.

## Verification performed

- Balanced-parens/braces check on every edited file.
- Grep audit: `Color(0x...)` and `RoundedCornerShape(...dp)` outside
  `ui/theme/` → zero hits (already compliant).
- Grep audit: custom `IconButton`/`FAB` size overrides → zero hits (stock
  M3 components already meet the 48dp target).
- Confirmed `colorScheme.tertiary` had no existing call sites before this
  change (zero-risk remap).
- Confirmed both `OnboardingScreen` and `MasrofyNavHost` are composed
  inside `MasrofyTheme` in `MainActivity`, so the new global RTL provider
  reaches both the pre-onboarding flow and the main app.
- Android/Gradle compilation still requires the Android SDK/toolchain
  environment; this archive has no `gradlew`, consistent with every prior
  K12 stage note.
