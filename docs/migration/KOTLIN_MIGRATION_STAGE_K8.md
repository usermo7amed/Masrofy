# K8 — Settings, categories, budgets, balance, and theme

## Implemented
- Add and remove categories using domain operations.
- Prevent deletion of categories used by existing expenses.
- Set monthly budget.
- Set/remove per-category budgets (`0` removes the budget).
- Start a new budget cycle without deleting historical expenses.
- Enable/disable available-balance mode.
- Set available balance with validation.
- Persist light/dark theme state while preserving the last light theme.
- Native Compose settings screen wired to the existing ViewModel and Room repository path.

## Invariants
- UI never mutates Room directly.
- All settings mutations go through domain operations and `StateValidator`.
- Category deletion cannot create orphaned expense or budget data.
- Budget cycle changes only the cycle timestamp; historical expenses remain intact.
- Disabling balance mode clears `balanceApplied` on expenses, matching the legacy application rule.

## Validation status
- K1-K7 core behavior retained.
- K8 structure audit is local/static.
- Full Android/Compose compilation still requires an Android SDK/Gradle environment.
