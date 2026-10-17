from pathlib import Path
root=Path(__file__).resolve().parents[1]
p=root/'app/src/main/java/com/masrofy/app/ui/screens/HistoryScreen.kt'
s=p.read_text()
checks={
 'filtered_declared':'val filtered = remember(' in s,
 'filtered_rendered':'items(filtered, key = Expense::id)' in s,
 'filtered_count':('${filtered.size} مصروف' in s) or ('saved_expense_count' in s),
 'no_undefined_displayedExpenses':'displayedExpenses' not in s,
 'filter_chip':'FilterChip(' in s,
 'expressive_shapes':'MaterialTheme.shapes.large' in s,
 'custom_dates_check':'customDatesValid' in s,
 'domain_delete':'viewModel.deleteExpense(' in s,
}
for k,v in checks.items(): print(f'{k}: {"PASS" if v else "FAIL"}')
raise SystemExit(0 if all(checks.values()) else 1)
