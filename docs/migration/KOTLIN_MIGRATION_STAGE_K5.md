# Kotlin Migration Stage K5 — Add Expense

## Scope

K5 implements the first production Compose screen: quick expense entry.

The screen preserves the legacy app's core behavior while using the Kotlin architecture:

`Compose -> ViewModel -> Use Case -> Domain -> Repository -> Room`

## Implemented

- Amount input with Arabic and Latin digit normalization.
- Positive finite amount validation.
- Category selection from persisted categories.
- Optional note.
- Optional date in `YYYY-MM-DD` format.
- Future-date rejection using the device's local date.
- Expense timestamps stored as `Instant`.
- Available-balance precheck when balance mode is enabled.
- Domain-level balance enforcement remains authoritative; UI validation is only an early user feedback layer.
- New expense IDs use UUID.
- Successful save clears the entry form.
- Selected category becomes the new default category, matching the legacy app behavior.
- Operation failures are returned as `Result` and do not replace the entire loaded UI state with an error screen.

## Deliberate limitation

Editing an existing expense is intentionally deferred to K6. K5 only implements creation.

## Validation

- K5 structure audit: PASS.
- K5 coroutine usage audit: PASS.
- Core/domain Kotlin compilation with `kotlinc`: PASS.
- K5 domain smoke tests: PASS.
- Full Android/Compose/Room compilation is not verified in this environment because the Android SDK/Gradle dependency cache is unavailable here.
