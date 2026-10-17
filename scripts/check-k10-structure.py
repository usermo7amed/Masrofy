from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
settings = ROOT / "app/src/main/java/com/masrofy/app/ui/screens/SettingsScreen.kt"
coordinator = ROOT / "app/src/main/java/com/masrofy/app/export/FileTransferCoordinator.kt"
importer = (ROOT / "core/src/main/kotlin/com/masrofy/core/export/CsvImporter.kt").read_text()

text = settings.read_text()
checks = {
    "SAF create/open document launchers": "rememberLauncherForActivityResult" in text and "CreateDocument" in text and "OpenDocument" in text,
    "Backup export/import wired": "exportBackup" in text and "importBackup" in text,
    "CSV export/import wired": "exportCsv" in text and "importCsv" in text,
    "PDF export wired": "exportPdf" in text,
    "Share chooser wired": "Intent.createChooser" in text,
    "Coordinator exists": coordinator.exists(),
    "CSV date compatibility": 'headers.indexOf("date")' in importer and 'headers.indexOf("createdAt")' in importer,
}
failed = [name for name, ok in checks.items() if not ok]
if failed:
    print("K10 structure audit: FAIL")
    for name in failed: print("-", name)
    raise SystemExit(1)
print("K10 structure audit: PASS")
