from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
required = [
    ROOT / "app/src/main/java/com/masrofy/app/MainActivity.kt",
    ROOT / "app/src/main/java/com/masrofy/app/ui/theme/Color.kt",
    ROOT / "app/src/main/java/com/masrofy/app/ui/theme/Theme.kt",
    ROOT / "app/src/main/java/com/masrofy/app/ui/navigation/MasrofyDestination.kt",
    ROOT / "app/src/main/java/com/masrofy/app/ui/navigation/MasrofyNavHost.kt",
    ROOT / "app/src/main/java/com/masrofy/app/ui/screens/MissingExpenseScreen.kt",
]
for path in required:
    if not path.is_file():
        raise SystemExit(f"Missing K4 file: {path}")

build = (ROOT / "app/build.gradle.kts").read_text(encoding="utf-8")
for token in (
    'id("org.jetbrains.kotlin.plugin.compose")',
    'compose = true',
    'androidx.compose:compose-bom:2026.06.00',
    'androidx.activity:activity-compose:1.13.0',
    'androidx.navigation:navigation-compose:2.9.8',
):
    if token not in build:
        raise SystemExit(f"Missing K4 build requirement: {token}")

main = (ROOT / "app/src/main/java/com/masrofy/app/MainActivity.kt").read_text(encoding="utf-8")
for token in ("ComponentActivity", "setContent", "enableEdgeToEdge", "collectAsStateWithLifecycle", "MasrofyTheme", "MasrofyNavHost"):
    if token not in main:
        raise SystemExit(f"Missing K4 MainActivity requirement: {token}")

print("K4 structure audit: PASS")
