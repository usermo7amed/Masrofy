# K12-F4.2.1 — Startup Loading Hardening

## Scope

Harden Android startup loading and SplashScreen release without changing domain or Room behavior.

## Rules

- The Android 12+ system splash is installed before `super.onCreate()`.
- The splash is kept only while the ViewModel reports `Loading`.
- No artificial delay, timer, or fixed startup duration is used.
- `Ready` and `Error` both release the system splash.
- Startup observation is single-owner: a retry cancels a previous initialization/observation job before starting another one.
- Retry is allowed only from the error path.
- Room/repository/use-case logic is unchanged.

## State flow

`Loading -> Ready` opens the app.

`Loading -> Error` releases the splash and exposes retry.

## Verification performed

- `installSplashScreen()` ordering reviewed.
- `setKeepOnScreenCondition` reviewed.
- No artificial startup delay found.
- Initialization job cancellation added to prevent duplicate collectors on retry.
- Domain layer untouched.
