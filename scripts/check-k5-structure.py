from pathlib import Path

root = Path(__file__).resolve().parents[1]
core = root / "core/src/main/kotlin/com/masrofy/core"
app = root / "app/src/main/java/com/masrofy/app"

required = [
    core / "util/ExpenseDateInput.kt",
    core / "usecase/ExpenseUseCases.kt",
    app / "ui/screens/AddExpenseScreen.kt",
    app / "ui/state/MasrofyViewModel.kt",
]
for path in required:
    assert path.exists(), f"missing: {path}"

usecases = (core / "usecase/ExpenseUseCases.kt").read_text()
assert "defaultCategory = expense.category" in usecases

vm = (app / "ui/state/MasrofyViewModel.kt").read_text()
assert "Result<Unit>" in vm
assert "_uiState.value = MasrofyUiState.Error(message" not in vm

screen = (app / "ui/screens/AddExpenseScreen.kt").read_text()
for token in ["InputNormalization.normalizeNumberInput", "ExpenseDateInput.isValidPastOrToday", "viewModel.addExpense", "balanceModeEnabled", "UUID.randomUUID"]:
    assert token in screen, f"missing K5 behavior: {token}"

print("K5 structure audit: PASS")
