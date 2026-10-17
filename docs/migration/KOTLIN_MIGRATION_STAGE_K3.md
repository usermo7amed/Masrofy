# Masrofy Kotlin Migration — Stage K3

## Scope

K3 introduces the application data flow without introducing the Compose UI:

`Room -> Repository -> Domain Use Cases -> ViewModel -> StateFlow`

## Rules

1. Multi-table expense changes are atomic.
2. Business rules remain in `core` and never depend on Android or Room.
3. The Room repository is the only Android-side implementation of `MasrofyRepository`.
4. `updateState` reads and writes inside one Room write transaction, preventing stale-read balance races.
5. Normal expense edits do not delete/reinsert the full expense table; the repository persists deltas.
6. Full replacement is reserved for initialization/recovery/import flows.
7. UI observes immutable `StateFlow`; UI code does not write directly to Room.
8. ViewModel operations run in `viewModelScope` and expose explicit Loading/Ready/Error states.

## Validation

The core module compiles with the local Kotlin compiler plus the bundled coroutines jar.
The Android/Room module was not compiled in this environment because Gradle/Android SDK and the project dependency cache are not available here. That is intentionally recorded as unverified rather than reported as a pass.
