# UI Restructure K16

## Scope
Reviewed the main application screens against the Settings page pattern:
- screen hierarchy and visual grouping
- consistent spacing and content widths
- cards/surfaces and section separation
- narrow-screen behavior
- language direction consistency
- empty and error states

## Changes
- Added shared `ScreenPrimitives.kt` with `AppScreenHeader`, `AppSectionCard`, and `AppSectionTitle`.
- Standardized Add Expense, History, Insights, and Weekly page headers with semantic icons and consistent hierarchy.
- Grouped History search/filter controls into a single section card instead of scattering independent controls.
- Added explicit section titles to Insights and Weekly content blocks.
- Removed forced RTL from Theme and individual Add Expense/History screens; the global language provider now controls RTL/LTR.
- Kept onboarding and empty/error states as dedicated patterns because their interaction model is different from settings/data screens.
- Preserved existing Material 3 Expressive shapes, theme-based chart colors, and existing data operations.

## Validation
All existing structure checks under `scripts/check-*.py` pass after the changes, including language, settings, add-expense, history, and export/import checks.

## Limitation
No Gradle wrapper is included in the source project and Gradle is not installed in the current execution environment, so a full Android build/emulator screenshot pass could not be performed here.
