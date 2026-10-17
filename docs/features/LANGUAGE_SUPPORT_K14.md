# Language Support K14

## Added
- Arabic and English app languages.
- Language selector in Settings.
- Persistent language preference using SharedPreferences.
- Automatic RTL for Arabic and LTR for English.
- Localized navigation labels, onboarding, add/edit expense, history, insights, weekly summary, settings, dialogs, feedback messages, empty states, and currency formatting.
- English keeps EGP currency while using English locale formatting.

## Compatibility
- Existing expense/category/backup data model was not changed for language support.
- Existing domain and Room persistence logic remain unchanged.
- Switching language is a UI preference and does not require a Room schema migration.

## Validation
All existing structure checks pass, plus `scripts/check-language-structure.py`.

A Gradle/APK build was not run because this project snapshot does not include a Gradle wrapper and the execution environment does not provide Gradle.
