#!/usr/bin/env python3
from pathlib import Path

root = Path(__file__).resolve().parents[1]
checks = {
    "History screen exists": (root / "app/src/main/java/com/masrofy/app/ui/screens/HistoryScreen.kt").exists(),
    "History route is wired": 'composable(MasrofyDestination.History.route)' in (root / "app/src/main/java/com/masrofy/app/ui/navigation/MasrofyNavHost.kt").read_text(),
    "Edit route exists": 'composable("edit/{expenseId}")' in (root / "app/src/main/java/com/masrofy/app/ui/navigation/MasrofyNavHost.kt").read_text(),
    "Add screen supports editing": 'editingExpense: Expense? = null' in (root / "app/src/main/java/com/masrofy/app/ui/screens/AddExpenseScreen.kt").read_text(),
    "Delete confirmation exists": 'AlertDialog(' in (root / "app/src/main/java/com/masrofy/app/ui/screens/HistoryScreen.kt").read_text(),
    "Filter uses domain analytics": 'ExpenseAnalytics.filterExpenses(' in (root / "app/src/main/java/com/masrofy/app/ui/screens/HistoryScreen.kt").read_text(),
}
failed = [name for name, ok in checks.items() if not ok]
if failed:
    print("K6 structure audit: FAIL")
    for name in failed:
        print(f"- {name}")
    raise SystemExit(1)
print("K6 structure audit: PASS")
for name in checks:
    print(f"- {name}")
