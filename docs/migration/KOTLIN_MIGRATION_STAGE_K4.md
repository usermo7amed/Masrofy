# Kotlin Migration — K4

## Scope

K4 establishes the Android UI foundation only. It does not implement the feature screens yet.

## Added

- Jetpack Compose setup with the Compose BOM `2026.06.00`.
- Material 3 theme and the five existing Masrofy visual themes.
- Edge-to-edge `ComponentActivity`.
- Navigation Compose shell with the five top-level destinations.
- Loading and error states driven by `MasrofyViewModel`.
- Arabic labels and Material 3 navigation components.
- K4 structure audit script.

## Deliberate constraints

- No feature screen logic is duplicated from React Native yet.
- No export, backup, OAuth, or Android-specific feature work is introduced in K4.
- Placeholder screens are temporary and are intentionally replaced in K5–K9.

## Validation

The repository currently contains the correct Compose dependencies and source structure. Full Android compilation remains unverified in this environment because a complete Gradle/Android SDK toolchain is not available here.
