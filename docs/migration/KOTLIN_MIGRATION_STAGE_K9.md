# K9 — Backup, CSV, PDF, import, and sharing

## Implemented
- Stable JSON backup codec compatible with the legacy state shape.
- Backup validation through the existing domain validator before serialization and after decoding.
- CSV export with RFC-style escaping for commas, quotes, and line breaks.
- CSV import for the legacy `amount,category,note,createdAt` format.
- CSV import never changes the available balance automatically; imported expenses use `balanceApplied = false` until explicitly handled by the domain/UI workflow.
- Android SAF-based file read/write services for JSON and CSV.
- Native `PdfDocument` report generation without a WebView dependency, using `StaticLayout`/RTL text layout for Arabic shaping and direction.
- Android sharing intent helper with temporary read permission support.
- FileProvider path configuration for app-owned shared files.

## Safety rules
- Never replace Room data before a backup is fully parsed and domain-validated.
- Backup import is still executed through `LegacyStateRoomMigrator`, which writes in one Room transaction and verifies counts/totals.
- Export failures must not mutate application data.
- Do not log backup contents, OAuth/session tokens, or exported file contents.

## Validation status
- Core K9 export/import logic has isolated Kotlin tests.
- Android PDF/file/share code is source-audited but requires the Android SDK/Gradle environment for compilation and device testing.


## Compatibility notes
- New JSON backups keep the same v1 core fields used by the legacy Stage 10 importer.
- The legacy `data` envelope remains supported by `LegacyStateJsonImporter` for old files.
- CSV import uses the legacy headers `amount,category,note,createdAt` and adds imported expenses with `balanceApplied = false`; it never silently changes the available balance.
- PDF generation is native Android and does not depend on WebView.

## Not yet device-verified
- Full Gradle/Room/KSP/Compose compilation requires an Android SDK + Gradle environment.
- SAF file picker, PDF rendering, and Android Sharesheet need a physical/emulator smoke test in the next integration stage.
