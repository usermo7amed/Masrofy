# Settings Redesign K15

## What changed

- Reorganized the Settings screen into four functional groups:
  1. Money & budget
  2. Categories
  3. Personalization & appearance
  4. Data & backups
- Added semantic Material icons to section headers and individual actions.
- Kept the existing business logic and repository calls unchanged.
- Kept Arabic/English localization and RTL/LTR behavior intact.
- Preserved compact layouts for narrow screens; actions remain full-width where needed.

## Icon mapping

- Available balance: AccountBalanceWallet
- Monthly/category budget: Savings
- Add category: Add
- Delete category: DeleteOutline
- Language: Language
- Appearance/theme: Palette
- Backup export: FileDownload
- Backup import: FileUpload
- CSV: TableChart
- PDF: PictureAsPdf
- Share backup: Share
- Save: Save
- Start new cycle: RestartAlt

## Validation

- All existing structural audits pass.
- Language/RTL/LTR audits pass.
- K15 Settings audit passes.
- No business/data-layer changes were made.
