from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
ui = ROOT / 'app/src/main/java/com/masrofy/app/ui'
checks = {
    'shared_primary_system': 'secondary = palette.primary,' in (ui/'theme/Theme.kt').read_text(),
    'quiet_surfaces': 'surface = Color(0xFFF8F2FC)' in (ui/'theme/Color.kt').read_text(),
    'active_nav_primary_indicator': 'indicatorColor = MaterialTheme.colorScheme.primaryContainer' in (ui/'navigation/MasrofyNavHost.kt').read_text(),
    'active_nav_content': 'selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer' in (ui/'navigation/MasrofyNavHost.kt').read_text(),
    'weekly_kpi_primary': 'color = MaterialTheme.colorScheme.primaryContainer' in (ui/'screens/WeeklyScreen.kt').read_text(),
    'weekly_kpi_content': 'color = MaterialTheme.colorScheme.onPrimaryContainer' in (ui/'screens/WeeklyScreen.kt').read_text(),
    'budget_semantic_success': 'MaterialTheme.colorScheme.tertiary' in (ui/'screens/InsightsScreen.kt').read_text(),
    'budget_semantic_error': 'MaterialTheme.colorScheme.error' in (ui/'screens/InsightsScreen.kt').read_text(),
}
for name, ok in checks.items():
    print(f"{name}: {'PASS' if ok else 'FAIL'}")
if not all(checks.values()):
    raise SystemExit(1)
