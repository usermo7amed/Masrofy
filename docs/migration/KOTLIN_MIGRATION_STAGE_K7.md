# Kotlin migration — K7: Analytics and weekly summary

## Scope

K7 moves the analytics and weekly-summary behavior from the legacy application into a single domain source of truth and renders it with Jetpack Compose.

## Domain

`AnalyticsDashboard` is the only aggregation entry point used by the new analytics screens. It delegates to the already-tested `ExpenseAnalytics` functions for:

- Current-month total and previous-month comparison.
- Six-month trend.
- Category totals.
- Monthly budget progress.
- Category-budget progress using the active budget cycle.
- Saturday-to-Friday weekly summary.

The domain layer receives an explicit `Instant` and `ZoneId`, so calendar calculations are testable and do not depend on implicit machine time.

## UI

- `InsightsScreen` renders summary values, trend bars, category totals, and budget progress.
- `WeeklyScreen` renders the current Saturday-to-Friday range, total, category totals, and expense list.
- Navigation now points the Insights and Weekly tabs to real screens instead of placeholders.

No third-party chart library was introduced; the six-month trend is rendered with Compose `Canvas` to keep the dependency surface small.

## Validation

- K7 structure audit: PASS.
- Isolated Kotlin compilation of the analytics domain sources: PASS.
- K7 smoke tests: PASS.
- Full Android/Compose/Room compilation remains unverified in the current environment because the Android/Gradle toolchain is not installed there.

## Correctness rules

1. Month and week boundaries use the supplied `ZoneId`.
2. Week starts on Saturday and ends on Friday.
3. The UI does not calculate totals itself; it only renders `AnalyticsDashboard` snapshots.
4. Monthly budget and category budget calculations use the same domain functions as other app features.
5. No analytics operation mutates the stored state.
