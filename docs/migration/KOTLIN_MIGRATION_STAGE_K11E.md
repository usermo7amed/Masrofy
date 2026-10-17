# Kotlin Migration — Stage K11-E

## Scope

Process-death, state-restoration, and write-concurrency hardening before Android build verification.

## Implemented

- `MasrofyViewModel` receives a `SavedStateHandle` through `AbstractSavedStateViewModelFactory`.
- UI draft fields already use Compose `rememberSaveable`, so normal Activity recreation does not require serializing the entire domain state into the Activity Bundle.
- Domain/application data is restored from Room through the repository/ViewModel.
- All ViewModel write operations are serialized through one coroutine `Mutex`, preventing concurrent UI events from interleaving state transitions.
- Existing Room write transactions remain the final atomicity boundary for multi-table changes.
- OAuth/deep-link callbacks remain isolated in `OAuthCallbackActivity`; the main Activity does not retain arbitrary incoming URI data.

## Double-submit rule

The save action disables itself while a request is in flight. The ViewModel also serializes writes, so two concurrent calls cannot overlap. Process death does not replay a completed Android click event.

## State-restoration boundary

- Room: durable application/domain data.
- ViewModel + SavedStateHandle: small transient state that must survive Activity recreation/process recreation.
- `rememberSaveable`: small screen/form state.
- Navigation state: managed by Navigation Compose.

Large domain collections are never copied into saved-instance state.

## Validation boundary

- K11-E source hardening audit: PASS
- Stale placeholder references: NONE
- Android process-death runtime test: UNVERIFIED until an emulator/device build is available.
- Room/Compose compilation: UNVERIFIED until Gradle + Android SDK are available.
