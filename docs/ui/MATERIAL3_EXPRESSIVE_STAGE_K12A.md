# Material 3 Expressive — Stage K12-A

## Scope

This stage establishes the app-wide Material 3 Expressive foundation without changing business behavior.

### Changes

- Material 3 upgraded to `1.5.0-alpha25`, the current alpha line that exposes Material 3 Expressive APIs.
- Replaced the root `MaterialTheme` wrapper with `MaterialExpressiveTheme`.
- Enabled `MotionScheme.expressive()` globally.
- Added an expressive shape scale with larger container radii.
- Preserved Masrofy's existing palette choices and light/dark behavior.
- Added tertiary roles so expressive components have a complete color system.

## Why this is separate from the screen redesign

Changing the theme globally first lets every subsequent screen use the same expressive tokens. Screen-specific redesigns will then use expressive components rather than hard-coded visual values.

## Important risk

`1.5.0-alpha25` is an alpha dependency. The stable Material 3 line is `1.4.0` as of this migration stage. The alpha is intentional because the expressive theming APIs are in the 1.5 alpha line. This stage therefore requires a real Gradle/Android build before proceeding to broad UI migration.

## Review of current UI

- Add Expense: functional, but visually card-heavy and uses a standard outlined category button; candidate for expressive input/button treatment.
- History: functional; candidate for expressive list items, search/filter chips, and swipe/confirm affordances.
- Insights: functional; candidate for expressive cards, charts, and section hierarchy.
- Weekly: functional; candidate for expressive summary cards and list items.
- Settings: functional but dense; candidate for grouped sections, expressive list items, segmented controls, and dialogs.
- Onboarding: functional; candidate for expressive pager, shapes, and motion.
- Bottom navigation: functional; should be redesigned only after the theme foundation is verified.

No domain or persistence behavior is intentionally changed in K12-A.
