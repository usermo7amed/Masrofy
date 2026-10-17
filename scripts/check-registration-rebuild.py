from pathlib import Path
root = Path(__file__).resolve().parents[1]
add = (root/'app/src/main/java/com/masrofy/app/ui/screens/AddExpenseScreen.kt').read_text(encoding='utf-8')
home = (root/'app/src/main/java/com/masrofy/app/ui/screens/HomeScreen.kt').read_text(encoding='utf-8')
nav = (root/'app/src/main/java/com/masrofy/app/ui/navigation/MasrofyNavHost.kt').read_text(encoding='utf-8')
checks = {
    'home_record_button': 'Button(onClick = onAddExpense' in home,
    'home_to_add_route': 'onAddExpense = { navController.navigate(MasrofyDestination.Add.route) }' in nav,
    'persistent_bottom_save': 'bottomBar = {' in add and 'save_expense' in add,
    'save_above_keyboard': 'Modifier.imePadding()' in add,
    'add_calls_viewmodel': 'viewModel.addExpense(expense)' in add,
    'edit_calls_viewmodel': 'viewModel.updateExpense(expense)' in add,
    'success_returns': 'result.onSuccess' in add and 'onFinished()' in add,
    'monthly_card_removed': 'monthTotal' not in add and 'new_expense' not in add,
    'progressive_optional_fields': 'AnimatedVisibility(showDate)' in add and 'AnimatedVisibility(showNote)' in add,
}
for name, ok in checks.items():
    print(f'{name}: {"PASS" if ok else "FAIL"}')
if not all(checks.values()):
    raise SystemExit(1)
