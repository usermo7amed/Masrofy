# K12-F4.1 — Empty States

## Scope

Introduced one reusable Material 3 Expressive empty-state component and applied it to the main data-empty contexts.

## Contexts

- History with no saved expenses.
- History search with no matching results.
- History filters with no matching results.
- Analytics with insufficient data.
- Weekly view with no expenses.

## UX rule

Empty is not an error. Empty states use neutral/surface-container styling; error colors remain reserved for actual failures.

## Data rule

No domain, repository, Room, or calculation logic was changed. The UI only selects the appropriate empty-state message from existing state.

## Verification

- Changed Kotlin files have balanced braces and parentheses.
- Gradle compile is not claimed here because the project archive has no `gradlew` wrapper.
