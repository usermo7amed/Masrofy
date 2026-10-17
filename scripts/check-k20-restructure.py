from pathlib import Path
ROOT = Path(__file__).resolve().parents[1]
ui = ROOT / 'app/src/main/java/com/masrofy/app/ui'
checks = {
    'home_screen_exists': (ui/'screens/HomeScreen.kt').exists(),
    'home_top_level': 'data object Home' in (ui/'navigation/MasrofyDestination.kt').read_text(),
    'four_primary_tabs': 'listOf(Home, History, Insights, Settings)' in (ui/'navigation/MasrofyDestination.kt').read_text(),
    'home_is_start': 'startDestination = MasrofyDestination.Home.route' in (ui/'navigation/MasrofyNavHost.kt').read_text(),
    'weekly_secondary': 'currentDestination?.route == "weekly"' in (ui/'navigation/MasrofyNavHost.kt').read_text(),
    'weekly_back_path': 'onBackToInsights' in (ui/'screens/WeeklyScreen.kt').read_text(),
    'home_primary_action': 'quick_add_expense' in (ui/'screens/HomeScreen.kt').read_text(),
    'home_recent_activity': 'recent_expenses' in (ui/'screens/HomeScreen.kt').read_text(),
}
for name, ok in checks.items():
    print(f'{name}: {'PASS' if ok else 'FAIL'}')
if not all(checks.values()):
    raise SystemExit(1)
