#!/usr/bin/env python3
from pathlib import Path
import sys

root = Path(__file__).resolve().parents[1]
checks = {
    "core category operations": root / "core/src/main/kotlin/com/masrofy/core/domain/ExpenseOperations.kt",
    "settings use cases": root / "core/src/main/kotlin/com/masrofy/core/usecase/ExpenseUseCases.kt",
    "settings ViewModel operations": root / "app/src/main/java/com/masrofy/app/ui/state/MasrofyViewModel.kt",
    "settings screen": root / "app/src/main/java/com/masrofy/app/ui/screens/SettingsScreen.kt",
    "settings navigation": root / "app/src/main/java/com/masrofy/app/ui/navigation/MasrofyNavHost.kt",
    "K8 tests": root / "core/src/test/kotlin/com/masrofy/core/K8SettingsTests.kt",
}
missing = [name for name, path in checks.items() if not path.is_file()]
if missing:
    print("K8 structure audit: FAIL")
    for name in missing:
        print(f"- missing: {name}")
    sys.exit(1)

ops = (checks["core category operations"]).read_text()
required = ["fun addCategory", "fun setMonthlyBudget", "fun setCategoryBudget", "fun startBudgetCycle", "fun setTheme"]
for token in required:
    if token not in ops:
        print(f"K8 structure audit: FAIL (missing {token})")
        sys.exit(1)

screen = checks["settings screen"].read_text()
for token in ["BalanceCard", "BudgetCard", "AddCategoryDialog", "CategoryBudgetDialog", "ThemeSection"]:
    if token not in screen:
        print(f"K8 structure audit: FAIL (missing {token})")
        sys.exit(1)

print("K8 structure audit: PASS")
