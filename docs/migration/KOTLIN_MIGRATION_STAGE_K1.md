# Masrofy Kotlin Migration — Stage K1

## Goal

Move the business/domain layer from the React Native implementation to pure Kotlin without introducing Android UI, Room, Compose, or native services yet.

## Covered rules

- Expense identity and validation
- Available-balance session semantics
- Add/edit/delete balance calculations
- Protection for old expenses when a new balance session starts
- Category deletion safety
- Saturday-Friday week definition
- Local-time month boundaries using `ZoneId`
- Monthly and weekly aggregations
- Category totals and budget progress
- Arabic number normalization
- State normalization and validation
- CSV template defaults
- Theme state invariants

## Design decision

The Kotlin domain layer intentionally uses `Instant` for stored timestamps and converts to `LocalDate`/`ZonedDateTime` only at the boundary where a calendar concept is required. This prevents UTC string slicing errors from the previous implementation.

## Not included yet

- Android app module
- Jetpack Compose UI
- Room database
- DataStore/preferences
- File picker and sharing
- PDF/CSV rendering
- OAuth/deep links
- Android build configuration

Those are separate stages so failures can be isolated.
