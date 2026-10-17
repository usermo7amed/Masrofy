# K12-F3 — Expressive Onboarding

## Scope

Redesign onboarding while preserving the existing onboarding completion use case.

## Changes

- Expressive large rounded container for each onboarding page.
- Stronger title/body hierarchy.
- Explicit page progress indicator.
- Saved current pager page with `rememberSaveable`.
- Prevent duplicate completion requests while the completion write is running.
- Show completion failure without losing the current onboarding page.
- Preserve Back navigation between pages.
- Preserve Skip and final completion behavior.

## Invariants

- `MasrofyViewModel.completeOnboarding()` remains the only completion write path.
- No Room or repository access was added to the UI.
- No artificial startup delay was introduced.
- Existing `onboardingCompleted` routing remains unchanged.

## Verification

- Source structure reviewed.
- Existing material-icons dependency is already present.
- Archive integrity verified after packaging.
- Android/Gradle compilation remains pending until the project is built in Android Studio.
