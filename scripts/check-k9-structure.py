#!/usr/bin/env python3
from pathlib import Path
import sys

root = Path(__file__).resolve().parents[1]
required = {
    "backup codec": root / "core/src/main/kotlin/com/masrofy/core/export/BackupJsonCodec.kt",
    "csv exporter": root / "core/src/main/kotlin/com/masrofy/core/export/CsvExporter.kt",
    "csv importer": root / "core/src/main/kotlin/com/masrofy/core/export/CsvImporter.kt",
    "backup file service": root / "app/src/main/java/com/masrofy/app/export/BackupFileService.kt",
    "csv file service": root / "app/src/main/java/com/masrofy/app/export/CsvFileService.kt",
    "pdf generator": root / "app/src/main/java/com/masrofy/app/export/PdfReportGenerator.kt",
    "share intent": root / "app/src/main/java/com/masrofy/app/export/ShareFileIntent.kt",
    "provider paths": root / "app/src/main/res/xml/file_paths.xml",
    "K9 tests": root / "core/src/test/kotlin/com/masrofy/core/K9ExportTests.kt",
}
missing = [name for name, path in required.items() if not path.is_file()]
if missing:
    print("K9 structure audit: FAIL")
    for item in missing:
        print("- missing:", item)
    sys.exit(1)

manifest = (root / "app/src/main/AndroidManifest.xml").read_text()
for token in ["androidx.core.content.FileProvider", "@xml/file_paths", "grantUriPermissions"]:
    if token not in manifest:
        print(f"K9 structure audit: FAIL (missing {token})")
        sys.exit(1)

codec = required["backup codec"].read_text()
for token in ["version", "exportedAt", "balanceApplied", "StateValidator.validate"]:
    if token not in codec:
        print(f"K9 structure audit: FAIL (backup codec missing {token})")
        sys.exit(1)

csv_import = required["csv importer"].read_text()
for token in ["amount", "category", "StateValidator.validate", "UUID.randomUUID"]:
    if token not in csv_import:
        print(f"K9 structure audit: FAIL (CSV importer missing {token})")
        sys.exit(1)

print("K9 export/import structure audit: PASS")
