# Project Build and Compilation Fix Plan

This plan aims to resolve the build failures and compilation errors in the "Masrouf" project.

## User Review Required

- **Offline Mode**: The build failed because it couldn't download dependencies in offline mode. I will attempt to run Gradle without the offline flag if possible, or ensure all dependencies are correctly declared.
- **API Level**: Several `java.time` calls require API level 26, but `minSdk` is 24. I will enable library desugaring to support these on older devices.

## Proposed Changes

### Core Module

#### [ExpenseDateInput.kt](file:///run/media/mohamed/AHMUD/000_Storage/30_PROJECTS/34_Building Apks/Masrouf/core/src/main/kotlin/com/masrofy/core/util/ExpenseDateInput.kt)
- No changes needed here, but I will use its `parse` method instead of `parseIsoDate`.

---

### App Module

#### [build.gradle.kts](file:///run/media/mohamed/AHMUD/000_Storage/30_PROJECTS/34_Building Apks/Masrouf/app/build.gradle.kts)
- Enable `coreLibraryDesugaring` to support `java.time` on API < 26.
- Add `com.android.tools:desugar_jdk_libs` dependency.

#### [HomeScreen.kt](file:///run/media/mohamed/AHMUD/000_Storage/30_PROJECTS/34_Building%20Apks/Masrouf/app/src/main/java/com/masrofy/app/ui/screens/HomeScreen.kt)
- Fix `Unresolved reference 'parseIsoDate'` by changing it to `parse`.
- Handle `HapticFeedbackConstants.CONFIRM` for API < 30 by using a fallback or version check.
- Remove unused imports.

---

### Project Configuration

#### [.aiexclude](file:///run/media/mohamed/AHMUD/000_Storage/30_PROJECTS/34_Building Apks/Masrouf/.aiexclude)
- [x] Already created to exclude sensitive and unnecessary files.

## Verification Plan

### Automated Tests
- Run `:app:assembleDebug` to verify the build completes.
- Run `:app:lintVitalAnalyzeRelease` to verify the original issue is resolved.

### Manual Verification
- Check the code for any remaining `java.time` related warnings using `analyze_file`.
