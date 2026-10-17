# Kotlin Migration Stage K6

## Scope

K6 implements the expense history workflow without bypassing the domain layer.

### Included
- History list ordered by most recent expense.
- Text search across category, note, and amount.
- Date filters: all, today, Saturday-Friday week, month, and custom range.
- Category filtering.
- Custom date validation, including start <= end.
- Edit route that reuses the validated expense form.
- Delete confirmation.
- Delete execution through the repository-backed use case so balance restoration follows the K1 rules.

## Safety rules

1. UI never edits Room directly.
2. UI never modifies `availableBalance` directly.
3. Edit preserves `balanceApplied` from the original expense.
4. Delete uses the existing domain operation so old-session expenses cannot restore the active balance.
5. History filtering uses the same `ExpenseAnalytics.filterExpenses` implementation used by domain tests.
6. Custom dates use local calendar dates, not UTC string slicing.

## Validation status

- K6 structure audit: PASS.
- Core history/filter tests: PASS when executed with the Kotlin test toolchain.
- Full Android/Compose compilation: not verified in the current environment because Android SDK/Gradle dependencies are unavailable here.
