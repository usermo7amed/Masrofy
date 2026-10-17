# Masrofy UI & Function Audit — K13 Hardening

## Fixed in this pass

- History screen now refreshes its reference time every minute so date filters do not remain tied to a stale instant while the screen stays open.
- History category filter resets to `All` when a previously selected category disappears after an import or settings change.
- Edit-expense screen now exposes an explicit in-app Back action instead of relying only on the system back gesture/button.
- Settings category actions were reorganized so action buttons do not compete with the category name on narrow screens.
- Monthly-budget actions now stack vertically on narrow phones and remain side-by-side on wider layouts.
- Backup/CSV/PDF/share action groups now switch to a vertical layout on narrow phones to avoid cramped Arabic labels and touch targets.
- Weekly screen no longer shows an empty `Expenses` section heading when there are no weekly expenses.
- Category-budget analytics explicitly ignores zero-budget entries when rendering progress bars, preventing meaningless full bars for categories without a budget.
- Removed stale `.kt.bak` and temporary checker files that could confuse maintenance.

## Validation performed

- All existing project structure audits in `scripts/check-*.py` pass.
- Kotlin source delimiter sanity check passed for all 60 Kotlin files.
- No stale `.kt.bak` or `.tmp` checker files remain.

## Build limitation

This archive does not contain `gradlew`/Gradle Wrapper files, and the validation environment does not have Gradle installed. A full Android/Compose compile was therefore not executable in this environment. The changes were kept within the existing APIs and the project's structural checks were rerun after editing.
