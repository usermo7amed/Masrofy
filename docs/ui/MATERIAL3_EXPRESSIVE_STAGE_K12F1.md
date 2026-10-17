# K12-F1 — Navigation and Bottom Navigation

## Scope

Refine top-level navigation to match the Material 3 Expressive visual language without changing routes or screen behavior.

## Changes

- Top-level destinations now define selected and unselected icons.
- Selected destinations use Filled icons; unselected destinations use Outlined icons.
- NavigationBar uses the existing Expressive color scheme through `surfaceContainer` and `secondaryContainer`.
- Navigation state behavior remains `launchSingleTop + restoreState + saveState`.
- The edit route continues to hide the bottom navigation.
- No route names were changed.

## Functional invariants

- Add remains the start destination.
- History still opens the edit route.
- Edit route still returns with Back.
- Missing expenses still use `MissingExpenseScreen`.
- Analytics and Weekly still build their existing domain snapshots.
- Settings remains reachable from the top-level navigation.

## Verification limitation

This project archive does not contain `gradlew`, so a local Gradle compile cannot be executed from the archive itself. Android Studio/Gradle environment verification remains required before declaring compile/runtime PASS.
