# Kotlin Migration Stage K10 — Android file integration

## Scope

K10 connects the K9 backup/export core to Android's Storage Access Framework and shares the result through FileProvider.

## User flows

- Create backup JSON with `ACTION_CREATE_DOCUMENT`.
- Open backup JSON with `ACTION_OPEN_DOCUMENT`.
- Export expenses to CSV.
- Import CSV and replace the current state through the repository transaction.
- Export PDF.
- Share a temporary backup using `FileProvider` and the Android Sharesheet.

## Important K9 correction

The K9 CSV exporter emitted a `date` header with a local date-time, while the importer only recognized `createdAt` with an `Instant`. K10 fixes the importer to accept both forms. The `date` form is interpreted in the device `ZoneId`, preserving the instant represented by the exporter.

## Safety rules

- File imports are validated before repository replacement.
- Imported CSV expenses have `balanceApplied = false`; importing a CSV must not silently deduct the available balance.
- Android file sharing uses a non-exported `FileProvider` and read URI grants.
- Export failures must not mutate Room state.

## Validation

K10 structure validation can run without Android SDK. Full Compose/Room/SAF/PDF rendering validation still requires a real Android Gradle build and preferably an emulator/device.
