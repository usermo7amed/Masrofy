from pathlib import Path

root = Path(__file__).resolve().parents[1]
settings = root / 'app/src/main/java/com/masrofy/app/ui/screens/SettingsScreen.kt'
strings = root / 'app/src/main/java/com/masrofy/app/ui/i18n/AppStrings.kt'
s = settings.read_text()
t = strings.read_text()
checks = {
    'settings_screen': 'fun SettingsScreen(' in s,
    'money_section': 'SettingsSectionTitle(Icons.Outlined.AccountBalanceWallet' in s,
    'categories_section': 'SettingsSectionTitle(Icons.Outlined.Category' in s,
    'personalization_section': 'SettingsSectionTitle(Icons.Outlined.Palette' in s,
    'data_section': 'SettingsSectionTitle(Icons.Outlined.Backup' in s,
    'balance_icon': 'Icons.Outlined.AccountBalanceWallet' in s,
    'budget_icon': 'Icons.Outlined.Savings' in s,
    'category_add_icon': 'Icons.Outlined.Add' in s,
    'category_delete_icon': 'Icons.Outlined.DeleteOutline' in s,
    'language_icon': 'Icons.Outlined.Language' in s,
    'theme_icon': 'Icons.Outlined.Palette' in s,
    'backup_export_icon': 'Icons.Outlined.FileDownload' in s,
    'backup_import_icon': 'Icons.Outlined.FileUpload' in s,
    'csv_icon': 'Icons.Outlined.TableChart' in s,
    'pdf_icon': 'Icons.Outlined.PictureAsPdf' in s,
    'share_icon': 'Icons.Outlined.Share' in s,
    'save_icon': 'Icons.Outlined.Save' in s,
    'cycle_icon': 'Icons.Outlined.RestartAlt' in s,
    'personalization_ar': '"personalization" to "التخصيص والمظهر"' in t,
    'personalization_en': '"personalization" to "Personalization & appearance"' in t,
    'personalization_subtitle_ar': '"personalization_subtitle" to "اللغة والمظهر وتجربة الاستخدام"' in t,
    'personalization_subtitle_en': '"personalization_subtitle" to "Language, appearance, and user experience"' in t,
}
failed = [k for k, v in checks.items() if not v]
for k, v in checks.items():
    print(f'{k}: {"PASS" if v else "FAIL"}')
if failed:
    raise SystemExit(1)
