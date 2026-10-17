from pathlib import Path
root=Path(__file__).resolve().parents[1]
main=(root/"app/src/main/java/com/masrofy/app/MainActivity.kt").read_text()
lang=(root/"app/src/main/java/com/masrofy/app/ui/i18n/AppLanguage.kt").read_text()
strings=(root/"app/src/main/java/com/masrofy/app/ui/i18n/AppStrings.kt").read_text()
settings=(root/"app/src/main/java/com/masrofy/app/ui/screens/SettingsScreen.kt").read_text()
nav=(root/"app/src/main/java/com/masrofy/app/ui/navigation/MasrofyNavHost.kt").read_text()
checks={
  "language_manager": "AppLanguageManager" in lang and "SharedPreferences" in lang,
  "arabic_english": "ARABIC" in lang and "ENGLISH" in lang,
  "bilingual_strings": '"settings"' in strings and "Settings" in strings and "الإعدادات" in strings,
  "language_setting_ui": "LanguageSection" in settings and "manager.setLanguage" in settings,
  "rtl_ltr": "LocalLayoutDirection" in main and "LayoutDirection.Rtl" in main and "LayoutDirection.Ltr" in main,
  "localized_navigation": "labelKey" in nav and "LocalAppStrings.current" in nav,
}
for k,v in checks.items(): print(f"{k}: {'PASS' if v else 'FAIL'}")
raise SystemExit(0 if all(checks.values()) else 1)
