# Kotlin Migration K2 Dependency Baseline

This stage intentionally fixes a small, auditable Android toolchain baseline before UI work.

| Component | Version | Purpose |
|---|---:|---|
| Android Gradle Plugin | 9.3.0 | Android build system |
| Kotlin | 2.3.21 | Kotlin compiler/language |
| KSP | 2.3.9 | Room code generation |
| Room 3 | 3.0.1 | Local persistence |
| SQLite bundled | 2.7.0 | Consistent SQLite engine |
| AndroidX Core KTX | 1.19.0 | Android APIs |
| Activity | 1.13.0 | Activity integration |
| kotlinx.serialization JSON | 1.11.0 | Legacy JSON migration |
| kotlinx.coroutines Android | 1.10.2 | Async database work |

## Safety rules

- Do not replace Room 3 with Room 2 artifacts in this project.
- Do not bypass the BundledSQLiteDriver without a deliberate compatibility review.
- Do not migrate the private AsyncStorage SQLite schema by guessing its internal tables.
- Legacy migration must enter through the validated JSON representation until a real-device migration test proves a direct storage migration is safe.
- Category references are protected by database foreign keys. Deleting a referenced category must fail instead of orphaning expenses or budgets.
- The version numbers above are a baseline, not permission to upgrade dependencies independently. Any upgrade must pass the full K2+ validation suite and a clean Android build.
