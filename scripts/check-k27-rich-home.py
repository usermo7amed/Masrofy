from pathlib import Path
root=Path(__file__).resolve().parents[1]
engine=(root/'core/src/main/kotlin/com/masrofy/core/domain/SmartSpendingInsights.kt').read_text()
home=(root/'app/src/main/java/com/masrofy/app/ui/screens/HomeScreen.kt').read_text()
strings=(root/'app/src/main/java/com/masrofy/app/ui/i18n/AppStrings.kt').read_text()
checks={
'local_engine':'object SmartSpendingInsights' in engine and 'java.net' not in engine,
'budget_warning':'smart_budget_warning' in engine,
'month_comparison':'smart_category_rise' in engine and 'smart_category_drop' in engine,
'top_category':'smart_top_category' in engine,
'personalized_rail':'for_you' in home and 'SmartInsightCard' in home,
'analytics_path':'SmartInsightCard(insight, onOpenInsights)' in home,
'bilingual':all(x in strings for x in ['For you this month','لك هذا الشهر','Calculated privately on this device']),
'unit_test':(root/'core/src/test/kotlin/com/masrofy/core/SmartSpendingInsightsTest.kt').exists(),
}
for k,v in checks.items(): print(f'{k}: {"PASS" if v else "FAIL"}')
if not all(checks.values()): raise SystemExit(1)
