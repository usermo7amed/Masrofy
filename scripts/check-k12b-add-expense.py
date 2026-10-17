from pathlib import Path

root = Path(__file__).resolve().parents[1]
ui = (root / 'app/src/main/java/com/masrofy/app/ui/screens/AddExpenseScreen.kt').read_text(encoding='utf-8')
checks = {
    'hero_amount': 'fontSize = 38.sp' in ui and 'primaryContainer' in ui,
    'expressive_shapes': 'MaterialTheme.shapes.extraLarge' in ui and 'MaterialTheme.shapes.large' in ui,
    'tonal_category': 'FilledTonalButton' in ui,
    'secondary_chips': 'AssistChip' in ui,
    'animated_optional_fields': 'AnimatedVisibility' in ui,
    'balance_guard': 'balanceBlocked' in ui and 'availableBalance' in ui,
    'save_gate': 'canSave' in ui and 'saving' in ui,
    'domain_calls_unchanged': 'viewModel.addExpense(expense)' in ui and 'viewModel.updateExpense(expense)' in ui,
    'success_haptic': 'performHapticFeedback' in ui,
}
for key, ok in checks.items():
    print(f'{key}: ' + ('PASS' if ok else 'FAIL'))
if not all(checks.values()):
    raise SystemExit(1)
