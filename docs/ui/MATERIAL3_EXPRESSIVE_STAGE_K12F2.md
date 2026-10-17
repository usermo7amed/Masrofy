# K12-F2 — Splash and Startup Hardening

## Scope

Harden the Android system splash and the transition into the Compose UI without changing business logic.

## Changes

- Keep `installSplashScreen()` before `super.onCreate()`.
- Keep the system splash only while the ViewModel is in `Loading`.
- Do not introduce an artificial startup delay.
- Release the splash on both `Ready` and `Error` so failures are visible instead of trapping the user on the splash screen.
- Match the Android splash/post-splash resource theme to the app's light and dark startup backgrounds.
- Keep the existing Compose loading/error UI as the post-splash fallback.

## Safety rules

- Never use a timer to hide the splash.
- Never keep the splash indefinitely while waiting for a non-critical operation.
- Initialization failures must leave the splash and show the existing error/retry UI.
- Business logic, Room, repositories and use cases are untouched.

## Verification target

Static checks can confirm ordering and state conditions. A real Android 12+ emulator/device build is still required to verify the first-frame transition and process-death behavior.
