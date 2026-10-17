# Material 3 Expressive — Stage K12-C

## Scope

History screen redesign and correctness hardening.

## UI changes

- Replaced date `AssistChip` filters with selected `FilterChip` controls.
- Kept search and category filtering functionally identical.
- Reduced visual weight of repeated cards and standardized larger expressive shapes.
- Improved hierarchy for title, filters, result count, and expense items.
- Kept edit/delete actions explicit and accessible.

## Correctness fixes found during redesign

- Fixed an undefined `displayedExpenses` reference; the real filtered list is `filtered`.
- Invalid custom date ranges now produce an empty result set with validation feedback instead of silently behaving like an unfiltered search.
- The domain filter implementation was not changed; UI only gates invalid custom input before invoking it.

## Validation

- K12-C history structure check: PASS
- No undefined `displayedExpenses` reference: PASS
- Selected FilterChip usage: PASS
- Invalid custom-date guard: PASS
- Domain delete operation still routed through ViewModel: PASS
- No change to financial/domain calculations.

## Android build status

A full Gradle/Compose compilation still requires the Android SDK/toolchain environment. Static/source validation does not claim APK compilation.
