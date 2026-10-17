# Material 3 Expressive — Stage K12-G

## Scope

Close the remaining responsive-layout gap left after K12-A..F. Navigation
(`MasrofyNavHost`) already switched between `NavigationBar` and
`NavigationRail` at the 840dp breakpoint, and History/Insights/Weekly/Settings
already used the shared `ResponsiveContent` / `ResponsiveLazyColumn` /
`ResponsiveTwoPane` helpers in `ui/layout/ResponsiveLayout.kt`. Add Expense,
Onboarding, and the missing-expense error screen did not use those helpers
and had no (or only a manual, one-off) width constraint, so their content
stretched edge-to-edge with no visual ceiling on tablets and unfolded
foldables.

## Changes

- **AddExpenseScreen**: replaced the manual `widthIn(max = 720.dp)` +
  `align(TopCenter)` wrapper with `ResponsiveContent` (adds the same adaptive
  horizontal padding used elsewhere once width passes the expanded
  breakpoint). The form content is now split with `ResponsiveTwoPane`:
  amount hero + category card in the first pane, date/note toggles + month
  total in the second pane. Below 760dp width the two panes stack exactly as
  a single column, unchanged from before. Save/Clear stay full-width below
  both panes as the single primary action, per the K12-B design rule.
- **OnboardingScreen**: outer `Column` replaced with `ResponsiveContent`
  (`maxContentWidth = 720.dp`, `fillMaxHeight()` so the pager keeps filling
  available space and `SpaceBetween` still works). Pager, dots, and buttons
  no longer stretch full-bleed on large screens.
- **MissingExpenseScreen**: replaced the unconstrained `Column` with
  `ResponsiveContent` (`maxContentWidth = 480.dp`, `Center` arrangement,
  `fillMaxHeight()`), keeping the error text at a readable line length and
  centered instead of stretching across a tablet screen.

## Invariants preserved

- No ViewModel, use-case, Room, or repository code touched.
- `AddExpenseScreen`: amount/date/category/balance validation, haptic on
  success, save/update routing, and cleared-fields-after-add behavior are
  unchanged — only the container composables around the existing calls
  moved; no business logic line was edited.
- `OnboardingScreen`: `completeOnboarding()` remains the only completion
  write path; Back/Skip/pager-state behavior unchanged.
- `MissingExpenseScreen`: still receives the same `title`/`subtitle`/
  `paddingValues` and renders the same two `Text` composables.
- Bottom navigation vs. navigation rail switch (`MasrofyNavHost`) was
  already correct and was not modified.

## Verification performed

- Every edited file's parenthesis/brace counts are balanced.
- Full manual review of each changed file end-to-end (composable tree,
  imports, closures) — every local `var`/`val` referenced from a moved
  block is still in the same function scope.
- Unused imports (`widthIn` in AddExpenseScreen) removed; new imports
  (`ResponsiveContent`, `ResponsiveTwoPane`, `fillMaxHeight`, `TextAlign`
  where needed) added.
- Android/Gradle compilation still requires the Android SDK/toolchain
  environment; this archive has no `gradlew`, consistent with every prior
  K12 stage note.
