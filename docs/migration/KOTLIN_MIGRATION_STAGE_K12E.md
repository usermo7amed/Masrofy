# K12-E — Material 3 Expressive Settings

## Scope

Reorganized Settings into semantic sections while preserving existing ViewModel/domain operations.

## Sections

- Money and budget
- Categories
- Data and backups
- Appearance

## Invariants

- All writes still go through MasrofyViewModel.
- Room/repository/domain code was not changed.
- Backup, CSV, PDF and share operations keep their existing implementations.
- Category deletion remains protected by existing domain rules.
- Feedback is presented using a secondary container.
