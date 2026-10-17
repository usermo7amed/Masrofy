from pathlib import Path

root = Path(__file__).resolve().parents[1]
required = [
    root / "core/src/main/kotlin/com/masrofy/core/domain/AnalyticsDashboard.kt",
    root / "core/src/test/kotlin/com/masrofy/core/K7AnalyticsTests.kt",
    root / "app/src/main/java/com/masrofy/app/ui/screens/InsightsScreen.kt",
]
for path in required:
    if not path.exists():
        raise SystemExit(f"Missing K7 file: {path}")

nav = (root / "app/src/main/java/com/masrofy/app/ui/navigation/MasrofyNavHost.kt").read_text()
for token in ("InsightsScreen", "AnalyticsDashboard.buildInsights"):
    if token not in nav:
        raise SystemExit(f"Navigation integration missing: {token}")

analytics = (root / "core/src/main/kotlin/com/masrofy/core/domain/AnalyticsDashboard.kt").read_text()
if "monthlyTrend" not in analytics or "categoryBudgetProgress" not in analytics or "weeklySummary" not in analytics:
    raise SystemExit("K7 analytics source is incomplete")

print("K7 structure audit: PASS")
