# Kotlin Migration Stage K11

## Scope
- AndroidX SplashScreen integration for startup.
- Persisted onboarding gate backed by the existing Room state.
- Three-page Compose onboarding with skip/next/finish.
- Successful expense creation gives Android confirmation haptic feedback.
- Existing Navigation Compose back-stack behavior remains authoritative; edit routes pop normally.

## Startup flow
1. Android splash is shown immediately by the SplashScreen API.
2. Splash remains visible while `MasrofyUiState` is `Loading`.
3. Room initialization/observation completes.
4. If onboarding is incomplete, onboarding is shown.
5. Otherwise the main navigation graph is shown.

## Safety rules
- Onboarding completion is persisted through a domain use case, not by directly mutating Room from Compose.
- Skipping onboarding has the same persisted completion semantics as finishing it.
- Expense haptics are emitted only after a successful add operation.
- No network dependency was introduced.
- No broad storage permission was introduced.

## Verification
- Source/static audit required.
- Full Android/Compose/Room build remains environment-dependent until an Android SDK + Gradle environment is available.
