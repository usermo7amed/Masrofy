# Kotlin Migration — Stage K11-B

## Scope

This stage hardens Android back behavior and startup/process-recreation boundaries.

### Back behavior

- On onboarding pages after page 0, Android Back moves to the previous onboarding page.
- On onboarding page 0, Back is not intercepted, so Android's normal activity behavior applies.
- On an expense edit route, Android Back pops the edit route and returns to history.
- Top-level tabs do not intercept Back; Android keeps its normal top-level behavior.

### State restoration boundary

- Domain/application data is restored from Room through the ViewModel/repository.
- Compose UI state uses `rememberSaveable` where applicable.
- Navigation uses `rememberNavController()`, which is saveable across configuration recreation.
- No large domain state is serialized into the Activity saved-state Bundle.

## Important limitation

A real process-death test still requires an Android emulator/device. This stage therefore does not claim a full process-death validation without an Android runtime.

## Validation

- K11-B source audit: PASS
- No broad storage permission introduced.
- Back handlers are scoped only to states that require custom behavior.
